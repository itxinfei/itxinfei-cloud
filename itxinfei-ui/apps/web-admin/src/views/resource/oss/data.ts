import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ResourceOssApi } from '#/api/resource/oss';

import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('resource.oss.ossName')]),
      },
      label: $t('resource.oss.ossName'),
    },
    {
      component: 'Input',
      fieldName: 'code',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('resource.oss.code')]),
      },
      label: $t('resource.oss.code'),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'OSS_CATEGORY' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('resource.oss.category')]),
      },
      fieldName: 'category_eq',
      label: $t('resource.oss.category'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<ResourceOssApi.OssConfig>,
): VxeTableGridOptions<ResourceOssApi.OssConfig>['columns'] {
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
      title: $t('resource.oss.ossName'),
      minWidth: 150,
    },
    {
      align: 'center',
      field: 'code',
      title: $t('resource.oss.code'),
      slots: { default: 'code' },
      minWidth: 180,
    },
    {
      align: 'center',
      field: 'category',
      title: $t('resource.oss.category'),
      slots: { default: 'category' },
      minWidth: 100,
    },
    {
      align: 'center',
      field: 'accessKey',
      title: $t('resource.oss.accessKey'),
      minWidth: 150,
    },
    {
      align: 'center',
      field: 'bucketName',
      title: $t('resource.oss.bucketName'),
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
            accessCode: 'OSS_DEFAULT',
            type: 'warning',
            code: 'default',
            text: $t('resource.oss.default'),
            show: (row: ResourceOssApi.OssConfig) => !row.isDefault,
          },
          {
            accessCode: 'OSS_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'OSS_DELETE',
            code: 'delete',
            show: (row: ResourceOssApi.OssConfig) => !row.isSystem,
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('resource.oss.operation'),
      width: 160,
    },
  ];
}
