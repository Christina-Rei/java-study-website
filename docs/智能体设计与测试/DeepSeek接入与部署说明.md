# 第19组 Java 智学部署说明

## Windows 一键启动

安装下列依赖并启动 MySQL，双击源码根目录的 **启动项目.cmd**，按提示隐藏输入密钥。需要换钥时双击 **配置密钥.cmd**。详见同目录 [联网搜索与费用管理](联网搜索与费用管理.md)，包括 Linux 一键部署及费用设置。

## 手动启动

使用 JDK 17、Maven 3.9、Node.js 20 或 22、MySQL 8。打开项目根目录，确认 mvn -v 使用 JDK 17，MySQL 在 localhost:3306 运行。给开发用数据库用户授予 java_zhixue 库的建表、修改表、触发器、视图、读写权限。已有数据先备份。前后端分别在两个 PowerShell 终端运行。

```powershell
$env:DB_USERNAME = "你的数据库用户"
$env:DB_PASSWORD = "你的数据库密码"
$env:JWT_SECRET = "换成至少32字节随机字符串"
# 可选。通过本机私密环境配置 DEEPSEEK_API_KEY，切勿提交到 Git
$env:DEEPSEEK_MODEL = "deepseek-flash"
mvn -f backend/pom.xml clean package
java -jar backend/target/java-zhixue-1.0.0.jar
```

Windows 可在配置环境变量后直接使用 .\backend\start-local.ps1 完成打包和启动。部分 Windows 主机在 UnixDomainSockets.connect 抛出 Invalid argument。测试机通过在 Java 命令中指定完整的长目录解决，路径长度不足时可在项目下新建较长的临时目录，使用以下命令。

```powershell
$socketPath = Join-Path $PWD ('java-temp-' + ('x' * 95))
New-Item -ItemType Directory -Force -Path $socketPath
java "-Djdk.net.unixdomain.tmpdir=$socketPath" -jar backend/target/java-zhixue-1.0.0.jar
```

```powershell
Set-Location frontend
npm ci
npm run dev
```

访问 http://localhost:5173/#/assistant ，注册测试账号。页面显示“本地检索”时可使用资料检索、练习提示、错题讲解、日志线索、历史及学习建议。配置密钥后重新启动后端，显示 DeepSeek 仅代表已配置。发送“finally 里的 return 有何影响”，检查出现流式回答且没有降级提示，才表示在线调用成功。使用私密环境配置密钥，演示时勿展示终端环境变量。附件正文可能发送到模型，请先删除个人信息及密钥。

## 数据与配置

- 应用启动以连接串指定的库为准。空库自动执行 schema.sql、seed.sql，再执行 assistant.sql。已有旧库执行增量迁移，按列检查后跳过已有字段。不要手工反复执行 ALTER。手工导入时三份脚本需在同一目标库按上述顺序执行一次。测试库可通过 SPRING_DATASOURCE_URL 独立指定。
- 数据库脚本位于 backend/src/main/resources/db。语料在每次检索时由知识详情和片段动态组织，无需安装向量库。仅在可信环境启用知识导入，生产环境设置 KB_IMPORT_ENABLED=false，启用时设置 KB_IMPORT_TOKEN。
- DeepSeek 通过后端 POST /chat/completions 访问。默认地址 https://api.deepseek.com 。模型名可由 DEEPSEEK_MODEL 调整。在线参数包括 stream=true、max_tokens=4096 和 thinking.type。参考 [官方接入说明](https://api-docs.deepseek.com/zh-cn/) 与 [思考模式](https://api-docs.deepseek.com/zh-cn/guides/thinking_mode/)。
- 云端构建使用 npm run build，托管 frontend/dist，Nginx 反向代理 /api/ 到 8080，关闭响应缓冲。密钥与数据库参数写入后端进程的受限环境文件，重新部署时保留配置。仅对可信用户演示，公网部署须开启 HTTPS 并关闭默认演示账号。
- 依赖清单位于 pom.xml 和 package-lock.json。后端使用 Spring Boot、MyBatis-Plus、MySQL Connector/J、PDFBox 和 POI。前端使用 Vue 3、Element Plus、Vite、Lucide、markdown-it、DOMPurify 和 highlight.js。

## 复测

在隔离的空库上启动后端，不配置模型密钥，设置 QA_URL=http://127.0.0.1:8080/api 。安装 Python 的 requests、python-docx、pymupdf 后执行 python backend/qa/check.py。脚本会注册临时账号、生成练习和会话数据，写入当前目录 results.json。模拟模型测试运行 mvn -f backend/pom.xml test，无需密钥。测试未调用付费接口。
