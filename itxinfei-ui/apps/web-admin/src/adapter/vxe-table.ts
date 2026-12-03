import type { VxeTableGridOptions } from '@vben/plugins/vxe-table';
import type { Recordable } from '@vben/types';

import type { ComponentPropsMap, ComponentType } from './component';
import type { VbenFormProps } from './form';

import { h } from 'vue';

import { useAccess } from '@vben/access';
import { IconifyIcon } from '@vben/icons';
import { $t, $te } from '@vben/locales';
import { setupVbenVxeTable, useVbenVxeGrid as useVbenVxeGridOriginal } from '@vben/plugins/vxe-table';
import { get, isFunction, isString } from '@vben/utils';

import { objectOmit } from '@vueuse/core';
import {
  ElButton,
  ElDropdown,
  ElDropdownItem,
  ElDropdownMenu,
  ElIcon,
  ElImage,
  ElPopconfirm,
  ElSwitch,
  ElTag,
} from 'element-plus';

import { useVbenForm } from './form';

setupVbenVxeTable({
  configVxeTable: (vxeUI) => {
    vxeUI.setConfig({
      // 设置全局 z-index，确保 tooltip 在抽屉(modal z-index: 2000)之上正常显示
      zIndex: 2000,
      grid: {
        align: 'center',
        border: false,
        height: 'auto',
        columnConfig: {
          resizable: true,
        },
        minHeight: 180,
        formConfig: {
          // 全局禁用vxe-table的表单配置，使用formOptions
          enabled: false,
        },
        proxyConfig: {
          autoLoad: true,
          response: {
            result: 'list',
            total: 'total',
            list: 'list',
          },
          showActionMsg: true,
          showResponseMsg: false,
        },
        round: true,
        showOverflow: true,
        size: 'small',
        toolbarConfig: {
          custom: true,
          export: false,
          refresh: true,
          search: true,
          zoom: true,
        },
      } as VxeTableGridOptions,
    });

    // 表格配置项可以用 cellRender: { name: 'CellImage' },
    vxeUI.renderer.add('CellImage', {
      renderTableDefault(renderOpts, params) {
        const { props } = renderOpts;
        const { column, row } = params;
        const src = row[column.field];
        return h(ElImage, { src, previewSrcList: [src], ...props });
      },
    });

    // 表格配置项可以用 cellRender: { name: 'CellLink' },
    vxeUI.renderer.add('CellLink', {
      renderTableDefault(renderOpts) {
        const { props } = renderOpts;
        return h(ElButton, { size: 'small', link: true }, { default: () => props?.text });
      },
    });

    vxeUI.renderer.add('CellSwitch', {
      renderTableDefault({ attrs, props }, { column, row }) {
        const loadingKey = `__loading_${column.field}`;
        const finallyProps = {
          activeText: $t('common.enabled'),
          inlinePrompt: true,
          activeValue: true,
          inactiveText: $t('common.disabled'),
          inactiveValue: false,
          ...props,
          modelValue: row[column.field],
          loading: row[loadingKey] ?? false,
          'before-change': onChange,
        };
        async function onChange() {
          // 计算切换后的新值
          const activeValue = finallyProps.activeValue ?? true;
          const inactiveValue = finallyProps.inactiveValue ?? false;
          const newVal = row[column.field] === activeValue ? inactiveValue : activeValue;
          row[loadingKey] = true;
          try {
            const result = await attrs?.beforeChange?.(newVal, row);
            if (result === false) {
              // 阻止切换：before-change 返回 false 则 ElSwitch 自身会阻止切换
              return false;
            }
            row[column.field] = newVal;
            return true;
          } finally {
            row[loadingKey] = false;
          }
        }
        return h(ElSwitch, finallyProps);
      },
    });

    // 单元格渲染： Tag
    vxeUI.renderer.add('CellTag', {
      renderTableDefault({ options, props }, { column, row }) {
        const value = get(row, column.field);
        const tagOptions = options ?? [
          {
            type: 'success',
            label: $t('common.enabled'),
            value: typeof value === 'number' ? 1 : true,
          },
          {
            type: 'error',
            label: $t('common.disabled'),
            value: typeof value === 'number' ? 0 : false,
          },
        ];
        const tagItem = tagOptions.find((item) => item.value === value);
        return h(
          ElTag,
          {
            ...props,
            ...objectOmit(tagItem ?? {}, ['label']),
          },
          { default: () => tagItem?.label ?? value },
        );
      },
    });

    // 单元格渲染： icon
    vxeUI.renderer.add('CellIcon', {
      renderTableDefault({ props }, { column, row }) {
        const value = get(row, column.field);
        return h('span', {
          ...props,
          class: `icon-[${value}]`,
        });
      },
    });

    /**
     * 注册表格的操作按钮渲染器
     * 支持混合模式：部分按钮直接显示，部分按钮在下拉菜单中
     * 在操作项上配置 dropdown: true 可将该按钮放入下拉菜单
     */
    vxeUI.renderer.add('CellOperation', {
      renderTableDefault({ attrs, options, props }, { column, row }) {
        const defaultProps = { link: true, type: 'primary', ...props };
        let align: string;
        switch (column.align) {
          case 'left': {
            align = 'start';
            break;
          }
          case 'right': {
            align = 'end';
            break;
          }
          default: {
            align = 'center';
            break;
          }
        }
        const presets: Recordable<Recordable<any>> = {
          delete: {
            type: 'danger',
            text: $t('common.delete'),
          },
          edit: {
            type: 'primary',
            text: $t('common.edit'),
          },
        };
        const allOperations: Array<Recordable<any>> = (options || ['edit', 'delete'])
          .map((opt) => {
            if (isString(opt)) {
              return presets[opt]
                ? { code: opt, ...defaultProps, ...presets[opt] }
                : {
                    code: opt,
                    text: $te(`common.${opt}`) ? $t(`common.${opt}`) : opt,
                    ...defaultProps,
                  };
            } else {
              return { ...defaultProps, ...presets[opt.code], ...opt };
            }
          })
          .map((opt) => {
            const optBtn: Recordable<any> = {};
            Object.keys(opt).forEach((key) => {
              optBtn[key] = isFunction(opt[key]) ? opt[key](row) : opt[key];
            });
            return optBtn;
          })
          .filter((opt) => {
            // 过滤 show 为 false 的按钮
            if (opt.show === false) return false;
            // 处理 accessCode 权限控制
            if (opt.accessCode) {
              const { hasAccessByCodes } = useAccess();
              const codes = Array.isArray(opt.accessCode) ? opt.accessCode : [opt.accessCode];
              if (!hasAccessByCodes(codes)) return false;
            }
            return true;
          });

        // 分离直接显示的按钮和下拉菜单中的按钮
        const directBtns = allOperations.filter((opt) => !opt.dropdown);
        const dropdownBtns = allOperations.filter((opt) => opt.dropdown);

        function renderBtn(opt: Recordable<any>, listen = true) {
          return h(
            ElButton,
            {
              ...props,
              ...opt,
              onClick: listen
                ? () =>
                    attrs?.onClick?.({
                      code: opt.code,
                      row,
                    })
                : undefined,
            },
            {
              default: () => {
                const content = [];
                if (opt.icon) {
                  content.push(h(ElIcon, { class: 'size-5' }, () => h(IconifyIcon, { icon: opt.icon })));
                }
                content.push(opt.text);
                return content;
              },
            },
          );
        }

        function renderConfirm(opt: Recordable<any>) {
          let viewportWrapper: HTMLElement | null = null;
          // 用 row 对象作为响应式载体存储加载状态，与 CellSwitch 的实现方式保持一致
          const loadingKey = `__popconfirm_loading_${opt.code}`;
          // ElButton 专属属性，不应传入 ElPopconfirm，否则会导致弹窗样式异常
          const btnOnlyKeys = new Set([
            'code',
            'danger',
            'disabled',
            'icon',
            'link',
            'loading',
            'plain',
            'round',
            'size',
            'tag',
            'text',
            'type',
          ]);
          // 从 props/opt 中过滤出 ElPopconfirm 可接受的属性
          const popconfirmProps = Object.fromEntries(
            Object.entries({ ...props, ...opt }).filter(([k]) => !btnOnlyKeys.has(k)),
          );
          return h(
            ElPopconfirm,
            {
              /**
               * 当popconfirm用在固定列中时，将固定列作为弹窗的容器时可能会因为固定列较窄而无法容纳弹窗
               * 将表格主体区域作为弹窗容器时又会因为固定列的层级较高而遮挡弹窗
               * 将body或者表格视口区域作为弹窗容器时又会导致弹窗无法跟随表格滚动。
               * 鉴于以上各种情况，一种折中的解决方案是弹出层展示时，禁止操作表格的滚动条。
               * 这样既解决了弹窗的遮挡问题，又不至于让弹窗随着表格的滚动而跑出视口区域。
               * ElPopconfirm 默认 teleported: true，弹出层挂载到 body，可避免固定列遮挡问题。
               */
              width: 'auto',
              minWidth: '200',
              teleported: true,
              placement: 'top-start',
              title: $t('ui.actionMessage.deleteConfirm', [row[attrs?.nameField || 'name']]),
              ...popconfirmProps,
              onShow: () => {
                // 当弹窗打开时，定位表格视口并禁止滚动
                viewportWrapper = (opt as any)?.__triggerEl?.closest?.('.vxe-table--viewport-wrapper') ?? null;
                viewportWrapper?.style.setProperty('pointer-events', 'none');
              },
              onHide: () => {
                viewportWrapper?.style.removeProperty('pointer-events');
              },
              onConfirm: async () => {
                row[loadingKey] = true;
                try {
                  await attrs?.onClick?.({
                    code: opt.code,
                    row,
                  });
                } finally {
                  row[loadingKey] = false;
                }
              },
            },
            {
              reference: () => renderBtn({ ...opt, loading: row[loadingKey] ?? false }, false),
            },
          );
        }

        // 下拉菜单项渲染
        function renderDropdownItems(items: Array<Recordable<any>>) {
          return items.map((opt) => {
            // 渲染下拉菜单项内容（图标 + 文字）
            const renderItemContent = () => {
              const content = [];
              // 支持图标
              if (opt.icon) {
                content.push(h(ElIcon, { class: 'mr-1' }, () => h(IconifyIcon, { icon: opt.icon })));
              }
              content.push(h('span', { class: opt.type === 'danger' ? 'text-danger' : '' }, opt.text));
              return content;
            };

            return h(
              ElDropdownItem,
              {
                key: opt.code,
                divided: opt.divided || false,
                onClick: () => {
                  attrs?.onClick?.({
                    code: opt.code,
                    row,
                  });
                },
              },
              {
                default: renderItemContent,
              },
            );
          });
        }

        // 下拉菜单渲染
        function renderMoreDropdown() {
          // 支持配置触发方式：click 或 hover
          const trigger = attrs?.dropdownTrigger || 'click';
          return h(
            ElDropdown,
            {
              trigger,
              class: 'ml-[12px]',
            },
            {
              default: () =>
                h(
                  ElButton,
                  { link: true, type: 'primary' },
                  {
                    default: () => [
                      $t('common.more'),
                      h(ElIcon, { class: 'el-icon--right' }, () => h(IconifyIcon, { icon: 'ep:arrow-down' })),
                    ],
                  },
                ),
              dropdown: () => h(ElDropdownMenu, {}, { default: () => renderDropdownItems(dropdownBtns) }),
            },
          );
        }

        // 如果没有可显示的操作项，返回空
        if (allOperations.length === 0) {
          return [] as any;
        }

        // 构建渲染内容
        const renderContent: any[] = [];

        // 直接显示的按钮
        if (directBtns.length > 0) {
          renderContent.push(...directBtns.map((opt) => (opt.code === 'delete' ? renderConfirm(opt) : renderBtn(opt))));
        }

        // 下拉菜单按钮
        if (dropdownBtns.length > 0) {
          renderContent.push(renderMoreDropdown());
        }

        return h(
          'div',
          {
            class: 'flex table-operations',
            style: { justifyContent: align },
          },
          renderContent,
        );
      },
    });

    // 这里可以自行扩展 vxe-table 的全局配置，比如自定义格式化
    // vxeUI.formats.add
  },
  useVbenForm,
});

// export { useVbenVxeGrid };

// 全局搜索表单默认配置
const globalFormOptions: VbenFormProps = {
  showCollapseButton: true,
  submitOnChange: false,
  submitOnEnter: true,
  // 在这里统一设置全局的搜索表单行为
};

// 从原始函数推导正确的 options 类型（包含 formOptions 等自定义属性）
type VxeGridOptions<T extends Record<string, any>> = Parameters<
  typeof useVbenVxeGridOriginal<T, ComponentType, ComponentPropsMap>
>[0];

export function useVbenVxeGrid<T extends Record<string, any>>(options: VxeGridOptions<T>) {
  // 如果页面传了 formOptions，就将全局默认配置合并进去
  const mergedOptions: VxeGridOptions<T> = options.formOptions
    ? {
        ...options,
        formOptions: {
          ...globalFormOptions,
          ...options.formOptions, // 页面级配置优先级更高
        },
      }
    : options;

  return useVbenVxeGridOriginal<T, ComponentType, ComponentPropsMap>(mergedOptions);
}

export type OnActionClickParams<T = Recordable<any>> = {
  code: string;
  row: T;
};
export type OnActionClickFn<T = Recordable<any>> = (params: OnActionClickParams<T>) => void;

export type * from '@vben/plugins/vxe-table';
