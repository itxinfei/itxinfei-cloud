-- =====================================================================
-- 由 itxinfei-gen 生成，表：${config.tableName}
-- 生成时间：${.now?string("yyyy-MM-dd HH:mm:ss")}
-- 执行顺序：执行本文件 -> 菜单管理「功能点同步」-> 重新登录 -> 角色授权
-- 幂等说明：所有语句按 code / 唯一键判重，可重复执行
-- =====================================================================

SET @client_id = (SELECT id FROM tb_core_client WHERE client_code = '${config.clientCode}' AND delete_time = 0 LIMIT 1);
SET @parent_id = (SELECT id FROM tb_core_function WHERE code = '${config.parentMenuCode}' AND delete_time = 0 LIMIT 1);

-- 1. 菜单
INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT ${functions[0].id?c}, @client_id, '${functions[0].sqlName}', '${functions[0].sqlName}', '${functions[0].code}', @parent_id,
       '${functions[0].url}', '${config.menuRoute}', 1, 0, '${config.icon}', '_self', ${functions[0].sort?c},
       NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@parent_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @parent_id), '-1'))
FROM DUAL
WHERE @client_id IS NOT NULL AND @parent_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = '${functions[0].code}');

SET @menu_id = (SELECT id FROM tb_core_function WHERE code = '${config.menuCode}' AND delete_time = 0 LIMIT 1);
<#if functions?size gt 1>

-- 2. 按钮与接口
<#list functions as function>
<#if function.functionType != 1>
-- ${function_index + 1}. ${function.name}
INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT ${function.id?c}, @client_id, '${function.sqlName}', '${function.sqlName}', '${function.code}', @menu_id,
       '${function.url}', NULL, ${function.functionType?c}, 0, NULL, '_self', 0,
       NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = '${function.code}');

</#if>
</#list>
</#if>

-- 3. 顶级菜单映射：复制父菜单的映射关系
INSERT INTO tb_core_function_menu
  (id, function_id, menu_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), @menu_id, fm.menu_id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_function_menu fm
WHERE @menu_id IS NOT NULL AND fm.function_id = @parent_id AND fm.delete_time = 0
  AND NOT EXISTS (SELECT 1 FROM tb_core_function_menu x
                  WHERE x.function_id = @menu_id AND x.menu_id = fm.menu_id);

-- 4. 角色授权（默认按配置的角色别名与租户）
INSERT IGNORE INTO tb_core_role_function
  (id, role_id, function_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), r.id, f.id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_role r
JOIN tb_core_function f ON f.code IN (<#list functions as function>'${function.code}'<#if function_has_next>, </#if></#list>)
WHERE r.alias IN (<#list config.options.grantRoles as role>'${role}'<#if role_has_next>, </#if></#list>)
  AND r.tenant_code = '${config.options.grantTenantCode}' AND r.delete_time = 0;

-- 5. 角色顶级菜单授权
INSERT INTO tb_core_role_menu
  (id, role_id, menu_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), r.id, fm.menu_id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_role r
JOIN tb_core_function_menu fm ON fm.function_id = @menu_id AND fm.delete_time = 0
WHERE r.alias IN (<#list config.options.grantRoles as role>'${role}'<#if role_has_next>, </#if></#list>)
  AND r.tenant_code = '${config.options.grantTenantCode}' AND r.delete_time = 0
  AND NOT EXISTS (SELECT 1 FROM tb_core_role_menu rm WHERE rm.role_id = r.id AND rm.menu_id = fm.menu_id);
<#if config.options.dataScope>

-- 6. 可选：数据权限（注意：DataScopeDTO 契约缺口修复前不会真正过滤数据）
INSERT INTO tb_core_data_scope
  (id, menu_id, scope_code, scope_name, scope_field, scope_class, scope_column,
   scope_type, scope_value, all_role, note, create_user, create_time, update_user,
   update_time, create_org, delete_time)
SELECT ${functions[0].id?c}, @menu_id, '${dataScopeCode}', CONCAT(${menuNameSql}, ' [所在机构可见]'), NULL,
       '${dataScopeClass}', 'create_org', 3, 'create_org = {orgId}', 0, NULL, 1, NOW(), 1, NOW(), NULL, 0
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_data_scope WHERE scope_code = '${dataScopeCode}');
</#if>

-- 执行完成后：
-- 1) 系统设置 -> 菜单管理 -> 功能点同步（清理功能缓存）
-- 2) 重新登录（刷新 token 内的 URL 权限与数据权限缓存）
-- 3) 目标角色如未授权，请在角色管理中手工分配
