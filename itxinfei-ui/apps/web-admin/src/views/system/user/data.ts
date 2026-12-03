import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemUserApi } from '#/api/system/user';

import { formatDate } from '@vben/utils';

import { getDict } from '#/api/system/dict';
import { tenantSelect } from '#/api/system/tenant';
import { $t } from '#/locales';
import { disabledTenant } from '#/utils/tenant';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'ApiSelect',
      fieldName: 'tenantCode_eq',
      hide: disabledTenant(), // 直接静态计算，初始化时确定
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
      fieldName: 'loginId',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.user.loginId')]),
      },
      label: $t('system.user.loginId'),
    },
    {
      component: 'Input',
      fieldName: 'nickName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.user.nickName')]),
      },
      label: $t('system.user.nickName'),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'USER_TYPE' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('system.user.userType')]),
        afterFetch: (data: any[]) => {
          return Array.isArray(data)
            ? data.map((item: any) => ({
                label: item.label ?? item.name,
                value: Number(item.value ?? item.code),
              }))
            : [];
        },
      },
      fieldName: 'userType_eq',
      label: $t('system.user.userType'),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'YN01' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('system.user.activationStatus')]),
        afterFetch: (data: any[]) => {
          return Array.isArray(data)
            ? data.map((item: any) => ({
                label: item.label ?? item.name,
                value: Number(item.value ?? item.code),
              }))
            : [];
        },
      },
      fieldName: 'activationStatus_eq',
      label: $t('system.user.activationStatus'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemUserApi.SystemUser>,
  onHideChange?: ((newHide: boolean, row: SystemUserApi.SystemUser) => Promise<any>) | undefined,
): VxeTableGridOptions<SystemUserApi.SystemUser>['columns'] {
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
      field: 'loginId',
      title: $t('system.user.loginId'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'nickName',
      title: $t('system.user.nickName'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'userName',
      title: $t('system.user.userName'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'userType',
      title: $t('system.user.userType'),
      slots: { default: 'userType' },
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'orgName',
      title: $t('system.user.orgName'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'roleName',
      title: $t('system.user.roleName'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'onLine',
      title: $t('system.user.onLine'),
      slots: { default: 'onLine' },
      width: 90,
    },
    {
      align: 'center',
      field: 'activationStatus',
      title: $t('system.user.activationStatus'),
      cellRender: {
        name: onHideChange ? 'CellSwitch' : 'CellTag',
        attrs: { beforeChange: onHideChange },
      },
      width: 100,
    },
    {
      align: 'center',
      field: 'lastLoginTime',
      formatter: ({ cellValue }) => {
        return formatDate(cellValue, 'YYYY-MM-DD HH:mm');
      },
      title: $t('system.user.lastLoginTime'),
      minWidth: 130,
    },
    {
      align: 'right',
      cellRender: {
        attrs: {
          nameField: 'loginId',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'SYSTEM_USER_RESETPASSWORD',
            code: 'resetPassword',
            text: $t('system.user.resetPassword'),
          },
          {
            accessCode: 'SYSTEM_USER_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_USER_DELETE',
            show: (row: any) => row.id !== 1 && row.id !== 2,
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.user.operation'),
      width: 180,
    },
  ];
}
