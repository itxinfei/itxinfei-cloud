> 说明：本文含内网环境地址，仅作演示 / 联调参考。

<p align="center"><img src="docs/brand/banner.png" alt="ITXINFEI CLOUD" width="100%"/></p>

<h1 align="center">ITXINFEI Cloud · Microservice Rapid Development Platform</h1>

<p align="center">
  <b>An out-of-the-box foundation for gateway authentication, XSS filtering, Seata distributed transactions and system monitoring, built for parallel business systems</b><br/>
  8 top-level modules, 784 Java files, 29 tables, 69 admin pages; Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-cloud/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-cloud/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-cloud/demo/console/"><b>🏢 Tenant Console Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-cloud/demo/screen/"><b>📊 Monitoring Screen Demo</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-cloud.pages.dev/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/console/"><b>🏢 Tenant Console Demo</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/demo/screen/"><b>📊 Monitoring Screen Demo</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-cloud" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-cloud" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-cloud/releases">Releases</a>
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

<p align="center"><a href="README.md">简体中文</a> · <b>English</b></p>

<p align="center"><sub>The demos are static mock data and do not call a real backend. Entry code <code>itxinfei</code> (identical on Cloudflare and GitHub Pages); demo account <code>admin / 123456</code> is prefilled — just click login on each portal. A full backend deployment follows "Run it in three steps". GitHub Pages is the backup mirror.</sub></p>

---

Positioning: an out-of-the-box microservice development foundation that builds the repetitive parts — gateway authentication, distributed transactions and system monitoring — first, so you can plug in your own business systems directly.

### Pain points & solutions

| What you care about | How this solves it |
|---|---|
| Every new project rebuilds gateway, auth and logging | Shared modules + unified dependencies, ready for secondary development |
| Multiple business systems in parallel, each with its own login state | Gateway-wide auth + XSS filtering; one foundation hosts many systems |
| Cross-service data consistency is hard to guarantee | Seata distributed transactions; Spring Boot Admin / SkyWalking / ELK cover traces |
| Old scaffold versions and sparse comments | Spring Boot 4.0.10 / JDK 25, concise code with thorough comments |

> Both platforms host one copy with identical content: the same build artifact, two mirrors. Mainland China access prefers Cloudflare. The admin console is a complete Vue 3 + Element Plus interface with prefilled credentials; sign in to reach the dashboard, where user, department, post, dictionary, parameter and log pages are all openable. Demo data is answered by frontend mock with no real backend; "Reset demo data" at the bottom-left restores the initial state at any time.

---

## From skeleton to monitoring

The platform only provides foundational capabilities, no industry-specific business logic, built in four layers.

| Stage | What it adds |
| --- | --- |
| Framework | Unified dependencies and shared modules, an engineering skeleton ready for secondary development |
| Distributed microservice architecture | Gateway as the single entry, Nacos for registry and config, OpenFeign for service calls |
| Tooling | knife4j aggregated docs, automatic dictionary resolution, canary release and other common tools |
| System monitoring | Spring Boot Admin, SkyWalking and ELK covering services and traces |

## Built-in management

Six blocks every generic foundation needs — tenant, organization, permission, system settings, gateway and monitoring. They contain no industry business logic.

- **Tenant management** Super admin role manages creation of all tenants
- **Organization management** Department and user data maintenance, reset user passwords
- **Permission settings** Data scope, role management, role-to-user binding and menu resource authorization
- **System settings** Menus, attachments, dictionaries, administrative regions, system parameters, application management
- **Gateway management** Rate limiting, access blocking, registry
- **System monitoring** API docs, service monitoring, SkyWalking, ELK logs

## Twelve capabilities and implementation

| Capability | How it is implemented |
| --- | --- |
| Service discovery | Nacos registry and discovery, OpenFeign calls with a local-method feel |
| Service authentication | JWT strengthens permission checks between services |
| Circuit breaking | Sentinel degrades gracefully to avoid call avalanches |
| Service monitoring | Spring Boot Admin monitors each independent service's running state |
| Trace monitoring | SkyWalking full-link performance monitoring, cross-app call chains in one view |
| Data permission | Implemented with a MyBatis interceptor |
| XSS protection | A filter scrubs form parameters of all requests |
| Online API | knife4j packaged as a starter, directly pluggable into Spring Boot projects |
| Distributed transactions | Seata integrated with zero business-code intrusion |
| Automatic dictionary lookup | Cross-table, cross-database, cross-service paging and single-object property resolution |
| Canary release | Implemented by customizing the Spring LoadBalancing strategy |
| Interface monitoring | Supports custom parameters and monitoring other services' endpoints |

## Project layout

Grouped as api / auth / boot / common / core / gateway / ops / upms, eight top-level modules in total.

```
Itxinfei
├── itxinfei-api        Feign APIs (resource / system / user)
├── itxinfei-auth       Login and authorization
├── itxinfei-boot       Monolith launcher
├── itxinfei-common     Constants, enums, validation
├── itxinfei-core       auth / boot / dbs / deploy / exception
│                       feign / log / nacos / redis / seata
│                       swagger / util
├── itxinfei-gateway    Gateway
├── itxinfei-ops        admin / doc / log
└── itxinfei-upms       resource / system / user
```

- **itxinfei-gateway** Gateway: unified authentication, rate limiting, routing
- **itxinfei-auth** Login and authorization, JWT token issuing and verification
- **itxinfei-upms** Core business: user / system / resource
- **itxinfei-ops** Operations: Boot Admin, aggregated docs, log service
- **itxinfei-core** Toolkit: dbs / redis / seata / swagger / log / deploy
- **itxinfei-api / common / boot** Feign APIs, shared constants and validation, monolith launcher

The asterisk / ai / deploy modules are kept in this project; frontend source lives in the `itxinfei-ui` subdirectory and is maintained under the unified ITXINFEI series conventions.

## Startup commands

```bash
mvn clean install                          # Maven 3.9 build
# Monolith debugging: start itxinfei-boot (9999)
# Microservices: start in order upms → auth → ops → gateway
cd itxinfei-ui && pnpm dev:admin           # frontend dev server (5777)
```

## Run it in three steps

Stack: MySQL 8.4 (database `itxinfei`), Redis, Nacos, Sentinel, Seata, SkyWalking, MyBatis-Flex, Maven 3.9.

1. **Prepare middleware** Start MySQL, Redis and Nacos, import the Nacos configs under `docs/config`, then run `sql/mysql_create_core.sql` (the script creates the database itself: 29 tables + 638 seed rows)
2. **Choose a launch mode** Use `itxinfei-boot` (9999) for monolith debugging; for microservices start `upms` → `auth` → `ops` → `gateway` in that order
3. **Access** The frontend lives in the `itxinfei-ui` subdirectory; `pnpm dev:admin` starts the dev server on 5777, and its build output is the admin demo above

Ports, Nacos dataId list, startup order and common pitfalls are all in the **[deployment and run guide](DEPLOY.md)**.

### Demo defaults: replace every item before going live

The connection strings, accounts and keys in the project are demo defaults for out-of-the-box running; replace them item by item before production, do not carry them over.

| Item | Default | Location |
| --- | --- | --- |
| MySQL address & account | `192.168.20.88:3306/itxinfei`, `xf / 123456` | `itxinfei-boot/src/main/resources/application.yml`, `docs/config/nacos/itxinfei.yaml` |
| Redis password | `12345678` | `docs/config/nacos/itxinfei.yaml` |
| Nacos account | `nacos / nacos` | `itxinfei-auth` etc. `application.yml` |
| OAuth client | `admin / SCewmm` | `sql/mysql_create_core.sql` `tb_core_client`, `itxinfei-ui/apps/web-admin/.env`, `web-custom/.env` |
| Local encryption key | `please-replace-me-with-your-own-key` | `itxinfei-ui/apps/web-admin/.env` |
| Dev login account | `root / 123456` | `itxinfei-ui/apps/web-admin/.env.development` |
| Demo login account | `admin / 123456`, captcha disabled | `itxinfei-ui/apps/web-admin/.env.demo` (`VITE_DEMO_MODE=true`, `VITE_APP_CAPTCHA=none`) |
| Production build API URL | `http://192.168.20.88:9000/` | `itxinfei-ui/apps/web-admin/.env.production`, change to your own gateway |

Three easy pitfalls:

- After changing the client secret in `tb_core_client`, the `.env` `VITE_APP_CLIENT_SECRET` must change too, otherwise login returns 401 directly
- In production turn off `VITE_DEMO_MODE` and set `VITE_APP_CAPTCHA` to `backend`; mock data is only for the demo site
- These values are for local running and public demo, not real credentials; real merchant numbers, private keys and certificates never enter the repository

## FAQ

**Who maintains this repository?**
It is independently maintained by ITXINFEI (itxinfei), upgraded to Spring Boot 4.0.10, Spring Cloud 2025.1.5 and JDK 25, and evolves independently along the ITXINFEI product line. The primary repo is `gitee.com/itxinfei/itxinfei-cloud`; GitHub is a synchronized mirror.

**What is the baseline version?**
Spring Boot 4.0.10, Spring Cloud 2025.1.5, JDK 25, Spring AI 2.1, Redisson 4.8; since Boot 4 removed Undertow, Tomcat is used uniformly.

**How do I get a new version?**
`master` is the latest stable release, `dev` is the development branch, and tags map to fixed versions; run `git pull origin master` or check out the corresponding tag.

**What is the demo account?**
The admin demo credentials are prefilled in the login box; click login to enter the dashboard. Demo data is answered by frontend mock with no real backend and no writes, and "Reset demo data" restores the initial state at any time.

**How are the branches used?**
`master` is the latest stable release, `dev` is the development branch (it may have compile errors or missing commits), and tags mark fixed versions.

## Tech stack

| Item | Version |
| --- | --- |
| JDK | 25 |
| Spring Boot | 4.0.10 |
| Spring Cloud | 2025.1.5 |
| Spring AI | 2.1 |
| Redisson | 4.8 |
| Database | MySQL 8.4 LTS, schema `itxinfei` |
| Frontend | Vue 3 + Element Plus (`itxinfei-ui`) |
| Build | Maven 3.9 |

## Key numbers

The figures below come from the tech stack table and engineering configuration; they are engineering structure and version statistics, not load-test results:

- **Spring Cloud 2025.1.5 / Spring Boot 4.0.10 / JDK 25**, Spring AI 2.1, Redisson 4.8
- Database initialization: **29 tables + 638** seed rows (see `sql/mysql_create_core.sql`)
- **2 launch modes**: monolith `itxinfei-boot` (9999) and microservices (upms → auth → ops → gateway)
- **12** management capabilities (see the list above), Maven 3.9 build, frontend port 5777

## Interface screenshots

> The following are real screenshots of the repo's bundled online demo (`docs/demo/`, static mock data, no real backend), captured with Chrome on 2026-12-15 without retouching.

<div align="center">
<img src="docs/screenshots/demo-admin-01.png" alt="Admin console · Analytics" width="100%">
</div>

<p align="center"><sub>Admin console · Analytics</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-02.png" alt="Organization · User management" width="100%">
</div>

<p align="center"><sub>Organization · User management</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-03.png" alt="Organization · Role management" width="100%">
</div>

<p align="center"><sub>Organization · Role management</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-04.png" alt="Log management · Operation logs" width="100%">
</div>

<p align="center"><sub>Log management · Operation logs</sub></p>

## Boundaries

This is a development scaffold and demo project, not a production system:

- Connection strings, accounts and keys are demo defaults for out-of-the-box running and **must be replaced item by item before going live** (see the demo defaults table above).
- Demo site data is answered by frontend mock, not a real backend.
- No production-grade load testing or security audit has been done; complete them yourself before connecting real business.

## License

The repository proper is released under Apache License 2.0 — see [LICENSE](LICENSE).

**Exception — `itxinfei-core/itxinfei-core-asterisk`.** The `sip/` subtree in this module
comes from the third-party project *Peers, a java SIP softphone* (Copyright 2010 Yohann
Martineau) and is licensed under **GPL-3.0-or-later**. GPL-3.0 is incompatible with
Apache-2.0, so that code cannot be relicensed under Apache-2.0: the module as a whole is
provided under GPL-3.0+, while the self-written parts of it (agi / ami / audio / media /
deploy / dto / properties / utils) remain Apache-2.0.

Do **not** statically merge the `sip/` subtree into an artifact distributed under
Apache-2.0 (a single jar or deployment unit). Either ship it as a separate component,
or release the whole repository under GPL-3.0+.

See [NOTICE](NOTICE) at the repository root and `NOTICE` / `LICENSE` inside that module
for the full boundary statement and the complete GPL-3.0 text.

## Contact

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="docs/心飞为你飞.jpg" alt="ITXINFEI WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)

Repositories: [Gitee (primary)](https://gitee.com/itxinfei/itxinfei-cloud) · [GitHub mirror](https://github.com/itxinfei/itxinfei-cloud)
Frontend source: [itxinfei-ui](https://gitee.com/itxinfei/itxinfei-cloud/tree/master/itxinfei-ui)
