import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemPostApi } from '#/api/system/post';

import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.post.name')]),
      },
      label: $t('system.post.name'),
    },
    {
      component: 'Input',
      fieldName: 'code',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.post.code')]),
      },
      label: $t('system.post.code'),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'POST_TYPE' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('system.post.type')]),
      },
      fieldName: 'type_eq',
      label: $t('system.post.type'),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'YN01' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('system.post.status')]),
      },
      fieldName: 'status_eq',
      label: $t('system.post.status'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemPostApi.SystemPost>,
  onHideChange?: (newHide: any, row: SystemPostApi.SystemPost) => PromiseLike<boolean | undefined>,
): VxeTableGridOptions<SystemPostApi.SystemPost>['columns'] {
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
      title: $t('system.post.name'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'code',
      title: $t('system.post.code'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'type',
      title: $t('system.post.type'),
      slots: { default: 'type' },
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'status',
      cellRender: {
        name: onHideChange ? 'CellSwitch' : 'CellTag',
        attrs: { beforeChange: onHideChange },
      },
      title: $t('system.post.status'),
      width: 100,
    },
    {
      align: 'center',
      field: 'userNum',
      title: $t('system.post.userNum'),
      slots: { default: 'userNum' },
      width: 100,
    },
    {
      align: 'right',
      cellRender: {
        attrs: {
          nameField: 'name',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'POST_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'POST_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.post.operation'),
      width: 160,
    },
  ];
}
