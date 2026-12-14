# backend/config —— 外部配置目录（注意加载优先级）

这个目录是 **Spring Boot 的「外部配置目录」**：当工作目录（CWD）为 `backend/` 时，
`file:./config/` 就指向这里，其中的 `application.yml` 会被自动加载，并且
**优先级高于 classpath 下的 `application-{profile}.yml`**。

## 谁会以 `backend/` 作为 CWD？

只有 `manager-api`：

```xml
<!-- backend/manager-api/pom.xml -->
<workingDirectory>${project.basedir}/..</workingDirectory>
```

设置它是为了让 `data/uploads`、`local-secrets.yml` 相对 `backend/` 解析。
`buyer-api` / `im-api` 没有这个设置，CWD 是各自的模块目录，不会加载本目录。

## 现在怎么组织的

本地开发默认全部指向本机 `127.0.0.1`（MySQL `3306` / Redis `6379`）。

| 文件 | 用途 | 谁加载 |
|---|---|---|
| `application.yml` | 本地默认中间件地址（与各 `*-api` classpath 基线一致） | 外部目录扫描（CWD=`backend/` 时） |
| `application-dev.yml` | **本地开发覆盖**：显式本机地址 + 导入 `local-secrets.yml` | 同上，`dev` profile 下生效 |

`application-dev.yml` 通过 `spring.config.import: optional:file:./local-secrets.yml`
复用 `backend/local-secrets.yml` 里的数据库密码（该文件 gitignored）。

## 改动这里时的检查清单

1. 改 `config/application.yml` 后，确认仍指向本机，且 `application-dev.yml` 继续导入 `local-secrets.yml`；
2. 本地启动验证：`cd backend && .\mvnw.cmd -o -pl manager-api -am -DskipTests spring-boot:run`
   日志里应出现 `The following 1 profile is active: "dev"` 与
   `connections initialized for 127.0.0.1/127.0.0.1:6379`；
3. 集群/生产部署走各 `*-api` 的 `prod` profile + 环境变量，不依赖本目录旧集群地址。
4. **生产密钥不写进仓库**：`buyer-api` / `manager-api` / `im-api` 的 `application-prod.yml`
   强制环境变量 `BREEZE_JWT_SECRET`、`BREEZE_REDIS_PASSWORD`、`BREEZE_DB_PASSWORD`
   （无默认值，缺则启动失败）。可选：`BREEZE_REDIS_HOST`、`BREEZE_DB_HOST`、
   `BREEZE_DB_USERNAME`、`BREEZE_DB_USE_SSL`（默认 `true`）、`BREEZE_CORS_ALLOWED_ORIGINS`。
