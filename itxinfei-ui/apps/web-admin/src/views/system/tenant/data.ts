import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemTenantApi } from '#/api/system/tenant';

import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'tenantCode_like',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.tenant.tenantCode')]),
      },
      label: $t('system.tenant.tenantCode'),
    },
    {
      component: 'Input',
      fieldName: 'tenantName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.tenant.tenantName')]),
      },
      label: $t('system.tenant.tenantName'),
    },
    {
      component: 'Input',
      fieldName: 'contactName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.tenant.contactName')]),
      },
      label: $t('system.tenant.contactName'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemTenantApi.SystemTenant>,
): VxeTableGridOptions<SystemTenantApi.SystemTenant>['columns'] {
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
      field: 'tenantCode',
      title: $t('system.tenant.tenantCode'),
      width: 120,
    },
    {
      align: 'center',
      field: 'tenantName',
      title: $t('system.tenant.tenantName'),
      minWidth: 140,
    },
    {
      align: 'center',
      field: 'contactName',
      title: $t('system.tenant.contactName'),
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'contactPhone',
      title: $t('system.tenant.contactPhone'),
      minWidth: 130,
    },
    {
      align: 'center',
      field: 'accountNumber',
      title: $t('system.tenant.accountNumber'),
      slots: { default: 'accountNumber' },
      width: 110,
    },
    {
      align: 'center',
      field: 'expireTime',
      title: $t('system.tenant.expireTime'),
      slots: { default: 'expireTime' },
      minWidth: 140,
    },
    {
      align: 'right',
      cellRender: {
        attrs: {
          nameField: 'tenantName',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'TENANT_UPDATE_CONFIG',
            code: 'config',
            text: $t('system.tenant.config'),
          },
          {
            accessCode: 'SYSTEM_TENANT_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_TENANT_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.tenant.operation'),
      width: 200,
    },
  ];
}
