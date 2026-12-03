import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { LogErrorApi } from '#/api/log/error';

import { select } from '#/api/system/client';
import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'serverName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.error.serverName')]),
      },
      label: $t('log.error.serverName'),
    },
    {
      component: 'Input',
      fieldName: 'operName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.error.operName')]),
      },
      label: $t('log.error.operName'),
    },
    {
      component: 'ApiSelect',
      fieldName: 'clientCode_eq',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.error.clientCode')]),
        api: select,
        props: {
          label: 'name',
          value: 'code',
        },
      },
      label: $t('log.error.clientCode'),
    },
    {
      component: 'Input',
      fieldName: 'url',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.error.url')]),
      },
      label: $t('log.error.url'),
    },
    {
      component: 'Input',
      fieldName: 'exceptionName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.error.exceptionName')]),
      },
      label: $t('log.error.exceptionName'),
    },
    {
      component: 'DatePicker',
      fieldName: 'createTime',
      componentProps: {
        class: 'w-full',
        type: 'datetimerange',
        clearable: true,
        shortcuts: true,
        startPlaceholder: $t('common.pleaseEnter', [$t('log.error.createTime')]),
        endPlaceholder: $t('common.pleaseEnter', [$t('log.error.createTime')]),
        valueFormat: 'YYYY-MM-DD HH:mm:ss',
      },
      label: $t('log.error.createTime'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<LogErrorApi.ErrorLog>,
): VxeTableGridOptions<LogErrorApi.ErrorLog>['columns'] {
  return [
    {
      align: 'center',
      field: 'expand',
      fixed: 'left',
      type: 'expand',
      width: 50,
      slots: { content: 'expand_content' },
    },
    {
      align: 'center',
      field: 'seq',
      fixed: 'left',
      type: 'seq',
      width: 50,
    },
    {
      align: 'center',
      field: 'serverName',
      title: $t('log.error.serverName'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'serverIp',
      title: $t('log.error.serverIp'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'operIp',
      title: $t('log.error.operIp'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'operName',
      title: $t('log.error.operName'),
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'clientCode',
      title: $t('log.error.clientCode'),
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'url',
      title: $t('log.error.url'),
      minWidth: 160,
      showOverflow: true,
    },
    {
      align: 'center',
      field: 'exceptionName',
      title: $t('log.error.exceptionName'),
      minWidth: 200,
      showOverflow: true,
      slots: { default: 'exceptionName' },
    },
    {
      align: 'center',
      field: 'createTime',
      title: $t('log.error.createTime'),
      minWidth: 180,
      cellRender: {
        name: 'CellTag',
      },
    },
    {
      cellRender: {
        attrs: {
          nameField: 'serverName',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            code: 'view',
            text: $t('log.error.detail'),
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      showOverflow: false,
      title: $t('log.error.detail'),
      width: 100,
    },
  ];
}
