import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemDictApi } from '#/api/system/dict';

import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.dict.dictName')]),
      },
      label: $t('system.dict.dictName'),
    },
    {
      component: 'Input',
      fieldName: 'code',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.dict.dictCode')]),
      },
      label: $t('system.dict.dictCode'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemDictApi.DictItem>,
  isTreeMode: () => boolean,
  onStopDict?: ((newHide: boolean, row: SystemDictApi.DictItem) => Promise<any>) | undefined,
): VxeTableGridOptions<SystemDictApi.DictItem>['columns'] {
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
      title: $t('system.dict.dictName'),
      treeNode: true,
      minWidth: 180,
    },
    {
      align: 'center',
      field: 'code',
      title: $t('system.dict.dictCode'),
      slots: { default: 'code' },
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'params.locale',
      title: $t('system.dict.locale'),
      slots: { default: 'locale' },
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'isStop',
      title: $t('system.dict.isStop'),
      cellRender: {
        name: onStopDict ? 'CellSwitch' : 'CellTag',
        attrs: { beforeChange: onStopDict },
      },
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'note',
      title: $t('system.dict.note'),
      minWidth: 160,
    },
    {
      cellRender: {
        attrs: {
          nameField: 'name',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: 'SYSTEM_DICT_SAVE',
            code: 'append',
            text: $t('system.dict.addChild'),
            show: () => isTreeMode(),
          },
          {
            accessCode: 'SYSTEM_DICT_SAVE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_DICT_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      showOverflow: false,
      title: $t('system.dict.operation'),
      width: 200,
    },
  ];
}
