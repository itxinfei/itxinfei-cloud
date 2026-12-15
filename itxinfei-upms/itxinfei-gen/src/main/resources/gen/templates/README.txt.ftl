代码生成物说明
=====================================================================
表名：${config.tableName}
说明：${config.tableComment}
目标模块：itxinfei-${config.module.name}
生成时间：${.now?string("yyyy-MM-dd HH:mm:ss")}

一、文件清单
  1. 后端（放入仓库对应目录）
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/dbs/entity/${config.className}.java
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/dbs/dao/mapper/${config.className}Mapper.java
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/dbs/dao/${config.className}Dao.java
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/service/${config.className}Service.java
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/service/impl/${config.className}ServiceImpl.java
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/pojo/${config.className}${config.inputSuffix}.java
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/pojo/${config.className}VO.java
     ${config.moduleRoot}/src/main/java/${config.packageName?replace(".", "/")}/controller/${config.className}Controller.java
  2. 前端
     itxinfei-ui/apps/web-admin/src/api/${config.module.name}/${config.entityVar}.ts
     itxinfei-ui/apps/web-admin/src/views/${config.viewDir}/${config.entityVar}/index.vue
     itxinfei-ui/apps/web-admin/src/views/${config.viewDir}/${config.entityVar}/data.ts
     itxinfei-ui/apps/web-admin/src/views/${config.viewDir}/${config.entityVar}/modules/form.vue
     itxinfei-ui/apps/web-admin/src/locales/langs/zh-CN/gen_${config.snakeName}.json
     itxinfei-ui/apps/web-admin/src/locales/langs/en-US/gen_${config.snakeName}.json
  3. SQL
     sql/${config.tableName}_menu.sql

二、使用步骤
  1. 将文件按上述路径解压到仓库根目录（不要在容器内直接写工程）。
  2. 编译目标模块：mvn -pl itxinfei-upms/itxinfei-${config.module.name} -am -DskipTests clean package
  3. 执行 sql/${config.tableName}_menu.sql（MySQL，可重复执行）。
  4. 系统设置 -> 菜单管理 -> 功能点同步（清理功能缓存）。
  5. 重新登录（刷新 token 内的 URL 权限与数据权限缓存）。
  6. 角色管理给目标角色分配菜单与按钮：${config.menuCode} / ${config.menuCode}_ADD / ${config.menuCode}_UPDATE / ${config.menuCode}_DELETE / ${config.menuCode}_DETAIL<#if config.enableSwitch> / ${config.menuCode}_ENABLE</#if>
  7. 验证列表、分页、查询、新增、修改、删除<#if config.dictColumns?size gt 0>、字典回显</#if>。

三、必读注意事项
<#if config.tenant>
  1. 实体继承 TenantEntity，依赖全局 tenant_code 租户隔离，请勿在业务代码手写租户条件。
<#else>
  1. 当前为非租户模式（实体继承 BaseEntity），请确认该表已加入 itxinfei.tenant.exclude-tables。
</#if>
  2. 菜单编码 ${config.menuCode} 全局唯一；重新生成时保持编码不变，避免产生第二套菜单。
  3. Controller 只做参数接收与 R 包装，业务逻辑在 Service；修改后请补充单元测试。
  4. 数据权限：本期只生成 create_org 字段约定与可选 tb_core_data_scope SQL。由于 DataScopeDTO 缺少 scopeTables，
     现有数据权限链路不会真正过滤数据，请勿据此对外承诺数据隔离已生效；修复需单独立项评审。
  5. 前端 Long 统一按 string 处理（后端 Long 序列化为字符串），不要改成 number。
  6. 重新生成会覆盖同名文件，请先比对已有文件或提交 Git 后再覆盖。

四、警告
<#if config.table.uniqueColumn??>
  已按唯一列 ${config.table.uniqueColumn} 生成新增/修改的唯一性校验。
<#else>
  未检测到单列唯一索引，未生成唯一性校验，请在 Service 中补充。
</#if>
<#if !config.enableSwitch>
  未生成启停接口与启停按钮。
</#if>
