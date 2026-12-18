<p align="center"><img src="docs/brand/banner.png" alt="心飞云 · ITXINFEI CLOUD" width="100%"/></p>

<h1 align="center">心飞云 · 微服务快速开发平台</h1>

<p align="center">
  <b>网关统一鉴权、XSS 防护、Seata 分布式事务与系统监测的开箱底座，支持多业务系统并行开发</b><br/>
  8 个顶层模块、784 个 Java 文件、29 张表、69 个后台页面，Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-cloud/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-cloud/demo/admin/"><b>🖥 后台管理端演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-cloud/demo/console/"><b>🏢 租户控制台演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-cloud/demo/screen/"><b>📊 监控大屏演示</b></a>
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

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），演示账号 <code>admin / 123456</code> 已预填，各端登录页直接点「登录」即可。完整后端需按「三步把工程跑起来」本地部署。GitHub Pages 为备用镜像。</sub></p>

---

定位：一套开箱即跑的微服务开发底座，把网关鉴权、分布式事务、系统监测这些重复造轮子的部分先做好，让你直接挂自己的业务系统。

### 痛点与解法

| 你关心的 | 这套怎么解 |
|---|---|
| 每个新项目都要重搭网关、鉴权、日志 | 公共模块 + 统一依赖，直接二次开发 |
| 多业务系统并行，登录态各管各的 | 网关统一鉴权 + XSS 防护，一套底座挂多个系统 |
| 跨服务数据一致性难保证 | Seata 分布式事务，Spring Boot Admin / SkyWalking / ELK 覆盖链路 |
| 脚手架版本老旧、注释不全 | Spring Boot 4.0.10 / JDK 25，代码简洁注释齐全 |

> 两个平台各部署一份，内容一致：同一套构建产物，两个镜像。国内访问优先走 Cloudflare。后台管理端是 Vue 3 + Element Plus 的完整界面，账号已预填，点登录即可进入工作台；用户、部门、岗位、字典、参数、日志等页面都能点开。演示数据由前端 mock 应答，不连真实后端，左下角「重置演示数据」可随时还原。

---

## 从基础框架到系统监测

这套平台只做基础能力，不涉及具体行业业务，四个阶段逐层搭起来。

| 阶段 | 做的事 |
| --- | --- |
| 基础框架 | 统一依赖与公共模块，提供可直接二次开发的工程骨架 |
| 分布式微服务架构 | Gateway 统一入口，Nacos 注册配置，OpenFeign 服务互调 |
| 工具集成 | knife4j 聚合文档、字典自动回显、灰度发布等常用工具 |
| 系统监测 | Spring Boot Admin、SkyWalking、ELK 覆盖服务与链路 |

## 底座自带的管理能力

租户、组织、权限、系统设置、网关、监控六块，是通用底座，不含行业业务。

- **租户管理** 超级用户角色管理所有租户的创建
- **组织管理** 部门、用户数据维护，重置用户密码
- **权限设置** 数据权限、角色管理、角色绑定用户与菜单资源授权
- **系统设置** 菜单、附件、字典、行政地区、系统参数、应用管理
- **网关管理** 限流、阻止访问、注册中心
- **系统监控** 接口文档、服务监控、SkyWalking、ELK 日志

## 十二项能力与实现方式

| 能力 | 实现方式 |
| --- | --- |
| 注册与发现 | Nacos 注册发现，OpenFeign 互调，远程调用与本地方法体验一致 |
| 服务鉴权 | JWT 加强服务之间调度的权限验证 |
| 熔断机制 | Sentinel 熔断降级，避免服务调用雪崩 |
| 服务监控 | Spring Boot Admin 监控各独立 Service 运行状态 |
| 链路监控 | SkyWalking 全链路性能监控，跨应用调用链集中呈现 |
| 数据权限 | 基于 MyBatis 拦截器实现 |
| XSS 防护 | 过滤器对所有请求的表单参数做过滤 |
| 在线 API | knife4j 做成 starter，Spring Boot 项目可直接接入 |
| 分布式事务 | 集成 Seata，对业务 0 侵入 |
| 字典自动查询 | 跨表、跨库、跨服务的分页与单对象属性回显 |
| 灰度发布 | 修改 Spring LoadBalancing 负载均衡策略实现 |
| 接口监控 | 支持自定义参数，也可监控其他服务接口 |

## 工程结构

按 api / auth / boot / common / core / gateway / ops / upms 分包，共八个顶层模块。

```
Itxinfei
├── itxinfei-api        Feign API（resource / system / user）
├── itxinfei-auth       授权登录
├── itxinfei-boot       单体启动
├── itxinfei-common     常量、枚举、校验
├── itxinfei-core       auth / boot / dbs / deploy / exception
│                       feign / log / nacos / redis / seata
│                       swagger / util
├── itxinfei-gateway    网关
├── itxinfei-ops        admin / doc / log
└── itxinfei-upms       resource / system / user
```

- **itxinfei-gateway** 网关：统一鉴权、限流、路由
- **itxinfei-auth** 授权登录，JWT 令牌签发与校验
- **itxinfei-upms** 核心业务：user / system / resource
- **itxinfei-ops** 运维：Boot Admin、聚合文档、日志服务
- **itxinfei-core** 工具包：dbs / redis / seata / swagger / log / deploy
- **itxinfei-api / common / boot** Feign API、公共常量与校验、单体启动模块

asterisk / ai / deploy 模块在本项目保留，前端源码在 `itxinfei-ui` 子目录，按心飞系列统一规范维护。

## 启动命令

```bash
mvn clean install                          # Maven 3.9 构建
# 单体调试：启动 itxinfei-boot（9999）
# 微服务：按 upms → auth → ops → gateway 顺序启动
cd itxinfei-ui && pnpm dev:admin           # 前端开发服务（5777）
```

## 三步把工程跑起来

技术栈：MySQL 8.4（库名 `itxinfei`）、Redis、Nacos、Sentinel、Seata、SkyWalking、MyBatis-Flex、Maven 3.9。

1. **准备中间件** 起 MySQL、Redis、Nacos，把 `docs/config` 里的 Nacos 配置导入，再执行 `sql/mysql_create_core.sql`（脚本自带建库语句，29 张表 + 638 条初始化数据）
2. **选择启动形态** 单体调试用 `itxinfei-boot`（9999）；微服务形态按 `upms` → `auth` → `ops` → `gateway` 的顺序启动
3. **访问** 前端在 `itxinfei-ui` 子目录，`pnpm dev:admin` 起开发服务（5777），构建产物即上方的后台管理端

端口、Nacos dataId 清单、启动顺序、常见坑都写在 **[部署与运行指南](DEPLOY.md)**。

### 演示默认值：上线前必须逐项替换

工程里的连接串、账号、密钥都是为了开箱即跑配的演示默认值，部署到生产前按下表逐项改掉，不要沿用。

| 项 | 默认值 | 位置 |
| --- | --- | --- |
| MySQL 地址与账号 | `192.168.20.88:3306/itxinfei`，`xf / 123456` | `itxinfei-boot/src/main/resources/application.yml`、`docs/config/nacos/itxinfei.yaml` |
| Redis 密码 | `12345678` | `docs/config/nacos/itxinfei.yaml` |
| Nacos 账号 | `nacos / nacos` | `itxinfei-auth` 等模块的 `application.yml` |
| OAuth 客户端 | `admin / SCewmm` | `sql/mysql_create_core.sql` 的 `tb_core_client`、`itxinfei-ui/apps/web-admin/.env`、`web-custom/.env` |
| 本地加密密钥 | `please-replace-me-with-your-own-key` | `itxinfei-ui/apps/web-admin/.env` |
| 开发环境登录账号 | `root / 123456` | `itxinfei-ui/apps/web-admin/.env.development` |
| 演示环境登录账号 | `admin / 123456`，验证码关闭 | `itxinfei-ui/apps/web-admin/.env.demo`（`VITE_DEMO_MODE=true`、`VITE_APP_CAPTCHA=none`） |
| 生产构建 API 地址 | `https://mock-napi.vben.pro/api` | `itxinfei-ui/apps/web-admin/.env.production`，上线改成自己的网关地址 |

三件容易踩的事：

- `tb_core_client` 里改了客户端密钥，`.env` 的 `VITE_APP_CLIENT_SECRET` 必须同时改，否则登录直接 401
- 生产环境把 `VITE_DEMO_MODE` 关掉、`VITE_APP_CAPTCHA` 改成 `backend`，mock 数据只在演示站用
- 这些值是本地跑通和公开演示用的，不是真实凭据；真实商户号、私钥、证书一律不进仓库

## 接手前会问的几件事

**这个仓库是谁在维护？**
本仓库由心飞（itxinfei）独立维护，已升级到 Spring Boot 4.0.10、Spring Cloud 2025.1.5、JDK 25，按心飞系列的业务线独立演进。主干在 `gitee.com/itxinfei/itxinfei-cloud`，GitHub 为同步镜像。

**基线版本是多少？**
Spring Boot 4.0.10、Spring Cloud 2025.1.5、JDK 25、Spring AI 2.1、Redisson 4.8；因 Boot 4 移除 Undertow，统一改用 Tomcat。

**怎么拿到新版本？**
`master` 为最新稳定版，`dev` 为开发分支，tag 对应固定版本；直接 `git pull origin master` 或切到对应 tag 即可。

**演示账号是什么？**
后台演示的账号已预填在登录框，点登录即可进入工作台；演示数据由前端 mock 应答，不连真实后端，也没有写入，随时可用左下角「重置演示数据」还原。

**分支怎么用？**
`master` 为最新稳定版，`dev` 是开发分支（可能有编译错误或漏提交），tag 对应固定版本。

## 技术栈

| 项 | 版本 |
| --- | --- |
| JDK | 25 |
| Spring Boot | 4.0.10 |
| Spring Cloud | 2025.1.5 |
| Spring AI | 2.1 |
| Redisson | 4.8 |
| 数据库 | MySQL 8.4 LTS，库名 `itxinfei` |
| 前端 | Vue 3 + Element Plus（`itxinfei-ui`） |
| 构建 | Maven 3.9 |

## 关键数字

以下来自技术栈表与工程配置，是工程结构与版本统计，不是性能压测数据：

- **Spring Cloud 2025.1.5 / Spring Boot 4.0.10 / JDK 25**，Spring AI 2.1、Redisson 4.8
- 数据库初始化：**29 张表 + 638 条**初始化数据（见 `sql/mysql_create_core.sql`）
- **2 种启动形态**：单体 `itxinfei-boot`（9999）与微服务（upms → auth → ops → gateway）
- **12 项**管理能力（见上文清单），Maven 3.9 构建，前端端口 5777

## 界面截图

> 以下为仓库自带在线演示站（`docs/demo/`，静态演示数据，不对接真实后端）的真实运行截图，2026-12-15 用 Chrome 实拍，未做修饰。

<div align="center">
<img src="docs/screenshots/demo-admin-01.png" alt="管理后台 · 分析页" width="100%">
</div>

<p align="center"><sub>管理后台 · 分析页</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-02.png" alt="组织权限 · 用户管理" width="100%">
</div>

<p align="center"><sub>组织权限 · 用户管理</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-03.png" alt="组织权限 · 角色管理" width="100%">
</div>

<p align="center"><sub>组织权限 · 角色管理</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-04.png" alt="日志管理 · 操作日志" width="100%">
</div>

<p align="center"><sub>日志管理 · 操作日志</sub></p>

## 边界

这是开发脚手架与演示工程，不是生产系统：

- 连接串、账号、密钥都是开箱即跑的演示默认值，**上线前必须逐项替换**（见上文「演示默认值」表）。
- 演示站数据由前端 mock 应答，不连真实后端。
- 未做生产级压测与安全审计，接入真实业务前请自行补齐。

## 许可

Apache License 2.0，详见 [LICENSE](LICENSE)。

## 联系

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞 · 扫码关注
  <img src="docs/心飞为你飞.jpg" alt="心飞为你飞 公众号二维码" width="160">
- Gitee：[gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub：[github.com/itxinfei](https://github.com/itxinfei)

仓库：[Gitee 本仓库](https://gitee.com/itxinfei/itxinfei-cloud) · [GitHub 镜像](https://github.com/itxinfei/itxinfei-cloud)
前端源码：[itxinfei-ui](https://gitee.com/itxinfei/itxinfei-cloud/tree/master/itxinfei-ui)

## 商业交付方案

本仓源码以 Apache-2.0 协议开源，可自由修改与商用，不收授权费。若需要在此基础上部署上线、按你的业务改造，或由我方承担交付，请先看方案：

- [在线查看方案](docs/paid/商业交付方案-cloud.md)　|　[下载 Word 版](docs/paid/商业交付方案-cloud.docx)
- 咨询与报价：itxinfei@gmail.com
