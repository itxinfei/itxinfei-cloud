import type { VbenFormSchema } from '#/adapter/form';
import type { OnActionClickFn, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ${config.className}Api } from '#/api/${config.module.name}/${config.entityVar}';
<#if config.dictColumns?size gt 0>

import { getDict } from '#/api/system/dict';
</#if>
import { $t } from '#/locales';

export function useGridFormSchema(): VbenFormSchema[] {
  return [
<#list config.queryColumns as column>
    {
<#if column.dict>
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: '${column.dictTypeCode}' },
        clearable: true,
        placeholder: $t('common.pleaseSelect', [$t('gen_${config.snakeName}.field.${column.javaField}')]),
      },
<#elseif column.booleanType>
      component: 'Select',
      componentProps: {
        class: 'w-full',
        clearable: true,
        options: [
          { label: '是', value: true },
          { label: '否', value: false },
        ],
        placeholder: $t('common.pleaseSelect', [$t('gen_${config.snakeName}.field.${column.javaField}')]),
      },
<#elseif column.dateType>
      component: 'DatePicker',
      componentProps: {
        class: 'w-full',
        clearable: true,
        type: '${column.pickerType}',
      },
<#elseif column.numberType>
      component: 'InputNumber',
      componentProps: {
        class: 'w-full',
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('gen_${config.snakeName}.field.${column.javaField}')]),
      },
<#else>
      component: 'Input',
      componentProps: {
        clearable: true,
        placeholder: $t('common.pleaseEnter', [$t('gen_${config.snakeName}.field.${column.javaField}')]),
      },
</#if>
      fieldName: '${column.queryField}',
      label: $t('gen_${config.snakeName}.field.${column.javaField}'),
    },
</#list>
  ];
}

export function useColumns(
  onActionClick: OnActionClickFn<${config.className}Api.${config.className}>,<#if config.enableSwitch>
  onStatusChange?: (newStatus: boolean, row: ${config.className}Api.${config.className}) => PromiseLike<boolean | undefined>,</#if>
): VxeTableGridOptions<${config.className}Api.${config.className}>['columns'] {
  return [
    {
      align: 'center',
      field: 'checkbox',
      fixed: 'left',
      type: 'checkbox',
      width: 50,
    },
<#list config.listColumns as column>
    {
      align: 'center',
      field: '${column.javaField}',
      title: $t('gen_${config.snakeName}.field.${column.javaField}'),
<#if column.dict>
      slots: { default: '${column.javaField}' },
<#elseif config.enableSwitch && config.enableField.columnName == column.columnName>
      cellRender: {
        name: onStatusChange ? 'CellSwitch' : 'CellTag',
        attrs: { beforeChange: onStatusChange },
      },
</#if>
      minWidth: 120,
    },
</#list>
    {
      align: 'right',
      cellRender: {
        attrs: {
          nameField: '${config.pkField}',
          onClick: onActionClick,
        },
        name: 'CellOperation',
        options: [
          {
            accessCode: '${config.menuCode}_UPDATE',
            code: 'edit',
          },
          {
            accessCode: '${config.menuCode}_DELETE',
            code: 'delete',
          },
        ],
      },
      field: 'operation',
      fixed: 'right',
      headerAlign: 'center',
      showOverflow: false,
      title: $t('gen_${config.snakeName}.operation'),
      width: 160,
    },
  ];
}
