import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemOrgApi } from '#/api/system/org';

import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'name',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.org.name')]),
      },
      label: $t('system.org.name'),
    },
    {
      component: 'Input',
      fieldName: 'code',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.org.code')]),
      },
      label: $t('system.org.code'),
    },
    {
      component: 'Input',
      fieldName: 'contactName',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.org.contactName')]),
      },
      label: $t('system.org.contactName'),
    },
    {
      component: 'Input',
      fieldName: 'contactPhone',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('system.org.contactPhone')]),
      },
      label: $t('system.org.contactPhone'),
    },
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<SystemOrgApi.SystemOrg>,
): VxeTableGridOptions<SystemOrgApi.SystemOrg>['columns'] {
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
      title: $t('system.org.name'),
      treeNode: true,
      width: 220,
    },
    {
      align: 'center',
      field: 'code',
      title: $t('system.org.code'),
    },
    {
      align: 'center',
      field: 'contactName',
      title: $t('system.org.contactName'),
    },
    {
      align: 'center',
      field: 'contactPhone',
      title: $t('system.org.contactPhone'),
    },
    {
      align: 'center',
      field: 'headName',
      title: $t('system.org.headName'),
    },
    {
      align: 'center',
      field: 'type',
      title: $t('system.org.type'),
      slots: { default: 'type' },
    },
    {
      align: 'center',
      field: 'sort',
      title: $t('system.org.sort'),
      width: 80,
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
            accessCode: 'ORG_CHILD_ADD',
            code: 'append',
            text: $t('system.org.append'),
          },
          {
            accessCode: 'SYSTEM_ORG_UPDATE',
            code: 'edit',
          },
          {
            accessCode: 'SYSTEM_ORG_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('system.org.operation'),
      width: 200,
    },
  ];
}
