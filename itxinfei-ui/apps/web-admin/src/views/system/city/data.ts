import type { Recordable } from '@vben/types';

import type { VbenFormSchema } from '#/adapter/form';

import { h } from 'vue';

import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

const DEFAULT_CODE_CONFIG = {
  append: '0000000000',
  length: 2,
  prepend: '',
};

/**
 * 获取表单 schema
 * @param codeConfig 编码配置（前缀、后缀、长度）
 */
export function useFormSchema(codeConfig?: { append: string; length: number; prepend: string }): VbenFormSchema[] {
  const config = { ...DEFAULT_CODE_CONFIG, ...codeConfig };

  return [
    {
      component: 'Input',
      fieldName: 'pname',
      label: $t('system.city.pname'),
      componentProps: {
        disabled: true,
      },
    },
    {
      component: 'Input',
      fieldName: 'codePart',
      label: $t('system.city.code'),
      rules: `required`,
      componentProps: {
        maxlength: config.length,
        minlength: config.length,
      },
      renderComponentContent: () => {
        const slots: Record<string, () => any> = {};
        if (config.prepend) {
          slots.prepend = () => h('span', config.prepend);
        }
        if (config.append) {
          slots.append = () => h('span', config.append);
        }
        return slots;
      },
      help: `${$t('system.city.codePrefix')}: ${config.prepend || '-'}, ${$t('system.city.codeSuffix')}: ${config.append || '-'}`,
    },
    {
      component: 'Input',
      fieldName: 'name',
      label: $t('system.city.nameField'),
      rules: 'required',
    },
    {
      component: 'Input',
      fieldName: 'fullname',
      label: $t('system.city.fullname'),
      rules: 'required',
    },
    {
      component: 'InputNumber',
      fieldName: 'lng',
      label: $t('system.city.lng'),
      componentProps: {
        class: 'w-full!',
        precision: 6,
      },
    },
    {
      component: 'InputNumber',
      fieldName: 'lat',
      label: $t('system.city.lat'),
      componentProps: {
        class: 'w-full!',
        precision: 6,
      },
    },
    {
      component: 'Input',
      fieldName: 'countryCode',
      label: $t('system.city.countryCode'),
    },
    {
      component: 'ApiRadioGroup',
      fieldName: 'cityType',
      label: $t('system.city.cityType'),
      componentProps: {
        isButton: true,
        api: getDict,
        params: { dictTypeCode: 'CITY_TYPE' },
        afterFetch: (data: Recordable<any>[]) => {
          return data.map((item) => ({
            ...item,
            value: Number(item.value),
          }));
        },
      },
    },
    {
      component: 'InputNumber',
      fieldName: 'sortNum',
      label: $t('system.city.sortNum'),
      defaultValue: 0,
      rules: 'required',
      componentProps: {
        precision: 0,
        class: 'w-full!',
      },
    },
    {
      component: 'ApiRadioGroup',
      fieldName: 'rankd',
      label: $t('system.city.rankd'),
      rules: 'required',
      defaultValue: 1,
      componentProps: {
        isButton: true,
        api: getDict,
        params: { dictTypeCode: 'CITY_LEVEL' },
      },
    },
    {
      component: 'Input',
      componentProps: {
        type: 'textarea',
        rows: 6,
      },
      fieldName: 'note',
      label: $t('system.city.note'),
      formItemClass: 'col-span-2',
    },
  ];
}

/**
 * 根据层级计算编码配置
 * @param rankd 层级
 * @param parentCode 父级完整编码
 */
export function calcCodeConfig(rankd: number, parentCode = ''): { append: string; length: number; prepend: string } {
  const code = parentCode;

  switch (rankd) {
    case 1: {
      // 省级：编码2位，后缀10位
      return {
        append: code.slice(2) || '0000000000',
        length: 2,
        prepend: '',
      };
    }
    case 2: {
      // 市级：编码4位，前缀2位，后缀8位
      return {
        append: code.slice(4) || '00000000',
        length: 2,
        prepend: code.slice(0, 2),
      };
    }
    case 3: {
      // 县级：编码6位，前缀4位，后缀6位
      return {
        append: code.slice(6) || '000000',
        length: 2,
        prepend: code.slice(0, 4),
      };
    }
    case 4: {
      // 乡级：编码9位，前缀6位，后缀3位
      return {
        append: code.slice(9) || '000',
        length: 3,
        prepend: code.slice(0, 6),
      };
    }
    case 5: {
      // 村级：编码12位，前缀9位，后缀0位
      return {
        append: '',
        length: 3,
        prepend: code.slice(0, 9),
      };
    }
    default: {
      return {
        append: '',
        length: 3,
        prepend: code,
      };
    }
  }
}

/**
 * 格式化编码（补齐前导零）
 */
export function formatCode(code: string, length: number): string {
  if (!code) return code;
  if (code.length >= length) return code;

  // 补前导零
  return code.padStart(length, '0');
}
