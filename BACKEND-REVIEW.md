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
| L6 | 全仓此前 **0 个 Java 单元测试**，无测试依赖、无 `src/test`，核心鉴权/工具逻辑无回归基线（本次已补 22 个用例） | 全仓 `find -name "*.java" -path "*src/test*"` 为空 |

---

## 二、已实施的优化

### 第一阶段：低风险修复（13 个文件，均可低成本回滚）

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
| [JwtUtilTest.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/test/java/com/itxinfei/core/auth/utils/JwtUtilTest.java) | 令牌创建/解析、过期、畸形、签名篡改、前缀剥离、jwt-secret 回退 | 7 通过 |
| [FileUtilTest.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-util/src/test/java/com/itxinfei/core/util/utils/FileUtilTest.java) | 文件名清洗、上传落盘不越界 | 2 通过 |

测试依赖通过 `spring-boot-starter-test`（`test` scope）引入到 `itxinfei-core-auth`、`itxinfei-core-util` 两个 pom，不进入任何运行时包。

### 验证结果

```
JDK: Temurin 25.0.5.1+2   Maven: 3.9.9 (阿里云镜像)
mvn -B clean package         → BUILD SUCCESS（33 模块）
Tests run: 2 (FileUtilTest) + 5 (JwtUtilTest) = 7, Failures 0, Errors 0
```

> 第二阶段（P0 安全项）实施后，测试总数增至 22，全仓回归结果见「四、P0 安全项落地」。

因改动涉及 `itxinfei-core-*`，已按仓库指引执行**全仓回归**（非仅单模块）。无法验证的部分：未连接 MySQL/Redis/Nacos（内网不可达），因此未做启动与接口级验证；上述行为类改动（第 4/5/8/9 项）建议在联调环境补一次冒烟。

---

## 三、建议后续实施的优化（未实施，按优先级）

> 以下改动涉及接口契约、数据模型、配置语义或需要产品/安全决策，本次只给方案与影响面。

### P0（安全红线）—— 本次已全部落地，实施细节见「四、P0 安全项落地」

1. **JWT 密钥外置与轮换**：已外置为 `itxinfei.auth.jwt-secret`，未配置时回退内置密钥并在非 dev 环境启动告警；`kid` 双密钥平滑轮换（不中断在线令牌）仍建议后续实现。
2. **内部端点隔离**：网关已默认拒绝 `/feign/**`（服务间 Feign 走 Nacos 直连，不受影响）；服务侧内部调用凭证（共享 Header / mTLS）仍建议后续补。
3. **CORS 白名单化**：已改为 `itxinfei.gateway.cors.allowed-origins`，去掉任意 Origin 反射，`*` 与 credentials 互斥。
4. **登录与验证码频控**：已用 Redis 固定窗口实现 `itxinfei.auth.limit.login/captcha`；滑动窗口与失败锁定（按账号跨 IP 累计）仍建议后续增强。
5. **防提权：角色授予校验**：已在 `updateUsersRole`/`addRoleUsers` 中禁止非超管授予 `ROOT_ID`；"包含超管权限的角色"（自定义角色）仍需按功能权限二次判定，属后续增强。

### P1（规范与稳定性）

6. **DTO/VO 化改造（按模块分批）**
   - 现状：约 20 个接口以实体接收入参。建议先做高危实体：`CoreUser`、`CoreRole`、`CoreTenant`、`CoreFunction`、`CoreOrg`、`ResourceOss`。
   - 影响面：接口契约（字段白名单可能收窄）、前端入参、Swagger 文档；建议一个模块一个 PR，并补 `@Validated` 分组。
7. **收敛敏感端点（剩余部分）**
   - 已完成：`/druid/**` 移出鉴权白名单，且未配置 `itxinfei.druid.login-username/login-password` 时不再注册监控页；boot 的 actuator 收敛为 `health,info`；boot 与 doc 的接口文档默认开启 Basic 认证。
   - 待办：`itxinfei.test.is-login` 默认改 `true`（需产品确认测试环境流程）；微服务形态的 actuator/knife4j 配置在 Nacos，需运维同步收敛；druid 建议独立管理端口。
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

---

## 四、P0 安全项落地（第二阶段）

实施原则：全部按「不干扰现有业务」处理——默认值保持可用、旧令牌继续有效、服务间调用改直连、配置均可回退；Spring Boot 仍为 4.0.10，未升级任何依赖。

### 4.1 改动清单与行为/配置影响

#### ① JWT 密钥外置（保留当前值作默认回退）

| 文件 | 改动 |
|---|---|
| [AuthProperties.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/properties/AuthProperties.java) | 新增 `jwtSecret`，绑定 `itxinfei.auth.jwt-secret` |
| [JwtUtil.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/utils/JwtUtil.java) | 新增 `signKey()` / `signKey(AuthProperties)`，`parseJwt` 与 `createJwt` 统一走它；未配置时回退 `TokenConstant.JWT_BASE64_SECURITY`（即原硬编码值） |
| [JwtSecretAutoConfiguration.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/config/JwtSecretAutoConfiguration.java) | 新增启动检查：未配置密钥时，非 dev 环境打印 WARN 告警块，dev 只打 INFO |
| `AutoConfiguration.imports` | 注册上述自动配置（gateway 也生效，网关只扫描自己的包，靠 imports 加载） |

- 行为：**不配置时与现在完全一致**（同一把内置密钥，现有令牌不失效）；配置后按新密钥签发/校验。
- 配置：`itxinfei.auth.jwt-secret`（建议放 Nacos 共享配置 `itxinfei.yml`，也可用环境变量 `ITXINFEI_AUTH_JWT_SECRET`）。全部服务必须一致，否则跨服务解析失败。
- 影响面：core-auth 被 gateway/auth/upms/ops/boot 共用 → 属共享底座改动，已做全仓回归。轮换步骤见 4.3。

#### ② 网关拦截 `/feign/**`

| 文件 | 改动 |
|---|---|
| [AuthFilter.java（gateway）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-gateway/src/main/java/com/itxinfei/gateway/filter/AuthFilter.java) | 校验令牌前先判断路径是否为内部接口（原始路径或去掉路由前缀后的路径命中 `/feign/`），命中直接返回 404 + JSON |

- 行为：网关不再转发任何 `/feign/**`；返回 `{"code":404,"status":false,"message":"内部接口禁止通过网关访问"}`。
- 服务间调用不受影响：全仓 6 个 `@FeignClient` 均为 `value=服务名`（`ITXINFEI_USER/SYSTEM/RESOURCE`）+ `path=/feign/...`，经 Nacos 服务发现**直连**目标实例，不经过网关（已逐个核对 `itxinfei-api` 下的 Feign 契约）。
- 配置：无（硬编码拦截，避免被误配放开）。
- 影响面：仅"通过网关访问内部接口"这一非预期用法会变 404。

#### ③ CORS 白名单化（去掉任意 Origin 反射 + credentials）

| 文件 | 改动 |
|---|---|
| [CorsProperties.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-util/src/main/java/com/itxinfei/core/util/cors/CorsProperties.java)（新增，core-util） | `itxinfei.cors`：`allowed-origins`、`allowed-methods`、`exposed-headers`、`allow-credentials`、`max-age`；网关与单体共用同一份配置 |
| [OriginMatcher.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-util/src/main/java/com/itxinfei/core/util/cors/OriginMatcher.java)（新增，core-util） | 精确匹配 + 通配符（`https://*.example.com`）匹配，正则缓存 |
| [CorsConfig.java（gateway）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-gateway/src/main/java/com/itxinfei/gateway/gateway/config/CorsConfig.java) | 只有白名单来源返回跨域头；非白名单预检 403、普通请求不加跨域头；`*` 时不下发 `Allow-Credentials` |
| [CorsConfig.java（boot）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-boot/src/main/java/com/itxinfei/boot/config/CorsConfig.java) | 原 `addAllowedOriginPattern("*") + allowCredentials(true)` 改为同一份白名单（单体形态前端直连 9999 时同样受控） |

- 默认白名单（本地开发常用来源，网关与单体一致）：`localhost/127.0.0.1` 的 `5173`、`5174`、`5777`（web-admin）、`5778`（web-custom）、`5555`（playground）、`8080`；`allow-credentials` 默认 `true`（配合 `itxinfei.auth.cookie` 的登录态），方法与暴露头沿用原值。
- 影响面：前端如部署在其它域名/端口，需在 Nacos 的 `itxinfei.yml`（共享）或 `itxinfei-gateway.yml` 增加 `itxinfei.cors.allowed-origins`，否则跨域被拒（这是预期收敛）。

#### ④ 登录与验证码频控（可配置）

| 文件 | 改动 |
|---|---|
| [AuthLimitProperties.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-auth/src/main/java/com/itxinfei/auth/properties/AuthLimitProperties.java)（新增） | `itxinfei.auth.limit`：`enabled`、`login`、`captcha`（窗口秒数 + 最大次数） |
| [AuthRateLimiter.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-auth/src/main/java/com/itxinfei/auth/support/AuthRateLimiter.java)（新增） | Redis `INCR` + 首次设置过期；超限抛限流异常并提示剩余秒数 |
| [AuthController.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-auth/src/main/java/com/itxinfei/auth/controller/AuthController.java) | `/auth/login`、`/auth/captcha/{phone}`、`/auth/sendEmailCode/{email}` 接入 |

- 默认阈值（不影响正常登录）：登录 `60s/20 次`（按 `IP + 账号`，refresh_token 按 `IP + grantType` 计数）；手机/邮箱验证码 `60s/5 次`（按号码/邮箱）。
- 行为：超限返回限流错误码 `RECODE_RATELIMIT`，文案"操作过于频繁，请 N 秒后再试"；`enabled=false` 或 `max-requests<=0` 即完全关闭。
- 未纳入：图形验证码 `/auth/captcha`（无外部成本，避免影响登录页刷新体验）、忘记密码邮件；可按需补。

#### ⑤ 禁止非超管授予 ROOT 角色

| 文件 | 改动 |
|---|---|
| [RoleGrantUtil.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/utils/RoleGrantUtil.java)（新增） | 纯函数 `canGrant(currentUserIsRoot, roleIds)` |
| [CoreUserServiceImpl.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/service/impl/CoreUserServiceImpl.java) | `updateUsersRole`、`addRoleUsers` 入口校验；非超管授予 `ROOT_ID` → 权限异常"只有超级管理员可以授予超级管理员角色" |

- 行为：超管操作完全不变；拥有「设置角色」权限的普通管理员给用户勾选超级管理员会被拒绝（错误码 `RECODE_AUTH`）。
- 影响面：仅 `/core/user/addRole`、`/core/user/addRoleUser` 两个接口的越权场景；注册等内部赋角色链路不经过这两个方法（已核对调用点）。

#### ⑥ 敏感端点默认收敛

| 文件 | 改动 |
|---|---|
| [AuthDefExculdesUrl.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/properties/AuthDefExculdesUrl.java) | 移除 `/druid/**` 免鉴权 |
| [DruidConfig.java](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/config/DruidConfig.java) | 未配置 `itxinfei.druid.login-username/login-password` 时不注册 `/druid/*` 监控页（WARN 提示）；`resetEnable` 默认 `false` |
| [application.yml（boot）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-boot/src/main/resources/application.yml) | `management.endpoints.web.exposure.include: "*"` → `health,info`；`knife4j.basic.enable: false` → `true` |
| [application.yml（doc）](file:///workspace/itxinfei-cloud-q1skxj6t/itxinfei-ops/itxinfei-doc/src/main/resources/application.yml) | 新增 `knife4j.basic-auth.enable: true`（聚合文档默认 Basic 认证） |
| [DEPLOY.md](file:///workspace/itxinfei-cloud-q1skxj6t/DEPLOY.md) | 同步上述默认行为说明 |

- 行为：未配置 druid 账号密码的部署**看不到** `/druid` 监控页（需要时补配置即可恢复）；boot 只暴露 `health,info`；boot 与 doc 的接口文档需要 Basic 认证。
- 演示值提醒：`itxinfei/itxinfei`（文档）、`admin/admin`（SBA）等仍是演示值，上线必须替换。
- 未改：微服务形态的 actuator / knife4j 配置在 Nacos（仓库外），需运维同步；`/v3/api-docs/**` 仍在鉴权白名单（避免打断聚合文档），建议后续结合产品决策收敛。

### 4.2 验证结果

```
JDK: Temurin 25.0.5.1+2   Maven: 3.9.9
mvn -B clean package                → BUILD SUCCESS（33 模块，含全部单测）
单测：JwtUtilTest 7 + FileUtilTest 2 + RoleGrantUtilTest 4 + OriginMatcherTest 4 + AuthRateLimiterTest 5 = 22，全绿
```

- 新增测试：`RoleGrantUtilTest`（ROOT 授予判断）、`OriginMatcherTest`（CORS 来源匹配/通配符/拒绝）、`AuthRateLimiterTest`（阈值内放行、超限拒绝、关闭开关、独立阈值）、`JwtUtilTest` 补 2 例（密钥回退/配置密钥）。
- 未做运行时验证：MySQL/Redis/Nacos 均为用户提供的内网地址 192.168.20.88，当前云端不可达；上述行为类改动建议在联调环境补一次冒烟（登录、验证码、跨域、角色授予、`/feign/**` 404）。

### 4.3 JWT 密钥外置与轮换说明

配置（Nacos 共享配置 `itxinfei.yml`，键必须是 `itxinfei` 根）：

```yaml
itxinfei:
  auth:
    # 上线必须替换：不少于 32 字符的随机串，可用 openssl rand -base64 48 生成
    jwt-secret: "REPLACE_WITH_YOUR_OWN_RANDOM_SECRET"
```

环境变量等价写法：`ITXINFEI_AUTH_JWT_SECRET=...`（优先级高于配置文件）。

轮换步骤（当前实现为单密钥，**不支持在线平滑切换**）：

1. 先在 Nacos 配置好新密钥，确认 gateway、auth、upms（system/user/resource）、ops（admin/doc/log）、boot 读到同一份配置（共享配置或同名环境变量）。
2. 选低峰期重启全部服务；重启窗口内新旧实例并存时，跨实例校验会失败，因此建议整批发布（滚动发布需接受短暂登录失败）。
3. 轮换后所有已签发令牌立即失效，用户需重新登录；建议提前公告。
4. 回退：删除该配置项并重启即可回到内置密钥（内置密钥保留，正是为了"不配置也能跑 + 可回退"）。
5. 如需不中断轮换：后续实现双密钥（`kid` 标识，旧密钥仅验签、新密钥签发），验签先按 `kid` 再回退旧密钥，一个版本后移除旧密钥——属建议中的后续增强。

### 4.4 交付文件

| 文件 | 说明 |
|---|---|
| `BACKEND-REVIEW.md` | 本报告（审查发现 + 已实施优化 + P0 落地 + 后续建议） |
| `backend-p0-security.patch` | 相对 `origin/master` 的全部审查改动（第一阶段低风险修复 + 第二阶段 P0 安全项，共 35 个文件，其中新增 12 个），不包含仓库原有 `docs/`、`README.md` 站点内容的变化 |

补丁使用：

```bash
git apply --check backend-p0-security.patch   # 基于 origin/master 的工作区校验
git apply backend-p0-security.patch           # 应用
```

> 校验方式：在 `origin/master` 的干净检出上 `git apply --check` 通过；补丁只覆盖本次审查涉及的 35 个文件，不含 `docs/`、`README.md` 等与本轮无关的站点内容，也不含补丁文件自身。


