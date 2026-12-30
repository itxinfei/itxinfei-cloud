<p align="center"><img src="docs/brand/banner.png" alt="心飞云 · ITXINFEI CLOUD" width="100%"/></p>

<h1 align="center">心飞云 · 微服务快速开发平台</h1>

<p align="center">
  <b>网关统一鉴权、XSS 防护、Seata 分布式事务与系统监测的开箱底座，支持多业务系统并行开发</b><br/>
  8 个顶层模块、10 个启动类、784 个 Java 文件、29 张表 + 638 条初始化数据，Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei-cloud.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/admin/"><b>🖥 后台管理端演示</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/console/"><b>🏢 租户控制台演示</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/screen/"><b>📊 监控大屏演示</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-cloud.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/admin/"><b>🖥 后台管理端演示</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/console/"><b>🏢 租户控制台演示</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/screen/"><b>📊 监控大屏演示</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-cloud" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-cloud" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-cloud/releases">版本发布</a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-cloud/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-cloud/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/itxinfei-cloud/members"><img src="https://gitee.com/itxinfei/itxinfei-cloud/badge/fork.svg?theme=gvp" alt="fork"></a>
</p>

<p align="center">
  <img src="docs/badges/jdk.svg" alt="Java 25"/>
  <img src="docs/badges/spring-boot.svg" alt="Spring Boot 4.0.10"/>
  <img src="docs/badges/spring-cloud.svg" alt="Spring Cloud 2025.1.5"/>
  <img src="docs/badges/spring-cloud-alibaba.svg" alt="Spring Cloud Alibaba 2025.1.0.0"/>
  <img src="docs/badges/license.svg" alt="License Apache-2.0"/>
</p>

<p align="center"><b>简体中文</b> · <a href="README.en.md">English</a></p>

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），演示账号 <code>admin / 123456</code> 已预填，各端登录页直接点「登录」即可。完整后端需按「启动」部署 MySQL / Redis / Nacos 等中间件。GitHub Pages 为备用镜像。</sub></p>

---

> **⚠️ 先说清楚：克隆下来跑不起来是正常的**
>
> 本仓库只开放源码，不含建库脚本。数据库表结构与初始化数据随商业授权 / 私有化部署交付，克隆后启动连不上数据源属于预期现象，不是文件漏传。
>
> - **只想知道长什么样** → 点上面的演示地址，静态 mock 数据，不用装任何东西。
> - **要能真跑起来** → 拿预置虚拟机镜像（数据库、缓存、注册中心、消息队列全部配好，导入即用），或走私有化交付同时获取建库脚本。
> - **只想读代码、看架构** → 完全不受影响。
>
> 联系方式见文末。

## 60 秒看懂

心飞云是一套**微服务快速开发底座**：把网关鉴权、统一认证、用户 / 权限 / 资源 / 日志 / 文档等通用能力，以及 Seata 分布式事务、Sentinel 限流、SkyWalking 链路追踪、ELK 日志与 Spring Boot Admin 监控这些重复造轮子的部分先做好，让业务系统直接挂在底座上并行开发。后端为 Spring Cloud 多模块工程（8 个顶层模块、10 个启动类），持久层使用 **MyBatis-Flex 1.11.8**；前端是基于 Vue 心飞云 5 的 pnpm monorepo（`web-admin` 后台管理端 + `web-custom` 租户控制台，均为 Vue 3 + Element Plus），并提供 admin / console / screen 三个静态演示端。

| 你关心的事 | 心飞云怎么解 |
| --- | --- |
| 每个新项目都要重搭网关、鉴权、日志 | 公共模块 + 统一依赖（`itxinfei-common` / `itxinfei-core` / `itxinfei-api`），直接二次开发 |
| 多业务系统并行，登录态各管各的 | 网关统一鉴权 + XSS 防护，一套底座挂多个业务系统 |
| 跨服务数据一致性难保证 | Seata 分布式事务，Sentinel 限流降级，SkyWalking / ELK / Spring Boot Admin 覆盖链路与监控 |
| 脚手架版本老旧、注释不全 | Spring Boot 4.0.10 / JDK 25 / Spring Cloud 2025.1.5，代码结构清晰 |
| 想先看界面又不想起微服务 | `docs/demo/` 三端静态 mock（admin / console / screen），访问码 `itxinfei` |

> 这是**平台底座 / 教学与二次开发工程**，不包含具体行业业务；在线演示为静态 mock，不连真实后端，见文末[边界](#边界)。

---

## 三条主线

```text
平台底座主线  gateway(9000,统一鉴权/XSS/路由) → auth(9001,OAuth2/令牌) → common/core/api 公共能力
权限与组织主线 upms-system(9002,用户/角色/菜单/部门/岗位/字典) · upms-user(9003) · upms-resource(9004,资源/文件)
运维可观测主线 ops-admin(8868,后台管理) · ops-log(17000,日志) · ops-doc(18000,接口文档)
              + Sentinel(限流) · Seata(事务) · SkyWalking(链路) · ELK(日志) · Spring Boot Admin(监控)
两种启动形态  单体 itxinfei-boot(9999) 便于本地调试；微服务按 upms → auth → ops → gateway 顺序启动
前端主线      itxinfei-ui(pnpm monorepo) → web-admin(@itxinfei/web-admin,5777) · web-custom(@itxinfei/web-custom)
```

以上为模块职责与调用关系梳理；Seata 事务、Sentinel 限流、SkyWalking 追踪与 ELK 采集的运行时行为需在完整中间件环境验证，见[边界](#边界)。

---

## 关键数字

| 指标 | 结果 | 口径 |
| --- | --- | --- |
| 根 Maven 模块 | **8 个顶层模块** | auth / core / gateway / api / upms / ops / common / boot（根 `pom.xml` 实测，2026-12-19） |
| 启动类 | **10 个** | 含单体 `boot`、网关、auth、upms 三服务、ops 三服务与 core-deploy |
| Java 源文件 | **784 个** | 不含 `target/`，与旧 README 记录一致，2026-12-19 实测 |
| Controller / Mapper | **29 个 / 28 个** | `*Controller.java`、`*Mapper.java` 实测 |
| 数据库初始化 | **29 张表 + 638 条 INSERT** | `sql/mysql_create_core.sql`（自带建库语句，库名 `itxinfei`） |
| 前端应用 | **2 个业务 app** | `@itxinfei/web-admin`、`@itxinfei/web-custom`（Vben5 monorepo，另有 playground 与内部 packages） |
| 在线演示端 | **3 个 + assets** | admin / console / screen（`docs/demo/`，均有 `index.html`） |
| 技术基线 | **Boot 4.0.10 / JDK 25** | Spring Cloud 2025.1.5 · SCA 2025.1.0.0 · MyBatis-Flex 1.11.8 |
| 构建验证 | **compile 通过** | 2026-12-19 本机根工程 `mvn -DskipTests compile` EXIT=0 |

<sub>数字来自仓库源码、`pom.xml`、`package.json` 与 `sql/` 统计，是工程结构统计，不是性能压测数据；演示站只证明界面，不证明后端。</sub>

---

## 为什么选它

| 差异点 | 做到什么 |
| --- | --- |
| **开箱即用的微服务底座** | 网关、认证、用户 / 权限 / 资源 / 日志 / 文档模块齐备，公共模块统一依赖，业务系统直接挂载 |
| **统一安全入口** | 网关统一鉴权、XSS 防护与路由，OAuth2 客户端与令牌体系（`tb_core_client`），前端登录态集中管理 |
| **分布式一致性与稳定性** | Seata 2.6.0 分布式事务、Sentinel 1.8.9 限流降级、Redisson 4.8 分布式锁与缓存 |
| **可观测体系完整** | SkyWalking 10.4 链路追踪、ELK 9.5.7（ES / Kibana / Logstash / Filebeat）日志、Spring Boot Admin 4.0.4 监控 |
| **两种启动形态** | 本地用 `itxinfei-boot` 单体（9999）快速调试，生产按 upms → auth → ops → gateway 微服务拆分 |
| **现代前端工程** | Vue 心飞云 5 monorepo（pnpm 11 + Turbo），`web-admin` 与 `web-custom` 双端，Vue 3 + Element Plus + Pinia |
| **演示与部署友好** | `docs/demo/` 三端静态 mock，`script/app` 与 `script/elk` 两套 Docker Compose，`DEPLOY.md` 部署指南 |
| **技术栈新** | JDK 25、Spring Boot 4.0.10、Spring Cloud 2025.1.5、MyBatis-Flex 1.11.8、Spring AI 2.1（可选） |

<details>
<summary>展开：后端模块与端口口径</summary>

| 模块 / 服务 | 本地端口 | 职责 |
| --- | --- | --- |
| `itxinfei-gateway` | 9000 | API 网关：路由、鉴权、XSS、限流入口 |
| `itxinfei-auth` | 9001 | 认证授权服务（OAuth2 / 令牌） |
| `itxinfei-upms/itxinfei-system` | 9002 | 用户、角色、菜单、部门、岗位、字典、参数 |
| `itxinfei-upms/itxinfei-user` | 9003 | 用户域服务 |
| `itxinfei-upms/itxinfei-resource` | 9004 | 资源 / 文件服务 |
| `itxinfei-ops/itxinfei-admin` | 8868 | 运维后台管理服务 |
| `itxinfei-ops/itxinfei-log` | 17000 | 日志服务 |
| `itxinfei-ops/itxinfei-doc` | 18000 | 接口文档服务 |
| `itxinfei-boot`（单体） | 9999 | 单体调试启动模块，聚合各能力 |
| `itxinfei-core/itxinfei-core-deploy` | 无本地端口 | 部署 / 核心装配模块，端口以实际配置为准 |

> 微服务形态启动顺序：**upms（system / user / resource）→ auth → ops（admin / log / doc）→ gateway**；单体调试直接启动 `itxinfei-boot`（9999）。端口取自各模块 `src/main/resources/application.yml`（2026-12-19 实测），Nacos 配置集下发时以配置为准。

</details>

---

## 界面

> ⚠️ 以下为仓库自带静态演示站 `docs/demo/` 的 **mock 截图**（2026-12 整理），数据全为前端假数据，**不对接真实后端、非 192.168.20.88 运行环境**；真实用户、权限与日志需后端部署后替换。

<table>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-01.png" alt="后台管理端 1" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>后台管理端</b> · 工作台（mock）</sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-02.png" alt="后台管理端 2" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>后台管理端</b> · 系统管理（mock）</sub>
</td>
</tr>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-03.png" alt="后台管理端 3" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>后台管理端</b> · 列表 / 表单（mock）</sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-04.png" alt="后台管理端 4" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>后台管理端</b> · 演示页面（mock）</sub>
</td>
</tr>
</table>

完整可点界面见[在线演示](https://itxinfei-cloud.pages.dev/demo/)：`admin`（后台管理端）、`console`（租户控制台）、`screen`（监控大屏）三端，入口访问码 `itxinfei`。

---

## 架构

```text
接入层   itxinfei-ui(Vben5 monorepo) · web-admin(后台,5777) · web-custom(租户控制台)
网关层   itxinfei-gateway(9000)：路由 · 统一鉴权 · XSS 防护 · 限流入口
认证层   itxinfei-auth(9001)：OAuth2 客户端 / 令牌 / 验证码
业务层   upms-system(9002) · upms-user(9003) · upms-resource(9004)
         ops-admin(8868) · ops-log(17000) · ops-doc(18000)
公共层   itxinfei-common · itxinfei-core(core-dbs/core-deploy) · itxinfei-api
支撑层   Nacos 3.3.1 · MySQL 8.4(itxinfei 库) · Redis/Redisson · Seata 2.6.0 · Sentinel 1.8.9
可观测   SkyWalking 10.4 · ELK 9.5.7 · Spring Boot Admin 4.0.4
单体形态 itxinfei-boot(9999) 聚合启动，便于本地调试
```

调用分层：前端 → `itxinfei-gateway`（9000）→ auth / upms / ops 各服务 → MySQL / Redis / Nacos；分布式事务经 Seata，限流降级经 Sentinel，链路与日志分别进入 SkyWalking 与 ELK。

<details>
<summary>展开：两套 Docker Compose 编排</summary>

- [`script/app/docker-compose.yml`](script/app/docker-compose.yml)：Nacos v3.3.1、Sentinel Dashboard 1.8.9、Seata 2.6.0、SkyWalking OAP/UI 10.4.0、Nginx 1.30.8-alpine-perl，以及 `itxinfei-admin/gateway/auth/user/system/resource/doc/log:3.0.7` 八个业务镜像。
- [`script/elk/docker-compose.yml`](script/elk/docker-compose.yml)：Elasticsearch / Kibana / Logstash / Filebeat 9.5.7。

> 编排文件未直接包含 MySQL 与 Redis 镜像，这两类基础中间件按 [`DEPLOY.md`](DEPLOY.md) 自备或使用内网运行环境；`docs/config/nacos/` 下提供 `itxinfei.yaml` 与 `itxinfei-doc.yaml` 两个 Nacos 配置集。

</details>

---

## 技术栈

| 层 | 选型（版本以 `pom.xml` / `package.json` / compose 实测为准） |
| --- | --- |
| 基础框架 | JDK 25 · Spring Boot **4.0.10** · Spring Cloud **2025.1.5** · Spring Cloud Alibaba **2025.1.0.0** |
| 注册配置 / 网关 | Nacos 3.3.1 · Spring Cloud Gateway |
| 认证 / 安全 | OAuth2（`tb_core_client`）· JWT 0.13.0 · EasyCaptcha 1.6.2 · 网关 XSS 防护 |
| 持久层 | **MyBatis-Flex 1.11.8**（`mybatis-flex-spring-boot4-starter` + 注解处理器）· Druid 1.2.28 · MySQL 8.4（库名 `itxinfei`） |
| 缓存 / 锁 | Redis · Redisson 4.8.0 |
| 事务 / 限流 | Seata 2.6.0 · Sentinel Dashboard 1.8.9 |
| 可观测 | SkyWalking 10.4.0 · ELK 9.5.7（ES/Kibana/Logstash/Filebeat）· Spring Boot Admin 4.0.4 |
| 接口文档 | knife4j 4.5.0 · springdoc-openapi 3.2.1 |
| 工具 / 存储 | Hutool 5.8.48 · FastJSON2 2.0.66 · Apache POI 6.0.0 · FastDFS 1.27.2 · 阿里云 OSS / SMS · 七牛 · S3 |
| AI（可选） | Spring AI 2.1.0 · Spring AI Alibaba 2.1.0.0 |
| 前端 | Vue 3 · Vite · TypeScript · Element Plus（pnpm catalog 统一版本）· Pinia · vue-router · Vue 心飞云 5（`@vben/*` workspace） |
| 前端工程 | pnpm **11.16.0** · Node `>=24.16.0`（根 `.nvmrc` 固化 24.16.0）· Turbo（`turbo-run` / `turbo build`） |
| 构建 / 部署 | Maven 3.9+ · Jib 3.5.1（容器镜像）· Docker Compose · GitHub Actions（仅 `deploy-cf-pages.yml` 官网部署） |

<sub>版本取自根 `pom.xml` 属性、`itxinfei-ui/package.json` 与 compose 镜像（2026-12-19 实测）。根 pom 中另保留 `mybatis-plus.version=3.5.18.1` 属性，但全仓依赖坐标与编译注解处理器均为 MyBatis-Flex，该 MP 属性为历史残留，不代表实际持久层。</sub>

---

## 启动

**前置环境**：JDK 25、Maven 3.9+、Node 24.16.0（根 `.nvmrc`）、pnpm 12（`itxinfei-ui` 的 `packageManager` 已指定 `pnpm@12.23.0`）、MySQL 8.4、Redis、Nacos 3.3.1；可选 Sentinel / Seata / SkyWalking / ELK。

**第 1 步：准备中间件与数据库。**

1. 启动 MySQL 8.4 与 Redis、Nacos（可用 [`script/app/docker-compose.yml`](script/app/docker-compose.yml) 起 Nacos / Sentinel / Seata / SkyWalking，ELK 用 [`script/elk/docker-compose.yml`](script/elk/docker-compose.yml)）。
2. 把 [`docs/config/nacos/`](docs/config/nacos/) 下的 `itxinfei.yaml`、`itxinfei-doc.yaml` 导入 Nacos 配置集。
3. 执行 [`sql/mysql_create_core.sql`](sql/mysql_create_core.sql)：脚本自带建库语句，共 29 张表 + 638 条初始化数据。

**第 2 步：选择启动形态。**

```bash
mvn clean install        # Maven 3.9 构建全部模块
```

- **单体调试**：直接启动 `itxinfei-boot` 的 `BootStartApplication`（端口 **9999**），聚合各能力，适合本地快速跑通。
- **微服务形态**：按 **upms（system/user/resource）→ auth → ops（admin/log/doc）→ gateway** 的顺序启动，端口见[架构](#架构)展开表。

2026-12-19 本机根工程 `mvn -DskipTests compile` **EXIT=0**（MyBatis-Flex 注解处理器正常执行）。端口、Nacos dataId 清单、启动顺序与常见坑见 [`DEPLOY.md`](DEPLOY.md)。

**第 3 步：启动前端。**

```bash
cd itxinfei-ui
pnpm install
pnpm dev:admin          # 后台管理端 @itxinfei/web-admin，开发服务端口 5777
# 租户控制台：pnpm --filter @itxinfei/web-custom dev
```

**第 4 步：访问与演示。** 后端网关与前端开发服务启动后，按 `DEPLOY.md` 配置代理；只想看界面可直接访问[在线演示](https://itxinfei-cloud.pages.dev/demo/)，入口访问码 `itxinfei`，`admin / 123456` 已预填，静态演示不校验密码。

### 演示默认值：上线前必须逐项替换

工程内连接串、账号与密钥是为开箱即跑配置的**演示默认值**，部署生产前必须逐项替换（位置以实际配置文件为准）：

| 项 | 演示默认（据旧 README 与配置整理） | 位置 |
| --- | --- | --- |
| MySQL | `192.168.20.88:3306/itxinfei`，`xf / 123456` | `itxinfei-boot/src/main/resources/application.yml`、`docs/config/nacos/itxinfei.yaml` |
| Redis 密码 | `12345678` | `docs/config/nacos/itxinfei.yaml` |
| Nacos | `nacos / nacos` | 各模块 `application.yml` |
| OAuth 客户端 | `admin / SCewmm` | `sql/mysql_create_core.sql` 的 `tb_core_client`、`web-admin/.env`、`web-custom/.env` |
| 本地加密密钥 | `please-replace-me-with-your-own-key` | `itxinfei-ui/apps/web-admin/.env` |
| 开发环境登录 | `root / 123456` | `web-admin/.env.development` |
| 演示环境登录 | `admin / 123456`，验证码关闭 | `web-admin/.env.demo`（`VITE_DEMO_MODE=true`、`VITE_APP_CAPTCHA=none`） |
| 生产构建 API | `http://192.168.20.88:9000/` | `web-admin/.env.production`，上线改成自己的网关地址 |

> 注意：`tb_core_client` 改了客户端密钥后，前端 `.env` 的 `VITE_APP_CLIENT_SECRET` 必须同步，否则登录直接 401；生产环境关闭 `VITE_DEMO_MODE`、把 `VITE_APP_CAPTCHA` 改为 `backend`。这些是本地跑通与公开演示用的默认值，不是真实凭据；真实商户号、私钥、证书一律不进仓库。

---

## 文档与资源

| 内容 | 位置 |
| --- | --- |
| 部署与运行指南（端口 / dataId / 启动顺序 / 排障） | [`DEPLOY.md`](DEPLOY.md) |
| 在线演示（admin / console / screen） | [`docs/demo/`](docs/demo/) |
| 界面截图（4 张 admin） | [`docs/screenshots/`](docs/screenshots/) |
| Nacos 配置集 | [`docs/config/nacos/itxinfei.yaml`](docs/config/nacos/itxinfei.yaml) · [`itxinfei-doc.yaml`](docs/config/nacos/itxinfei-doc.yaml) |
| 数据库初始化脚本 | [`sql/mysql_create_core.sql`](sql/mysql_create_core.sql)（29 表 + 638 条） |
| 应用编排 | [`script/app/docker-compose.yml`](script/app/docker-compose.yml) |
| ELK 编排 | [`script/elk/docker-compose.yml`](script/elk/docker-compose.yml) |
| 前端 monorepo | [`itxinfei-ui/`](itxinfei-ui/)（`apps/web-admin`、`apps/web-custom`） |
| 商业交付方案 | [在线查看方案](docs/paid/商业交付方案-cloud.md) · [Word 版](docs/paid/商业交付方案-cloud.docx) |
| 贡献 / 设计 / 变更 / 安全 | [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`DESIGN.md`](DESIGN.md) · [`CHANGELOG.md`](CHANGELOG.md) · [`SECURITY.md`](SECURITY.md) |
| 公众号二维码 | [`docs/心飞为你飞.jpg`](docs/心飞为你飞.jpg) |
| 开源协议 | [`LICENSE`](LICENSE)（Apache-2.0）；**例外见下方「许可证边界」**——[`NOTICE`](NOTICE) |
| 英文 README | [`README.en.md`](README.en.md) |

---

## 边界

诚实说清楚，免得你踩坑：

- **平台底座，不是行业成品**：本仓只提供网关、认证、权限、日志、文档、监控等基础能力，不含具体行业业务；`docs/demo/` 三端为静态 mock，不连网关与 provider，不能验证真实登录、权限与数据。
- **演示默认凭据必须替换**：MySQL / Redis / Nacos / OAuth 客户端 / 加密密钥 / 登录账号均为开箱演示值（见「启动」表格），生产部署前必须逐项修改，不能直接沿用。
- **生产 API 地址需自行确认**：`web-admin/.env.production` 默认指向内网网关 `http://192.168.20.88:9000/`，上线必须改为自有网关；演示模式 `VITE_DEMO_MODE` 与验证码开关仅用于静态演示。
- **两种启动形态不要混用**：`itxinfei-boot`（9999）是单体聚合调试模块；微服务形态需按 upms → auth → ops → gateway 顺序启动，端口与 Nacos 配置以 `DEPLOY.md` 和实际配置为准。
- **中间件依赖与资源占用**：完整微服务 + 可观测需 MySQL、Redis、Nacos，可选 Seata、Sentinel、SkyWalking、ELK（ELK 与 SkyWalking 内存占用较高）；`script/app` 编排未直接包含 MySQL / Redis 镜像，需自备或使用内网环境。
- **持久层口径**：实际使用 MyBatis-Flex 1.11.8（编译处理器实证），根 pom 的 `mybatis-plus.version` 仅为未使用的属性残留，不要据此误判技术栈。
- **前端为 Vben5 monorepo**：`web-admin` 与 `web-custom` 共享 `@vben/*` workspace 包与 pnpm catalog，需用 pnpm 11 + Node 24.16.0 安装；不要用 npm / yarn 混用 lockfile。
- **AI 能力可选**：Spring AI / Spring AI Alibaba 版本属性已声明，是否启用取决于具体模块与密钥配置，未配置时不影响底座主流程。
- **截图与演示口径**：`docs/screenshots/` 为 2026-12 静态演示整理，`docs/demo/` 为 mock 数据，均非 192.168.20.88 运行环境；GitHub Actions 仅部署官网（`deploy-cf-pages.yml`），无后端编译 CI。

---

## 许可证边界（务必先读）

本仓主体以 **Apache-2.0** 发布，但有一个模块是例外，必须先说清：

- **`itxinfei-core/itxinfei-core-asterisk` 内含 GPL-3.0+ 代码。** 其中的 `sip/` 子树
  来自第三方项目 Peers（a java SIP softphone，Copyright 2010 Yohann Martineau），共 138 个
  Java 文件，许可为 GNU GPL version 3 or later。GPL-3.0 与 Apache-2.0 不兼容，这部分代码
  不能按 Apache-2.0 再授权。
- 该模块整体按 **GPL-3.0+** 对待，其余部分按 Apache-2.0；模块内自研代码（agi / ami /
  audio / media / deploy / dto / properties / utils）仍按 Apache-2.0 提供。
- 因此**不要把它静态打进以 Apache-2.0 分发的单一制品**（同一 jar / 同一部署单元）。
  需要合并打包时，要么拆成独立构件分别交付，要么整个仓库改按 GPL-3.0+ 发布。
- 该模块目录下有 `NOTICE`（边界说明）与 `LICENSE`（GPL-3.0 全文）；仓库根目录
  [`NOTICE`](NOTICE) 汇总了全部第三方组件与依赖清单。

## 开源版与商业交付

本仓源码以 **Apache-2.0** 协议开源（见 [`LICENSE`](LICENSE)），可自由学习、修改与商用，不收授权费，但需保留版权声明与许可文件；**例外是 `itxinfei-core-asterisk` 模块按 GPL-3.0+ 提供，见上方「许可证边界」**，商用或交付前请一并阅读该节与 [`NOTICE`](NOTICE)。若需要在此基础上部署上线、按业务改造或由我方承担交付，可参考商业方案：[在线查看方案](docs/paid/商业交付方案-cloud.md)　|　[下载 Word 版](docs/paid/商业交付方案-cloud.docx)。

| 项目 | 开源版（本仓库） | 商业交付 |
| --- | --- | --- |
| 平台底座 | 网关 / 认证 / 权限 / 日志 / 文档 / 监控源码 | 多业务系统接入与定制开发 |
| 前端 | web-admin + web-custom（Vben5 + Element Plus） | 品牌化、租户控制台与大屏定制 |
| 部署 | Docker Compose 编排 + `DEPLOY.md` | Nacos / MySQL / Redis / Seata / SkyWalking / ELK 生产编排 |
| 可观测 | 开源组件组合 | 监控告警、链路与日志平台落地、压测调优 |
| 运维 | 自行维护 | 部署、备份、升级、安全加固与按年维护 |

常见合作方式：底座私有化部署、业务系统挂载开发、多租户 / 权限体系定制、可观测体系落地与按年维护。报价按接入业务系统数量、部署规模与定制范围算，不按仓库算；咨询写明「cloud 商业咨询」，说清业务系统数量、部署环境与是否需要可观测 / 多租户，我按此出方案与报价。

## 授权与联系

本项目主体基于 [Apache License 2.0](LICENSE) 开源，详见 [`LICENSE`](LICENSE)；`itxinfei-core-asterisk` 模块为 GPL-3.0+ 例外，见 [`NOTICE`](NOTICE) 与「许可证边界」一节；商业定制与私有化交付请邮件联系。

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞（扫码关注）

<p align="center"><img src="docs/心飞为你飞.jpg" alt="心飞为你飞 公众号二维码" width="150"/></p>

- Gitee：[gitee.com/itxinfei/itxinfei-cloud](https://gitee.com/itxinfei/itxinfei-cloud)
- GitHub：[github.com/itxinfei/itxinfei-cloud](https://github.com/itxinfei/itxinfei-cloud)

---

## FAQ

**`itxinfei-boot` 单体和微服务形态怎么选？**
本地快速调试、只想跑通登录与后台界面时，启动 `itxinfei-boot`（9999）即可；生产或多业务系统并行时用微服务形态，按 upms → auth → ops → gateway 顺序启动各服务。两者共用同一套代码与数据库，不是两套工程。

**为什么根 pom 有 `mybatis-plus.version`，却说是 MyBatis-Flex？**
实际依赖坐标与编译注解处理器都是 `com.mybatis-flex:mybatis-flex-spring-boot4-starter` / `mybatis-flex-processor`（1.11.8），`mybatis-plus.version=3.5.18.1` 只是根 pom 中未被依赖引用的历史属性，不代表使用 MyBatis-Plus。

**`web-admin` 和 `web-custom` 有什么区别？**
`web-admin`（`@itxinfei/web-admin`）是平台后台管理端（用户 / 角色 / 菜单 / 字典 / 日志等），`web-custom`（`@itxinfei/web-custom`）是租户控制台；两者共享 `@vben/*` 基础包与 Element Plus，分别对应在线演示的 admin 与 console 端。

**前端开发服务端口是多少？**
`cd itxinfei-ui && pnpm dev:admin` 启动后台管理端，开发端口为 **5777**；租户控制台用 `pnpm --filter @itxinfei/web-custom dev`。

**演示账号和验证码是什么？**
静态演示站入口访问码 `itxinfei`，登录页预填 `admin / 123456`，不校验密码；本地开发环境可用 `root / 123456`（见 `.env.development`），演示模式 `.env.demo` 关闭验证码。真实后端登录以数据库与 OAuth 配置为准。

**生产构建为什么还没指向真实业务？**
`web-admin/.env.production` 默认是内网网关地址 `http://192.168.20.88:9000/`，上线前必须改为自有网关地址，并关闭 `VITE_DEMO_MODE`、把 `VITE_APP_CAPTCHA` 设为 `backend`。

**Nacos 配置怎么导入？**
`docs/config/nacos/` 下有 `itxinfei.yaml` 与 `itxinfei-doc.yaml` 两个配置集，在 Nacos 控制台按 dataId 导入；端口、dataId 与启动顺序详见 [`DEPLOY.md`](DEPLOY.md)。

**Seata、Sentinel、SkyWalking、ELK 必须全部启动吗？**
不是。最小跑通只需 MySQL、Redis、Nacos 与核心服务；Seata（分布式事务）、Sentinel（限流）、SkyWalking（链路）、ELK（日志）与 Spring Boot Admin（监控）按需要启用，`script/app` 与 `script/elk` 提供对应编排。

**本仓的 `itxinfei-auth` 和独立的 `itxinfei-auth` 仓是同一个吗？**
不是。本仓 `itxinfei-auth` 是云平台底座内的认证服务模块；独立的 `itxinfei-auth` 是另一套权限脚手架仓库，二者模块结构与定位不同，不要混用。

---

## 参与贡献

Issue 与 PR 都欢迎，方向先在 Issue 里聊清楚再动手。主分支统一为 `master`（不使用 `main`）；提交信息遵循 Conventional Commits（`type(scope): 中文简述`）。后端改动后在根目录执行 `mvn -DskipTests clean compile`（或按模块 `-pl <module> -am package`），前端改动在 `itxinfei-ui` 执行 `pnpm install && pnpm build`。详见 [`CONTRIBUTING.md`](CONTRIBUTING.md) 与 [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md)。

---

<p align="center"><sub>心飞云 · JDK 25 · Spring Boot 4.0.10 · Spring Cloud 2025.1.5 · MyBatis-Flex 1.11.8 · Apache-2.0</sub></p>