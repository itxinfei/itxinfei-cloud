# 开源脚手架竞品调研报告

> 调研对象：RuoYi-Cloud、RuoYi-Cloud-Plus、JeecgBoot、Pig4Cloud、lamp-cloud、yudao-cloud、vue-vben-admin、SoybeanAdmin，以及与本仓库同源的 JPower
> 对照对象：本仓库 itxinfei-cloud（Spring Boot 4.0.10 / Spring Cloud 2025.1.5 / JDK 25）
> 调研时间：2026-12-15　｜　作者：itxinfei 团队架构师
> 结论适用范围：只用于确定 itxinfei-cloud 的产品取舍与改进优先级，不作为竞品的法律或采购建议

---

## 0. 一页结论

1. **"最新技术栈"已不再是独占卖点。** 【事实】RuoYi-Cloud 的 master 分支已切到 Spring Boot 4.x + Nacos 3.x，Pig 6.2.1 已到 Spring Boot 4.2.0 / Spring Cloud 2026.0.0。itxinfei 的 Boot 4.0.10 / Cloud 2025.1.5 / JDK 25 属于"同代"，不是"领先一代"。真正能持续讲的是 **JDK 25 + Spring AI 2.1 + 单体/微服务同源 + 多业务系统挂载** 的组合。
2. **本仓库当前最大的可修短板不是功能，是"克隆后跑不起来"。** 【事实】`docs/config/` 被 `.gitignore` 排除，克隆下来没有 Nacos 配置，微服务形态必然起不来；`DEPLOY.md` 已经写清了这一点，但用户第一次体验就卡在这里。竞品里 Pig 直接给 `docker compose up`，Jeecg 给 docker-compose/k8s/jenkins 三件套。这一项的投入产出比远高于再加任何业务模块。
3. **代码生成器是 Java 底座的"入场券"，我们是唯一没有的。** 【事实】RuoYi-Cloud、JeecgBoot、Pig（`pig-codegen`）、lamp-cloud（可视化前后端生成器）、yudao-cloud 全部内置代码生成。缺它，用户第二次打开项目就走了。建议以最小闭环补齐（表 → 后端 CRUD 骨架 + 菜单 SQL + 前端列表/表单），不做模板市场。
4. **权限与多租户我们处在"中游偏上但要讲清楚"的位置。** 【事实】本仓库同时有 RBAC + 数据权限（`DataScope` 拦截器）+ 多租户字段隔离（`tenant_code`），比 RuoYi-Cloud（无多租户）和 Pig 开源版（多租户已移入商业版）强；但比 lamp-cloud（数据库/SCHEMA/字段/无租户四种模式 + 大小租户嵌套）和 yudao（SaaS 全链路）弱。当前 `TenantConfiguration` 只做字段隔离且"租户为空即不过滤"，必须在文档里写明边界，否则会被当成安全缺陷。
5. **社区规模差 3~4 个数量级，不能打"功能数量战"。** 【事实】Gitee 抓取：RuoYi-Cloud 20.6K star / 17.1K fork，Pig 45.8K star / 13.4K fork，lamp-cloud 5.7K star，本仓库 1 star / 0 fork / 68 次提交。策略只能是 **"跑得起来 + 讲得清楚 + 升级可靠"** 的窄而深路线。
6. **2026 年出现了新的比较维度：AI 友好度。** 【事实】RuoYi-Cloud-Plus 仓库内直接带 `.claude/agents`、`.codex/skills` 等 AI 编码规则；JeecgBoot 把"AI 生成 → 在线配置 → 代码生成 → 手工合并"写成主线。本仓库已有 `itxinfei-core-ai`（Spring AI 2.1）但没有任何面向 AI 协作者的项目级规则文件，这是**成本极低、叙事收益极高**的空白。
7. **最有性价比的 7 件事**（详见第 6 节）：一键本地编排、Nacos 配置模板入库、后端 CI + badge、Boot 3→4 / JDK 25 升级指南、AI 协作规则文件、启动自检脚本、前端文档补齐。

---

## 1. 调研方法与证据等级

| 标记 | 含义 |
| --- | --- |
| 【事实】 | 来自仓库文件、官方 README/文档站、Gitee/GitHub 页面抓取、第三方独立测评，可复核 |
| 【推断】 | 基于事实的架构判断或社区共性反馈，未经本项目实测 |
| 【评估】 | 本文打分，主观，仅用于排序 |

- **数据抓取口径**：star / fork / commit 数为 2026-12-15 抓取，Gitee 与 GitHub 是两套独立计数，**不可相加**；同一项目两平台差异很大（如 Pig 主力在 Gitee，yudao 主力在 GitHub）。
- **技术栈判断**以各项目 README 的版本徽章与依赖表为准，不看文章转述。
- **未做**：没有实际部署运行任何竞品，因此"性能""稳定性"不下结论；第三方测评（finds.dev / mrkeyoor.com）只用于佐证"上手是否顺畅"这类可观察事实。
- 本报告不修改仓库代码。

### 信息源一览

- RuoYi-Cloud：[Gitee 仓库页](https://gitee.com/y_project/RuoYi-Cloud)、[官方文档站](https://doc.ruoyi.vip/ruoyi-cloud/)、[官网版本页](https://ruoyi.vip/)
- RuoYi-Cloud-Plus：[Gitee 仓库页](https://gitee.com/dromara/RuoYi-Cloud-Plus)
- JeecgBoot：[官网](https://www.jeecg.com/)、[Gitee 仓库页](https://gitee.com/jeecg/JeecgBoot)、[下载/版本对比](https://www.jeecg.com/download)、[独立测评 mrkeyoor](https://mrkeyoor.com/repos/jeecgboot/)、[OSSEAN 元数据](https://ossean.com/jeecgboot/JeecgBoot)
- Pig4Cloud：[README（raw）](https://gitee.com/log4j/pig/raw/master/README.md)、[开源文档](https://docs.pig4cloud.com/open)、[商业版支付页](https://www.pig4cloud.com/data/doc/info/pay.html)、[商业版授权声明](https://www.pig4cloud.com/data/doc/info/auth-intro.html)
- lamp-cloud：[README（raw）](https://gitee.com/dromara/lamp-cloud/raw/java17/5.x/README.md)、[Gitee 仓库页](https://gitee.com/dromara/lamp-cloud)
- yudao-cloud：[开发指南](https://cloud.iocoder.cn/intro/)、[OSSEAN 元数据](https://ossean.com/YunaiV/yudao-cloud)、[CVE-2026-116016](https://nvd.nist.gov/vuln/detail/cve-2026-116016)、[CVE-2026-7710](https://www.cve.org/CVERecord?id=CVE-2026-7710)
- vue-vben-admin：[官方文档](https://doc.vben.pro/)、[独立测评 finds.dev](https://finds.dev/repo/vbenjs/vue-vben-admin)
- SoybeanAdmin：[官方文档](https://admin-docs.soybeanjs.cn/guide/intro)、[独立测评 finds.dev](https://finds.dev/repo/soybeanjs/soybean-admin)
- JPower（本仓库上游）：[Gitee 仓库](https://gitee.com/pine/JPower/blob/master/README.md)

---

## 2. 基线：itxinfei-cloud 现状体检

### 2.1 仓库事实

| 维度 | 现状 | 证据 |
| --- | --- | --- |
| 版本 | `3.0.7-boot4`，Boot 4.0.10 / Cloud 2025.1.5 / JDK 25 | [pom.xml](file:///workspace/itxinfei-cloud-lvv63v25/pom.xml#L20-L40) |
| 模块 | 8 个顶层模块，`itxinfei-core` 下 15 个子模块（含 ai / asterisk / dependencies） | `itxinfei-core/` 目录 |
| 代码量 | 784 个 Java 文件，31 个 `@RestController` | `find` / `grep` 统计 |
| 测试 | **0 个测试类**（`src/test` 下无 Java 文件） | `find` 统计 |
| 数据模型 | 29 张表，638 条初始化数据，SQL 自带建库 | `sql/mysql_create_core.sql` |
| 鉴权 | 网关统一鉴权 `AuthFilter` + JWT + XSS 过滤 + 白名单 | [AuthFilter.java](file:///workspace/itxinfei-cloud-lvv63v25/itxinfei-gateway/src/main/java/com/itxinfei/gateway/filter/AuthFilter.java) |
| 多租户 | 仅**字段隔离**（默认列 `tenant_code`）+ 排除表；租户为空则不过滤 | [TenantConfiguration.java](file:///workspace/itxinfei-cloud-lvv63v25/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/TenantConfiguration.java)、[ItxinfeiTenantHandler.java](file:///workspace/itxinfei-cloud-lvv63v25/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/ItxinfeiTenantHandler.java) |
| 数据权限 | MyBatis 拦截器 `DataScope` + `tb_core_data_scope` 配置 | `itxinfei-core-dbs/.../datascope/` |
| 中间件 | Seata 2.6.0、Sentinel、SkyWalking、Spring Boot Admin、knife4j 4.5、Redisson 4.8 | 根 pom 属性与模块依赖 |
| 缺少 | 代码生成器、定时任务、工作流、移动端 | 全仓检索无相关模块 |
| 前端 | vue-vben-admin 5.7.0 fork，只有 Element Plus，`web-admin` + `web-custom`；`itxinfei-ui/docs` 仅一张图 | [itxinfei-ui/README.md](file:///workspace/itxinfei-cloud-lvv63v25/itxinfei-ui/README.md) |
| 配置交付 | `docs/config/` 被 gitignore，克隆后无 Nacos 配置 | [.gitignore](file:///workspace/itxinfei-cloud-lvv63v25/.gitignore#L47-L60)、[DEPLOY.md](file:///workspace/itxinfei-cloud-lvv63v25/DEPLOY.md#L34-L36) |
| CI | 仅 Cloudflare Pages 部署 `docs/`，**无后端构建/测试流水线** | [deploy-cf-pages.yml](file:///workspace/itxinfei-cloud-lvv63v25/.github/workflows/deploy-cf-pages.yml) |
| 部署编排 | `script/app/docker-compose.yml` 只覆盖 nginx / skywalking 等，不含 MySQL/Redis/Nacos 一键起 | `script/app/` |
| 社区 | Gitee 1 star / 0 fork / 68 次提交 / 1 个分支 | Gitee 页面抓取 |

### 2.2 与竞品的功能差集

| 能力 | itxinfei | RuoYi-Cloud | Pig 开源版 | JeecgBoot | lamp-cloud | yudao-cloud |
| --- | --- | --- | --- | --- | --- | --- |
| 代码生成器 | ✗ | ✓ | ✓（`pig-codegen`） | ✓✓（在线+AI） | ✓（可视化） | ✓ |
| 多租户 | 字段隔离 | ✗ | ✗（商业版） | ✓ | ✓✓（4 种模式） | ✓✓ |
| 数据权限 | ✓ | ✓（部门维度） | ✗（商业版） | ✓（行/列级） | ✓ | ✓ |
| 工作流 | ✗ | ✗ | ✗（商业版） | ✓（BPM 商业版） | ✓ | ✓（Flowable） |
| 定时任务 | ✗ | ✓（Quartz） | ✓（Quartz） | ✓ | ✓（lamp-job） | ✓（Quartz/XXL） |
| 单体 + 微服务双形态 | ✓ | ✗ | ✓（`-Pboot`） | ✓ | ✓ | ✗（单体版单列仓库） |
| 多业务系统挂载 | ✓（主打） | 部分 | 部分 | ✓ | ✓ | ✓ |
| 网关统一鉴权 | ✓ | ✓ | ✓（SAS OAuth2） | ✓ | ✓ | ✓ |
| 分布式事务 | ✓（Seata） | ✓（Seata） | 部分 | ✓ | ✓ | ✓（Seata） |
| AI 能力自带 | ✓（Spring AI 2.1） | ✗ | ✗ | ✓✓（AI 应用平台） | ✗ | ✓（AI 大模型模块） |
| 一键本地编排 | ✗ | 部分（docker 目录） | ✓（compose） | ✓（compose/k8s） | ✗ | 部分 |
| 后端自动化测试 | ✗ | ✗ | 少量 | ✗ | 少量 | 少量 |
| 在线演示（真后端） | ✗（前端 mock） | ✓ | ✓ | ✓ | ✓（5 个） | ✓ |

> 说明：✓ 表示开源版具备，✗ 表示开源版不具备或需商业版；"部分"表示需要手工补配置。数据来自各项目 README/文档，未逐项跑通。

---

## 3. 单体项目分析

### 3.1 RuoYi-Cloud（若依微服务版）

**定位**：国内认知度最高的 Java 微服务权限管理脚手架，"教学 + 交付"双用途，事实上的行业基线。

**技术栈**（【事实】官方文档）：master 分支 Spring Boot 4.x + Spring Cloud & Alibaba + Nacos 3.x + Sentinel + Seata + Redis；前端提供 Vue2 / Vue3 / Vue3-TypeScript 三套可任意搭配。

**核心卖点**：模块极少（auth / gateway / modules / api / common / visual）、代码直白、代码生成器一键出 CRUD、文档站结构完整（快速了解 / 环境部署 / 项目介绍 / 后台手册 / 前端手册 / 组件 / 扩展 / 视频教程 / 更新日志）、有真后端在线演示。

**用户认可的优点**
- 【事实】Gitee 20.6K star、17.1K fork、1260 次提交、v3.6.9（2026-12-12）；文档站含视频教程，是国内少见的"文档密度"。
- 【事实】同时维护 Boot 2.x / 3.x / 4.x 三条分支，用户可按客户环境选版本。
- 【推断】改造成本低：模块职责单一、没有抽象层，新人一天能读懂主链路，这是它在乙方交付市场长期占位的原因。

**明显的缺点与坑**
- 【事实】无多租户、无工作流；代码生成器只覆盖单表 CRUD 模板，复杂表单要手写。
- 【事实】三套技术栈分支 + 三套前端并存，官方维护重心在 Vue3；issue 列表长期为 0（Gitee 页面显示 Issues 0），【推断】更接近"关闭而非闭环"，遇到深层问题主要靠自己。
- 【推断】无自动化测试，升级（尤其 Boot 2→4 这种跨度）没有回归保护网。
- 【推断】"极简"是双刃剑：数据权限只到部门维度，SaaS 场景要另找 RuoYi-Cloud-Plus。

**最值得吸收的一件事**：文档站的**目录结构**（把"环境部署 / 后台手册 / 前端手册 / 扩展 / 视频"分栏），以及"多版本分支让用户选"的交付思路（我们可以用 tag + 升级指南替代分支）。

---

### 3.2 RuoYi-Cloud-Plus（dromara，附注：RuoYi 生态的"加强版"）

**定位**：重写 RuoYi-Cloud 的工程化版本，补齐多租户、工作流、多数据源代码生成、容器化。

**事实**：Gitee 7.3K star / 4.5K fork / 3933 次提交，最新 6.1.0（约 1 个月前），分支 `6.X`；技术栈 Sa-Token + Dubbo3 + MyBatis-Plus + MQ + warm-flow + ES + Docker；README 明确对比表：多数据源代码生成、插件化扩展包、集群级服务监控。仓库内直接带 `.claude/agents`、`.codex/skills`（AI 编码规则）与"新增工具类前先检索复用"的规则文件。

**优点**：【推断】把 RuoYi 的"教学价值"和企业的"工程要求"折中得最好；AI 规则文件说明作者在 2026 年已把"AI 协作"当作工程资产。

**缺点**：【推断】模块数远超原版，学习曲线陡；Dubbo3 与 OpenFeign 双栈并存增加选型负担；Sa-Token 与 Spring Security 生态不同，迁移成本高。

**最值得吸收的一件事**：仓库内沉淀 **AI 协作规则**（`.claude/agents` / `codex skills` / 能力复用检索规则），成本极低。

---

### 3.3 JeecgBoot

**定位**：低代码 + AI 低代码平台，卖"效率"而不是"底座"。

**事实**：GitHub 48.8K star（官网口径 50K+），v3.9.6，Apache-2.0；官网强调"AI 生成 → 在线配置 → 代码生成 → 手工合并"、RBAC 精细到行/列/字段级数据权限、AI 应用平台（聊天/知识库/流程编排/MCP）；商业版在开源版之上加表单设计器、BPM 流程、门户、OA、核心模块源码与技术支持。

**优点**
- 【事实】能力密度极高：代码生成 + Online 表单 + 报表/大屏 + 工作流（商业版）+ AI 知识库，一套覆盖"表单驱动"的绝大多数场景。
- 【事实】官网/文档的叙事非常成熟（效率提升百分比、十年沉淀、AI Skills 一句话生成系统），转化率高。

**缺点与坑**
- 【事实】体量：独立测评记录为 3514 个文件、约 51 万行、57MB；同一测评在 3C/8G 环境下 `pnpm install` 39 秒失败（lockfile 与 registry 元数据不匹配），后端未跑通。
- 【事实】许可证虽为 Apache-2.0，但**附加条款限制"用于开发同类竞品"**，第三方测评据此建议做平台的团队避开；这对我们是"不能抄、也不该抄"的路线。
- 【推断】低代码运行时 + 生成代码 + 手工合并三态并存，长期维护成本高；升级时"生成物"与"手写物"冲突是常态。
- 【事实】英文支持弱，社区与文档以中文为主。

**最值得吸收的一件事**：**能力边界的表达方式**——开源版 / 商业版差异写得极清楚（哪块开源、哪块付费、付费买到什么）。如果我们不打算商业化，就把"永久全开源、无商业版"写成明确承诺（yudao 的做法），这本身就是信任资产。

---

### 3.4 Pig4Cloud（Pig）

**定位**：以 Spring Authorization Server 为安全基座的"企业级 RBAC 快速开发平台"，单体 + 微服务双形态。

**事实**（README 6.2.1）：Spring Boot 4.2.0 / Spring Cloud 2026.0.0 / SCA 2025.1.0.0 / JDK 17+ / SAS 7.2.0 / MyBatis-Plus 3.5.19 / Vue 3.5.45 + Element Plus 2.13.7；模块划分 `pig-register`（内置 Nacos，8848）/ `pig-gateway`（9999）/ `pig-auth`（3000）/ `pig-upms`（4000）/ `pig-common-*`（bom/core/data/datasource/log/oss/security/sentinel/swagger/feign/excel/xss）/ `pig-visual`（monitor/codegen/quartz）/ `pig-boot`（`-Pboot` 单体）。提供 Docker Compose 一键起 MySQL/Redis/Nacos/服务；开源版**移除了**多租户、数据权限、动态路由、流程、支付、公众号、报表、移动端；商业版 ￥3999 永久（单授权包）。

**优点**
- 【事实】安全叙事最硬：把 SAS OAuth2 的授权码/密码/刷新令牌讲成"生产级最佳实践"，文档站开篇即"安全至上"。
- 【事实】工程规范：`spring-javaformat`、模块化 `pig-common-*`、`-Pcloud/-Pboot` profile 切形态，是"可读的工程示范"。
- 【事实】Gitee 45.8K star / 13.4K fork / 2855 次提交 / 5 天内仍有提交，国内影响力第一梯队。

**缺点与坑**
- 【事实】开源版是"功能裁剪版"：多租户与数据权限被移入商业版，社区用户常踩"文档说的是商业版能力"。
- 【事实】商业版授权声明写明"非一次性买断、仅限授权单位与授权包范围"，采购需谨慎。
- 【推断】开源文档标注"不适配商业产品"，两条产品线文档分裂，用户容易走错路。

**最值得吸收的一件事**：**`docker compose up` 就能起整套栈** + `-Pcloud/-Pboot` 的形态切换方式（我们已有 `itxinfei-boot`，缺的是"一条命令起中间件 + 服务"）。

---

### 3.5 lamp-cloud

**定位**：专注 **SaaS 多租户** 的微服务中后台平台，"租户隔离方案"是它的护城河。

**事实**（README）：Java 17 / Spring Cloud Alibaba + Spring Cloud + Boot；已实现**大租户嵌套小租户、数据库隔离、字段隔离、无租户隔离**；自研 RBAC（基于租户应用的角色权限）、网关统一鉴权、数据权限、可视化前后端代码生成器、灰度发布、XSS/SQL 注入防护、分布式事务、分布式定时任务；项目集拆成 `lamp-util`（工具集）→ `lamp-cloud`（后端）→ `lamp-job`（调度），**编译有顺序要求**；前端 `lamp-web` 基于 vben；演示站按租户模式分 5 个（数据源模式 vben5/vben2、字段模式 vben5/vben2、非租户模式）；开源版 Apache-2.0（要求注明引用），另有赞助版（私有 GitLab 托管）。

**优点**
- 【事实】租户隔离的**模式多样性**国内第一：同一套代码可切数据库隔离 / 字段隔离 / 无租户，且有"按模式划分的演示站"——这是最有说服力的演示设计。
- 【事实】Gitee 5.7K star / 2.3K fork / 1180 次提交。

**缺点与坑**
- 【事实】最近一次提交约在 2 个月前，`java17/5.x` 为唯一推荐分支；【推断】维护节奏已明显放缓（对比 RuoYi/Pig 的周级提交）。
- 【事实】三个仓库的依赖链（util → cloud → job）让"只想要一个底座"的用户必须理解项目集拆分。
- 【推断】赞助版存在使开源版能力边界需要自行核对；文档在个人站点（tangyh.top），站点稳定性与检索体验弱于独立文档站。

**最值得吸收的一件事**：**按"部署形态/隔离模式"拆演示站**（而不是一个 demo 打天下），以及把"我们支持哪几种租户模式"做成对照表。

---

### 3.6 yudao-cloud（芋道）

**定位**：RuoYi-Vue-Pro 的 Cloud 版，全功能开源的后台 + 业务套件（商城/CRM/ERP/MES/IM/IoT）。

**事实**：GitHub 19.9K star / 5K fork / MIT；`ruoyi-vue-pro` 41K star；技术栈 Spring Cloud Alibaba + Gateway + Nacos + RocketMQ + MyBatis-Plus + Vue/Element + UniApp；能力含 RBAC 动态权限、数据权限、SaaS 多租户、Activiti+Flowable、三方登录、支付、短信、商城；**信创数据库适配清单**覆盖达梦、金仓、openGauss、OceanBase、TiDB、GaussDB、MogDB、Vastbase、PolarDB、神通；官方声明"现在、未来都不会有商业版本，所有代码全部开源"；文档站设有"国内顶级开源项目对比"栏目。2026 年公开了两个 CVE：CVE-2026-116016（通过 `data-permission-enable` 请求头绕过行级数据权限）、CVE-2026-7710（`mock-token` 参数导致认证缺陷）。

**优点**
- 【事实】文档工程化程度最高：每个模块有开发指南、有项目对比页、有信创适配表，检索体验接近商业产品文档。
- 【事实】MIT 协议"不用保留作者与 Copyright"，对企业闭源分发最友好——这是它与 Apache-2.0 阵营的实质差异。
- 【事实】业务模块齐全，适合"要在底座上直接长出业务"的团队。

**缺点与坑**
- 【事实】两个 CVE 都落在**权限/租户这类横向能力**上，说明这类"大而全"平台的横切面安全审计压力很大；给我们的直接教训是：租户与数据权限必须有回归测试。
- 【推断】代码体量巨大（商城/CRM/ERP/MES 并存），想只取"底座"需要自己裁剪；版本节奏高度依赖单一作者。
- 【推断】默认配置为了"能跑"放宽了安全项（`mock-token` 类后门是最典型的形态）。

**最值得吸收的一件事**：**"与同类项目对比"页 + 信创适配表** 这种"把选型信息前置"的文档写法，以及"全开源无商业版"的公开承诺。

---

### 3.7 vue-vben-admin

**定位**：Vue 3 管理端模板的事实标准，一套 monorepo 产出多套 UI 变体。

**事实**：32.6K star / MIT；v5 支持 Ant Design Vue / Element Plus / Naive UI / Shadcn 四种变体，pnpm workspace + changesets + Nitro mock 后端；v5 相对 v2 是**不兼容重写**，只支持现代浏览器（Safari 16.4+/Chrome 111+/Firefox 128+）；第三方测评（2026-06）指出：树内看不到测试、英文文档滞后于中文、换真后端只有"改 request.ts baseURL"级别的指引。本项目 `itxinfei-ui` 即 vben 5.7.0 fork（`package.json` version 5.7.0，仅保留 Element Plus）。

**优点**：动态路由 + 后端权限、主题/暗色、i18n、组件封装、mock 一体化，开箱即用的完成度最高；【事实】维护活跃（测评时当日仍有提交）。

**缺点**：四套 UI 变体导致 demo 页面重复，改一处要判断"我在哪个变体"；v2→v5 断代让老用户升级困难；无测试使改造核心行为时没有安全网。

**对 itxinfei 的直接启示**：我们已经做了正确取舍（只保留 Element Plus + 两个 app），**要把这个取舍写进 README**——"为什么只有一个 UI 变体"是加分项而不是缺失。同时 vben 的 mock 机制可以继续用于 demo，但不能替代真后端演示。

---

### 3.8 SoybeanAdmin

**定位**：清新风格 Vue 3 模板，主打文件路由与严格的工程规范。

**事实**：14.5K star / MIT；Naive UI + UnoCSS + Vite；Elegant Router 依据文件系统自动生成路由、类型与守卫；HTTP 层可选 axios/alova；官方提供"代码同步"指南。第三方测评指出：这是"克隆即改造"的模板而非可安装库，**同步上游修复需手工 rebase**；中文优先；后端契约完全自理；追新（Vite 8 等）存在依赖断裂窗口。

**优点**：文件路由显著降低大型后台的路由样板代码；主题配置可视化程度高（布局/标签页/侧栏/色板实时调节）。

**缺点**：生态与企业级组件（组织/权限/流程）远不如 Java 阵营配套；无后端契约参考，认证与路由拉取基本要重写。

**对 itxinfei 的启示**：前端"颜值与配置自由度"是 vben 之外的第二条差异化路线，但我们已绑定 Element Plus + vben，**不建议换基座**；可借鉴它的"配置抽屉即时预览"式体验。

---

### 3.9 JPower（本仓库上游，作为"前车之鉴"）

**事实**：本仓库 pom 描述为"基于上游 v3.0.7 的 fork"，提交记录写明"JPower 二次开发"；JPower 自我定位为"集各种工具于一体的微服务管理框架，底层由**政府商业项目**升级而成，Spring Boot 2.x + Spring Cloud 2020.x"，Apache-2.0。Gitee 上 JPower 的 star 量级为两位数。

**教训**：
- 【事实】上游长期停留在 Boot 2.x / Cloud 2020.x，与本仓库已升级到 Boot 4 形成"事实分叉"，未来无法平滑同步上游修复。
- 【推断】"由商业项目下放"的底座往往缺少**面向陌生人的文档**：原作者知道怎么跑，新人不知道。这正是 `docs/config` 被 gitignore 这类问题的根源——它在原作者环境里"本来就有"。
- 我们必须在 README/CHANGELOG 中保留与上游的关系说明与许可声明（Apache-2.0 的 NOTICE 义务），同时明确"本仓独立演进"。

---

## 4. 横向对比

### 4.1 评分矩阵

> 1~5 分，**主观评估**，用于排序而非结论；只评"对陌生开发者是否友好"，不评绝对技术优劣。

| 项目 | 上手成本（越高越易） | 文档与示例 | 权限/多租户 | 微服务治理 | 前端体验 | 社区活跃度 | 协议友好度 | AI 友好度 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| RuoYi-Cloud | 4.5 | 4.5 | 3.0 | 3.5 | 3.0 | 5.0 | 5.0（MIT） | 1.0 |
| RuoYi-Cloud-Plus | 3.0 | 3.5 | 4.5 | 4.5 | 4.0 | 4.0 | 4.5（Apache） | 4.5 |
| JeecgBoot | 2.5 | 4.0 | 4.5 | 4.0 | 3.5 | 5.0 | 3.5（附加限制） | 5.0 |
| Pig4Cloud | 4.0 | 4.0 | 3.0 | 4.5 | 3.5 | 5.0 | 4.5（Apache） | 2.0 |
| lamp-cloud | 2.5 | 3.0 | 5.0 | 4.0 | 4.0 | 2.5 | 4.0 | 2.0 |
| yudao-cloud | 3.0 | 4.5 | 5.0 | 4.5 | 3.5 | 5.0 | 5.0（MIT） | 3.5 |
| vue-vben-admin | 4.0 | 4.0 | — | — | 5.0 | 5.0 | 5.0（MIT） | 2.5 |
| SoybeanAdmin | 3.5 | 3.5 | — | — | 4.5 | 4.0 | 5.0（MIT） | 2.5 |
| **itxinfei-cloud** | **2.0** | **3.5** | **3.5** | **4.0** | **4.5** | **1.0** | **4.5** | **3.5** |

**读法**
- 我们唯一领先的是"前端体验（继承 vben）"和"AI 友好度（已有 Spring AI 模块，但缺规则文件）"。
- 最低的两项（上手成本 2.0、社区 1.0）都不是靠写代码解决的，前者靠"配置与编排交付"，后者靠时间与内容运营。
- 权限/多租户 3.5 的扣分点不在能力，而在**边界未文档化**（字段隔离 + 空租户不过滤）。

### 4.2 分项说明

**上手成本**
- 第一梯队：RuoYi（模块最少、文档带视频）、Pig（compose 一键）。
- 中游：Jeecg/lamp/yudao（能力多，但需要理解模块关系与版本选型）。
- 本仓库：后端文档质量其实高于平均（`DEPLOY.md` 有端口表、dataId 清单、三大坑），但**缺配置交付**直接导致首跑失败，属"文档写对了但东西没给"。

**文档与示例**
- RuoYi 胜在结构与视频；yudao 胜在"每模块一篇指南 + 项目对比 + 信创表"；Jeecg 胜在商业化叙事；Pig 胜在安全主题聚焦。
- 共同短板：几乎都没有"从 0 到第一个业务模块"的连续教程（RuoYi 的视频部分弥补）。这是我们可以低成本切进去的空位。

**权限与多租户**
- lamp（4 种隔离）> yudao（SaaS 全链路）> Jeecg（行/列级数据权限）> RuoYi-Cloud-Plus > itxinfei（字段隔离 + 数据权限）> Pig 开源版（无）≈ RuoYi-Cloud（无租户）。
- 【推断】"租户模式可选"是 SaaS 客户的第一诉求；"空租户不过滤"这类设计如果不在文档里显式声明，会被安全审计直接判红。

**微服务治理**
- 大家能力趋同（Nacos + Sentinel + Seata + 链路追踪）；差异在**是否给一键编排**与**是否有可观测集成**。
- 本仓库在治理组件上并不弱（SkyWalking + ELK + Spring Boot Admin + knife4j 聚合 + 灰度），弱在"没有演示给人看"。

**前端体验**
- vben 系（含本仓库、lamp-web）体验最好；Jeecg/RuoYi 的 Element 系偏传统；Soybean 颜值最高但企业组件少。
- 【事实】本仓库已收敛为单一 UI 变体（Element Plus），维护成本低于 vben 官方四变体，这对"脚手架用户"是优势。

**社区活跃度**
- 【事实】RuoYi-Cloud v3.6.9（2026-12-12）、Pig v6.2.1（5 天前）、yudao（push 于 2026-12-13）、RuoYi-Cloud-Plus 6.1.0（约 1 个月前）、JeecgBoot v3.9.6、lamp-cloud（约 2 个月前）。
- 【事实】本仓库 68 次提交 / 1 star / 0 fork。这个差距不会因为功能补齐而缩小，只能靠**内容与可复现性**逐步积累。

**协议与商业化**
| 项目 | 协议 | 商业化方式 | 对我们的含义 |
| --- | --- | --- | --- |
| RuoYi-Cloud | MIT | 捐赠、无商业版 | 最宽松，用户迁移无心理负担 |
| RuoYi-Cloud-Plus | Apache-2.0 | 捐赠/生态 | Apache 需保留 NOTICE |
| JeecgBoot | Apache-2.0 + 附加条款 | 商业版（表单/BPM/OA/源码/支持） | 附加限制是"平台型团队"的硬伤 |
| Pig | Apache-2.0 | 商业版 ￥3999/授权包，非买断 | 定价锚点可参考 |
| lamp-cloud | Apache-2.0（要求注明引用） | 赞助版 | 开源/赞助能力边界需核对 |
| yudao | MIT | 明确无商业版 | 信任叙事最强 |
| vben / Soybean | MIT | 赞助 | — |
| **itxinfei** | **Apache-2.0**（后端）+ MIT（前端 fork） | 暂无 | 需在 README 明确"是否会有商业版"，模糊是信任成本 |

---

## 5. 定位建议：与其更全，不如更确定

### 5.1 三句话定位（建议写进 README 首屏）

1. **能跑**：一条命令起中间件与服务，克隆到登录不超过一屏文档。
2. **能升**：Spring Boot 4 / JDK 25 的升级路径有清单、有回归、有 tag。
3. **能挂**：一个网关鉴权底座挂多个业务系统，单体与微服务同一份业务代码。

### 5.2 不打的仗

- 不打"功能数量"（对 Jeecg/yudao 必输）。
- 不打"低代码/表单设计器"（体量与定位冲突，且许可证风险）。
- 不打"多版本分支并行"（RuoYi 靠团队与十年积累撑三条分支，我们只有一条 master）。
- 不打"多 UI 变体"（vben 已证明 demo 重复维护的代价）。

### 5.3 SWOT 速览

| | 内容 |
| --- | --- |
| S 优势 | 技术栈最新且已跑通（Boot 4 / JDK 25 / Spring AI 2.1）；网关统一鉴权 + 多业务系统挂载的设计目标清晰；同时具备数据权限与多租户；后端文档（DEPLOY/DESIGN/CONTRIBUTING）质量高于同规模项目；前端继承 vben 5.7 |
| W 劣势 | 无代码生成器/定时任务/工作流；0 测试、0 后端 CI；配置不随仓库交付；社区近乎为零；与上游 JPower 已分叉 |
| O 机会 | 竞品普遍停在 JDK 17/21，"Boot 4 + JDK 25 迁移指南"是空白；AI 协作规则（AGENTS.md/skills）几乎无人做；Pig 开源版砍掉多租户、RuoYi 无多租户，我们的组合正好卡位；真后端演示稀缺度不高但"单体形态演示"成本最低 |
| T 威胁 | RuoYi-Cloud master 已上 Boot 4，"最新栈"叙事被稀释；yudao MIT + 文档工程化形成降维打击；用户对"fork 项目"的信任门槛高（需明确上游关系与许可） |

---

## 6. 可吸收清单（按优先级 / 成本 / 收益）

> **成本**：S（改文档/配置，无需动架构）、M（新增模块或脚本，需回归）、L（跨模块能力建设）
> **收益**：高 / 中 / 低　｜　⭐ = 低成本高收益
> 排序原则：先修"跑不起来"，再修"看不见价值"，最后补"业务能力"。

### P0　让陌生人 30 分钟内跑通（全部 ⭐，成本 S，收益高）

| # | 事项 | 具体做法 | 落点 | 为什么 |
| --- | --- | --- | --- | --- |
| 1 | ⭐ 中间件一键编排 | 新增 `script/dev/docker-compose.yml`：MySQL 8.4（自动执行 `sql/mysql_create_core.sql`）+ Redis 8（db 10）+ Nacos 3.x；提供 `make dev-up` / `scripts/dev-up.sh` | `script/dev/`（新建） | Pig 靠 `docker compose up` 拿到 45.8K star 的第一印象；我们当前连 MySQL 都要手工装 |
| 2 | ⭐ Nacos 配置模板入库 | 把 `docs/config/` 里 8 个 dataId 的**脱敏模板**提交为 `script/nacos/`（IP 改 `127.0.0.1`、口令改占位符），并在 DEPLOY.md 指向它；同时保留"真实配置不入库"的纪律 | `script/nacos/`（新建）+ [DEPLOY.md](file:///workspace/itxinfei-cloud-lvv63v25/DEPLOY.md) | 网关路由全在 Nacos，缺配置 = 网关 404 = 首跑失败；这是当前最硬的短板 |
| 3 | ⭐ 后端 CI | GitHub Actions + Gitee Go 各一条：`mvn -DskipTests clean package` + enforcer 校验 + JDK 25 矩阵；README 挂 badge | `.github/workflows/ci.yml` | 仓库指引已要求"改 core 模块全仓回归"，但流水线只有 Pages 部署；CI 是开源可信度的最低门槛 |
| 4 | ⭐ 启动自检脚本 | `scripts/doctor.sh`：校验 JDK/Maven/Node/pnpm 版本；探测 3306/6379/8848/9000-9004；校验 `VITE_APP_CLIENT_SECRET` 与 `tb_core_client` 是否一致；校验 Nacos dataId 是否存在 | `scripts/doctor.sh`（新建） | README 已列"三件容易踩的事"，把它自动化就是差异化体验 |
| 5 | ⭐ 升级指南独立成篇 | 把根 pom 里的注释沉淀为 `UPGRADE.md`：Jackson 2 锁定原因、log4j 覆盖 SCA BOM 的"先声明先赢"、Seata 2.6 与服务端对齐、Boot 4 移除 Undertow、JDK 25 要求 | `UPGRADE.md`（新建） | 竞品都停在 JDK 17/21，没有 Boot 4 迁移手册；这是我们唯一"内容领先"的领域，且材料已存在 |
| 6 | ⭐ AI 协作规则包 | `AGENTS.md` + `.trae/rules`（或 `.claude/agents`）：配置根键必须是 `itxinfei`、Controller 不写业务、改 core 必须全仓回归、端口与 dataId 真源、提交规范 | 仓库根（新建） | RuoYi-Cloud-Plus 已做；我们已有 Spring AI 模块，却没有任何 AI 规则，叙事与实现脱节 |
| 7 | ⭐ 前端文档与命令统一 | 根 README 写 `pnpm dev:admin`、`itxinfei-ui/README.md` 写 `npm run dev`，二者统一；补"登录 → 菜单 → 第一个列表页"的路径说明 | [README.md](file:///workspace/itxinfei-cloud-lvv63v25/README.md)、[itxinfei-ui/README.md](file:///workspace/itxinfei-cloud-lvv63v25/itxinfei-ui/README.md) | 两个入口两套命令，是"没人从头跑过"的典型信号；`itxinfei-ui/docs` 目前只有一张图 |
| 8 | ⭐ 同类项目对比页 | 在站点加一页"与 RuoYi / Pig / Jeecg / yudao / lamp 的差异"，只写事实与适用场景，不写"最强" | `docs/`（站点产物另建源文件） | yudao 用这一页承接了大量选型流量；诚实对比比自夸有效 |

### P1　补齐"入场券"能力（成本 M，收益高）

| # | 事项 | 具体做法 | 成本 | 收益 | 理由 |
| --- | --- | --- | --- | --- | --- |
| 9 | 代码生成器 MVP | 读表元数据 → 生成 Entity/Mapper/Service/Controller/VO/DTO + 菜单 SQL + 前端列表/表单；**与现有租户列、数据权限、字典回显打通** | M-L | 高 | 五个竞品全有，这是"有没有"而不是"好不好"的问题；打通租户/数据权限是我们能超过 RuoYi 生成器的地方 |
| 10 | 最小冒烟测试集 | 10~20 个用例：登录/刷新令牌、网关白名单、**跨租户取数应查不到**、数据权限过滤、字典回显、401/403 分支 | M | 高 | 当前 0 测试；yudao 的 CVE 恰好打在数据权限与 mock 认证上，我们这两块代码同构，风险相同 |
| 11 | 定时任务 | Quartz（与 Pig/RuoYi 对齐）或引入 SnailJob；单体内嵌、微服务独立部署两种形态都要能跑 | M | 高 | 运维刚需，竞品标配；缺它会在选型表里直接出局 |
| 12 | 真后端在线演示 | 用 `itxinfei-boot` 单体（9999）+ 只读账号 + 定时重置；保留前端 mock 作为离线演示 | M | 高 | 当前 demo 是 mock，用户点"用户管理"看到的是假数据；单体形态做演示的成本远低于拉起 4 个微服务 |
| 13 | 多租户边界文档 + 增强预案 | 先文档写清"字段隔离 + 空租户不过滤 + 排除表"的语义与风险；再评估加"数据源隔离"开关 | S→M | 中高 | lamp 证明"模式可选"是 SaaS 硬需求；但若无 SaaS 用户，先文档后实现更稳 |
| 14 | 前端"第一个业务页"示例 | 在 `web-custom` 放一个完整的业务模块示例（列表/表单/详情/权限点/字典），并写成教程 | M | 中高 | 竞品普遍缺"从 0 到 1"的连续教程，这是空位 |

### P2　有则更好（成本 L，收益中）

| # | 事项 | 说明 |
| --- | --- | --- |
| 15 | 工作流（warm-flow / Flowable） | Jeecg 商业版、yudao、lamp 都有；若目标客户是政企审批场景则需要，否则可后置 |
| 16 | 信创数据库适配 | yudao 已列 11 种；To G 项目招标常为硬指标，成本高、需真机验证 |
| 17 | 多 UI 变体（Ant Design Vue） | 建议**不做**：demo 重复维护，vben 已示警 |
| 18 | 移动端 / 小程序 | 与"微服务底座"定位弱相关，交由业务方自行选型 |

### 6.1 成本收益四象限速览

```
收益高 │ ①一键编排 ②配置模板 ③CI ④自检脚本        │ ⑨代码生成器 ⑩冒烟测试
       │ ⑤升级指南 ⑥AI 规则 ⑦前端文档 ⑧对比页      │ ⑪定时任务 ⑫真后端演示
       ├───────────────────────────────────────────┼──────────────────────────
收益中 │ ⑬租户边界文档 ⑭业务页示例                  │ ⑮工作流 ⑯信创适配
       └───────────────────────────────────────────┴──────────────────────────
            成本 S（低）                                  成本 M/L（高）
```

**唯一需要立刻决策的是 ⑨（代码生成器）**：它是所有 Java 底座的入场券，但也是本清单里最贵的一项。建议做成"最小闭环 + 明确不做什么（不做模板市场、不做可视化拖拽）"。

---

## 7. 明确不做的事

| 不做 | 理由 |
| --- | --- |
| 低代码 / Online 表单 / 报表大屏 | 与"轻底座"定位冲突；Jeecg 用 51 万行换来，且许可证限制同类平台 |
| 多版本分支并行（Boot 2/3/4） | 需要团队与十年积累；我们用 tag + `UPGRADE.md` 替代 |
| 四套 UI 变体 | demo 重复维护，vben 自身是反面教材 |
| 商城 / CRM / ERP / MES 业务模块 | yudao 已占位，跟随只会变成"更小的 yudao" |
| 把真实配置（内网 IP、口令）入库 | `docs/config` 的 gitignore 纪律是对的，问题在"没有给模板"而不是"不该排除" |

---

## 8. 建议节奏（按版本主题，不排工期）

| 版本主题 | 内容 | 出口标准 |
| --- | --- | --- |
| **v3.1「能一键跑」** | P0 第 1~4、7 项 | 全新机器上：`git clone` → `docker compose up` → 导入 SQL/配置 → 单体 9999 登录成功；微服务形态网关 9000 可达；`doctor.sh` 全绿 |
| **v3.2「可信 + AI 友好」** | P0 第 5、6、8 项 + P1 第 10 项（冒烟测试） | CI 绿、badge 可见；跨租户/数据权限用例覆盖；`UPGRADE.md` 可独立指导 Boot 3→4；仓库根有 AGENTS 规则 |
| **v3.3「能长业务」** | P1 第 9、14 项 | 任选一张表，5 步内生成可运行的前后端 CRUD，且带租户过滤与数据权限 |
| **v3.4「能演示 / 能运维」** | P1 第 11、12 项 + 第 13 项文档 | 真后端演示站可登录；定时任务在单体与微服务两形态均可用；租户能力边界成文 |

---

## 9. 事实核查与不确定性声明

1. **star 数**为 2026-12-15 页面抓取，随时间变动；Gitee 与 GitHub 分平台计数不可相加。RuoYi-Cloud 的 20.6K 为 Gitee，yudao 的 19.9K 为 GitHub，Jeecg 的 48.8K 为 GitHub（官网口径 50K+）。
2. **技术栈版本**取自各项目 README/文档徽章；RuoYi-Cloud "master 为 Boot 4.x" 来自官方文档站的分支说明，未逐条核对 pom。
3. **"缺点"部分**分为两类：带【事实】的来自文档/仓库/独立测评；带【推断】的为本文判断，未经部署验证。**本报告没有实际运行任何竞品**，因此不对性能、稳定性、安全强度下结论。
4. **CVE 引用**仅说明"横切能力需要测试"这一论点，不代表相关项目当前版本仍存在该问题。
5. **本仓库数据**（784 Java 文件、31 个 Controller、0 测试、29 表、1 star/68 提交、`docs/config` 缺失）均来自本地仓库与页面抓取的直接观察。
6. 本报告**未修改任何代码**，仅新增本文件。

---

*报告结束。如需把第 6 节拆成可执行的 issue 列表，可按 P0 的 8 项逐一开单，每项都已有明确的落点文件。*
