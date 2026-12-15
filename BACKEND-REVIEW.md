# itxinfei-cloud 后端审查与优化报告

- 仓库：itxinfei-cloud（master，本地工作区 `/workspace/itxinfei-cloud-q1skxj6t`）
- 范围：itxinfei-core（common/api/auth/dbs/redis/…）、itxinfei-gateway、itxinfei-auth、itxinfei-upms（system/user/resource）、itxinfei-ops（admin/doc/log）、itxinfei-boot
- 技术栈：Spring Boot 4.0.10 / Spring Cloud 2025.1.5 / JDK 25 / MyBatis-Flex / Seata / Feign / Nacos
- 验证环境：Temurin JDK 25.0.5.1 + Maven 3.9.9（阿里云镜像），`mvn clean package`（含单元测试）
- 说明：用户提供的 192.168.20.88:3306 / 8848 / 22 在当前云端环境均不可达（内网地址），无法做运行时验证；Nacos 配置（`docs/config/nacos`）按仓库约定被 gitignore，不在仓库内，因此配置类问题只能校验本地 `application.yml` 与代码中的 key 定义。

---

## 一、审查发现（按严重级）

### 阻断（0 项）

本次未发现导致编译失败、启动失败或数据必然损坏的阻断级缺陷；基线 `mvn clean package` 可通过。

### 高

| # | 问题 | 位置 |
|---|---|---|
| H1 | **JWT 签名密钥硬编码在源码常量中**，且全环境共用一把：拿到源码的人可为任意 `id/roleIds/tenantCode` 伪造合法令牌，绕过网关鉴权；也无法按环境轮换 | [TokenConstant.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-util/src/main/java/com/itxinfei/core/util/constants/TokenConstant.java#L36-L37) |
| H2 | **内部 Feign 端点没有任何调用方校验**：`/feign/core/user/updatePasswordById`、`/validatePassword`、`/saveUser` 等一旦被网关路由或被直连服务端口访问，等于开放"任意改密/建号" | [UserClientController.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/controller/api/UserClientController.java#L96-L117)；同类的 [LogClientController.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-ops/itxinfei-log/src/main/java/com/itxinfei/log/controller/api/LogClientController.java#L34-L49) |
| H3 | **网关 CORS 反射任意 Origin 且 `Allow-Credentials: true`**：任意站点可携带用户 Cookie 跨域调用后端（配合 `itxinfei.auth.cookie=true` 时可直接读取数据） | [CorsConfig.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-gateway/src/main/java/com/itxinfei/gateway/gateway/config/CorsConfig.java#L47-L52) |
| H4 | **Druid 监控页 `/druid/**` 在鉴权白名单中，且代码侧未提供默认账号密码**：匿名可看数据源、SQL、Session，可重置统计；属于典型信息泄露面（Nacos 里是否配置了 `itxinfei.druid.login-username` 无法从仓库验证） | [AuthDefExculdesUrl.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/properties/AuthDefExculdesUrl.java#L24)、[DruidConfig.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/config/DruidConfig.java#L28-L55) |
| H5 | **登录与验证码接口无频控/锁定**：`/auth/login` 无失败计数，`/auth/captcha/{phone}`、`/auth/sendEmailCode/{email}` 无发送频率限制（短信轰炸、邮件轰炸、口令爆破） | [AuthController.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-auth/src/main/java/com/itxinfei/auth/controller/AuthController.java#L90-L191) |
| H6 | **角色授予无提权校验**：`/core/user/addRole` 直接把 `roleIds` 落库，拥有 `SYSTEM_USER_UPDATEROLE` 的账号可把 `ROOT_ID` 授给自己或他人，实现自我提权 | [RoleUserController.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/controller/RoleUserController.java#L47-L55)、[CoreUserServiceImpl.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/service/impl/CoreUserServiceImpl.java#L314-L353) |
| H7 | **分层规范偏离：约 20 个写接口直接用实体当 `@RequestBody`**（`CoreUser`/`CoreRole`/`CoreOrg`/`CoreTenant`/`CoreFunction`/`CoreDict`/`ResourceOss`…），缺 DTO 白名单，存在字段越权写入（`tenantCode`、`ancestorId`、`licenseKey`、`accountNumber`、`isSysRole`），目前仅靠个别 Service 手工 `setXxx(null)` 兜底，容易漏 | 例：[RoleController.java#L69](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/controller/role/RoleController.java#L69)、[UserController.java#L103](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/controller/UserController.java#L103)、[TenantController.java#L92](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/controller/tenant/TenantController.java#L92) |
| H8 | **actuator 全量暴露且单体形态没有 Spring Security**：`include: "*"` 下 `env`/`heapdump`/`configprops`/`threaddump` 匿名可读，会直接泄露数据库口令、Nacos 口令；`shutdown` 原本还是 `unrestricted`（本次已关闭） | [application.yml（boot）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-boot/src/main/resources/application.yml#L82-L93) |
| H9 | **演示默认口令/密钥入库**：数据库 `123456`、Redis `123456`、Nacos `nacos/nacos`（7 个模块）、knife4j basic `itxinfei/itxinfei`（当前 `enable: false` 但口令仍在仓库）、SBA `admin/admin`。与「仓库指引」要求的"上线必须逐项替换"一致，但仓库缺少强制提示与启动校验 | [application.yml（boot）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-boot/src/main/resources/application.yml#L35-L41)、[auth/application.yml](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-auth/src/main/resources/application.yml#L12-L15) |

### 中

| # | 问题 | 位置 |
|---|---|---|
| M1 | `itxinfei.test.is-login: false` 作为默认值随仓库发布，配合 `AuthFilter` 的 TEST 分支：只要把 `itxinfei.env` 设成 `test`，**单体形态全站免鉴权** | [application.yml#L156-L158](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-boot/src/main/resources/application.yml#L156-L158)、[AuthFilter.java#L79](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-boot/src/main/java/com/itxinfei/boot/config/AuthFilter.java#L79) |
| M2 | **事务靠方法名前缀织入**（`add*/save*/del*/update*/exec*/set*/insert*/import*`），`remove*` 与自定义命名的多表写操作不在覆盖范围（如 `removeByIds`、`removeTenantAll`），失败会半成功 | [TransactionConfig.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-boot/src/main/java/com/itxinfei/core/boot/config/TransactionConfig.java#L47-L62) |
| M3 | 鉴权上下文依赖三个可伪造请求头（`itxinfei-auth-pass`、`data-scope`、菜单头）：网关会覆盖写，但**下游服务没有二次校验**，服务端口直连即可伪造身份/数据范围 | [AuthFilter.java（gateway）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-gateway/src/main/java/com/itxinfei/gateway/filter/AuthFilter.java#L166-L173)、[LoginUserContext.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/utils/LoginUserContext.java#L84-L111) |
| M4 | 通用查询把**请求参数 key 当列名**拼进 SQL（`eq/in/like` 的列名部分仅加反引号过滤），属于 SQL 注入面 | [SqlWrapper.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/support/SqlWrapper.java#L38-L50) |
| M5 | 数据权限「自定义范围」把后台配置的 `scope_value` 直接作为 SQL 片段拼入（`formatMap`），配置权限即可注入任意 SQL | [DataScopeHandler.java#L118](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/datascope/handler/DataScopeHandler.java#L118) |
| M6 | 口令摘要强度与健壮性：BCrypt cost=5 过低（本次已提升到 10）；`checkPwd` 在密文为空时抛 `IllegalArgumentException`，用户无密码时登录直接 500 | [DigestUtil.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-util/src/main/java/com/itxinfei/core/util/utils/DigestUtil.java#L25-L47) |
| M7 | 组织新增时父部门不存在会 NPE（`getById(parentId).getAncestorId()`） | [CoreOrgServiceImpl.java#L61](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/service/org/impl/CoreOrgServiceImpl.java#L61) |
| M8 | 图形验证码有效期 30 分钟（应为分钟级）、验证码 key 无上限；本次已改为**一次性使用** | [AuthController.java#L163-L173](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-auth/src/main/java/com/itxinfei/auth/controller/AuthController.java#L163-L173) |
| M9 | 文件存储构建器在 `storageType` 未知/为空时 `resourceOss` 可能为 `null`，随后 `getId()`/`getCategory()` NPE，返回 500 而非参数错误 | [FileOperateBuilder.java#L44-L53](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-resource/src/main/java/com/itxinfei/resource/service/file/FileOperateBuilder.java#L44-L53) |
| M10 | 日志规范：core-util 多处 `e.printStackTrace()`（`JdbcUtil`、`OkHttp`、`ExcelUtil`、`BufferUtil`、`FileType`）、`PageFilter`、`TaskServiceImpl`，输出到 stderr，丢失级别/traceId | [PageFilter.java#L70](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/page/PageFilter.java#L70)、[OkHttp.java#L445](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-util/src/main/java/com/itxinfei/core/util/utils/OkHttp.java#L445) |
| M11 | `itxinfei-doc` 内嵌了一份 knife4j 聚合源码副本（`com.github.xiaoymin.*`），Basic 认证为明文 `equals` 比对，后续升级/安全修复需要手工同步 | [itxinfei-doc/src/main/java/com/github/xiaoymin](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-ops/itxinfei-doc/src/main/java/com/github/xiaoymin/knife4j/aggre/core/filter/Knife4jSecurityBasicAuthFilter.java#L76-L113) |
| M12 | Spring Boot Admin 放行 `instances/**`、`applications/**`、`actuator/**`，未认证即可注册/摘除被监控实例 | [SecuritySecureConfig.java#L35-L47](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-ops/itxinfei-admin/src/main/java/com/itxinfei/admin/config/SecuritySecureConfig.java#L35-L47) |
| M13 | `treeClientMenu` 的 if/else 分支完全相同（`disabled` 恒为 `false`），是死代码或逻辑错误 | [CoreFunctionServiceImpl.java#L258-L267](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/service/role/impl/CoreFunctionServiceImpl.java#L258-L267) |

### 低

| # | 问题 | 位置 |
|---|---|---|
| L1 | `assert tokens.length == 2` 依赖 `-ea`，生产默认不生效，等于没有校验 | [ShieldUtil.java#L67](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/utils/ShieldUtil.java#L67) |
| L2 | 退出登录用 GET + `userId` 参数，跨域场景可被第三方页面触发登出（体验型 CSRF） | [AuthController.java#L146-L161](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-auth/src/main/java/com/itxinfei/auth/controller/AuthController.java#L146-L161) |
| L3 | `spring.security.user` 配置在 boot 中无效（classpath 无 Spring Security），易造成"以为有认证"的误解 | [application.yml#L71-L74](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-boot/src/main/resources/application.yml#L71-L74) |
| L4 | `PaginationContext.optimizeCountQuery` 用普通静态字段保存请求级参数（同配置下无害，但与其余 ThreadLocal 设计不一致） | [PaginationContext.java#L31-L33](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/page/PaginationContext.java#L31-L33) |
| L5 | 定时任务 cron 为空时直接 `throw new RuntimeException`，报错信息缺少"配置项名称 + 示例" | [RestfulMonitorTask.java#L28-L38](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-ops/itxinfei-log/src/main/java/com/itxinfei/log/config/RestfulMonitorTask.java#L28-L38) |
| L6 | 全仓此前 **0 个 Java 单元测试**，无测试依赖、无 `src/test`，核心鉴权/工具逻辑无回归基线（本次已补 7 个用例） | 全仓 `find -name "*.java" -path "*src/test*"` 为空 |

---

## 二、已实施的优化（13 个文件，均可低成本回滚）

| # | 改动 | 为什么 | 影响面 | 验证 |
|---|---|---|---|---|
| 1 | `JwtUtil.parseJwt` 增加 `catch (JwtException / IllegalArgumentException)`，非法令牌记 warn 后返回 `null` | 原实现只捕获 `ExpiredJwtException`，伪造/畸形令牌会在网关与各服务抛出 500，且日志刷栈；鉴权语义应为"未认证" | core-auth，被 gateway/auth/upms/boot 共用；行为从 500 变为 401/403 | 单测 `JwtUtilTest`（含畸形、篡改、过期令牌） |
| 2 | `FileUtil` 新增 `safeFileName`，`saveFile(MultipartFile…)` 只取文件基名并清洗 `..`、非法字符，空名回退 UUID | 原实现直接把 `getOriginalFilename()` 拼进落盘路径，`../../x.xlsx` 可写出存储目录（目录穿越/任意文件写） | core-util，影响用户导入等所有 Multipart 落盘 | 单测 `FileUtilTest`（穿越文件名、落盘路径断言） |
| 3 | `DigestUtil.bcrypt` cost 5 → 10 | cost=5 的口令摘要可被离线快速爆破；旧密文仍可校验（cost 存在哈希里），登录无感 | core-util；新建/改密生成的哈希变更，已有账号不受影响 | 全仓 `mvn clean package` 通过 |
| 4 | `CoreUserServiceImpl.createUser`：把 `ItxinfeiAssert.notNull(tenant)` 与配额判断从 `if (tenant==null)` 内移出，并加 `accountNumber > 0` 守卫 | 原代码把"额度校验"写在"租户不存在"分支里，是死代码且 `tenant.getLicenseKey()` 会 NPE，**租户账号数上限从未生效** | user 服务新增用户链路；现在会真实拦截超额创建，`-1`/`0` 视为不限 | 编译 + 静态复核（无 DB 环境，未做集成验证） |
| 5 | `CoreUserServiceImpl.createUser`：初始密码加密与默认 `userType` 移出多租户分支 | 原实现仅在开启多租户时加密初始口令，单租户模式下新用户口令明文入库 → 该用户**永远无法登录** | user 服务；单租户模式行为修正，多租户无变化 | 编译通过 |
| 6 | `CoreUserServiceImpl.removeTenantAll` 增加 `@Transactional(rollbackFor = Exception.class)` | 先删岗位再删用户，无事务会半成功（方法名 `remove*` 不在 `TransactionConfig` 前缀内） | user 服务；失败时整体回滚 | 编译通过 |
| 7 | `TenantServiceImpl.removeByIds` 增加 `@Transactional(rollbackFor = Exception.class)` | 一次删组织/角色/权限/字典/用户 5 处数据，无事务会残留脏数据 | system 服务；本地事务回滚（跨 user 服务的 Feign 调用仍非原子，需 Seata，见建议） | 编译通过 |
| 8 | `CoreFunctionServiceImpl.update` 的重复编码判断 `equals(function.getId(), function.getId())` → 与入参 `coreFunction.getId()` 比较 | 自比较恒为 false，**修改功能时编码重复从未校验**，可写出重复 code 造成权限匹配错乱 | system 服务；编辑功能编码重复时开始正确报错 | 编译通过 |
| 9 | `CoreRoleFunctionServiceImpl.addRoleFunctions` 的 `notNull(boolean)` → `isTrue(boolean)` | `existsByField` 返回基本类型，装箱后永不为 null，角色存在性校验从不生效，会给不存在的角色写关联数据 | system 服务；不存在的角色开始返回"数据不存在" | 编译通过 |
| 10 | `CaptchaTokenGranter` 校验通过后立即删除验证码 key | 验证码 30 分钟可重复使用（重放），可绕过"人机校验"批量登录 | auth 服务；验证码变为一次性，前端流程不变 | 编译通过 |
| 11 | `AuthController.login` 增加 `ItxinfeiAssert.notNull(client, …)` | 客户端 header 非法时 `client.getLoginLimit()` NPE → 500；改为明确的"权限异常" | auth 服务；仅错误码/文案变化 | 编译通过 |
| 12 | `TaskServiceImpl` 去掉可变成员 `authInterceptor`，改为方法内局部变量透传 | 单例 Bean 的成员变量被多个路由的定时任务并发覆盖，会**用错认证方式**请求被测接口（串数据/误报） | log 服务接口监控任务；串行执行时行为不变 | 编译通过 |
| 13 | boot `application.yml`：`management.endpoint.shutdown.access: unrestricted → none` | 单体形态无 Spring Security，`POST /actuator/shutdown` 匿名即可停服 | 仅关闭关机端点，其余 actuator 端点保持原样（便于 SBA 监控） | 配置静态校验 |

### 新增单元测试（此前为 0）

| 测试 | 覆盖点 | 结果 |
|---|---|---|
| [JwtUtilTest.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/test/java/com/itxinfei/core/auth/utils/JwtUtilTest.java) | 令牌创建/解析、过期、畸形、签名篡改、前缀剥离 | 5 通过 |
| [FileUtilTest.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-util/src/test/java/com/itxinfei/core/util/utils/FileUtilTest.java) | 文件名清洗、上传落盘不越界 | 2 通过 |

测试依赖通过 `spring-boot-starter-test`（`test` scope）引入到 `itxinfei-core-auth`、`itxinfei-core-util` 两个 pom，不进入任何运行时包。

### 验证结果

```
JDK: Temurin 25.0.5.1+2   Maven: 3.9.9 (阿里云镜像)
mvn -B clean package         → BUILD SUCCESS（33 模块）
Tests run: 2 (FileUtilTest) + 5 (JwtUtilTest) = 7, Failures 0, Errors 0
```

因改动涉及 `itxinfei-core-*`，已按仓库指引执行**全仓回归**（非仅单模块）。无法验证的部分：未连接 MySQL/Redis/Nacos（内网不可达），因此未做启动与接口级验证；上述行为类改动（第 4/5/8/9 项）建议在联调环境补一次冒烟。

---

## 三、建议后续实施的优化（未实施，按优先级）

> 以下改动涉及接口契约、数据模型、配置语义或需要产品/安全决策，本次只给方案与影响面。

### P0（安全红线，建议下个迭代完成）

1. **JWT 密钥外置与轮换**
   - 方案：`TokenConstant.SIGN_KEY` 改为从 `itxinfei.auth.jwt-secret`（或环境变量 `ITXINFEI_JWT_SECRET`）读取，未配置时启动失败并给出提示；支持 `kid` 双密钥平滑轮换。
   - 影响面：`itxinfei-core-util`（常量）→ gateway/auth/upms/ops/boot 全部；Nacos `itxinfei.yml` 需新增配置；老令牌会失效，需要公告或做一次性兼容（保留旧密钥验签 1 个版本）。
2. **内部端点隔离**
   - 方案：Feign 端点统一前缀 `/feign/**`，网关不路由该前缀；服务侧增加内部调用凭证校验（共享密钥 Header 或 mTLS）；`/feign/core/user/updatePasswordById` 改为"仅内部 + 一次性令牌"。
   - 影响面：`itxinfei-api` 全部 Feign 契约路径、网关路由、各服务 Controller；属于契约变更，需前后端与运维同步。
3. **CORS 白名单化**
   - 方案：`CorsConfig` 改为读取 `itxinfei.cors.allowed-origins` 列表，去掉 Origin 反射；`credentials=true` 与通配二选一。
   - 影响面：gateway；前端多域名部署需补充白名单，否则跨域被拒。
4. **登录与验证码频控**
   - 方案：按 `账号/IP/设备` 维度用 Redis 做滑动窗口计数 + 失败锁定（`itxinfei.auth.login-fail-limit`）；短信/邮件验证码按手机号/邮箱 60s/天级限流；验证码接口加图形码/风控。
   - 影响面：auth 服务，新增配置项；错误码需新增（前端提示）。
5. **防提权：角色授予校验**
   - 方案：`updateUsersRole`/`addRoleUsers` 中，非超管禁止授予 `ROOT_ID` 及"包含超管权限的角色"；返回明确错误码。
   - 影响面：user 服务 + 角色授权页交互（超管操作不受影响）。

### P1（规范与稳定性）

6. **DTO/VO 化改造（按模块分批）**
   - 现状：约 20 个接口以实体接收入参。建议先做高危实体：`CoreUser`、`CoreRole`、`CoreTenant`、`CoreFunction`、`CoreOrg`、`ResourceOss`。
   - 影响面：接口契约（字段白名单可能收窄）、前端入参、Swagger 文档；建议一个模块一个 PR，并补 `@Validated` 分组。
7. **收敛敏感端点**
   - 方案：`/druid/**` 从白名单移除并用独立端口 + 强口令；`management.endpoints.web.exposure.include` 收敛为 `health,info`（SBA 通过独立管理端口提供其余端点）；`itxinfei.test.is-login` 默认 `true`。
   - 影响面：运维监控面板、SBA 采集配置。
8. **事务模型显式化**
   - 方案：`TransactionConfig` 的方法名魔法可保留，但对 `remove*`/自定义命名方法统一补 `@Transactional`；跨服务（租户删除 → 用户删除）引入 Seata AT 或改为"先标记后清理"的最终一致方案。
   - 影响面：`itxinfei-common`/dbs 配置与多个 Service；分布式事务需 Seata 服务端 2.6.0 就绪。
9. **数据权限与查询条件白名单**
   - 方案：`SqlWrapper` 由"任意参数 key → 列名"改为按实体元数据校验列名；`DataScopeHandler` 的 `scope_value` 改为结构化条件（字段/操作符/值）拼装，或做 SQL 解析白名单。
   - 影响面：所有列表接口的查询参数语义；后台数据权限配置数据结构变更（需迁移脚本）。
10. **日志规范化**
    - 方案：清理 `printStackTrace()`，统一 `log.error(msg, e)`；关键安全事件（登录失败、越权、令牌非法）单独 logger 便于审计告警。
    - 影响面：core-util / core-dbs / ops-log，纯日志，无业务影响。

### P2（体验与工程化）

11. **单测基线扩展**：为 `DigestUtil`、`TokenUtil`（auth）、`SqlWrapper`、`DataScopeHandler`、`CoreRoleFunctionServiceImpl` 补单测；Controller 层引入 MockMvc；`mvn test` 接入 CI。
12. **演示默认值治理**：README/DEPLOY 增加"上线替换清单"，并在启动时对 `nacos/nacos`、`123456`、`itxinfei/itxinfei` 等演示值打印 WARN（或 `--strict` 时直接失败），契合"一键跑通 + 上线可管"的双目标。
13. **`itxinfei-doc` 去副本化**：直接依赖 knife4j 官方聚合 starter，或把副本纳入独立模块管理，避免安全修复滞后。
14. **配置可观测性**：Nacos dataId（`itxinfei.yml`、`itxinfei-<svc>.yml`、`-dev`）目前不在仓库，建议提供 `docs/config/nacos/*.yml.example` 模板（脱敏），降低新用户接入成本，并能在 CI 做 key 前缀（`itxinfei`）校验。
