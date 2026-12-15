# 升级指南：Spring Boot 3 → Spring Boot 4 / JDK 25

本仓库当前基线（`master`）：

| 组件 | 版本 | 位置 |
| --- | --- | --- |
| JDK | 25 | 根 `pom.xml` 的 `java.version`，enforcer 强制 `[25,)` |
| Spring Boot | 4.0.10 | 根 `pom.xml` 的 `<parent>` |
| Spring Cloud | 2025.1.5 | `spring-cloud.version` |
| Spring Cloud Alibaba | 2025.1.0.0 | `spring-alibaba.version` |
| Maven | 3.9.x | enforcer 强制 `[3.9,)` |

> 本文只讲**从 Boot 3 升到当前基线**要注意什么，以及哪些依赖版本是刻意锁定的。版本升级不在本文范围内；当前基线保持不变，升级需要单独评估。

## 1. 升级前先确认工具链

```bash
java -version      # 必须是 25
mvn -v             # 必须是 3.9.x
```

根 `pom.xml` 用 `maven-enforcer-plugin` 做门禁，版本不满足会直接失败：

```xml
<requireMavenVersion><version>[3.9,)</version></requireMavenVersion>
<requireJavaVersion><version>[25,)</version></requireJavaVersion>
```

JDK 25 下还有两个编译相关设置不能删：

- `<proc>full</proc>`：JDK 23 起默认关闭注解处理，删掉后 Lombok、MyBatis-Flex Processor、`@AutoService` 全部失效，表现为"实体没有 getter/setter""DeployService 找不到实现"。
- `<compilerArgs><arg>-parameters</arg></compilerArgs>`：保留方法参数名，Spring MVC 参数绑定、MyBatis 映射依赖它。

## 2. 依赖版本锁定：刻意处理，不要随手改

根 `pom.xml` 的 `dependencyManagement` 里有三处是为了压住 BOM 冲突，**不是遗留垃圾**。删除或调换顺序会改变运行时实际版本。

| 锁定项 | 版本 | 为什么必须锁 |
| --- | --- | --- |
| `com.fasterxml.jackson:jackson-bom` | `2.21.8` | Boot 4 起只管理 Jackson 3（`tools.jackson`），而本项目的序列化层、JWT、网关过滤器仍绑定 Jackson 2。显式 import 覆盖 Boot 4 自带的管理，否则 Jackson 2 会掉到无管理版本或被 3.x 顶掉 |
| `log4j-core` / `log4j-slf4j2-impl` | `${log4j2.version}`（继承 Boot 4.0.10，当前 2.25.5） | Spring Cloud 2025.1.5 的 BOM 会把 log4j 压回 2.25.1，缺少 Boot 4.0.10 自带的安全修复。锁定声明放在 SCA BOM import **之前**，按"先声明先赢"生效 |
| `seata-spring-boot-starter` / `seata-all` | `2.6.0` | Spring Cloud Alibaba BOM 默认 2.5.0，与服务端 `apache/seata-server:2.6.0` 不一致。声明同样放在 SAA import 之前 |

改动这三处之前，先跑：

```bash
mvn -q help:effective-pom -Doutput=target/effective-pom.xml
mvn -q dependency:tree -Dincludes=com.fasterxml.jackson.core:jackson-databind
mvn -q dependency:tree -Dincludes=org.apache.logging.log4j:log4j-core
mvn -q dependency:tree -Dincludes=org.apache.seata:seata-all
```

对比升级前后的实际版本，确认没有回退再提交。

其余常用版本也集中在 `<properties>`：`springdoc 3.2.1`、`swagger-core 3.0.0`、`knife4j 4.5.0`、`spring-boot-admin 4.0.4`、`mybatis-flex 1.11.8`、`redisson 4.8.0`、`hutool 5.8.48`。升级单个组件时只改属性值，不要在子模块里另写版本。

## 3. Boot 3 → Boot 4 的代码迁移清单

按模块排查，改动前先全仓编译一次建立基线：

```bash
mvn -DskipTests clean package
```

- [ ] **javax → jakarta**：`javax.servlet`、`javax.validation`、`javax.annotation` 全部改 `jakarta.*`。仓库已迁完，新增代码不要引回 `javax`。
- [ ] **Undertow 移除**：Boot 4 不再支持 Undertow，统一用 Tomcat。`itxinfei-boot/src/main/resources/application.yml` 里的 `server.undertow.*` 是历史遗留，改它不生效，不要据此排障。
- [ ] **Jackson 3 默认**：Boot 4 自动配置偏向 `tools.jackson`。项目通过锁 Jackson 2 BOM 继续使用 `com.fasterxml.jackson.*`，新增序列化代码沿用现有 `ObjectMapper` 注入方式，不要混用两套 API。
- [ ] **Spring Security / OAuth2**：Boot 4 只保留新版配置模型。本项目鉴权走自定义 JWT + 网关过滤器，不依赖旧 `WebSecurityConfigurerAdapter`。
- [ ] **Spring Cloud Gateway**：保持 `RouteDefinition` + Nacos JSON 的动态路由方式，升级后确认 `itxinfei-gateway-dev.json` 仍能解析（`PredicateDefinition.args` 的 `_genkey_0` 结构不能变）。
- [ ] **springdoc / swagger**：Boot 4 需要 springdoc 3.x，项目锁 `3.2.1` + swagger-core `3.0.0`。降到 2.x 会出现 `/v3/api-docs` 404 或启动期 `NoClassDefFoundError`。
- [ ] **Spring Boot Admin**：`4.0.4` 才有 Boot 4 适配，`itxinfei-admin` 的发现配置依赖 Nacos，升级后确认监控页能列出实例。
- [ ] **MyBatis-Flex / Druid**：`mybatis-flex 1.11.8`，注意 JDK 25 下注解处理器必须随 `<proc>full</proc>` 一起生效；Druid 使用 `druid-spring-boot-4-starter`（见 `itxinfei-core-dbs/pom.xml`），不要改回 Boot 3 的坐标。
- [ ] **Seata**：客户端 `2.6.0` 必须与服务端镜像 `apache/seata-server:2.6.0` 对齐；只升一端会出现事务分组注册失败。
- [ ] **Nacos**：Boot 4 使用 `spring.config.import: optional:nacos:...`，仓库已改为该写法；不要再使用 `bootstrap.yml` + `spring-cloud-starter-bootstrap`。
- [ ] **测试**：仓库目前无单测，CI 用 `-DskipTests`。补测试时优先覆盖 `itxinfei-core` 的公共工具与网关过滤器，再逐步下沉到业务模块。

## 4. 升级操作顺序

1. 新建分支，先只改根 `pom.xml` 的 Boot 版本，保持 Cloud / Alibaba / Jackson / log4j / Seata 锁定不动。
2. `mvn -DskipTests clean package`，把编译错误按"core → common → api → upms/ops → gateway/auth/boot"顺序修完。
3. 用第 2 节的 `dependency:tree` 三条命令核对锁定版本没有漂移。
4. 本地起单体 `itxinfei-boot`（9999）验证登录、字典、权限；再起微服务形态验证网关路由与 Nacos 配置。
5. 更新本文与 README 的版本表，提交信息用 `chore(deps): 升级 Spring Boot 到 x.y.z`。

## 5. 回滚

- 代码回滚：`git revert` 升级提交，不要强推 `master`。
- 依赖回滚：恢复根 `pom.xml` 与被改动的子模块 pom，删除本地 `~/.m2/repository` 中对应 SNAPSHOT/milestone 缓存后再构建。
- 数据库：升级过程不应包含 DDL；如确实改了表结构，先备份再执行，回滚用备份恢复。

## 6. 相关文档

- 端口、启动顺序、常见坑：[DEPLOY.md](DEPLOY.md)
- Nacos 脱敏模板：[config-templates/nacos/README.md](config-templates/nacos/README.md)
- 协作与代码规范：[AGENTS.md](AGENTS.md)、[CONTRIBUTING.md](CONTRIBUTING.md)
