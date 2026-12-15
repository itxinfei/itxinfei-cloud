# AGENTS.md — 项目级 AI 协作规则

本文件面向在本仓库工作的 AI 助手（以及新加入的开发者），说明**必须遵守的边界**与**可复制的命令**。与 `CONTRIBUTING.md` 冲突时，以本文件为准并同步修正 `CONTRIBUTING.md`。

## 1. 项目定位

- `itxinfei-cloud` 是可运行的微服务开发底座（Spring Boot 4.0.10 / Spring Cloud 2025.1.5 / JDK 25），不是具体行业业务系统。
- 主分支 `master`；Gitee 为主干，GitHub 为镜像。
- 前端在 `itxinfei-ui/`，是 pnpm + Turbo 的独立 monorepo。
- **版本基线不要擅自升级**：Boot 4.0.10、Spring Cloud 2025.1.5、JDK 25 是当前统一口径，升级需要单独评审并更新 `UPGRADE.md`。

## 2. 环境与构建命令

| 工具 | 要求 | 说明 |
| --- | --- | --- |
| JDK | 25 | `maven-enforcer-plugin` 强制 `[25,)` |
| Maven | 3.9.x | 强制 `[3.9,)` |
| Node | ≥ 24.16.0 | 见根 `.nvmrc` 与 `itxinfei-ui/package.json` 的 `engines` |
| pnpm | 11.x | `packageManager: pnpm@11.16.0`，`preinstall` 会拦截 npm/yarn |

```bash
# 后端全量构建（提交前必跑）
mvn -DskipTests clean package

# 只构建某个服务及其依赖
mvn -pl itxinfei-gateway -am -DskipTests package

# 启动前自检：工具链版本、端口占用、MySQL/Redis/Nacos 连通性
bash scripts/doctor.sh

# 中间件（MySQL 8.4 + Redis 8 + Nacos 3.x）
docker compose -f script/app/docker-compose.yml up -d mysql redis nacos

# 前端（在 itxinfei-ui 目录执行，命令入口统一在根 package.json）
cd itxinfei-ui
pnpm install
pnpm dev:admin       # 管理端开发，5777
pnpm build:admin     # 产物 apps/web-admin/dist
pnpm dev:custom      # 定制端
pnpm check           # 类型 / 依赖 / 循环引用检查
```

构建产物、`target/`、`node_modules/`、日志不要提交。

## 3. 代码规范

- **Controller 不写业务逻辑**：只做参数接收、调用 Service、返回结果；校验放 DTO 注解与 Service。
- **入参用 DTO、出参用 VO**：不要裸返回实体（Entity/DO），不要把 `Map` 当接口契约。
- 新增类放入对应模块既有包结构：`com.itxinfei.<模块>.<分层>`，分层沿用 `controller / service / dto / vo / entity`。
- 公共能力放 `itxinfei-core`，业务服务只写自己的编排逻辑；不要复制粘贴一份工具类到各模块。
- 配置根键必须是 `itxinfei`，Java 侧对应 `@ConfigurationProperties(prefix = "itxinfei")`；写成 `xinfei` 整段不生效。
- 注释只解释"为什么"，不复述代码；中文注释与现有风格保持一致。
- 不引入与当前任务无关的重构、格式化、依赖升级或重命名。一个提交只做一件事。

## 4. 目录边界

| 目录 | 边界 |
| --- | --- |
| `itxinfei-core/`（含 `itxinfei-common`、`itxinfei-api`） | 全仓共享底座，**改动需全仓回归** `mvn -DskipTests clean package`；不要随意改公共 starter、常量枚举、Feign 契约 |
| `itxinfei-gateway/auth/upms/ops/boot` | 可部署服务层；端口与路由以各模块 `application.yml` 与 Nacos 配置为准 |
| `itxinfei-ui/` | 前端 monorepo；脚本统一从 `itxinfei-ui/package.json` 进入，不要在文档里写 `cd apps/web-admin && npm run dev` |
| `docs/` | **站点构建产物目录**（官网、演示站），不要放部署文档、配置或临时文件 |
| `docs/config/` | 含内网 IP 与明文口令，已被 `.gitignore` 排除；克隆后按 `config-templates/nacos/` 自建 |
| `config-templates/nacos/` | 脱敏模板，可入库；只放占位符，不放真实地址与口令 |
| `sql/` | `mysql_create_core.sql` 是初始化真源，改表结构需同步数据与文档 |
| `script/` | 容器编排与运维脚本；`.gitignore` 对 `script/**` 有白名单，新增脚本可正常入库 |

## 5. 分支与提交

- 主分支固定 `master`，**不要使用 `main`**；功能分支用 `feat/xxx`、`fix/xxx`。
- 提交信息遵循 Conventional Commits：`type(scope): 中文简述`。
  - 允许的 `type`：`feat` / `fix` / `refactor` / `docs` / `test` / `chore` / `perf` / `build` / `ci`
  - 示例：`fix(gateway): 修复路由前缀剥离后鉴权路径不匹配`
- 不提交 `.env`、密钥、口令、证书、私钥、`target/`、`node_modules/`、日志。
- 不 force push `master`，不改写已推送的历史。

## 6. AI 助手工作约束

1. **先读后改**：修改前读相关 `pom.xml`、`application.yml`、`DEPLOY.md`，不要凭印象写端口或 dataId。
2. **不做未授权的版本升级**：Jackson 2、log4j、Seata 的版本锁定是刻意处理（原因见 `UPGRADE.md`），不要删改或调换声明顺序。
3. **不破坏配置真源**：端口、路由、dataId 以 `itxinfei-*/src/main/resources/application.yml` 与 `config-templates/nacos/` 为准。
4. **交付要可验证**：改脚本用 `bash -n` 校验；改 compose 用 `docker compose config` 校验；改工作流至少做 YAML 语法校验。
5. **安全默认值不等于生产值**：演示口令、OAuth 客户端密钥、Nacos token 上线前必须替换，文档里要显式提醒。
6. **不要自动提交或推送**，除非用户明确要求；完成后说明改动文件、影响模块与端口、验证方式。

## 7. 相关文档

- 部署、端口、启动顺序、常见坑：[DEPLOY.md](DEPLOY.md)
- 升级与依赖锁定说明：[UPGRADE.md](UPGRADE.md)
- Nacos 模板与导入：[config-templates/nacos/README.md](config-templates/nacos/README.md)
- 贡献流程：[CONTRIBUTING.md](CONTRIBUTING.md)
