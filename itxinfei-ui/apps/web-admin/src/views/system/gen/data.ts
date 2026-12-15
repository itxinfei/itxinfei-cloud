import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemGenApi } from '#/api/system/gen';

import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.gen.tableName')]),
      },
      fieldName: 'tableName',
      label: $t('system.gen.tableName'),
    },
    {
      component: 'Input',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.gen.tableComment')]),
      },
      fieldName: 'tableComment',
      label: $t('system.gen.tableComment'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemGenApi.GenTable>,
): VxeTableGridOptions<SystemGenApi.GenTable>['columns'] {
  return [
    {
      align: 'left',
      field: 'tableName',
      minWidth: 220,
      title: $t('system.gen.tableName'),
    },
    {
      align: 'left',
      field: 'tableComment',
      minWidth: 260,
      title: $t('system.gen.tableComment'),
    },
    {
      align: 'center',
      cellRender: {
        attrs: {
          nameField: 'tableName',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'SYSTEM_GEN_TABLE_DETAIL',
            code: 'config',
            text: $t('system.gen.configure'),
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.gen.operation'),
      width: 120,
    },
  ];
}
