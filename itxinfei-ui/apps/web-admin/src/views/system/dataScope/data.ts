import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemDataScopeApi } from '#/api/system/dataScope';

import { $t } from '#/locales';

/** 主表格（菜单树）搜索表单 */
export function useMenuFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'functionName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.menu.functionName')]),
      },
      label: $t('system.menu.functionName'),
    },
    {
      component: 'Input',
      fieldName: 'code',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.menu.code')]),
      },
      label: $t('system.menu.code'),
    },
  ];
}

/** 抽屉内数据权限列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'scopeName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.dataScope.scopeName')]),
      },
      label: $t('system.dataScope.scopeName'),
    },
    {
      component: 'Input',
      fieldName: 'scopeCode',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.dataScope.scopeCode')]),
      },
      label: $t('system.dataScope.scopeCode'),
    },
  ];
}

/** 主表格（菜单树）列配置 — 与Vue2 table/system/dataScope.js 对齐 */
export function useMenuColumns(
  onActionClick: OnActionClickFn<SystemDataScopeApi.MenuItem>,
): VxeTableGridOptions<SystemDataScopeApi.MenuItem>['columns'] {
  return [
    {
      align: 'left',
      field: 'functionName',
      fixed: 'left',
      title: $t('system.menu.functionName'),
      treeNode: true,
      slots: { default: 'functionName' },
    },
    {
      align: 'center',
      field: 'alias',
      title: $t('system.menu.alias'),
    },
    {
      align: 'center',
      field: 'code',
      cellRender: { name: 'CellTag' },
      title: $t('system.menu.code'),
    },
    {
      align: 'center',
      field: 'route',
      title: $t('system.menu.route'),
    },
    {
      align: 'center',
      field: 'url',
      title: $t('system.menu.url'),
    },
    {
      cellRender: {
        attrs: {
          nameField: 'functionName',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            show: (row: SystemDataScopeApi.MenuItem) => row.isData,
            accessCode: 'SYSTEM_DATASCOPE_LISTPAGE',
            code: 'config',
            text: $t('system.dataScope.configBtn'),
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.dataScope.operation'),
      width: 150,
    },
  ];
}

/** 抽屉内数据权限列表的表格列配置 */
export function useColumns(
  onActionClick: OnActionClickFn<SystemDataScopeApi.DataScope>,
): VxeTableGridOptions<SystemDataScopeApi.DataScope>['columns'] {
  return [
    {
      align: 'center',
      field: 'checkbox',
      fixed: 'left',
      type: 'checkbox',
      width: 50,
    },
    {
      align: 'center',
      field: 'scopeName',
      title: $t('system.dataScope.scopeName'),
      minWidth: 150,
    },
    {
      align: 'center',
      field: 'scopeCode',
      title: $t('system.dataScope.scopeCode'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'scopeType',
      title: $t('system.dataScope.scopeType'),
      minWidth: 120,
      slots: { default: 'scopeType' },
    },
    {
      align: 'center',
      field: 'allRole',
      cellRender: {
        name: 'CellTag',
      },
      title: $t('system.dataScope.allRole'),
      width: 120,
    },
    {
      align: 'center',
      field: 'note',
      title: $t('system.dataScope.remark'),
      minWidth: 150,
      showOverflow: true,
    },
    {
      cellRender: {
        attrs: {
          nameField: 'scopeName',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'SYSTEM_DATASCOPE_COPY',
            code: 'copy',
            text: $t('system.dataScope.copy'),
          },
          {
            accessCode: 'SYSTEM_DATASCOPE_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_DATASCOPE_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.dataScope.operation'),
      width: 150,
    },
  ];
}
