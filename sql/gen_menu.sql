-- =====================================================================
-- 代码生成器（itxinfei-gen）菜单与权限初始化
-- 说明：脚本幂等，重复执行不会产生重复数据
-- 执行顺序：执行本文件 -> 菜单管理「功能点同步」-> 重新登录
-- =====================================================================

SET @client_id = (SELECT id FROM tb_core_client WHERE client_code = 'admin' AND delete_time = 0 LIMIT 1);
SET @parent_id = (SELECT id FROM tb_core_function WHERE code = 'SYSTEM' AND delete_time = 0 LIMIT 1);

-- 1. 菜单：系统设置 -> 代码生成
INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000101, @client_id, '代码生成', '代码生成', 'SYSTEM_GEN', @parent_id,
       '/core/gen', '/system/gen/index', 1, 0, 'carbon:code', '_self', 90,
       '直读 information_schema 生成后端 CRUD、菜单 SQL 与前端页面', 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@parent_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @parent_id), '-1'))
FROM DUAL
WHERE @client_id IS NOT NULL AND @parent_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'SYSTEM_GEN');

SET @menu_id = (SELECT id FROM tb_core_function WHERE code = 'SYSTEM_GEN' AND delete_time = 0 LIMIT 1);

-- 2. 接口
INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000102, @client_id, '生成器配置', '生成器配置', 'SYSTEM_GEN_CONFIG', @menu_id,
       '/core/gen/config', NULL, 2, 0, NULL, '_self', 0, NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'SYSTEM_GEN_CONFIG');

INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000103, @client_id, '表清单', '表清单', 'SYSTEM_GEN_TABLE', @menu_id,
       '/core/gen/table/list', NULL, 2, 0, NULL, '_self', 0, NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'SYSTEM_GEN_TABLE');

INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000104, @client_id, '表详情', '表详情', 'SYSTEM_GEN_TABLE_DETAIL', @menu_id,
       '/core/gen/table/*', NULL, 2, 0, NULL, '_self', 0, NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'SYSTEM_GEN_TABLE_DETAIL');

-- 3. 按钮
INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000105, @client_id, '预览', '预览', 'SYSTEM_GEN_PREVIEW', @menu_id,
       '/core/gen/preview', NULL, 0, 0, NULL, '_self', 0, NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'SYSTEM_GEN_PREVIEW');

INSERT INTO tb_core_function
  (id, client_id, function_name, alias, code, parent_id, url, route, function_type,
   is_hide, icon, target, sort, remark, create_user, create_time, update_user, update_time,
   delete_time, create_org, ancestor_id)
SELECT 1840000000000000106, @client_id, '下载', '下载', 'SYSTEM_GEN_DOWNLOAD', @menu_id,
       '/core/gen/download', NULL, 0, 0, NULL, '_self', 0, NULL, 1, NOW(), 1, NOW(), 0, NULL,
       CONCAT(@menu_id, ',', IFNULL((SELECT ancestor_id FROM tb_core_function WHERE id = @menu_id), '-1'))
FROM DUAL
WHERE @menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'SYSTEM_GEN_DOWNLOAD');

-- 4. 顶级菜单映射：复制父菜单（SYSTEM）的映射
INSERT INTO tb_core_function_menu
  (id, function_id, menu_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), @menu_id, fm.menu_id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_function_menu fm
WHERE @menu_id IS NOT NULL AND fm.function_id = @parent_id AND fm.delete_time = 0
  AND NOT EXISTS (SELECT 1 FROM tb_core_function_menu x
                  WHERE x.function_id = @menu_id AND x.menu_id = fm.menu_id);

-- 5. 角色授权（默认 ADMIN / 租户 000000）
INSERT IGNORE INTO tb_core_role_function
  (id, role_id, function_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), r.id, f.id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_role r
JOIN tb_core_function f ON f.code IN ('SYSTEM_GEN', 'SYSTEM_GEN_CONFIG', 'SYSTEM_GEN_TABLE',
                                      'SYSTEM_GEN_TABLE_DETAIL', 'SYSTEM_GEN_PREVIEW', 'SYSTEM_GEN_DOWNLOAD')
WHERE r.alias = 'ADMIN' AND r.tenant_code = '000000' AND r.delete_time = 0;

INSERT INTO tb_core_role_menu
  (id, role_id, menu_id, create_user, create_time, update_user, update_time, delete_time, create_org)
SELECT UUID_SHORT(), r.id, fm.menu_id, 1, NOW(), 1, NOW(), 0, NULL
FROM tb_core_role r
JOIN tb_core_function_menu fm ON fm.function_id = @menu_id AND fm.delete_time = 0
WHERE r.alias = 'ADMIN' AND r.tenant_code = '000000' AND r.delete_time = 0
  AND NOT EXISTS (SELECT 1 FROM tb_core_role_menu rm WHERE rm.role_id = r.id AND rm.menu_id = fm.menu_id);
