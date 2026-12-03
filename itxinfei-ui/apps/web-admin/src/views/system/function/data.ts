import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemMenuApi } from '#/api/system/menu';

import { $t } from '#/locales';

export function getMenuTypeOptions() {
  return [
    {
      type: 'error',
      label: $t('system.menu.typeButton'),
      value: 0,
    },
    { type: 'success', label: $t('system.menu.typeInterface'), value: 2 },
    { type: 'primary', label: $t('system.menu.typeMenu'), value: 1 },
  ];
}

export function useGridFormSchema(): VbenFormSchema[] {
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
      fieldName: 'alias',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.menu.alias')]),
      },
      label: $t('system.menu.alias'),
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
    {
      component: 'Input',
      fieldName: 'url',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.menu.url')]),
      },
      label: $t('system.menu.url'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemMenuApi.SystemMenu>,
  onHideChange?: (newHide: any, row: SystemMenuApi.SystemMenu) => PromiseLike<boolean | undefined>,
): VxeTableGridOptions<SystemMenuApi.SystemMenu>['columns'] {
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
      field: 'functionName',
      fixed: 'left',
      slots: { default: 'functionName' },
      title: $t('system.menu.functionName'),
      treeNode: true,
      width: 250,
    },
    {
      align: 'center',
      field: 'alias',
      title: $t('system.menu.alias'),
    },
    {
      align: 'center',
      field: 'code',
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
      width: 200,
    },
    {
      align: 'center',
      cellRender: { name: 'CellTag', options: getMenuTypeOptions() },
      field: 'functionType',
      title: $t('system.menu.functionType'),
      width: 200,
    },
    {
      align: 'center',
      cellRender: {
        name: onHideChange ? 'CellSwitch' : 'CellTag',
        attrs: { beforeChange: onHideChange },
        options: [
          { type: 'error', label: $t('common.yes'), value: true },
          { type: 'success', label: $t('common.no'), value: false },
        ],
      },
      field: 'isHide',
      width: 100,
      title: $t('system.menu.isHide'),
    },
    {
      align: 'right',
      cellRender: {
        attrs: {
          nameField: 'functionName',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            show: (row: SystemMenuApi.SystemMenu) => row.functionType === 1 || row.functionType === 0,
            accessCode: 'SYSTEM_FUNCTION_ADD',
            code: 'append',
            text: $t('system.menu.append'),
          },
          {
            accessCode: 'SYSTEM_FUNCTION_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_FUNCTION_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.menu.operation'),
      width: 200,
    },
  ];
}
