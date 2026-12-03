import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ResourceSmsApi } from '#/api/resource/sms';

import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('resource.sms.smsName')]),
      },
      label: $t('resource.sms.smsName'),
    },
    {
      component: 'Input',
      fieldName: 'code',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('resource.sms.code')]),
      },
      label: $t('resource.sms.code'),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'SMS_CATEGORY' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('resource.sms.category')]),
      },
      fieldName: 'category_eq',
      label: $t('resource.sms.category'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<ResourceSmsApi.SmsConfig>,
): VxeTableGridOptions<ResourceSmsApi.SmsConfig>['columns'] {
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
      title: $t('resource.sms.smsName'),
      minWidth: 150,
    },
    {
      align: 'center',
      field: 'code',
      title: $t('resource.sms.code'),
      slots: { default: 'code' },
      minWidth: 180,
    },
    {
      align: 'center',
      field: 'params.category',
      title: $t('resource.sms.category'),
      slots: { default: 'category' },
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'accessKey',
      title: $t('resource.sms.accessKey'),
      minWidth: 150,
    },
    {
      align: 'center',
      field: 'template',
      title: $t('resource.sms.template'),
      minWidth: 120,
    },
    {
      align: 'center',
      field: 'sign',
      title: $t('resource.sms.sign'),
      minWidth: 120,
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
            accessCode: 'SMS_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SMS_DEL',
            code: 'delete',
          },
          {
            accessCode: 'SMS_TEST',
            code: 'test',
            text: $t('resource.sms.test'),
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('resource.sms.operation'),
      width: 220,
    },
  ];
}
