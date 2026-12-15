# 部署与运行指南

面向"把仓库克隆下来、从零跑起来"的场景。所有端口、库名、账号都来自仓库内的实际配置文件，改配置请以 `itxinfei-*/src/main/resources/application.yml` 为准。

## 1. 环境要求

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 25（开发机实测 25.0.5.1 LTS） | 编译与运行都用它，低于 25 起不来 |
| Maven | 3.9.x（实测 3.9.16） | 离线仓库不全时先联网 `mvn -DskipTests package` |
| Node | ≥ 24.16.0（见 `.nvmrc` / `itxinfei-ui/package.json`） | 前端 `itxinfei-ui` 的 `engines` 要求 |
| pnpm | 11.x（`packageManager` 锁 pnpm@11.16.0） | 用 npm/yarn 会被 `preinstall` 拦下 |
| MySQL | 8.4 LTS | 库名 `itxinfei`，建表脚本见第 2 节 |
| Redis | 8.x | 项目固定用 `database: 10` |
| Nacos | 3.x | 仅微服务形态需要；单体 `itxinfei-boot` 已关闭注册与配置 |

## 2. 数据库

库名固定 **`itxinfei`**，字符集 `utf8mb4` / `utf8mb4_general_ci`。仓库里的 `sql/mysql_create_core.sql` 已经自带建库语句（`CREATE DATABASE IF NOT EXISTS itxinfei` + `USE itxinfei`），导入后即有 29 张表与 638 条初始化数据，不需要先手工建库。

```bash
# Linux / macOS
mysql -h127.0.0.1 -P3306 -uroot -p < sql/mysql_create_core.sql
```

```powershell
# Windows PowerShell
Get-Content .\sql\mysql_create_core.sql -Raw | mysql -h127.0.0.1 -P3306 -uroot -p
```

账号密码在配置里有两处，都要跟着你的库改：

- `itxinfei-boot/src/main/resources/application.yml`：`192.168.20.88:3306/itxinfei`，账号 `xf / 123456`
- `config-templates/nacos/itxinfei.yml`：占位符 `${MYSQL_HOST}` / `${MYSQL_USER}` / `${MYSQL_PASSWORD}`，导入 Nacos 前替换成自己的值

> `docs/config/` 目录按 `.gitignore` 排除（含内网 IP 与明文口令），克隆下来是空的。脱敏模板放在 `config-templates/nacos/`，可以入库；按第 3 节导入后，同样要按第 2 节把 MySQL 账号改成你自己的。

用 `script/app/docker-compose.yml` 起 MySQL 时，首次启动会自动执行 `sql/mysql_create_core.sql`（数据卷为空才执行），不需要再手工导入。

## 3. 配置中心 Nacos

- 地址：各服务 `application.yml` 里默认 `192.168.20.88:8848`，本地部署改成 `127.0.0.1:8848`；账号 `nacos / nacos`
- Nacos 3.x 控制台默认在 8080（`http://127.0.0.1:8080`），客户端连接仍用 8848
- 每个服务启动时会 `import` 四个 dataId，全部是 `optional:` 前缀，缺了不阻断启动，但缺关键项会功能异常：

| dataId | 内容 |
| --- | --- |
| `itxinfei.yml` | 共享配置：Redis、MyBatis-Flex 数据源、knife4j、swagger、日志 |
| `itxinfei-dev.yml` | 环境差异（dev 环境覆盖项） |
| `itxinfei-<服务名>.yml` | 服务专属配置，如 `itxinfei-gateway.yml` |
| `itxinfei-<服务名>-dev.yml` | 服务专属的环境覆盖 |

服务名取值：`auth`、`gateway`、`system`、`user`、`resource`、`admin`、`doc`、`log`。

导入用的脱敏模板在 `config-templates/nacos/`（不在 `.gitignore` 里），对应关系、占位符说明和上线前替换清单见 [config-templates/nacos/README.md](config-templates/nacos/README.md)。

几个必须知道的点：

1. **配置根键是 `itxinfei`**。Java 侧是 `@ConfigurationProperties(prefix = "itxinfei")`，写成 `xinfei:` 整段都不生效。
2. **网关的路由全靠 Nacos**。`itxinfei-gateway/src/main/resources/application.yml` 里只有端口和 Nacos 地址，路由配在 `itxinfei-gateway.yml` / `itxinfei-gateway-dev.yml`，样例见 `docs/config/nacos/gateway/itxinfei-gateway-dev.json`。网关起得来但 404，先查这一项。
3. 参数开关（如 `ITXINFEI_IS_FORGET_PASSWORD`、`ITXINFEI_USER_DEFAULT_PASSWORD`）存在 `tb_core_param` 表里，SQL 脚本已初始化，Java 常量在 `itxinfei-common/.../ParamsConstants.java`，两边必须同名。

## 4. Redis

单机模式，默认 `192.168.20.88:6379`，密码 `123456`，`database: 10`。集群配置在 `application.yml` 里注释好了，切集群时把 `cluster.nodes` 打开、单机 host 注释掉。

排障时注意是 **db 10**，用 `redis-cli -n 10` 看，别在 db 0 里找 key。

## 5. 端口与启动顺序

| 服务 | 模块 | 端口 |
| --- | --- | --- |
| 网关 | `itxinfei-gateway` | 9000 |
| 授权 | `itxinfei-auth` | 9001 |
| 系统 | `itxinfei-upms/itxinfei-system` | 9002 |
| 用户 | `itxinfei-upms/itxinfei-user` | 9003 |
| 资源 | `itxinfei-upms/itxinfei-resource` | 9004 |
| 单体启动 | `itxinfei-boot` | 9999 |
| 服务监控 | `itxinfei-ops/itxinfei-admin` | 8868 |
| 聚合文档 | `itxinfei-ops/itxinfei-doc` | 18000 |
| 日志服务 | `itxinfei-ops/itxinfei-log` | 17000 |

**微服务形态**按这个顺序起，前面的没起来后面的会一直重试：

1. MySQL → Redis → Nacos（导入配置 + 执行 SQL）
2. `system` → `user` → `resource`
3. `auth`
4. `log` → `doc` → `admin`
5. `gateway`，最后访问 `http://localhost:9000`

容器形态按同样顺序分三批拉起，`docker compose ps` 里中间件显示 `healthy` 再继续：

```bash
# 1. 中间件（MySQL 首次启动自动导入 sql/mysql_create_core.sql）
docker compose -f script/app/docker-compose.yml up -d mysql redis nacos
# 2. 可选基础设施（Sentinel / Seata / SkyWalking / Nginx）
docker compose -f script/app/docker-compose.yml up -d sentinel seata skywalking-oap skywalking-ui nginx
# 3. 应用服务
docker compose -f script/app/docker-compose.yml up -d itxinfei-system itxinfei-user itxinfei-resource \
  itxinfei-auth itxinfei-log itxinfei-doc itxinfei-admin itxinfei-gateway
```

也可以直接用 `sh script/app/deploy.sh infra`、`sh script/app/deploy.sh base`、`sh script/app/deploy.sh core`。

**单体形态**只起 `itxinfei-boot`（9999），只需要 MySQL + Redis，Nacos 注册与配置已在 yml 里关掉，适合先验证库和登录能不能通。

打包与运行：

```bash
mvn -DskipTests package
java -jar itxinfei-gateway/target/*.jar
```

## 6. 可选组件

不装也能跑，装了对应菜单才有内容：

- **Sentinel Dashboard**：8858。默认 `spring.cloud.sentinel.enabled: false`，要限流熔断就打开；控制台地址在 Nacos 共享配置里，键是 `spring.cloud.sentinel.transport.dashboard: 127.0.0.1:8858`。容器构建见 `docs/config/sentinel/Dockerfile`。
- **Spring Boot Admin**（`itxinfei-admin`，8868）：服务监控页面。单体 `itxinfei-boot` 默认只暴露 `health,info` 两个 actuator 端点（`management.endpoints.web.exposure.include: health,info`），要监控更多端点请按需追加；微服务各模块的 yml 里没有这段，要监控某个服务得自己补。
- **聚合文档**（`itxinfei-doc`，18000）：knife4j 聚合，内部各分组指向网关 `localhost:9000`。默认开启 Basic 认证（`knife4j.basic-auth`），演示账号 `itxinfei/itxinfei` 上线前必须替换。
- **日志服务**（`itxinfei-log`，17000）：操作日志、错误日志落库与查询。
- **SkyWalking / ELK**：只影响链路与日志可视化，服务本身不强依赖；装法见 `script/docker/skywalking`、`script/docker/elk`（agent 目录按 .gitignore 排除，需要自己下载解压）。
- **对象存储**：文件模块走 S3 兼容接口（`OssAwsFileOperate`），RustFS / MinIO 都可以；不配则上传下载不可用，其余功能正常。

## 7. 容器化

`script/app/docker-compose.yml` 是整套服务的编排文件，网络名 `itxinfei_net`。文件里已经包含中间件，可一键拉起 MySQL 8.4、Redis 8、Nacos 3.x：

| 服务 | 端口 | 数据卷 | 健康检查 |
| --- | --- | --- | --- |
| `mysql` | 3306 | `mysql_data` | `mysqladmin ping`，首次启动执行 `sql/mysql_create_core.sql` |
| `redis` | 6379 | `redis_data` | `redis-cli ... ping`，AOF 持久化 |
| `nacos` | 8080 控制台 / 8848 API / 9848 gRPC | `nacos_data`、`nacos_logs` | `/nacos/v3/admin/core/state/readiness` |

```bash
cd script/app
cp .env.example .env          # 改口令后再启动；.env 不要提交
docker compose config         # 校验 compose 与变量
docker compose up -d mysql redis nacos
docker compose ps             # 三个都 healthy 才算就绪
```

环境变量（`.env.example` 有模板）：`MYSQL_ROOT_PASSWORD`、`MYSQL_USER`、`MYSQL_PASSWORD`、`MYSQL_PORT`、`REDIS_PASSWORD`、`REDIS_PORT`、`NACOS_AUTH_TOKEN`、`NACOS_AUTH_IDENTITY_KEY/VALUE`、`NACOS_AUTH_ENABLE`。

Nacos 默认用内置存储，开箱即用；要改成 MySQL 持久化，需要先在 MySQL 里建 `nacos` 库并导入 Nacos 发行包的 `conf/mysql-schema.sql`，再放开 compose 里 `nacos` 服务注释掉的 `SPRING_DATASOURCE_PLATFORM` / `MYSQL_SERVICE_*`，否则会因缺表启动失败。无论哪种存储，业务配置都要从 `config-templates/nacos/` 导入。

镜像本身不在仓库里，需要自己构建推送：

```bash
mvn -pl itxinfei-gateway -am -DskipTests package jib:build -Djib.to.image=<你的仓库>/itxinfei-gateway:<tag>
```

各模块的 jib `workingDirectory` 已统一为 `/itxinfei/<服务>`，容器内的工作目录、挂载路径（nginx 配置、skywalking agent）都按这个前缀写，改路径要三处一起改：pom、compose、Dockerfile/passwd。

## 8. 前端

```bash
cd itxinfei-ui
pnpm install
pnpm dev:admin      # 开发，端口 5777，接口默认打 http://127.0.0.1:9999（单体）
pnpm build:admin    # 产物在 apps/web-admin/dist
pnpm dev:custom     # 定制端开发
pnpm build:demo     # 演示构建（mock 数据）
```

命令统一从 `itxinfei-ui/package.json` 进入，不要在 `apps/web-admin` 里用 `npm run dev`；脚本入口与子应用对应关系见 `itxinfei-ui/README.md`。

- `apps/web-admin` 是正式后台；`apps/web-custom` 是定制门户（标题在 `apps/web-custom/.env` 的 `VITE_APP_TITLE`）。
- 开发时接口地址改 `apps/web-admin/.env.development` 的 `VITE_GLOB_API_URL`：接单体填 `http://127.0.0.1:9999`，接网关填 `http://127.0.0.1:9000`。

## 9. 常见坑

| 现象 | 原因 |
| --- | --- |
| 编译报 class 版本 / record 相关错误 | JDK 不是 25，先 `java -version` 确认 |
| 启动后连不上库 | 库名必须是 `itxinfei`；配置里的 host 还是 `192.168.20.88` 的记得改成自己的 |
| 网关 404 / 路由不生效 | Nacos 里没有 `itxinfei-gateway.yml`，或配置根键写成了 `xinfei` |
| 登录提示未开启忘记密码 | `tb_core_param` 里 `ITXINFEI_IS_FORGET_PASSWORD` 不是 `true`，SQL 未导入或导入了旧脚本 |
| 改了 `server.undertow` 没效果 | 项目用的是 `spring-boot-starter-web`（Tomcat），这段是历史遗留配置，实际不生效 |
| 克隆后没有 `docs/config` | 该目录被 .gitignore 排除（内网 IP、口令），按第 3 节自己补 |
| 改 `docs/index.html` 第二天被覆盖 | `docs/` 是官网与演示站的构建产物目录，别往里放部署文档或配置 |
| 不确定环境缺什么 | 先跑 `bash scripts/doctor.sh`，会检查 JDK / Maven / Node / pnpm、端口占用和 MySQL / Redis / Nacos 连通性，并给出修复命令 |
