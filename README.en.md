<p align="center">
  <img src="docs/logo.png" width="88" alt="Itxinfei">
</p>

<h1 align="center">Microservice Rapid Development Platform</h1>

<p align="center">[中文](README.md) · English</p>

<p align="center">
  Spring Cloud 2025.1.5 + Spring Boot 4.0.10 + JDK 25<br>
  Unified gateway authentication, XSS filtering and Seata distributed transactions. Multiple business systems can be developed in parallel, with concise code and thorough comments — a solid scaffold for backend services.
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-cloud/"><b>🌐 Site</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-cloud/demo/admin/"><b>🖥 Admin Demo</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-cloud.pages.dev/itxinfei-cloud/"><b>🌐 Site</b></a> ·
  <a href="https://itxinfei-cloud.pages.dev/itxinfei-cloud/demo/admin/"><b>🖥 Admin Demo</b></a>
</p>

<p align="center">Both platforms host the same build — one artifact, two mirrors. GitHub Pages is often unreachable from mainland China; use the Cloudflare mirror for demos.</p>

The admin demo is the complete Vue 3 + Element Plus interface. Credentials are pre-filled — sign in and you land on the dashboard, where tenant, organization, permission, dictionary, parameter and log pages are all reachable. Every response comes from an in-browser mock, so no backend is needed; the「Reset demo data」button restores the initial state at any time.

---

## From skeleton to monitoring

The platform only provides infrastructure, never industry-specific business logic. It was built in four layers.

| Stage | What it adds |
| --- | --- |
| Framework | Unified dependencies and shared modules, ready for secondary development |
| Distributed architecture | Gateway as the single entry, Nacos for registry and config, OpenFeign for service calls |
| Tooling | knife4j aggregated docs, automatic dictionary resolution, canary release |
| Monitoring | Spring Boot Admin, SkyWalking and ELK across services and traces |

## Built-in management

Six modules that every backend needs — tenant, organization, permission, system settings, gateway and monitoring. Generic by design, free of industry logic.

- **Tenant management** Super admin creates and manages all tenants
- **Organization** Departments and users, password resets included
- **Permission** Data scope, roles, role-to-user and role-to-menu binding
- **System settings** Menus, attachments, dictionaries, regions, parameters, applications
- **Gateway** Rate limiting, access blocking, registry
- **Monitoring** API docs, service health, SkyWalking, ELK logs

## Twelve capabilities

| Capability | How it is implemented |
| --- | --- |
| Service discovery | Nacos registry with OpenFeign calls that feel like local method calls |
| Service authentication | JWT strengthens permission checks between services |
| Circuit breaking | Sentinel degrades gracefully to prevent cascading failures |
| Service monitoring | Spring Boot Admin tracks every independent service |
| Trace monitoring | SkyWalking renders cross-application call chains in one view |
| Data permission | Implemented with a MyBatis interceptor |
| XSS protection | A filter scrubs every request parameter |
| Online API | knife4j packaged as a starter, pluggable into any Spring Boot project |
| Distributed transactions | Seata integrated with zero business-code intrusion |
| Automatic dictionary lookup | Cross-table, cross-database, cross-service resolution for paging and single objects |
| Canary release | Custom Spring LoadBalancing strategy |
| Interface monitoring | Custom parameters, and other services' endpoints too |

## Project layout

Eight top-level modules, grouped as api / auth / boot / common / core / gateway / ops / upms.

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

- **itxinfei-gateway** Authentication, rate limiting and routing in one place
- **itxinfei-auth** Login, JWT issuing and verification
- **itxinfei-upms** Core business: user / system / resource
- **itxinfei-ops** Operations: Boot Admin, aggregated docs, log service
- **itxinfei-core** Toolkit: dbs / redis / seata / swagger / log / deploy
- **itxinfei-api / common / boot** Feign APIs, shared constants and validation, monolith launcher

The asterisk / ai / deploy modules are kept here; the frontend lives in the `itxinfei-ui` folder and follows the Xinfei conventions.

## Run it in three steps

Stack: MySQL 8.4 (database `itxinfei`), Redis, Nacos, Sentinel, Seata, SkyWalking, MyBatis-Flex, Maven 3.9.

1. **Prepare middleware** Start MySQL, Redis and Nacos, import the Nacos configs under `docs/config`, then run `sql/mysql_create_core.sql` (the script creates the database itself: 29 tables, 638 seed rows)
2. **Pick a launch mode** `itxinfei-boot` (9999) for monolith debugging; for microservices start `upms` → `auth` → `ops` → `gateway` in that order
3. **Open the UI** The frontend lives in `itxinfei-ui`; `pnpm dev:admin` serves it on 5777, and its build output is the admin demo linked above

Ports, Nacos dataIds, startup order and common pitfalls are in the **[deployment guide](DEPLOY.md)**.

## FAQ

**Who maintains this repo?**
It is maintained by Xinfei (itxinfei), upgraded to Spring Boot 4.0.10, Spring Cloud 2025.1.5 and JDK 25, and evolved independently along the Xinfei product line. The primary repo is `gitee.com/itxinfei/itxinfei-cloud`; GitHub is a mirror.

**What is the baseline?**
Spring Boot 4.0.10, Spring Cloud 2025.1.5, JDK 25, Spring AI 2.1 and Redisson 4.8; Boot 4 removed Undertow, so Tomcat is used instead.

**How do I get a new version?**
`master` is the latest stable, `dev` is the development branch, and tags map to fixed versions — run `git pull origin master` or check out the tag you need.

**What is the demo account?**
The admin demo pre-fills the credentials; just sign in. Responses are served by an in-browser mock with no backend and no writes, and「Reset demo data」restores the initial state.

**How are the branches used?**
`master` is the latest stable release, `dev` is the development branch (it may not compile or may miss commits), tags mark fixed versions.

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

## License

Apache License 2.0 — see [LICENSE](LICENSE).

## Contact

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="docs/心飞为你飞.jpg" alt="Xinfei WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)

Repositories: [Gitee (primary)](https://gitee.com/itxinfei/itxinfei-cloud) · [GitHub mirror](https://github.com/itxinfei/itxinfei-cloud)
Frontend: [itxinfei-ui](https://gitee.com/itxinfei/itxinfei-cloud/tree/master/itxinfei-ui)
