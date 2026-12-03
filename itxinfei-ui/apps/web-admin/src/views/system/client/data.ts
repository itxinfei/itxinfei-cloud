import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemClientApi } from '#/api/system/client';

import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.client.name')]),
      },
      label: $t('system.client.name'),
    },
    {
      component: 'Input',
      fieldName: 'clientCode',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.client.clientCode')]),
      },
      label: $t('system.client.clientCode'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemClientApi.SystemClient>,
): VxeTableGridOptions<SystemClientApi.SystemClient>['columns'] {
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
      field: 'name',
      title: $t('system.client.name'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'clientCode',
      title: $t('system.client.clientCode'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'clientSecret',
      title: $t('system.client.clientSecret'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'params.loginLimit',
      title: $t('system.client.loginLimit'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'accessTokenValidity',
      title: $t('system.client.accessTokenValidity'),
      minWidth: 120,
      slots: { default: 'accessTokenValidity' },
    },
    {
      align: 'center',
      field: 'refreshTokenValidity',
      title: $t('system.client.refreshTokenValidity'),
      minWidth: 140,
      slots: { default: 'refreshTokenValidity' },
    },
    {
      align: 'center',
      cellRender: {
        attrs: {
          nameField: 'name',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'SYSTEM_CLIENT_SAVE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_CLIENT_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.client.operation'),
      width: 160,
    },
  ];
}
