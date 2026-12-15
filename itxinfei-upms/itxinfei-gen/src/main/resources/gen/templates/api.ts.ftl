import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const prefixUrl = import.meta.env.${config.apiPrefixEnv};

export namespace ${config.className}Api {
  /** ${config.tableComment} */
  export interface ${config.className} {
    [key: string]: any;
    /** 主键 */
    id: string;
<#list config.bizColumns as column>
    /** ${column.label?js_string} */
    ${column.javaField}?: ${column.tsType};
</#list>
  }
}

/**
 * 分页查询${config.menuName}
 */
async function get${config.className}List(params: Recordable<any>) {
  return requestClient.get<Array<${config.className}Api.${config.className}>>(
    `${r"${prefixUrl}"}${config.apiPath}/list`,
    { params },
  );
}

/**
 * ${config.menuName}详情
 * @param id 主键
 */
async function get${config.className}(id: string) {
  return requestClient.get<${config.className}Api.${config.className}>(
    `${r"${prefixUrl}"}${config.apiPath}/get/${r"${id}"}`,
  );
}

/**
 * 新增${config.menuName}
 */
async function create${config.className}(data: Partial<${config.className}Api.${config.className}>) {
  return requestClient.post(`${r"${prefixUrl}"}${config.apiPath}/add`, data);
}

/**
 * 修改${config.menuName}
 */
async function update${config.className}(data: Partial<${config.className}Api.${config.className}>) {
  return requestClient.put(`${r"${prefixUrl}"}${config.apiPath}/update`, data);
}

/**
 * 删除${config.menuName}
 * @param ids 主键，多个用逗号分隔
 */
async function delete${config.className}(ids: string) {
  return requestClient.delete(`${r"${prefixUrl}"}${config.apiPath}/delete`, {
    params: { ids },
  });
}
<#if config.enableSwitch>

/**
 * 启用停用${config.menuName}
 * @param id 主键
 * @param status 状态
 */
async function enable${config.className}(id: string, status: boolean) {
  return requestClient.post(`${r"${prefixUrl}"}${config.apiPath}/enable/${r"${id}"}`, {
    status,
  });
}
</#if>

export {
  create${config.className},
  delete${config.className},<#if config.enableSwitch>
  enable${config.className},</#if>
  get${config.className},
  get${config.className}List,
  update${config.className},
};
