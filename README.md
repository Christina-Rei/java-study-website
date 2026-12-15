# java智学 后端（Spring Boot）

Java 异常处理智能学习平台的后端工程，按系统架构设计、数据库详细设计、接口设计文档实现 **完整后端功能**：数据库自动初始化、持久层、业务层、接口层、JWT 鉴权、统一返回与全局异常处理。

上游依据：`../docs/系统设计/系统架构设计.md`、`../docs/后端设计/数据库详细设计文档.md`、`../docs/后端设计/接口设计文档.md`、`../docs/后端设计/schema.sql`、`../docs/后端设计/seed.sql`。

## 技术栈

| 层 | 选型 |
|---|---|
| 语言 | Java 17 |
| 框架 | Spring Boot 3.2.5 |
| ORM | MyBatis-Plus 3.5.7 |
| 数据库 | MySQL 8.0（InnoDB / utf8mb4） |
| 鉴权 | 自实现 JWT（HMAC-SHA256，JDK 内置，无额外依赖） |
| 密码 | BCrypt（spring-security-crypto） |
| 校验 | spring-boot-starter-validation（@Valid） |

## 目录结构

```
后端/
├── pom.xml
└── src/main/
    ├── java/com/zhixue/
    │   ├── ZhixueApplication.java          # 启动类（@MapperScan）
    │   ├── common/                          # 统一返回、错误码、业务异常、全局异常处理、分页
    │   │   ├── Result.java / PageResult.java
    │   │   ├── ErrorCode.java / BizException.java
    │   │   └── GlobalExceptionHandler.java
    │   ├── config/                          # MyBatis-Plus 分页插件、CORS
    │   ├── security/                        # JWT 工具、鉴权过滤器、用户上下文、Token 黑名单
    │   ├── init/DatabaseInitializer.java    # 空库自动建表 + 种子导入（幂等）
    │   ├── entity/                          # 15 张表实体（+ vo 统计视图结果）
    │   ├── mapper/                          # 15 个 Mapper（BaseMapper + 联表/视图查询）
    │   ├── dto/                             # 请求/响应对象（auth/user/kb/question/record/ai）
    │   ├── service/                         # Auth/User/Knowledge/Question/Record/Ai 服务
    │   └── controller/                      # 6 个 Controller（27 接口）
    └── resources/
        ├── application.yml
        ├── db/schema.sql                    # 建表 + CHECK + 视图 + 触发器
        ├── db/seed.sql                      # 种子数据
        └── mapper/*.xml                     # 联表查询结果映射
```

## 运行前置

1. JDK 17、Maven 3.6+、MySQL 8.0（本地 `localhost:3306`）。
2. MySQL 账号默认 `root/root`，可用环境变量覆盖：
   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=你的密码
   ```

> 连接串带 `createDatabaseIfNotExist=true`，首次启动自动建库 `java_zhixue`；若账号无 CREATE 权限，先手动建库：
> `mysql -u root -p -e "CREATE DATABASE java_zhixue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"`

## 启动

```bash
cd 后端
mvn spring-boot:run
```

启动日志出现 `[数据库初始化] 完成。` 即表示建库建表与种子导入成功，服务监听 `http://localhost:8080`。

> 手动执行 SQL（二选一）：`mysql -u root -p < src/main/resources/db/schema.sql` 再执行 `seed.sql`。

## 演示账号

| 用户名 | 密码 |
|---|---|
| `liming` | `123456` |

## 已实现接口（27 个，对应接口设计文档）

| 模块 | 接口 | 鉴权 |
|---|---|---|
| 认证 | `POST /api/auth/register` `POST /api/auth/login` `POST /api/auth/logout` | 🔓/🔓/🔒 |
| 用户 | `GET/PUT /api/users/me` `PUT /api/users/me/password` | 🔒 |
| 知识 | `GET /api/kb/knowledge-points` `GET .../{kpId}` `GET .../{kpId}/related` `POST /api/kb/search` `GET /api/kb/chunks/{chunkId}` `GET /api/home` `GET /api/kb/hot-searches` | 🔓 |
| 题库 | `GET /api/kb/questions` `GET /api/kb/questions/{id}`（🔓）`POST /api/questions/{id}/submit` 错题本查/增/删（🔒） | 混合 |
| 记录 | `GET /api/users/me/records/summary` `/mastery` `/history` `POST /api/users/me/progress` | 🔒 |
| AI | `POST /api/ai/chat` `GET/POST /api/ai/conversations` `GET /api/ai/conversations/{id}/messages` | 🔒 |

## 关键设计说明

1. **统一返回 + 全局异常**：所有接口返回 `{code,message,data}`；业务异常经 `@RestControllerAdvice` 统一转换，未捕获异常记录堆栈日志（不裸 printStackTrace）——呼应课程「异常处理」专题。
2. **判题规则**：单选/判断/代码阅读精确匹配、多选无序集合相等、填空大小写不敏感多答案；判题结果写 `practice_record`，错题收录由触发器 `trg_practice_wrong` 自动完成（避免重复计数）。
3. **JSON 列类型化**：`keywords/options/answer/common_wrong/tags/context/refs` 用 `JacksonTypeHandler` 映射为 `List`/`Map`。
4. **字符串主键稳定**：知识点/片段/题目沿用种子包 `EX-*` 字符串 ID，不重排不自动生成。
5. **AI 检索式问答**：`POST /api/ai/chat` 先检索知识库（topK=4）再拼装回答并附引用；未命中明确拒答、不编造。真实大模型调用作为扩展点（替换 `AiService` 中检索拼装逻辑即可）。
6. **空库自动初始化 + 幂等**：`DatabaseInitializer` 仅当表不存在时建表、表为空时导入种子，支持 `DELIMITER` 指令执行触发器。

## 联调提示

- 前端 Axios 需统一拦截 `code != 0` 与 `code == 1002`（未登录跳登录页）。
- 鉴权：登录后请求头带 `Authorization: Bearer <token>`；知识/题库只读接口无需登录。
- CORS 已全局放开，前端 Vite dev server 可直接调用 `http://localhost:8080`。
