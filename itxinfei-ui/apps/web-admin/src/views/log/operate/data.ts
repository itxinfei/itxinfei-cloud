import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { LogOperateApi } from '#/api/log/operate';

import { select } from '#/api/system/client';
import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'title',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.operate.title')]),
      },
      label: $t('log.operate.title'),
    },
    {
      component: 'ApiSelect',
      fieldName: 'businessType_eq',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'BUSINESS_TYPE' },
        clearable: true,
        filterable: true,
        placeholder: $t('common.pleaseSelect', [$t('log.operate.businessType')]),
      },
      label: $t('log.operate.businessType'),
    },
    {
      component: 'Input',
      fieldName: 'serverName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.operate.serverName')]),
      },
      label: $t('log.operate.serverName'),
    },
    {
      component: 'Input',
      fieldName: 'operName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.operate.operName')]),
      },
      label: $t('log.operate.operName'),
    },
    {
      component: 'ApiSelect',
      fieldName: 'clientCode_eq',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('log.operate.clientCode')]),
        api: select,
        props: {
          label: 'name',
          value: 'code',
        },
      },
      label: $t('log.operate.clientCode'),
    },
    {
      component: 'DatePicker',
      fieldName: 'createTime',
      componentProps: {
        class: 'w-full',
        type: 'datetimerange',
        clearable: true,
        shortcuts: true,
        startPlaceholder: $t('common.pleaseEnter', [$t('log.operate.createTime')]),
        endPlaceholder: $t('common.pleaseEnter', [$t('log.operate.createTime')]),
        valueFormat: 'YYYY-MM-DD HH:mm:ss',
      },
      label: $t('log.operate.createTime'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<LogOperateApi.OperateLog>,
): VxeTableGridOptions<LogOperateApi.OperateLog>['columns'] {
  return [
    {
      align: 'center',
      field: 'seq',
      fixed: 'left',
      type: 'seq',
      width: 50,
    },
    {
      align: 'left',
      field: 'title',
      title: $t('log.operate.title'),
      minWidth: 160,
      showOverflow: true,
    },
    {
      align: 'center',
      field: 'businessType',
      title: $t('log.operate.businessType'),
      minWidth: 100,
      slots: { default: 'businessType' },
    },
    {
      align: 'center',
      field: 'serverName',
      title: $t('log.operate.serverName'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'operIp',
      title: $t('log.operate.operIp'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'operName',
      title: $t('log.operate.operName'),
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'clientCode',
      title: $t('log.operate.clientCode'),
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'url',
      title: $t('log.operate.url'),
      minWidth: 160,
      showOverflow: true,
    },
    {
      align: 'center',
      field: 'status',
      title: $t('log.operate.status'),
      minWidth: 100,
      slots: { default: 'status' },
    },
    {
      align: 'center',
      field: 'createTime',
      title: $t('log.operate.createTime'),
      cellRender: {
        name: 'CellTag',
      },
      minWidth: 180,
    },
    {
      cellRender: {
        attrs: {
          nameField: 'title',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            code: 'view',
            text: $t('log.operate.detail'),
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('log.operate.detail'),
      width: 100,
    },
  ];
}
