import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemParamApi } from '#/api/system/param';

import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.param.paramName')]),
      },
      label: $t('system.param.paramName'),
    },
    {
      component: 'Input',
      fieldName: 'code',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.param.paramCode')]),
      },
      label: $t('system.param.paramCode'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemParamApi.SystemParam>,
): VxeTableGridOptions<SystemParamApi.SystemParam>['columns'] {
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
      title: $t('system.param.paramName'),
      minWidth: 150,
    },
    {
      align: 'center',
      field: 'code',
      title: $t('system.param.paramCode'),
      minWidth: 150,
    },
    {
      align: 'center',
      field: 'value',
      title: $t('system.param.paramValue'),
      minWidth: 200,
    },
    {
      align: 'center',
      field: 'note',
      title: $t('system.param.note'),
      minWidth: 200,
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
            accessCode: 'SYSTEM_PARAMS_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_PARAMS_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.param.operation'),
      width: 160,
    },
  ];
}
