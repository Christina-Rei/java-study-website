# java智学 — Java 异常处理智能学习平台

面向「Java 异常处理」专题的智能学习平台，提供知识库学习、题库练习、错题本、学习记录与 AI 检索式问答。前后端分离，并已完整对接。

## 快速启动

Windows 安装 JDK 17、Maven、Node.js 和 MySQL 8，启动数据库后双击 **启动项目.cmd**，按提示输入 DeepSeek 密钥。更换密钥可双击 **配置密钥.cmd**。首次留空可使用站内资料。默认本机数据库 root/root，可通过 DB_USERNAME 与 DB_PASSWORD 调整。浏览器自动打开后登录，进入学习助手即可选择联网并查看用量。

[联网搜索、限额与费用管理](docs/智能体设计与测试/联网搜索与费用管理.md) 包含启动、部署、默认预算、轮换密钥和并发验证结果。公开部署前请先阅读。

## 学习助手更新

[第19组部署与测试说明](docs/智能体设计与测试/DeepSeek接入与部署说明.md) 和 [智能体接口](docs/智能体设计与测试/智能体接口设计.md) 说明当前实现，以此为准。测试前备份数据库。首次启动自动执行 db/assistant.sql 增量迁移。未配置 DEEPSEEK_API_KEY 时使用本地知识资料。页面位于 /#/assistant 。

## 功能特性

- **知识库**：三级知识树（4 模块 / 16 分组 / 36 叶子知识点，共 56 节点），含讲解、代码示例与常见错误
- **题库**：单选 / 多选 / 判断 / 填空 / 代码阅读五种题型，自动判题
- **学习记录**：掌握度、练习统计、历史记录
- **错题本**：判题后由触发器自动收录，支持手动增删
- **学习助手**：DeepSeek 流式问答、知识库检索、习题辅导、日志诊断、学习建议、文件解析和历史会话管理
- **账号体系**：注册 / 登录 / JWT 鉴权 / 个人中心

## 技术栈

| 端 | 技术 |
|---|---|
| 前端 | Vue 3 + Vite 5 + Element Plus + Vue Router 4 |
| 后端 | Spring Boot 3.2.5 + MyBatis-Plus 3.5.7（Java 17） |
| 数据库 | MySQL 8.0（InnoDB / utf8mb4） |
| 鉴权 | 自实现 JWT（HMAC-SHA256）+ BCrypt |

## 目录结构

```
.
├── backend/                     # Spring Boot 后端（27 个接口）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/zhixue/     # controller / service / mapper / entity / dto / security …
│       └── resources/
│           ├── application.yml
│           ├── db/schema.sql    # 建库建表 + 视图 + 触发器
│           └── db/seed.sql      # 种子数据
├── frontend/                    # Vue 3 前端
│   ├── package.json / vite.config.js
│   └── src/                     # views / components / api / router / store …
├── deploy/                      # 云服务器部署配置（传统方式）
│   ├── nginx.conf               # 前端托管 + /api 反向代理
│   ├── java-zhixue-backend.service   # systemd 服务
│   └── deploy.sh                # 一键部署脚本
├── docs/                        # 设计文档（需求/系统/数据库/接口/原型/知识库种子包）
└── README.md
```

## 本地开发

### 前置要求

JDK 17、Maven 3.6+、Node.js 18+（Vite 5 要求）、MySQL 8.0（本机 3306 已启动）。

### 1. 启动后端

```bash
# Windows Git Bash 下 Maven 通常不在 PATH，先加入（路径按你的安装位置改）
export PATH="/d/Maven/apache-maven-3.9.11/bin:$PATH"

cd backend
export DB_USERNAME=root
export DB_PASSWORD=你的本地MySQL密码
mvn spring-boot:run          # 监听 http://localhost:8080
```

首次启动会自动建库建表并导入种子数据，日志出现 `[数据库初始化] 完成。` 即成功。

### 2. 启动前端（另开一个终端）

```bash
cd frontend
npm install                  # 首次运行执行一次
npm run dev                  # http://localhost:5173，/api 已代理到 8080
```

### 3. 访问

浏览器打开 http://localhost:5173，用演示账号 `liming` / `123456` 登录。

> 生产构建：`cd frontend && npm run build`，产物在 `frontend/dist/`。

## 云服务器部署（传统方式）

> 部署目标：JDK 17 + Maven + Node 18+ + Nginx + MySQL 8.0。
> 前端由 Nginx 托管静态产物，`/api` 反向代理到本机 8080 的 Spring Boot 服务（systemd 常驻）。

### 1. 环境准备（以 Ubuntu 22.04 为例）

```bash
# JDK 17 + Maven + Nginx + MySQL
sudo apt update
sudo apt install -y openjdk-17-jdk maven nginx mysql-server python3 curl util-linux

# Node 22
curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
sudo apt install -y nodejs
```

> CentOS / Alibaba Cloud Linux 等发行版请把 `apt` 换成对应包管理器（`yum`/`dnf`），并安装 `nodejs`、`nginx`、`mysql-server` 等。

### 2. 获取代码

```bash
# 上传本次完整源码并进入含 deploy、frontend、backend 的目录
cd /path/to/project
```

### 3. 配置 MySQL

```bash
sudo mysql
```

在 MySQL 里执行（创建专用账号；后端连接串带 `createDatabaseIfNotExist=true`，不建库也会自动创建）：

```sql
CREATE DATABASE IF NOT EXISTS java_zhixue DEFAULT CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'zhixue'@'localhost' IDENTIFIED BY '你的强密码';
GRANT ALL PRIVILEGES ON java_zhixue.* TO 'zhixue'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 4. 一键部署

```bash
sudo bash deploy/deploy.sh
```

首次按提示输入 MySQL 密码和可选的 DeepSeek 密钥，JWT 自动生成。重部署保留 /opt/java-zhixue/backend/env 和已有 Nginx 站点。更换密钥使用 `sudo bash deploy/deploy.sh --rotate-key`，禁用使用 `sudo bash deploy/deploy.sh --disable-ai`。部署后确认 Nginx 默认站点、域名和 HTTPS 配置。

### 5. 手动部署（不使用脚本时）

```bash
# 后端
cd backend && mvn clean package -DskipTests && cd ..
sudo mkdir -p /opt/java-zhixue/backend/logs /opt/java-zhixue/frontend
sudo cp backend/target/java-zhixue-*.jar /opt/java-zhixue/backend/java-zhixue.jar

# 前端
cd frontend && npm ci && npm run build && cd ..
sudo cp -r frontend/dist/. /opt/java-zhixue/frontend/

# 环境变量
sudo python3 deploy/configure_env.py
id java-zhixue || sudo useradd --system --no-create-home --shell /usr/sbin/nologin java-zhixue

# Nginx + systemd
sudo cp deploy/nginx.conf /etc/nginx/conf.d/java-zhixue.conf
sudo nginx -t && sudo systemctl reload nginx
sudo cp deploy/java-zhixue-backend.service /etc/systemd/system/
sudo systemctl daemon-reload && sudo systemctl enable --now java-zhixue-backend
```

### 6. 验证与排错

```bash
# 后端是否启动、是否初始化完成
systemctl status java-zhixue-backend
tail -f /opt/java-zhixue/backend/logs/app.log

# 本地后端自检
curl http://127.0.0.1:8080/api/home
```

浏览器访问 `http://<服务器IP>/`。常见问题：

- **打不开网页**：确认云控制台安全组已放行 **80** 端口；本机 `ufw` 放行 `sudo ufw allow 80/tcp`。
- **接口 502**：后端没起来，看 `app.log`；若数据库初始化失败，确认 MySQL 账号权限与密码（`env` 文件）正确。
- **MySQL 拒绝连接**：确认 `java_zhixue` 库与 `zhixue` 账号已按第 3 步创建，密码一致。

## 配置项（环境变量）

| 变量 | 默认 | 说明 |
|---|---|---|
| `DB_USERNAME` | `root` | MySQL 账号 |
| `DB_PASSWORD` | `root` | MySQL 密码 |
| `JWT_SECRET` | 内置开发值 | JWT 签名密钥，**生产务必更换** |
| `DEEPSEEK_API_KEY` | 空 | DeepSeek API 密钥；为空时学习助手走「本地知识库检索」模式 |
| `DEEPSEEK_MODEL` | `deepseek-flash` | DeepSeek 模型名（可选 `deepseek-v4-pro` 等） |
| `DEEPSEEK_BASE_URL` | `https://api.deepseek.com` | DeepSeek API 地址 |
| `AI_DAILY_LIMIT` | `20` | 每日在线调用次数上限 |
| `AI_PER_MINUTE` / `AI_SITE_PER_MINUTE` | `5` / `15` | 个人 / 全站每分钟限流 |
| `AI_DAILY_BUDGET` / `AI_MONTHLY_BUDGET` | `5` / `50` | 日 / 月预算（人民币，按单价预估） |
| `AI_WEB_ENABLED` | `true` | 是否允许联网搜索 |
| `AI_MAX_OUTPUT` | `4096` | 单次最大输出 token |

> 生产环境通过 `/opt/java-zhixue/backend/env`（systemd `EnvironmentFile`）注入，本地开发可直接 `export`。

## AI 接入（DeepSeek API）

学习助手的对话生成依赖 DeepSeek，接入只需配置一个密钥，其余走默认值：

1. 到 [DeepSeek 开放平台](https://platform.deepseek.com/) 创建 API Key（形如 `sk-…`）。
2. 通过**环境变量**注入，**不要把密钥写进代码或提交到 Git**：

   ```bash
   # 本地开发（Windows Git Bash）
   export DEEPSEEK_API_KEY=sk-你的密钥

   # 或双击根目录「配置密钥.cmd」，用 Windows 账户加密保存到仓库外
   # （%LOCALAPPDATA%\JavaZhixue\deepseek.dpapi），不会上传 GitHub

   # 云服务器（systemd EnvironmentFile）
   echo 'DEEPSEEK_API_KEY=sk-你的密钥' | sudo tee -a /opt/java-zhixue/backend/env
   sudo systemctl restart java-zhixue-backend
   ```

3. 重启后端后，学习助手自动从「本地检索」切换为「DeepSeek」模式，支持流式问答与联网搜索。

**安全提醒**：密钥只放后端环境变量；`.gitignore` 已忽略 `.env`、`.env.local`、`/deploy/env`、`*.dpapi`；提交前用 `git grep -n "sk-"` 自检。前端任何 `VITE_*` 变量都会暴露到浏览器，切勿把密钥写进前端。

## 数据库说明

- 数据库名 `java_zhixue`，连接串带 `createDatabaseIfNotExist=true`，首次启动自动建库。
- 建表与种子数据由 `DatabaseInitializer` 幂等执行（仅空库时导入），脚本见 `backend/src/main/resources/db/`。
- 也可手动导入：`mysql -u root -p java_zhixue < backend/src/main/resources/db/schema.sql`，再执行 `seed.sql`。

## 接口概览

原有普通业务接口统一返回 `{code, message, data}`，详见 [backend/README.md](backend/README.md)。模块：认证 / 用户 / 知识库 / 题库 / 学习记录 / AI 问答。

## 知识库导入接口（预留）

知识库同学交付「完整版」数据（80+ 知识点、更多片段/题目）后，可直接调用导入接口，无需改 `seed.sql` 重新初始化。

- **接口**：`POST /api/kb/import`
- **开关**：`application.yml` 中 `zhixue.kb.import-enabled`（默认开，公网部署前设置 KB_IMPORT_ENABLED=false）；若设了 `zhixue.kb.import-token`，需带请求头 `X-Admin-Token`
- **请求体**：字段对齐知识库种子包 v0.1（snake_case），三类数据均可选、可任意组合：

```json
{
  "kb_version": "0.2.0",
  "knowledge_points": [
    { "kp_id": "EX-01", "title": "异常的概念与体系", "level": 1, "parent_id": null, "order": 1, "keywords": ["异常"] }
  ],
  "chunks": [
    {
      "chunk_id": "EX-CH-0001",
      "kb_version": "0.2.0",
      "kp_ids": ["EX-01-02-01"],
      "title": "Throwable 继承体系",
      "type": "concept",
      "difficulty": 1,
      "text": "Java 中所有能被 throw 的对象都继承自 Throwable……",
      "source": { "id": "SRC-ORACLE-01", "title": "The Java Tutorials", "url": "https://…", "license": "…", "locator": "…" },
      "keywords": ["Throwable"],
      "min_jdk": 8,
      "updated_at": "2026-11-21"
    }
  ],
  "questions": [
    {
      "question_id": "EX-Q-0001",
      "kp_ids": ["EX-01-03-01"],
      "type": "single",
      "difficulty": 1,
      "stem": "下列哪个异常属于受检异常？",
      "options": [{ "key": "A", "text": "NullPointerException" }, { "key": "B", "text": "IOException" }],
      "answer": ["B"],
      "explanation": "IOException 继承 Exception，属于受检异常。",
      "common_wrong": { "A": "NPE 是运行时异常。" },
      "source_chunk_ids": ["EX-CH-0002"],
      "score": 2,
      "tags": ["受检异常"]
    }
  ]
}
```

- **语义**：按主键（`kp_id` / `chunk_id` / `question_id`）upsert；关联表（片段-知识点、题目-知识点、题目-片段）先删后插；整个导入在一个事务内，任一条失败整体回滚。
- **说明**：智能体（大模型）侧接口暂未预留，待拿到大模型后再接入（扩展点已标注在 `AiService`）。
