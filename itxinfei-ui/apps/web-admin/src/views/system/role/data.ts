import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemRoleApi } from '#/api/system/role';

import { getDict } from '#/api/system/dict';
import { tenantSelect } from '#/api/system/tenant';
import { $t } from '#/locales';
import { disabledTenant } from '#/utils/tenant';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'ApiSelect',
      fieldName: 'tenantCode_eq',
      hide: disabledTenant(),
      componentProps: {
        class: 'w-full',
        api: tenantSelect,
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('system.tenant.name')]),
        afterFetch: (data: any[]) => {
          return Array.isArray(data)
            ? data.map((item: any) => ({
                label: item.name,
                value: item.code,
              }))
            : [];
        },
      },
      label: $t('system.tenant.name'),
    },
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.role.roleName')]),
      },
      label: $t('system.role.roleName'),
    },
    {
      component: 'Input',
      fieldName: 'alias',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.role.alias')]),
      },
      label: $t('system.role.alias'),
    },
    {
      component: 'ApiSelect',
      fieldName: 'isSysRole_eq',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'YN01' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('system.role.isSysRole')]),
      },
      label: $t('system.role.isSysRole'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemRoleApi.SystemRole>,
): VxeTableGridOptions<SystemRoleApi.SystemRole>['columns'] {
  return [
    {
      align: 'center',
      field: 'checkbox',
      fixed: 'left',
      type: 'checkbox',
      width: 50,
    },
    {
      align: 'left',
      field: 'name',
      fixed: 'left',
      title: $t('system.role.roleName'),
      treeNode: true,
      minWidth: 180,
    },
    {
      align: 'center',
      field: 'alias',
      title: $t('system.role.alias'),
      minWidth: 120,
    },
    ...((disabledTenant()
      ? []
      : [
          {
            align: 'center',
            field: 'tenantName',
            title: $t('system.role.tenantCode'),
            minWidth: 120,
          },
        ]) as any[]),
    {
      align: 'center',
      field: 'isSysRole',
      title: $t('system.role.isSysRole'),
      cellRender: {
        name: 'CellTag',
      },
      width: 100,
    },
    {
      align: 'center',
      field: 'remark',
      title: $t('system.role.remark'),
      minWidth: 150,
    },
    {
      align: 'right',
      cellRender: {
        attrs: {
          dropdownTrigger: 'hover',
          nameField: 'name',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'ORG_CHILD_ADD',
            code: 'append',
            dropdown: true,
            text: $t('system.role.append'),
          },
          {
            accessCode: 'SYSTEM_ROLE_USER',
            code: 'member',
            dropdown: true,
            divided: true,
            text: $t('system.role.member'),
          },
          {
            accessCode: 'SYSTEM_ROLE_SELECT_URL',
            code: 'functionPermission',
            dropdown: true,
            text: $t('system.role.functionPermission'),
          },
          {
            accessCode: 'SYSTEM_DATASCOPE_LIST',
            code: 'dataScope',
            dropdown: true,
            text: $t('system.role.dataPermission'),
          },
          {
            accessCode: 'SYSTEM_ROLE_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_ROLE_DELETE',
            code: 'delete',
            show: (row: SystemRoleApi.SystemRole) => row.isSysRole !== 1,
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.role.operation'),
      width: 160,
    },
  ];
}
