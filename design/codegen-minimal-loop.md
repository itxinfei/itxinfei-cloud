# itxinfei-cloud 代码生成器最小闭环方案

- 版本：v0.1（设计稿，未实施）
- 日期：2026-12-15
- 范围：数据库表 → 后端 CRUD 骨架（Spring Boot 4.0.10 / MyBatis-Flex）+ 菜单/权限 SQL + 前端列表/表单页
- 约束：Spring Boot 保持 4.0.10；不侵入 `itxinfei-core-*`、`itxinfei-common`、`itxinfei-api` 公共契约；不改变现有业务行为；配置根键使用 `itxinfei`

> 本文只做设计与调研，不修改任何业务代码，不提交代码。文中所有结论均基于当前仓库代码。

---

## 0. 结论速览

| 决策项 | 结论 |
| --- | --- |
| 生成器落位 | 在 `itxinfei-upms` 下新增 Maven 子模块 `itxinfei-gen`（packaging=jar），包名 `com.itxinfei.system.gen`，由 `itxinfei-system` 依赖并随其部署；**不新建独立可部署服务** |
| 元数据存储 | 直接读 `information_schema`，**不新增 `gen_table` 表、不持久化导入记录**；预览与下载共用一份无状态配置 |
| 模板引擎 | FreeMarker（版本由 Spring Boot 4.0.10 BOM 管理），不引入 `mybatis-flex-codegen` 内置生成器 |
| 生成物形态 | **在线预览 + 下载 zip**，不直接写开发机/容器内工程；菜单 SQL 作为独立 `.sql` 文件随 zip 交付，并在预览页可复制 |
| 生成器页面菜单 | 系统设置 → 代码生成，菜单编码 `SYSTEM_GEN`，路径 `/core/gen`，组件 `/system/gen/index` |
| 业务页面菜单 | 用户选择父菜单（默认 `SYSTEM`），菜单编码 `UPPER_SNAKE`，路径 `/core/<entityVar>`，组件 `/system/<entityVar>/index`（按目标模块可配） |
| 租户 | 实体统一继承 `TenantEntity`；表必须有 `tenant_code`；继承现有 MyBatis-Flex 租户机制，不在模板中手写租户条件 |
| 字典回显 | 列配置字典类型后，实体字段加 `@Dict(name="XXX")`；列表页展示 `row.params?.field`；表单/搜索用 `ApiSelect + getDict` |
| 数据权限 | 生成 `create_org/create_user` 字段约定，并可选生成 `tb_core_data_scope` SQL；**但现有数据权限链路存在入参缺口，当前不会真正过滤**，需单独立项修复（见 7.1），本期不修改 core |
| 权限码/ID | 菜单 `DEMO_ITEM`，按钮 `DEMO_ITEM_ADD/_UPDATE/_DELETE/_DETAIL/_ENABLE`，列表接口 `DEMO_ITEM_LIST`；ID 用 `KeyGenerators.flexId()` 生成后写入 SQL，SQL 按 `code` 幂等 |

---

## 1. 现有基础调研

### 1.1 仓库形态、模块边界与部署形态

后端为 8 个 Maven 顶层模块：`itxinfei-core`、`itxinfei-api`、`itxinfei-common`、`itxinfei-gateway`、`itxinfei-auth`、`itxinfei-upms`、`itxinfei-ops`、`itxinfei-boot`。其中：

- `itxinfei-core-*` 是全仓共享底座，`itxinfei-common` 放常量/枚举/校验，`itxinfei-api` 放跨服务 Feign 契约与 DTO；三者被所有服务依赖，属于本次"不可侵入"范围。
- `itxinfei-upms` 下三个可部署服务：`itxinfei-system`（9002）、`itxinfei-user`（9003）、`itxinfei-resource`（9004），见各模块 `application.yml`。
- `itxinfei-boot` 是单体启动形态（9999），通过 `@SpringBootApplication(scanBasePackages = "com.itxinfei")` 扫描全部包，并由 [ServicePathPrefixConfiguration.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-boot/src/main/java/com/itxinfei/boot/config/ServicePathPrefixConfiguration.java#L19-L26) 按包名前缀加 `/{serviceName}` 路径前缀；映射表在 [AppConstant.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-common/src/main/java/com/itxinfei/common/constants/AppConstant.java#L56-L66)。
- 微服务形态下，网关（9000）按 Nacos 路由转发，`/itxinfei-system/**` 到 system 服务；两种形态对前端暴露的 URL 都是 `${VITE_SYSTEM_PREFIX_URL}/...`，前端环境变量见 [.env.example](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/.env.example)。

这一点直接决定生成器落位：**只要包名放在 `com.itxinfei.system` 下，单体形态无需改 `AppConstant` 就能获得 `/itxinfei-system` 前缀，微服务形态也随 system 服务暴露**。

### 1.2 菜单与权限模型

菜单、按钮、接口统一存放在 `tb_core_function`，DDL 见 [mysql_create_core.sql](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L277-L306)：

| 字段 | 含义 | 生成器关注点 |
| --- | --- | --- |
| `id` | 主键（bigint，无自增） | SQL 中必须显式给值 |
| `client_id` | 客户端 ID | 通过 `tb_core_client.client_code='admin'` 查得，不能硬编码 |
| `function_name` / `alias` | 名称/别名 | 菜单名、按钮名 |
| `code` | 功能编码，**全局唯一** | 菜单/按钮/接口权限码 |
| `parent_id` | 父级 ID | 菜单挂在选定父菜单下 |
| `url` | 资源 URL / 前端路由地址 | 接口地址或前端菜单路径 |
| `route` | 页面组件地址 | 例如 `/system/post/index` |
| `function_type` | 0 按钮、1 菜单、2 接口 | 决定是否出现在前端按钮权限码中 |
| `is_hide` / `icon` / `target` / `sort` | 展示属性 | 菜单展示 |
| `ancestor_id` | 祖级 ID | 由 `create()` 的规则生成：`parentId + "," + parent.ancestorId` |

关键代码约定：

- 功能点由 Controller 上的 `@Function` + `@Menu` 注解声明，启动时 [FunctionGenerate.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/config/FunctionGenerate.java#L41-L75) 收集后由 `/getAllFunction` 暴露；菜单管理页的"功能点同步"调用 [FunctionController.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/controller/function/FunctionController.java#L147-L154)，最终由 [CoreFunctionServiceImpl.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/service/role/impl/CoreFunctionServiceImpl.java#L313-L380) 补齐缺失的按钮/接口。
- 同步逻辑**只处理已在 `tb_core_function` 中存在、且 `functionType=MENU` 的菜单编码**；因此生成的菜单行必须先落库，按钮/接口才可能被同步补齐。
- 网关鉴权按"当前登录角色可访问的 URL 列表"做 AntPath 匹配，root 直接放行，见 [AuthFilter.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-gateway/src/main/java/com/itxinfei/gateway/filter/AuthFilter.java#L69-L137)。**新接口如果没有对应的 `tb_core_function` 行并授权给角色，非 root 用户会 403**。
- 前端按钮权限码只取 `function_type=0`（BTN）的 `code`，见 `listCodeByRoleIdClientBtn`（[CoreFunctionDao.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/dbs/dao/role/CoreFunctionDao.java#L165-L175)）。因此新增/修改/删除/启停必须是 BTN，列表接口用 INTERFACE 即可。
- 菜单返回前端的字段包括 `functionName/code/route/url/icon/sort/isHide/functionType/target`，见 [CoreFunctionDao.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/dbs/dao/role/CoreFunctionDao.java#L311-L338)。

关联表：

- `tb_core_function_menu`：功能 ↔ 顶级菜单，见 [DDL](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L512-L527)。生成的新菜单如果要出现在某个顶级菜单（如"系统设置"）下，必须补这条映射。
- `tb_core_role_function`：角色 ↔ 功能，唯一键 `(role_id, function_id)`，见 [DDL](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L721-L734)。
- `tb_core_role_menu`：角色 ↔ 顶级菜单，见 [DDL](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L1031-L1046)。

演示数据中 `root=1`、`anonymous=2`（[RoleConstant.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/utils/constant/RoleConstant.java#L13-L24)），`ADMIN` 角色按 `alias` 识别，`admin` 客户端 `client_code='admin'`。

### 1.3 MyBatis-Flex 使用方式与分层规范

当前各业务模块的稳定范式（以 `itxinfei-user` 的岗位为例）：

| 层 | 约定 | 参考 |
| --- | --- | --- |
| Entity | `@Table("tb_xxx")`、`@Id(keyType=KeyType.Generator, value=KeyGenerators.flexId)`、`@EqualsAndHashCode(callSuper=true)`，继承 `TenantEntity` 或 `BaseEntity`；字段带 `@Schema`、`@NotBlank/@NotNull(groups=...)`、`@Dict` | [CorePost.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/dbs/entity/CorePost.java#L20-L48) |
| Mapper | `@Mapper interface XxxMapper extends ItxinfeiBaseMapper<Xxx>` | `CorePostMapper` |
| DAO | `@Repository class XxxDao extends ItxinfeiServiceImpl<XxxMapper, Xxx> implements BaseDaoWrapper<Xxx>`，用 `Wrappers.getQueryWrapper(map)` + `pgAs/listAs` 返回 VO | [CorePostDao.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/dbs/dao/CorePostDao.java#L28-L55) |
| Service | 接口 `extends BaseService<T>`；实现 `extends BaseServiceImpl<Mapper,T>`，负责存在性校验、缓存清理、事务 | [CorePostServiceImpl.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/service/impl/CorePostServiceImpl.java#L35-L82) |
| Controller | `extends BaseController`、`@RequiredArgsConstructor`、只做参数接收/校验与 `R` 包装；查询用 `@Ignore Map<String,Object> map` 接收动态条件；权限用 `@Function/@Menu` | [PostController.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/controller/PostController.java#L46-L136) |
| 出参 | `Pg<XxxVO>` / `R<XxxVO>`；VO 通常继承 Entity 再扩展展示字段 | [PostVO.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/pojo/PostVO.java) |

动态查询约定：`Wrappers.getQueryWrapper(map)` 会移除 `pageNum/pageSize/asc/desc/tenantCode`，其余 key 默认按 LIKE，按后缀识别操作符，见 [Wrappers.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/support/Wrappers.java#L21-L61)、[SqlWrapper.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/support/SqlWrapper.java#L31-L94) 与 [WrapperKeyword.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/support/WrapperKeyword.java#L13-L43)。常用后缀：`_eq`、`_noteq`、`_like`、`_leftlike`、`_rightlike`、`_gt/_lt/_ge/_le`、`_in`、`_null/_notnull`、`_datege/_datele`。

分页：`PaginationContext.page()` 读取 `pageNum/pageSize`，返回 `Pg{total,list}`（[PaginationContext.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/page/PaginationContext.java#L39-L56)）。

其他必须遵守的全局行为：

- 公共字段（`create_user/create_time/update_user/update_time/create_org/delete_time`）由 `BaseEntity` + 插入/更新监听器自动填充，见 [BaseEntity.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/dbs/entity/base/BaseEntity.java#L23-L76) 与 [InsertFieldsListener.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/config/filling/InsertFieldsListener.java#L29-L62)；生成实体不要重复声明这些字段。
- 主键默认策略为 `KeyGenerators.flexId`，见 [MybatisFlexConfig.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/config/MybatisFlexConfig.java#L108-L119)。
- 逻辑删除列 `delete_time`，全局配置见 [MybatisFlexConfig.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/config/MybatisFlexConfig.java#L132-L170)。
- `Long` 序列化为字符串，前端 ID 类型用 `string`，见 [ItxinfeiJacksonConfig.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-boot/src/main/java/com/itxinfei/core/boot/config/ItxinfeiJacksonConfig.java#L86-L97)。

### 1.4 多租户实现

- 实体继承 [TenantEntity.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/entity/TenantEntity.java#L15-L26)，字段 `tenantCode` 标注 `@Column(tenantId = true)`。
- 全局租户列为 `tenant_code`，可配置排除表，见 [ItxinfeiTenantProperties.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/ItxinfeiTenantProperties.java#L16-L30)。
- 租户上下文来自当前登录用户，root 跳过租户过滤，见 [TenantContextHolderFilter.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/TenantContextHolderFilter.java#L33-L57) 与 [ItxinfeiTenantHandler.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/ItxinfeiTenantHandler.java#L27-L40)。
- 业务表默认带 `tenant_code`，默认值 `000000`；`tb_core_function` 等菜单表继承 `BaseEntity`，不带租户字段（菜单是客户端级全局数据）。

对生成器的含义：**被生成的表必须有 `tenant_code`，实体继承 `TenantEntity`；如果表没有该字段，必须显式选择"非租户实体"并提示把该表加入 `itxinfei.tenant.exclude-tables`，否则查询可能被追加不存在的租户条件。**

### 1.5 数据权限现状（重点风险）

现有数据权限由网关把"当前菜单可用的数据权限"放进 `DATA_SCOPE_NAME` 请求头，后端 `DataScopeHandler` 解析后按表名匹配并进行 SQL 过滤：

- 登录时按角色查数据权限并写入 Redis，见 [TokenUtil.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-auth/src/main/java/com/itxinfei/auth/utils/TokenUtil.java#L156-L189)。
- 网关按 `HEADER_MENU`（前端传当前菜单 `code`）取出对应数据权限并透传，见 [AuthFilter.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-gateway/src/main/java/com/itxinfei/gateway/filter/AuthFilter.java#L92-L94)。
- 后端过滤逻辑见 [DataScopeHandler.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/datascope/handler/DataScopeHandler.java#L50-L57)、[#L72-L141](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/datascope/handler/DataScopeHandler.java#L72-L141)、[#L184-L207](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/datascope/handler/DataScopeHandler.java#L184-L207)。

但当前代码存在一个**契约缺口**：

1. `DataScopeHandler.findDataScope()` 先按 `d.getScopeTables()` 非空过滤，再按表名匹配（见上引 `#L184-L207`）。
2. `DataScopeDTO` 只有 `id/menuId/scopeCode/scopeName/scopeClass/scopeColumn/scopeType/scopeValue/allRole/note`，**没有 `scopeTables`**（见 [DataScopeDTO.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-api/itxinfei-system-api/src/main/java/com/itxinfei/system/api/dto/DataScopeDTO.java#L13-L35)）。
3. 登录时 `BeanUtil.copyProperties(dataScope, DataScope.class)` 把 DTO 转成 `DataScope`（[TokenUtil.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-auth/src/main/java/com/itxinfei/auth/utils/TokenUtil.java#L160-L183)），`scopeTables` 保持 `null`。
4. 于是 `findDataScope()` 返回空 Map，`buildDataScopeQueryWrapper()` 返回 `null`，**当前数据权限实际不产生过滤条件**。
5. `tb_core_data_scope.scope_field` 列存在（[DDL](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L81-L103)），但 Entity/DTO 都没有映射该字段（`CoreDataScope` 也没有 `scopeField`）。

结论：**不能把"数据权限生效"当作既有能力直接复用**。本期生成器只做到：

- 表结构/实体保证 `create_org`、`create_user` 字段存在（数据权限的列基础）；
- 可选生成 `tb_core_data_scope` 记录（`scope_column='create_org'`、`scope_class=<Mapper FQN>`）；
- 在交付说明中明确：在 `DataScopeDTO/DataScope` 契约修复前，这些记录不会真正过滤。

修复该缺口需要改 `itxinfei-api` 的共享 DTO（或改 core 的转换逻辑），属于公共契约变更，建议单独立项评审，不放进本期生成器范围。可选修复方向（供后续评审）：

- 方案 A：给 `DataScopeDTO` 增加 `scopeTables`（逗号分隔表名），由 `tb_core_data_scope.scope_field` 提供；`DataScopeHandler` 现有逻辑无需改。改动点在 `itxinfei-api` + 数据权限表单。
- 方案 B：不改 DTO，在 `DataScopeHandler` 中根据 `scopeClass` 反查 MyBatis-Flex 的 Mapper/表信息；实现复杂，且把表映射责任放到运行时。
- 方案 C：生成器在业务 DAO 内手写数据权限条件；不推荐，重复核心逻辑、口径不一致。

### 1.6 字典回显链路

- 实体字段加 `@Dict(name="字典类型编码")`，见 [Dict.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/dictbind/annotation/Dict.java#L12-L27)。
- 查询结果由 [DictBindInterceptor.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/dictbind/interceptor/DictBindInterceptor.java#L36-L76) 拦截，按注解把翻译值写入 `BaseEntity.params`；VO 继承实体时字段注解可被扫描到（`BeanUtil.getFieldList` 含父类字段）。
- 前端统一通过 `/core/dict/dictSelect` 获取下拉，见 [dict.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/api/system/dict.ts#L75-L79)；列表展示用 `row.params?.type`，见 [post/index.vue](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/views/system/post/index.vue#L127-L131)。

### 1.7 前端 Vben 列表页/表单页范式

- 菜单驱动路由：后端返回 `url/route/code/icon/sort`，前端把 `menu.url` 作为路由 path、`menu.route` 作为组件路径，见 [access.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/router/access.ts#L42-L84)。组件通过 `import.meta.glob('../views/**/*.vue')` 解析（[access.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/router/access.ts#L15-L35)），因此 `route` 必须等于 `/<目录>/<页面>/index`。
- 列表页范式：`Page + useVbenVxeGrid + useVbenModal`，`proxyConfig.ajax.query` 返回 `{total,list}`；查询表单 schema 与列定义放在 `data.ts`；操作列 `CellOperation` 带 `accessCode`；工具栏用 `v-access:code`，参考 [post/index.vue](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/views/system/post/index.vue#L66-L136) 与 [post/data.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/views/system/post/data.ts#L8-L128)。
- 表单页范式：`modules/form.vue` 内 `useVbenForm` + `useVbenModal`，字典下拉用 `ApiSelect`（`api: getDict, params: { dictTypeCode }`），提交时区分新增/编辑，参考 [post/modules/form.vue](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/views/system/post/modules/form.vue#L84-L118)。
- API 文件用 `VITE_<MODULE>_PREFIX_URL` 拼前缀，见 [post.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/api/system/post.ts#L35-L80)。
- 请求头会自动带上当前菜单 `code`（`meta.code`），用于数据权限，见 [request.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/api/request.ts#L89-L106)。
- 国际化：`langs/**/*.json` 按文件名形成命名空间，见 [locales/index.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/locales/index.ts#L16-L29)；因此生成 `gen_<entity>.json` 后可用 `$t('gen_<entity>.field')`。

---

## 2. 关键决策与理由

### 2.1 生成器放在哪个模块

**决策：新增 `itxinfei-upms/itxinfei-gen`（jar），包名 `com.itxinfei.system.gen`，由 `itxinfei-system` 依赖，随 system 服务部署；不新建独立服务。**

理由：

1. **不新增部署单元**：不增加端口、Nacos 服务名、网关路由、镜像与运维配置；对现有 system 服务的部署方式零改动。
2. **两种形态都可用**：包名在 `com.itxinfei.system` 下，单体 `itxinfei-boot` 的 `scanBasePackages="com.itxinfei"` 能扫描到，`ServicePathPrefixConfiguration` 也会自动加 `/itxinfei-system` 前缀；无需改 `itxinfei-common/AppConstant`。
3. **依赖可隔离**：FreeMarker、模板资源、生成器代码都在独立 jar 中，生产环境如不需要，只需从 `itxinfei-system` 的 `pom.xml` 移除一行依赖即可整体下线。
4. **职责匹配**：生成器需要读菜单/权限/字典/角色数据，这些都在 system 服务的数据库与职责范围内；复用 system 的鉴权、租户、数据源配置最自然。

被否方案：

- **独立服务 `itxinfei-gen`（9005）**：需要新增端口、Nacos dataId、网关路由、镜像/部署脚本，还要为单体形态补 `SERVICE_PREFIX_MAP`（改 `itxinfei-common`）；生成器是开发期工具，常驻服务增加攻击面，不符合"最小闭环"。
- **直接放在 `itxinfei-system` 的 `com.itxinfei.system.gen` 子包（不建新模块）**：改动更少，但生成器依赖（FreeMarker）与模板资源会进入 system 主 jar，无法按需整体移除；模块边界也不清晰。若团队更看重"零 pom 变更"，可作为降级方案，代码结构不变。

### 2.2 元数据存储：复用 `gen_table` 还是直读 `information_schema`

**决策：直读 `information_schema`，不新增 `gen_table/gen_column`，不持久化导入记录。**

理由：

1. 最小闭环只需要"选表 → 配一次 → 生成"，配置可由前端保存在页面状态，预览与下载请求都携带完整配置；无需跨会话恢复。
2. 新增 `gen_table/gen_column` 会引入建表、租户字段、菜单/权限、升级脚本、数据清理等额外治理成本，且这些表本身也要遵守 `tenant_code` 约定。
3. 避免"生成器元数据"与"业务表结构"不同步：直接读 `information_schema` 永远拿到当前真实结构。
4. 生成器只读，不写业务库，降低误操作风险。

代价与兜底：

- 不能保存历史导入配置、不能记录"哪些表已生成"；前端可在 `sessionStorage` 暂存当前配置，刷新丢失可接受。
- 后续如需持久化，再新增 `tb_gen_table/tb_gen_column`（附录 B 给出草案），不影响本期 API 形态。

### 2.3 模板引擎选型

**决策：FreeMarker（`org.freemarker:freemarker`），版本交给 Spring Boot 4.0.10 BOM 管理，不引入 `mybatis-flex-codegen` 内置生成器。**

理由：

1. Spring Boot 4.0 的依赖版本表仍管理 `freemarker.version`（Boot 4.0 文档的 Version Properties 中包含 `FreeMarker → freemarker.version`），因此无需在根 `pom.xml` 新增版本锁定，不会触碰现有的 Jackson 2 / log4j / Seata 锁定。
2. FreeMarker 2.3.x 为 Java 8+ 字节码，JDK 25 可直接运行；官方最新 2.3.35 仍要求 Java 8+，兼容性风险低。
3. 纯文本模板能力强（`<#list>`、宏、include、`?c` 数字格式化），适合同时生成 Java、TypeScript、Vue、SQL。
4. 不引入 `mybatis-flex-codegen`：它自带一套通用模板与元数据模型，无法直接产出 `TenantEntity`、`BaseController`、`R/Pg`、`@Function/@Menu`、`Wrappers` 等本仓规范；最终仍要重写模板，反而多一层依赖。

被否方案：

- Velocity 2.x：不在 Boot BOM 管理范围，需要额外版本治理；维护活跃度与生态不如 FreeMarker。
- Thymeleaf：偏 HTML 视图，生成 Java/TS/SQL 不自然，且会引入视图自动配置。
- JTE：需要预编译/构建期集成，不适合运行时模板。
- Java 文本块硬编码：模板可读性和可维护性差，后续加字段/组件成本高。

实现注意：

- 使用独立的 `freemarker.template.Configuration` Bean，`setClassLoaderForTemplateLoading(..., "gen/templates")`，不要用 Spring MVC 视图。
- 必须设置 `numberFormat="computer"` 或在模板中对所有 Long 使用 `?c`，否则雪花 ID 会被格式化成 `1,728,752,347,702,018,048`。
- 在 `itxinfei-system` 配置 `spring.freemarker.enabled=false` 兜底，避免 Boot 4 的 FreeMarker 视图自动配置介入（仅引入 freemarker 库、不引入 starter）。

### 2.4 生成物形态：在线预览 + 下载 zip，还是直接写入工程

**决策：在线预览 + 下载 zip；不直接写工程；菜单 SQL 作为 zip 内独立文件交付，并在预览页提供复制。**

理由：

1. 生成器运行在容器/远程环境，无法可靠访问开发者本机仓库；直接写工程会引入路径映射、权限、覆盖已有文件、Git 工作区污染等问题。
2. 预览 + zip 保留人工审查和 Git 管控，符合脚手架"可控、可回滚"的定位。
3. 菜单 SQL 需要 DBA/开发者确认后执行，不能由生成器在运行时直接写库；SQL 随 zip 交付最透明。
4. 后续可扩展"生成到指定模块目录"的本地 CLI，但不应作为服务端默认行为。

### 2.5 前端生成页面挂载与所需接口

生成器自身页面（手工开发，不由生成器生成）：

- 菜单：系统设置 → 代码生成；`code=SYSTEM_GEN`；`url=/core/gen`；`route=/system/gen/index`；组件 `views/system/gen/index.vue`。
- 页面接口：
  - `GET /core/gen/config`：可选模块、默认客户端/父菜单、排除表前缀；
  - `GET /core/gen/table/list`：表清单；
  - `GET /core/gen/table/{tableName}`：表与列元数据 + 默认配置；
  - `POST /core/gen/preview`：返回文件树与内容；
  - `POST /core/gen/download`：返回 zip 流。
- 页面可复用现有 `/core/function/menuTree`（选择父菜单）与 `/core/dict/dictTypeTree` 或 `getDict`（选择字典类型）。

生成的业务页面：

- 菜单挂在用户选择的父菜单（默认 `SYSTEM`）下；默认 `url=/core/<entityVar>`、`route=/system/<entityVar>/index`。
- 需要的接口就是生成的 CRUD 接口（见 4.3），以及 `/core/dict/dictSelect`（字典回显）。

### 2.6 多租户、数据权限、字典回显如何注入模板

- **租户**：模板固定 `extends TenantEntity`（可配置为 `BaseEntity`）；表必须有 `tenant_code`；不手写租户条件，依赖全局租户插件。若表缺少 `tenant_code`，生成前警告并要求选择"非租户模式 + 加入 exclude-tables"。
- **数据权限**：模板只负责生成 `create_org/create_user/create_time/create_user` 等基础字段约定；可选生成 `tb_core_data_scope` SQL（`scope_column='create_org'`、`scope_class=<Mapper FQN>`）。由于 1.5 的契约缺口，本期不承诺过滤生效，风险和后续修复单列。
- **字典**：列配置 `dictTypeCode` 后：
  - Entity 字段加 `@Dict(name="...")`；
  - VO 继承 Entity，自动获得翻译值到 `params`；
  - 前端列表用 `row.params?.field ?? row.field`；
  - 前端表单/搜索用 `ApiSelect` + `getDict`，按字段 Java 类型决定是否 `Number(value)`。

### 2.7 权限码、菜单数据、按钮权限的生成规则与 ID 策略

规则：

| 生成项 | `function_name` | `code` | `function_type` | `parent_id` | `url` | `route` |
| --- | --- | --- | --- | --- | --- | --- |
| 菜单 | 配置的菜单名（默认表注释） | `DEMO_ITEM` | 1 | 选定父菜单 | `/core/demoItem` | `/system/demoItem/index` |
| 列表接口 | 列表 | `DEMO_ITEM_LIST` | 2 | 菜单 ID | `/core/demoItem/list` | NULL |
| 详情 | 详情 | `DEMO_ITEM_DETAIL` | 0 | 菜单 ID | `/core/demoItem/get/{id}` | NULL |
| 新增 | 新增 | `DEMO_ITEM_ADD` | 0 | 菜单 ID | `/core/demoItem/add` | NULL |
| 修改 | 修改 | `DEMO_ITEM_UPDATE` | 0 | 菜单 ID | `/core/demoItem/update` | NULL |
| 删除 | 删除 | `DEMO_ITEM_DELETE` | 0 | 菜单 ID | `/core/demoItem/delete` | NULL |
| 启停（可选） | 启用停用 | `DEMO_ITEM_ENABLE` | 0 | 菜单 ID | `/core/demoItem/enable/{id}` | NULL |

- 前端工具栏/操作列只使用 BTN 的 `code`：`DEMO_ITEM_ADD/_UPDATE/_DELETE/_ENABLE`；`_LIST` 不需要 `v-access`。
- `ancestor_id` 按 system 服务 `CoreFunctionServiceImpl.create()` 的规则生成：`parentId + "," + parent.ancestorId`；生成器在生成时查父菜单的 `ancestor_id` 并渲染成字面量。
- `client_id` 不硬编码，用 `(SELECT id FROM tb_core_client WHERE client_code='admin' AND delete_time=0 LIMIT 1)`。
- 顶级菜单映射：复制父菜单在 `tb_core_function_menu` 中的 `menu_id`；如果父菜单没有映射，警告并跳过，提示在"菜单管理"中挂载。
- 角色授权：默认只给 `alias='ADMIN' AND tenant_code='000000'` 的角色授权（可配），root 不需要授权；其他租户/角色由管理员在界面分配。

ID 策略：

- 生成时用 `KeyGenerators.flexId()` 为每一行分配 ID，模板中用 `?c` 原样输出，避免前端/JS 精度问题。
- SQL 按业务唯一键幂等：
  - `tb_core_function`：按 `code`（唯一键）`WHERE NOT EXISTS`，重复执行不新增、不覆盖人工修改；
  - `tb_core_role_function`：`INSERT IGNORE`（唯一键 `role_id,function_id`）；
  - `tb_core_function_menu` / `tb_core_role_menu`：`INSERT ... SELECT ... WHERE NOT EXISTS`；
  - `tb_core_data_scope`：按 `scope_code` 唯一键 `WHERE NOT EXISTS`。
- 插入后统一用 `SET @menu_id = (SELECT id FROM tb_core_function WHERE code='DEMO_ITEM' ...)` 取真实 ID，后续按钮/角色/数据权限都引用 `@menu_id`，避免"重复执行时新 ID 与旧 ID 不一致"。

---

## 3. 最小闭环边界

### 3.1 本期做

1. 读取 MySQL 8.4 当前库的表/列元数据（表注释、列注释、类型、可空、主键、唯一索引）。
2. 单表 CRUD 生成：
   - 后端：Entity、Mapper、DAO、Service、ServiceImpl、BO、VO、Controller；
   - 前端：`api.ts`、`index.vue`、`data.ts`、`modules/form.vue`、i18n 片段；
   - SQL：菜单/按钮/接口/角色授权/顶级菜单映射，可选数据权限。
3. 生成器页面：表选择、字段配置（列表/查询/表单/字典/必填）、预览、下载 zip。
4. 与现有租户、字典回显打通；数据权限做到"字段 + SQL 就绪"并明确风险。
5. 生成器自身菜单/权限 SQL 与安装说明。
6. 生成物带 README，说明放置路径、SQL 执行顺序、缓存刷新、重新登录。

### 3.2 本期不做

- 主子表/关联表/一对多、树形表（`parent_id` 树）生成；
- 导入导出、批量导入、Excel 模板；
- 多数据源、跨库、跨服务生成；
- 直接写入工程目录、在线覆盖/合并已有文件；
- 在线执行菜单 SQL 或任何 DDL/DML；
- 生成器配置持久化、生成历史、审计日志；
- 字段级权限、按钮级数据权限、流程审批；
- 数据库 DDL 生成/迁移（表必须先存在）；
- 非 MySQL 方言；
- 生成前端完整英文翻译（en-US 先用中文占位，后续人工翻译）；
- 修复 1.5 的数据权限公共契约缺口（单独立项）。

---

## 4. 交付设计

### 4.1 模块与文件清单

新增 Maven 模块：

```text
itxinfei-upms/
└── itxinfei-gen/
    ├── pom.xml
    └── src/main/
        ├── java/com/itxinfei/system/gen/
        │   ├── config/GenProperties.java              # @ConfigurationProperties("itxinfei.gen")
        │   ├── config/GenConfiguration.java           # FreeMarker Configuration、条件开关
        │   ├── controller/GenController.java           # /core/gen/*
        │   ├── service/GenService.java
        │   ├── service/impl/GenServiceImpl.java
        │   ├── metadata/MetadataReader.java            # JDBC 读 information_schema
        │   ├── metadata/JavaTypeMapper.java            # DB 类型 → Java/表单组件
        │   ├── model/GenTable.java
        │   ├── model/GenColumn.java
        │   ├── model/GenConfig.java
        │   ├── model/GenFile.java
        │   ├── template/TemplateEngine.java            # 渲染 + zip
        │   └── util/NameUtils.java / SqlBuilder.java / GenConstants.java
        └── resources/gen/templates/                    # 见 4.5
```

需要修改的现有文件（仅 2 处 pom + 1 处配置）：

- `itxinfei-upms/pom.xml`：`<modules>` 增加 `itxinfei-gen`；
- `itxinfei-upms/itxinfei-system/pom.xml`：增加 `itxinfei-gen` 依赖；
- `itxinfei-upms/itxinfei-system/src/main/resources/application.yml`：增加 `spring.freemarker.enabled=false`、`itxinfei.gen.*`（Nacos `itxinfei-system*.yml` 同步）。

> 不修改 `itxinfei-core-*`、`itxinfei-common`、`itxinfei-api`、根 `pom.xml` 版本锁定、现有 Controller/Service/前端页面。

生成器自身前端文件（手工开发）：

```text
itxinfei-ui/apps/web-admin/src/
├── api/system/gen.ts
├── views/system/gen/
│   ├── index.vue
│   ├── data.ts
│   └── modules/
│       ├── config-form.vue
│       └── preview.vue
└── locales/langs/zh-CN/gen.json
```

### 4.2 元数据模型与读取规则

读取方式：注入 `javax.sql.DataSource`，用 `PreparedStatement` 只读查询 `information_schema`；不经过 MyBatis 拦截器（避免租户/数据权限对 `information_schema` 追加条件）。

核心 SQL：

```sql
SELECT TABLE_NAME, TABLE_COMMENT, ENGINE
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;

SELECT COLUMN_NAME, COLUMN_TYPE, DATA_TYPE, IS_NULLABLE, COLUMN_KEY,
       COLUMN_DEFAULT, EXTRA, COLUMN_COMMENT, ORDINAL_POSITION,
       CHARACTER_MAXIMUM_LENGTH, NUMERIC_PRECISION, NUMERIC_SCALE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?
ORDER BY ORDINAL_POSITION;

SELECT INDEX_NAME, COLUMN_NAME, NON_UNIQUE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?;
```

校验与限制：

- 表名必须命中 `information_schema.TABLES` 的精确匹配，且只允许 `[A-Za-z0-9_]+`；生成前再次校验，禁止把请求中的表名直接拼进 SQL。
- 默认排除 `tb_core_%`、`tb_log_%`、`tb_resource_%`、`tb_ai_%`、`undo_log`；可通过 `itxinfei.gen.excluded-table-prefixes` 配置。
- 主键要求：单列 `id`，类型 `bigint`；否则阻断并提示（当前框架主键/逻辑删除均围绕 `id`、`bigint`）。
- 唯一索引：用于生成 `code` 类字段的重复校验；若没有唯一索引，跳过重复校验。
- 表必须有 `tenant_code`（默认租户模式）或显式选择非租户模式。

类型映射（Java）：

| MySQL 类型 | Java 类型 | 表单组件 |
| --- | --- | --- |
| `bigint` | `Long` | `InputNumber` |
| `int/integer/mediumint/smallint` | `Integer` | `InputNumber` |
| `tinyint(1)/bit(1)` | `Boolean` | `Switch` |
| `tinyint`（非 1） | `Integer` | `InputNumber` |
| `decimal/numeric` | `BigDecimal` | `InputNumber` |
| `varchar/char` | `String` | `Input`（长文本可配 `Textarea`） |
| `text/mediumtext/longtext` | `String` | `Textarea` |
| `datetime/timestamp` | `LocalDateTime` | `DatePicker`（datetime） |
| `date` | `LocalDate` | `DatePicker`（date） |
| `time` | `LocalTime` | `TimePicker`（可选） |
| `json` | `String` | `Textarea` |
| `blob/binary` | `byte[]` | 不生成表单（本期不支持） |
| `enum` | `String` | `ApiSelect` 或 `Input` |

命名规则：

- 去掉 `tb_` 前缀；如配置了模块前缀 `tb_<module>_`，一并去掉。
- `demo_item` → 类名 `DemoItem`，变量/路由 `demoItem`；字段按列名转换：`item_name` → `itemName`。
- 菜单编码：去掉前缀后 `UPPER_SNAKE`，如 `DEMO_ITEM`。
- 入参类后缀默认 `BO`（本仓已有 `MoveBO`、`UserByRoleBO` 等入参对象先例，等价于入参 DTO），可通过 `itxinfei.gen.input-suffix` 改成 `DTO`；出参统一 `VO`。
- 路由：`/core/demoItem`；组件：`/system/demoItem/index`。
- Java 保留字（`class`、`interface`、`enum`、`default` 等）字段名加 `Field` 后缀并给出警告。

### 4.3 API 契约

生成器接口（统一在 system 服务，前端前缀 `VITE_SYSTEM_PREFIX_URL`）：

| 方法 | 路径 | 权限码（建议） | 返回 |
| --- | --- | --- | --- |
| GET | `/core/gen/config` | `SYSTEM_GEN_CONFIG`（INTERFACE） | `R<GenConfigVO>` |
| GET | `/core/gen/table/list?tableName=&tableComment=&includeInternal=false` | `SYSTEM_GEN_TABLE`（INTERFACE） | `R<List<GenTableVO>>` |
| GET | `/core/gen/table/{tableName}` | `SYSTEM_GEN_TABLE_DETAIL`（INTERFACE） | `R<GenTableVO>` |
| POST | `/core/gen/preview` | `SYSTEM_GEN_PREVIEW`（BTN） | `R<GenPreviewVO>` |
| POST | `/core/gen/download` | `SYSTEM_GEN_DOWNLOAD`（BTN） | `application/zip` 流 |

`GenConfigVO`：

```json
{
  "modules": [
    {
      "name": "system",
      "packageName": "com.itxinfei.system",
      "apiPrefixEnv": "VITE_SYSTEM_PREFIX_URL",
      "apiBase": "/core",
      "viewDir": "system"
    },
    {
      "name": "user",
      "packageName": "com.itxinfei.user",
      "apiPrefixEnv": "VITE_USER_PREFIX_URL",
      "apiBase": "/core",
      "viewDir": "system"
    },
    {
      "name": "resource",
      "packageName": "com.itxinfei.resource",
      "apiPrefixEnv": "VITE_RESOURCE_PREFIX_URL",
      "apiBase": "/resource",
      "viewDir": "resource"
    }
  ],
  "defaultClientCode": "admin",
  "defaultParentMenuCode": "SYSTEM",
  "excludedTablePrefixes": ["tb_core_", "tb_log_", "tb_resource_", "tb_ai_"],
  "dataScopeEnabled": false
}
```

`GenTableVO`（节选）：

```json
{
  "tableName": "tb_demo_item",
  "tableComment": "演示项",
  "columns": [
    {
      "columnName": "item_name",
      "columnComment": "名称",
      "columnType": "varchar(100)",
      "dataType": "varchar",
      "nullable": false,
      "primaryKey": false,
      "autoIncrement": false,
      "length": 100,
      "javaType": "String",
      "javaField": "itemName",
      "label": "名称",
      "unique": false,
      "queryType": "LIKE",
      "queryFlag": true,
      "listFlag": true,
      "formFlag": true,
      "formComponent": "Input",
      "dictTypeCode": null,
      "required": true
    }
  ]
}
```

`GenConfigBO`（预览/下载共用）：

```json
{
  "tableName": "tb_demo_item",
  "moduleName": "user",
  "className": "DemoItem",
  "entityVar": "demoItem",
  "menuName": "演示项",
  "menuCode": "DEMO_ITEM",
  "parentMenuCode": "SYSTEM",
  "clientCode": "admin",
  "icon": "carbon:data-table",
  "sort": 10,
  "author": "itxinfei",
  "options": {
    "tenant": true,
    "logicDelete": true,
    "enableSwitch": true,
    "menuSqlMode": "FULL",
    "dataScope": false,
    "grantRoles": ["ADMIN"],
    "grantTenantCode": "000000"
  },
  "columns": [
    {
      "columnName": "item_name",
      "javaField": "itemName",
      "label": "名称",
      "queryType": "LIKE",
      "queryFlag": true,
      "listFlag": true,
      "formFlag": true,
      "formComponent": "Input",
      "dictTypeCode": null,
      "required": true
    }
  ]
}
```

`GenPreviewVO`：

```json
{
  "tableName": "tb_demo_item",
  "config": { "...": "规范化后的 GenConfigBO，用于下载时原样回传" },
  "files": [
    {
      "path": "itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/dbs/entity/DemoItem.java",
      "language": "java",
      "content": "..."
    }
  ],
  "warnings": [
    { "code": "NO_TENANT_COLUMN", "message": "表缺少 tenant_code，已按非租户模式生成" }
  ]
}
```

下载：`POST /core/gen/download` 返回 `application/zip`，`Content-Disposition: attachment; filename="tb_demo_item.zip"`；zip 内路径全部使用 `/`，禁止 `..` 和绝对路径。

生成业务 CRUD 接口（以 `DemoItem` 为例，路径前缀由目标模块决定）：

| 方法 | 路径 | 入参 | 出参 | 权限码 |
| --- | --- | --- | --- | --- |
| GET | `/core/demoItem/list` | `pageNum/pageSize` + 动态条件 | `R<Pg<DemoItemVO>>` | `DEMO_ITEM_LIST` |
| GET | `/core/demoItem/get/{id}` | `id` | `R<DemoItemVO>` | `DEMO_ITEM_DETAIL` |
| POST | `/core/demoItem/add` | `DemoItemBO` | `R<Long>` | `DEMO_ITEM_ADD` |
| PUT | `/core/demoItem/update` | `DemoItemBO` | `R<Long>` | `DEMO_ITEM_UPDATE` |
| DELETE | `/core/demoItem/delete?ids=1,2` | `ids` | `R<Boolean>` | `DEMO_ITEM_DELETE` |
| POST | `/core/demoItem/enable/{id}` | `id` + `status` | `R<Boolean>` | `DEMO_ITEM_ENABLE`（可选） |

查询参数示例：`?pageNum=1&pageSize=10&itemName=abc&status_eq=1`（`itemName` 默认 LIKE，`status_eq` 等值）。

### 4.4 表结构

本期**不新增表**。生成器依赖的现有表：

| 表 | 用途 | 关键字段 |
| --- | --- | --- |
| `information_schema.TABLES/COLUMNS/STATISTICS` | 元数据来源 | 只读 |
| `tb_core_client` | 解析 `client_id` | `client_code` 唯一 |
| `tb_core_function` | 菜单/按钮/接口 | `code` 唯一、`function_type`、`ancestor_id` |
| `tb_core_function_menu` | 菜单 ↔ 顶级菜单 | `function_id`、`menu_id` |
| `tb_core_role` | 角色授权 | `alias`、`tenant_code` |
| `tb_core_role_function` | 角色 ↔ 功能 | 唯一 `(role_id,function_id)` |
| `tb_core_role_menu` | 角色 ↔ 顶级菜单 | `role_id`、`menu_id` |
| `tb_core_data_scope` | 可选数据权限记录 | `scope_code` 唯一、`menu_id` FK |
| `tb_core_dict` | 字典回显 | `dict_type_code`、`code`、`name` |

被生成业务表的硬性要求：`id bigint` 主键、`tenant_code`（租户模式）、`create_user/create_time/update_user/update_time/delete_time/create_org` 公共字段、可选 `status/is_stop/is_enable` 启停字段。

### 4.5 模板清单

| 模板 | 输出 | 关键上下文 |
| --- | --- | --- |
| `entity.java.ftl` | Entity | 表名、类名、业务列、`@Dict`、校验分组、`TenantEntity/BaseEntity` |
| `mapper.java.ftl` | Mapper | Mapper 名、Entity |
| `dao.java.ftl` | DAO | `pageVO`、`getVo`、可选 `listSelect` |
| `service.java.ftl` | Service 接口 | 方法签名 |
| `serviceImpl.java.ftl` | ServiceImpl | 唯一校验、新增/修改/删除/启停 |
| `bo.java.ftl` | BO | 业务字段、`Validation.Create/Update` |
| `vo.java.ftl` | VO | 继承 Entity、扩展展示字段 |
| `controller.java.ftl` | Controller | `@RequestMapping`、`@Function/@Menu`、`R/Pg` |
| `api.ts.ftl` | 前端 API | `VITE_*_PREFIX_URL`、类型、方法 |
| `index.vue.ftl` | 列表页 | Grid、工具栏、操作列、字典 slot |
| `data.ts.ftl` | 查询/列定义 | 查询条件、列、`accessCode` |
| `form.vue.ftl` | 表单弹窗 | `useVbenForm`、`ApiSelect`、校验 |
| `locale.zh.json.ftl` | 中文语言片段 | 字段 label |
| `locale.en.json.ftl` | 英文语言片段 | 默认复用中文 label |
| `menu.sql.ftl` | 菜单/权限 SQL | 菜单、按钮、接口、角色、顶级菜单、可选数据权限 |
| `README.txt.ftl` | 放置说明 | 文件清单、步骤、缓存/重登提示 |

模板约束：

- 所有数字 ID 用 `?c`；
- 输出 UTF-8、`\n`；
- 不生成 `params`、`createUser/createTime/...` 字段；
- Controller 只做参数接收/校验与 `R` 包装，业务判断全部在 Service；
- 不生成 `TableDef` 强依赖，默认用 Lambda/Map 条件，降低首次编译顺序风险；
- 生成文件头部注释包含表名、生成器版本、时间，提醒"重新生成前先比对"。

### 4.6 生成流程

```text
[前端] 1. 打开 系统设置 → 代码生成
       2. GET /core/gen/config（模块/默认父菜单/排除前缀）
       3. GET /core/gen/table/list（表清单）
       4. GET /core/gen/table/{tableName}（列元数据 + 默认配置）
       5. 用户在页面上配置：目标模块、类名、菜单、字段（列表/查询/表单/字典/必填）
[后端] 6. POST /core/gen/preview
          - 校验表名/主键/字段
          - 构建 GenConfig + 模板上下文
          - 渲染全部模板，返回 files + warnings（不落库、不执行 SQL）
[前端] 7. 预览文件内容、复制 SQL、处理警告
       8. POST /core/gen/download → 返回 zip
[开发者] 9. 解压到仓库对应路径
       10. mvn -DskipTests clean package（至少目标模块）
       11. 执行 zip 内 sql/<table>_menu.sql
       12. 菜单管理 → 功能点同步（清缓存 + 补缺失功能点）
       13. 重新登录（刷新 token 内的权限 URL/数据权限缓存）
       14. 在角色管理中给目标角色分配新菜单/按钮
       15. 验证列表/新增/修改/删除/字典回显/租户隔离
```

关键操作说明：

- **第 11 步的 SQL 必须先于第 12 步**：`generateFunction()` 只处理已存在的菜单编码。
- **第 13 步必须重新登录**：网关的 URL 权限与数据权限在登录时写入 Redis，直接执行 SQL 不会刷新 token 缓存；否则非 root 用户会 403。
- 如果只想让"功能点同步"自动补齐按钮/接口，可把 `menuSqlMode` 设为 `MENU_ONLY`，SQL 只插入菜单行；默认 `FULL` 更可控、可离线交付。

### 4.7 生成物目录树示例

以 `tb_demo_item`、目标模块 `user` 为例：

```text
tb_demo_item.zip
├── itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/
│   ├── controller/DemoItemController.java
│   ├── dbs/entity/DemoItem.java
│   ├── dbs/dao/DemoItemDao.java
│   ├── dbs/dao/mapper/DemoItemMapper.java
│   ├── pojo/DemoItemBO.java
│   ├── pojo/DemoItemVO.java
│   ├── service/DemoItemService.java
│   └── service/impl/DemoItemServiceImpl.java
├── itxinfei-ui/apps/web-admin/src/
│   ├── api/user/demoItem.ts
│   ├── views/system/demoItem/
│   │   ├── index.vue
│   │   ├── data.ts
│   │   └── modules/form.vue
│   └── locales/langs/
│       ├── zh-CN/gen_demo_item.json
│       └── en-US/gen_demo_item.json
├── sql/tb_demo_item_menu.sql
└── README.txt
```

### 4.8 菜单/权限 SQL 规则与样例

生成 SQL 采用"先查 code 再插入"的幂等写法，样例（节选）：

```sql
-- generated by itxinfei-gen
SET @client_id = (SELECT id FROM tb_core_client WHERE client_code = 'admin' AND delete_time = 0 LIMIT 1);
SET @parent_id = (SELECT id FROM tb_core_function WHERE code = 'SYSTEM' AND delete_time = 0 LIMIT 1);

-- 1. 菜单
INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000001, @client_id, '演示项', '演示项', 'DEMO_ITEM', @parent_id,
       '/core/demoItem', '/system/demoItem/index', 1, 0, 'carbon:data-table', '_self', 10,
       NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@parent_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @parent_id), '-1'))
FROM DUAL
WHERE @client_id IS NOT NULL AND @parent_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'DEMO_ITEM');

SET @menu_id = (SELECT id FROM tb_core_function WHERE code = 'DEMO_ITEM' AND delete_time = 0 LIMIT 1);

-- 2. 按钮/接口（示例：新增、列表）
INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000002, @client_id, '新增', '新增', 'DEMO_ITEM_ADD', @menu_id,
       '/core/demoItem/add', NULL, 0, 0, NULL, '_self', 0, NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'DEMO_ITEM_ADD');

INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000003, @client_id, '列表', '列表', 'DEMO_ITEM_LIST', @menu_id,
       '/core/demoItem/list', NULL, 2, 0, NULL, '_self', 0, NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'DEMO_ITEM_LIST');

-- 3. 顶级菜单映射：复制父菜单的映射
INSERT INTO tb_core_function_menu
  (id, function_id, menu_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), @menu_id, fm.menu_id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_function_menu fm
WHERE fm.function_id = @parent_id AND fm.delete_time = 0
  AND NOT EXISTS (SELECT 1 FROM tb_core_function_menu x
                  WHERE x.function_id = @menu_id AND x.menu_id = fm.menu_id);

-- 4. 角色授权（默认 ADMIN / 租户 000000）
INSERT IGNORE INTO tb_core_role_function
  (id, role_id, function_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), r.id, f.id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_role r
JOIN tb_core_function f
  ON f.code IN ('DEMO_ITEM', 'DEMO_ITEM_ADD', 'DEMO_ITEM_UPDATE',
                'DEMO_ITEM_DELETE', 'DEMO_ITEM_DETAIL', 'DEMO_ITEM_ENABLE', 'DEMO_ITEM_LIST')
WHERE r.alias = 'ADMIN' AND r.tenant_code = '000000' AND r.delete_time = 0;

-- 5. 可选：数据权限（注意 1.5 的契约缺口，当前不会真正过滤）
INSERT INTO tb_core_data_scope
  (id, menu_id, scope_code, scope_name, scope_field, scope_class, scope_column,
   scope_type, scope_value, all_role, note, create_user, create_time, update_user,
   update_time, create_org, delete_time)
SELECT 1840000000000000030, @menu_id, 'DEMO_ITEM_ORG', '演示项 [所在机构可见]', NULL,
       'com.itxinfei.user.dbs.dao.mapper.DemoItemMapper.selectPage', 'create_org', 3,
       'create_org = {orgId}', 0, NULL, 1, NOW(), 1, NOW(), NULL, 0
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_data_scope WHERE scope_code = 'DEMO_ITEM_ORG');
```

说明：

- `function_type`：0=按钮、1=菜单、2=接口；只有 0 会进入前端 `but/code`。
- `tb_core_function_menu` 依赖父菜单已有顶级菜单映射；没有则跳过并警告。父菜单可能映射到多个顶级菜单，此时示例中的 `SELECT` 会生成多行，因此映射/授权行使用 `UUID_SHORT()` 占位；实际实现也可为每行渲染固定的 `KeyGenerators.flexId()`。
- 如果目标角色还没有该顶级菜单权限，生成器还应追加 `tb_core_role_menu` 的 `INSERT ... SELECT ... WHERE NOT EXISTS`（按 `role_id + menu_id` 去重）。
- `scope_class` 目前是 Mapper 方法全限定名（与现有数据权限表单一致）；`scope_field` 未使用。
- 所有 ID 是生成时分配的雪花值，重复执行不会重复插入；`@menu_id` 用 code 反查，保证引用的是数据库真实 ID。

### 4.9 生成器自身安装 SQL

生成器页面/接口也需要菜单与权限。实现时新增 `sql/gen_menu.sql`（不修改 `sql/mysql_create_core.sql`）：

- 菜单：`SYSTEM_GEN`，`function_type=1`，`url=/core/gen`，`route=/system/gen/index`，父菜单 `SYSTEM`；
- 接口：`SYSTEM_GEN_CONFIG`、`SYSTEM_GEN_TABLE`、`SYSTEM_GEN_TABLE_DETAIL`（INTERFACE）；
- 按钮：`SYSTEM_GEN_PREVIEW`、`SYSTEM_GEN_DOWNLOAD`（BTN）；
- 顶级菜单映射与 ADMIN 角色授权，写法同 4.8。

初始化步骤：执行 SQL → 功能点同步 → 重新登录 → 系统设置下出现"代码生成"。

### 4.10 配置项

```yaml
spring:
  freemarker:
    enabled: false   # 兜底关闭视图自动配置，仅使用库内模板

itxinfei:
  gen:
    enabled: true
    author: itxinfei
    input-suffix: BO
    default-client-code: admin
    default-parent-menu-code: SYSTEM
    excluded-table-prefixes:
      - tb_core_
      - tb_log_
      - tb_resource_
      - tb_ai_
    excluded-tables:
      - undo_log
    max-preview-files: 40
    allowed-modules:
      - name: system
        package-name: com.itxinfei.system
        api-prefix-env: VITE_SYSTEM_PREFIX_URL
        api-base: /core
        view-dir: system
      - name: user
        package-name: com.itxinfei.user
        api-prefix-env: VITE_USER_PREFIX_URL
        api-base: /core
        view-dir: system
      - name: resource
        package-name: com.itxinfei.resource
        api-prefix-env: VITE_RESOURCE_PREFIX_URL
        api-base: /resource
        view-dir: resource
```

生产环境建议在 Nacos 中把 `itxinfei.gen.enabled` 设为 `false`，或从 `itxinfei-system` 移除 `itxinfei-gen` 依赖。

---

## 5. 实施拆分

### 5.1 任务顺序与依赖

后端（建议顺序）：

| 编号 | 任务 | 依赖 | 产出 |
| --- | --- | --- | --- |
| B1 | 新建 `itxinfei-gen` 模块、pom、`GenProperties/GenConfiguration`、FreeMarker Bean | 无 | 可编译空模块 |
| B2 | `MetadataReader`：表/列/唯一索引读取、类型映射、排除表、表名校验 | B1 | 元数据 API 可用 |
| B3 | 生成模型与命名工具（`GenTable/GenColumn/GenConfig/NameUtils`） | B2 | 统一上下文 |
| B4 | 后端模板：Entity/Mapper/DAO/Service/Impl/BO/VO/Controller | B3 | 后端代码可生成 |
| B5 | 前端模板：api/index/data/form/locale | B3 | 前端代码可生成 |
| B6 | SQL 模板：菜单/按钮/接口/角色/顶级菜单/数据权限（幂等） | B3 | SQL 可生成 |
| B7 | `GenController` + `GenService`：config/list/detail/preview/download + zip + 安全校验 | B4-B6 | API 闭环 |
| B8 | `@Function` 权限注解、生成器自身菜单 SQL、开关/配置 | B7 | 可授权访问 |
| B9 | 全仓回归 + 三种样例表端到端验证 | B8 | 验收 |

前端（可与 B4-B6 并行，接口契约冻结后开始）：

| 编号 | 任务 | 依赖 | 产出 |
| --- | --- | --- | --- |
| F1 | `api/system/gen.ts` + 类型定义 | B7 契约 | 前端 API |
| F2 | 生成器页面：表列表、配置表单、预览抽屉、下载 | F1 | `views/system/gen` |
| F3 | 生成器菜单/权限码接入（`v-access`） | B8 | 页面可访问 |
| F4 | 端到端联调：选表→预览→下载→落库→页面可用 | F2/F3/B9 | 验收 |

### 5.2 关键验收点

- 生成器模块单独 `mvn -pl itxinfei-upms/itxinfei-gen -am -DskipTests package` 通过；
- 全仓 `mvn -DskipTests clean package` 通过（新增模块 + system 依赖变更，必须回归）；
- 单体 `itxinfei-boot` 启动后 `/itxinfei-system/core/gen/config` 可访问；
- 微服务形态经网关 `/itxinfei-system/core/gen/*` 可访问；
- 生成代码在目标模块编译通过；
- 三张样例表覆盖：普通表、带字典表、带状态字段表（可选再加无 `tenant_code` 表验证警告）。

### 5.3 回归与兼容性检查

- 根 `pom.xml` 的 Jackson 2 / log4j / Seata 锁定无 diff；
- `itxinfei-core-*`、`itxinfei-common`、`itxinfei-api` 无 diff；
- 现有 Controller/Service/前端页面无 diff；
- 新增依赖只有 FreeMarker（版本由 BOM 管理），无其他传递依赖升级；
- 生成器默认不写库、不执行 SQL、不修改工程文件。

---

## 6. 工作量估算（规模）

> 按"文件数/代码行数/复杂度"评估，不折算工期；工期需结合团队人均产出与联调环境另行排期。

| 任务 | 新增/修改文件 | 预计代码行 | 复杂度 | 依赖 |
| --- | --- | --- | --- | --- |
| B1 模块骨架 + 配置 | 5 | 250-350 | 低 | 无 |
| B2 元数据读取 + 类型映射 | 3 | 350-500 | 中 | B1 |
| B3 模型/命名/上下文 | 5 | 250-350 | 低 | B2 |
| B4 后端模板（8 个） | 8 | 500-700 | 中高 | B3 |
| B5 前端模板（5 个） | 5 | 400-550 | 中 | B3 |
| B6 SQL 模板（1 个） | 1 | 200-300 | 高 | B3 |
| B7 预览/下载/zip/安全 | 3 | 350-450 | 中 | B4-B6 |
| B8 权限/安装 SQL/配置 | 2 | 100-150 | 低 | B7 |
| B9 回归与验证 | 0 | 100-200（修复） | 中 | B8 |
| F1 前端 API/类型 | 2 | 150-200 | 低 | B7 |
| F2 生成器页面 | 4 | 500-700 | 中高 | F1 |
| F3 菜单/权限接入 | 1 | 50-100 | 低 | B8 |
| F4 联调 | 0 | 100-200（修复） | 中 | 全部 |
| **合计** | **约 37-39** | **约 3,300-4,700** | 中高 | - |

规模判断：这是"一个开发工具 + 一套模板 + 一个管理页面"的中等体量改造；真正的工作量在**模板与本仓规范对齐**（B4/B5/B6）和**端到端验证**（B9/F4），而不是元数据读取。

---

## 7. 风险与兼容性

### 7.1 数据权限契约缺口（高）

- 现象与证据见 1.5：`DataScopeDTO` 无 `scopeTables`，`DataScopeHandler` 依赖 `scopeTables`，导致过滤条件不生效。
- 影响：本期生成的 `tb_core_data_scope` 记录、`create_org` 字段都不会产生实际过滤；如果对用户宣称"数据权限已打通"，会造成误解。
- 处理：本期只做"字段 + SQL 就绪 + 风险提示"；修复单独立项，需评审是否修改 `itxinfei-api` 的 `DataScopeDTO`（公共契约）。建议在生成器预览页和 README 中显式标注。
- 验证提醒：root 在 `DataScopeHandler` 中直接跳过数据权限（`userDto.isRoot()` 分支），**必须用普通角色验证**，不要用 root 得出结论。

### 7.2 菜单/权限缓存与重新登录（高，操作风险）

- 直接执行 SQL 不会清 `FUNCTION_KEY` 缓存，也不会刷新 token 中的 URL/数据权限缓存。
- 必须执行"功能点同步"（会清缓存）并重新登录；否则非 root 用户 403。
- 生成器 README 与页面提示都要写清楚。

### 7.3 菜单编码/URL 冲突（中）

- `tb_core_function.code` 全局唯一；生成前必须查重并阻断/警告。
- 同一张表重复生成时要复用 code；不要改菜单编码，否则会生成第二套菜单。
- `url` 必须与 Controller `@RequestMapping` 完全一致，否则网关鉴权匹配不到。

### 7.4 SQL 幂等与 FK 顺序（中）

- `tb_core_function_menu.menu_id` 外键指向 `tb_core_top_menu`、`function_id` 指向 `tb_core_function`；必须先插菜单，再插映射。
- `tb_core_data_scope.menu_id` 外键指向 `tb_core_function`；必须后插。
- 使用 `WHERE NOT EXISTS`/`INSERT IGNORE` + code 反查，避免重复执行产生重复行。
- 若父菜单不存在或没有顶级菜单映射，生成 SQL 要给出注释/警告，不能静默失败。

### 7.5 FreeMarker 数值格式化（中）

- 雪花 ID 是 19 位 Long，FreeMarker 默认可能输出千分位；必须 `numberFormat="computer"` 或 `?c`，否则 SQL/Java 中的 ID 非法。

### 7.6 FreeMarker 自动配置副作用（低）

- 仅引入 `freemarker` 库时，若 classpath 中存在 Boot 的 FreeMarker 自动配置，可能注册视图解析器；设置 `spring.freemarker.enabled=false` 兜底。
- 若 Boot 4 的模块化自动配置未引入 FreeMarker 模块，则该配置无副作用。

### 7.7 租户字段缺失（中）

- 表没有 `tenant_code` 时，租户插件可能追加不存在的列条件；生成器必须阻断或要求加入 `itxinfei.tenant.exclude-tables`。
- 非租户模式实体继承 `BaseEntity`，并在 README 中提示配置排除表。

### 7.8 生成代码编译风险（中）

- 包名/导入/泛型/注解处理器（Lombok、mybatis-flex-processor）必须与目标模块一致；模板需用样例表实际编译验证。
- 不依赖 `TableDef` 可降低首次编译顺序风险；如后续生成 join，再显式使用。

### 7.9 前端 ID 精度（中）

- 后端 Long 已序列化为字符串（[ItxinfeiJacksonConfig.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-boot/src/main/java/com/itxinfei/core/boot/config/ItxinfeiJacksonConfig.java#L86-L97)），生成的前端类型必须用 `string`，不要用 `number`。

### 7.10 新增模块与单体打包（低）

- 新增 `itxinfei-gen` 会进入 system 的依赖树，进而进入 boot 单体包；必须跑全仓 `mvn -DskipTests clean package`，并验证 boot 启动后 `/itxinfei-system/core/gen/*` 可访问。

### 7.11 Nacos 配置不在仓库（中）

- `docs/config/` 被 gitignore，Nacos 配置需在实际环境补 `spring.freemarker.enabled=false` 与 `itxinfei.gen.*`；仓库内只改 `itxinfei-system/application.yml` 的本地兜底。
- 若 Nacos 配置覆盖本地，务必同步，否则开关/模块列表不生效。

### 7.12 演示模式（低）

- `VITE_DEMO_MODE=true` 时前端走 mock，生成器接口未接入 mock；生成器页面应在真实后端模式使用，或在 mock 层显式排除/提示。

### 7.13 安全暴露（中）

- 生成器能读取库表结构并生成代码，属于开发期工具；必须：
  - `itxinfei.gen.enabled` 开关；
  - `SYSTEM_GEN` 菜单 + 权限码，默认只授权 ADMIN/root；
  - 表名白名单校验、禁止把请求参数拼 SQL；
  - 不执行生成 SQL、不写工程、不返回数据库连接信息；
  - 生产环境建议关闭或移除依赖。

### 7.14 兼容性结论

- Spring Boot 保持 4.0.10；不新增/修改根 `pom.xml` 版本属性与 BOM 锁定；
- JDK 25 与 FreeMarker 2.3.x 兼容；
- MyBatis-Flex 1.11.8 使用方式不变；
- 不侵入 `itxinfei-core-*`、`itxinfei-common`、`itxinfei-api`；
- 现有接口、表结构、菜单数据不变；生成器只读元数据，SQL 为可选、幂等、人工执行。

---

## 8. 验收清单

- [ ] `itxinfei-gen` 模块可独立编译，全仓 `mvn -DskipTests clean package` 通过。
- [ ] 生成器页面可在系统设置下打开，root 与 ADMIN（已授权）可访问，未授权角色 403。
- [ ] 表清单默认排除 `tb_core_*`、`tb_log_*`、`tb_resource_*`、`tb_ai_*`、`undo_log`。
- [ ] 选表后能看到列注释、类型、主键、可空、唯一索引，并能配置列表/查询/表单/字典。
- [ ] 预览返回完整文件树与内容，包含 8 个 Java 文件、4 个前端文件、2 个语言片段、1 个 SQL、1 个 README。
- [ ] zip 路径正确、无绝对路径/`..`，解压后可直接放入仓库对应目录。
- [ ] 生成代码在目标模块编译通过；Controller 只做参数与 `R` 包装，业务在 Service。
- [ ] 生成页面出现在选定父菜单下，路由/组件路径正确；列表分页、查询、增删改、详情可用。
- [ ] 字典字段列表回显 `params`，表单/搜索下拉正常。
- [ ] 租户用户只能看到本租户数据；root 可见全部。
- [ ] 菜单 SQL 重复执行不产生重复行；父菜单/顶级菜单映射正确。
- [ ] 执行 SQL → 功能点同步 → 重新登录后，ADMIN 权限正常；未授权时 403。
- [ ] 现有业务页面/接口无回归；根 `pom.xml` 版本锁定无 diff。
- [ ] 文档明确标注数据权限缺口与后续修复计划。

---

## 9. 后续演进（不在本期）

1. 数据权限契约修复：为 `DataScopeDTO` 增加 `scopeTables`（或等价机制），让 `tb_core_data_scope.scope_field` 真正参与过滤；需要架构评审。
2. 生成器配置持久化：`tb_gen_table/tb_gen_column`，支持历史配置、重复生成、增量更新。
3. 主子表/树表生成：`parent_id` 树、关联查询、级联保存。
4. 导入导出：Excel 模板、批量导入、导出。
5. 直接写入工程/CLI：本地开发模式提供 `gen-cli`，服务端仍保持 zip。
6. 在线执行菜单 SQL（需强审计与权限）。
7. 多数据源/多方言（PostgreSQL、达梦等）。
8. 模板可定制：按模块覆盖模板、模板版本管理。
9. 字段级权限、按钮级数据权限、审批流。
10. 生成审计日志（复用 `@OperateLog` 的 `GENCODE` 业务类型）。
11. 英文翻译与多语言完善。
12. 生成代码差异对比/合并（避免覆盖人工修改）。

---

## 附录 A 现有表字段速查

- `tb_core_function`：`id/client_id/function_name/alias/code/parent_id/url/route/function_type/is_hide/icon/target/sort/remark/moude_summary/operate_instruction/function_level/create_user/create_time/update_user/update_time/delete_time/create_org/ancestor_id`；`code` 唯一。
- `tb_core_function_menu`：`id/function_id/menu_id/create_user/create_time/update_user/update_time/delete_time/create_org`；无业务唯一键。
- `tb_core_role_function`：`id/role_id/function_id/...`；唯一 `(role_id,function_id)`。
- `tb_core_role_menu`：`id/role_id/menu_id/...`；无业务唯一键。
- `tb_core_data_scope`：`id/menu_id/scope_code/scope_name/scope_field/scope_class/scope_column/scope_type/scope_value/all_role/note/...`；`scope_code` 唯一。
- `tb_core_client`：`id/name/client_code/client_secret/...`；`client_code` 唯一。
- `tb_core_role`：`id/alias/name/parent_id/.../tenant_code`；`alias` 非唯一。
- `tb_core_dict`：`id/dict_type_code/code/name/locale/is_stop/parent_id/sort_num/.../tenant_code`。

## 附录 B 可选持久化表 DDL（不在本期）

若后续需要保存导入记录，建议新增（需遵守 `tenant_code` 约定并纳入升级脚本）：

```sql
CREATE TABLE `tb_gen_table` (
  `id` bigint NOT NULL COMMENT '主键',
  `table_name` varchar(100) NOT NULL COMMENT '表名',
  `table_comment` varchar(255) DEFAULT NULL COMMENT '表注释',
  `module_name` varchar(50) NOT NULL COMMENT '目标模块',
  `class_name` varchar(100) NOT NULL COMMENT '类名',
  `menu_code` varchar(64) NOT NULL COMMENT '菜单编码',
  `config_json` json DEFAULT NULL COMMENT '生成配置',
  `create_user` bigint NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_user` bigint NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_time` bigint NOT NULL DEFAULT '0',
  `create_org` bigint DEFAULT NULL,
  `tenant_code` varchar(6) NOT NULL DEFAULT '000000',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_gen_table_name` (`table_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成表配置';

CREATE TABLE `tb_gen_column` (
  `id` bigint NOT NULL COMMENT '主键',
  `table_id` bigint NOT NULL COMMENT '表配置ID',
  `column_name` varchar(100) NOT NULL COMMENT '列名',
  `column_comment` varchar(255) DEFAULT NULL COMMENT '列注释',
  `java_field` varchar(100) NOT NULL COMMENT 'Java 字段',
  `java_type` varchar(50) NOT NULL COMMENT 'Java 类型',
  `query_type` varchar(20) DEFAULT NULL COMMENT '查询方式',
  `query_flag` tinyint(1) NOT NULL DEFAULT '0',
  `list_flag` tinyint(1) NOT NULL DEFAULT '0',
  `form_flag` tinyint(1) NOT NULL DEFAULT '0',
  `form_component` varchar(50) DEFAULT NULL COMMENT '表单组件',
  `dict_type_code` varchar(50) DEFAULT NULL COMMENT '字典类型',
  `required` tinyint(1) NOT NULL DEFAULT '0',
  `create_user` bigint NOT NULL DEFAULT '1',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_user` bigint NOT NULL DEFAULT '1',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delete_time` bigint NOT NULL DEFAULT '0',
  `create_org` bigint DEFAULT NULL,
  `tenant_code` varchar(6) NOT NULL DEFAULT '000000',
  PRIMARY KEY (`id`),
  KEY `idx_gen_column_table` (`table_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成列配置';
```

## 附录 C 参考文件

- 菜单/权限 DDL：[mysql_create_core.sql](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L277-L306)、[function_menu](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L512-L527)、[role_function](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L721-L734)、[data_scope](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L81-L103)、[tenant](file:///workspace/itxinfei-cloud-90ms8ed0/sql/mysql_create_core.sql#L1069-L1088)
- 权限注解与同步：[FunctionGenerate.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-auth/src/main/java/com/itxinfei/core/auth/config/FunctionGenerate.java#L41-L75)、[FunctionController.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/controller/function/FunctionController.java#L147-L154)、[CoreFunctionServiceImpl.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-system/src/main/java/com/itxinfei/system/service/role/impl/CoreFunctionServiceImpl.java#L313-L380)
- 网关鉴权：[AuthFilter.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-gateway/src/main/java/com/itxinfei/gateway/filter/AuthFilter.java#L69-L137)
- MyBatis-Flex 配置：[MybatisFlexConfig.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/config/MybatisFlexConfig.java#L108-L170)、[Wrappers.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/support/Wrappers.java#L21-L61)、[SqlWrapper.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/support/SqlWrapper.java#L31-L94)
- 租户：[TenantEntity.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/entity/TenantEntity.java#L15-L26)、[TenantContextHolderFilter.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/tenant/TenantContextHolderFilter.java#L33-L57)
- 数据权限：[DataScopeHandler.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/datascope/handler/DataScopeHandler.java#L50-L57)、[DataScopeDTO.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-api/itxinfei-system-api/src/main/java/com/itxinfei/system/api/dto/DataScopeDTO.java#L13-L35)、[TokenUtil.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-auth/src/main/java/com/itxinfei/auth/utils/TokenUtil.java#L156-L189)
- 字典：[Dict.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/dictbind/annotation/Dict.java#L12-L27)、[DictBindInterceptor.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-core/itxinfei-core-dbs/src/main/java/com/itxinfei/core/dbs/dictbind/interceptor/DictBindInterceptor.java#L36-L76)
- 后端范式：[PostController.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/controller/PostController.java#L46-L136)、[CorePostDao.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/dbs/dao/CorePostDao.java#L28-L55)、[CorePostServiceImpl.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/service/impl/CorePostServiceImpl.java#L35-L82)
- 前端范式：[post/index.vue](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/views/system/post/index.vue#L66-L136)、[post/data.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/views/system/post/data.ts#L8-L128)、[post/form.vue](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/views/system/post/modules/form.vue#L84-L118)、[router/access.ts](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-ui/apps/web-admin/src/router/access.ts#L42-L84)
- 单体前缀：[AppConstant.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-common/src/main/java/com/itxinfei/common/constants/AppConstant.java#L56-L87)、[ServicePathPrefixConfiguration.java](file:///workspace/itxinfei-cloud-90ms8ed0/itxinfei-boot/src/main/java/com/itxinfei/boot/config/ServicePathPrefixConfiguration.java#L19-L26)
