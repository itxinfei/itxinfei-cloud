# Nacos 配置脱敏模板

`docs/config/` 因含内网 IP 与明文口令被 `.gitignore` 排除，克隆后是空目录。这里给出**可直接提交**的脱敏模板：只保留配置结构，地址、账号、口令、密钥一律换成占位符。

- 目录位置：`config-templates/nacos/`，不受 `.gitignore` 影响
- 适用版本：Nacos 3.x，Group 统一 `DEFAULT_GROUP`
- 配置根键必须是 `itxinfei`（Java 侧是 `@ConfigurationProperties(prefix = "itxinfei")`），写成 `xinfei` 整段都不生效

## 文件与 Data ID 对照

| 文件 | Data ID | 格式 | 说明 |
| --- | --- | --- | --- |
| `itxinfei.yml` | `itxinfei.yml` | YAML | 共享配置：Redis、MyBatis-Flex 数据源、knife4j、swagger、日志 |
| `itxinfei-dev.yml` | `itxinfei-dev.yml` | YAML | dev 环境覆盖项 |
| `itxinfei-gateway.yml` | `itxinfei-gateway.yml` | YAML | 网关专属配置 |
| `itxinfei-gateway-dev.yml` | `itxinfei-gateway-dev.yml` | YAML | 网关 dev 覆盖项 |
| `gateway/itxinfei-gateway-dev.json` | `itxinfei-gateway-dev.json` | JSON | 网关动态路由，`dataId = itxinfei-gateway-{env}.json` |
| `itxinfei-system.yml` | `itxinfei-system.yml` | YAML | 单服务配置样例，按服务复制改名（`itxinfei-auth.yml`、`itxinfei-user.yml`…） |

每个服务启动时会 import 四个 Data ID，全部带 `optional:` 前缀：

```
itxinfei.yml -> itxinfei-dev.yml -> itxinfei-{服务名}.yml -> itxinfei-{服务名}-dev.yml
```

缺配置不会阻断启动，但 Redis、数据源、网关路由缺失会在运行时报错，所以首次部署建议把上面四类都补齐。

## 导入步骤

1. 启动 Nacos（默认内置存储在 `nacos_data` 卷，开箱即用）：

   ```bash
   docker compose -f script/app/docker-compose.yml up -d mysql redis nacos
   docker compose -f script/app/docker-compose.yml ps   # 三个都 healthy 再继续
   ```

2. 打开控制台：<http://127.0.0.1:8080>（Nacos 3.x 独立控制台），账号 `nacos / nacos`。
   若容器未开启鉴权，可直接进入；开启鉴权时先用 `NACOS_AUTH_IDENTITY_KEY/VALUE` 对应的账号登录。

3. 进入「配置管理 → 配置列表 → 新建配置」，按下表逐条创建：
   - Data ID：见上表
   - Group：`DEFAULT_GROUP`
   - 配置格式：YAML（路由 JSON 选 JSON）
   - 配置内容：复制模板文件，替换全部 `${...}` 占位符

4. 网关路由单独建一条 `itxinfei-gateway-dev.json`，内容为 `gateway/itxinfei-gateway-dev.json`。
   网关起得来但业务接口 404，优先检查这条。

5. 启动服务后回到「服务管理 → 服务列表」确认实例已注册；应用日志里 `启动成功：appName=...` 说明本地配置加载完成。

> 批量导入可以用 Nacos OpenAPI（`POST /nacos/v1/cs/configs`），需要先登录拿 accessToken。不同 3.x 小版本的鉴权参数有差异，本文不固化脚本，避免版本升级后失效。

## 占位符与本地默认值

模板里的 `${NAME:default}` 由服务启动时的 Spring 环境解析：优先读环境变量 / `-D` 参数，没有才用默认值。与 `script/app/.env.example` 的对应关系（`change-me` 必须先改，否则等同弱口令）：

| 占位符 | 含义 | compose 默认值 |
| --- | --- | --- |
| `MYSQL_HOST` / `MYSQL_PORT` | 数据库地址与端口 | `mysql` / `3306`（容器内） |
| `MYSQL_DATABASE` | 库名，固定 `itxinfei` | `itxinfei` |
| `MYSQL_USER` / `MYSQL_PASSWORD` | 业务账号口令 | `xf` / `change-me` |
| `REDIS_HOST` / `REDIS_PORT` | Redis 地址与端口 | `redis` / `6379` |
| `REDIS_PASSWORD` | Redis 口令 | `change-me` |
| `SWAGGER_HOST` | 接口文档展示地址 | `127.0.0.1` |
| `SENTINEL_DASHBOARD` | Sentinel 控制台 | `127.0.0.1:8858` |

容器内的服务请把 `MYSQL_HOST`、`REDIS_HOST` 设成 compose 服务名（`mysql`、`redis`）；宿主机本地跑服务时用 `127.0.0.1`。

## 上线前检查

下面这些演示默认值必须替换，不要直接上线：

- **Nacos**：`NACOS_AUTH_TOKEN`（至少 32 字节的 Base64，生成命令 `openssl rand -base64 32`）、`NACOS_AUTH_IDENTITY_KEY/VALUE`，以及控制台 `nacos/nacos` 账号
- **MySQL / Redis**：root 口令、业务账号口令，禁止沿用 `123456`
- **OAuth 客户端**：`tb_core_client` 表里的 `client_secret`（SQL 初始化的是演示值），改库的同时前端 `VITE_APP_CLIENT_SECRET` 要一起改，否则登录 401
- **接口文档**：对外暴露时打开 `knife4j.basic.enable` 并设置独立账号口令
- **真实凭据**：证书、私钥、内网 IP 一律不要写进本目录或 `docs/config/`，后者已在 `.gitignore` 中

## 常见问题

| 现象 | 原因 |
| --- | --- |
| 服务起来了但连不上库 | `itxinfei.yml` 没导入，或 `MYSQL_*` 占位符没替换 |
| 网关 404 / 路由不生效 | `itxinfei-gateway-dev.json` 未导入，或 Data ID 写成了 `.yml` |
| 配置改了不生效 | 根键写错（必须是 `itxinfei`）；或改的是本地 `application.yml` 而不是 Nacos |
| 登录提示缺少令牌 | 网关没有拿到 Redis（db 10）里的 token，先确认 Redis 口令与 `REDIS_PASSWORD` 一致 |
