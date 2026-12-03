import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemCityApi {
  export interface CityTreeNode {
    [key: string]: any;
    id: string;
    key: string;
    name: string;
    code: string;
    hasChildren: boolean;
    leaf?: boolean;
    pcode?: string;
    pname?: string;
    fullname?: string;
    lng?: number;
    lat?: number;
    countryCode?: string;
    cityType?: string;
    sortNum?: number;
    rankd?: number;
    note?: string;
  }

  export interface CityForm {
    id?: string;
    code: string;
    name?: string;
    fullname?: string;
    pcode?: string;
    pname?: string;
    lng?: number;
    lat?: number;
    countryCode?: string;
    cityType?: string;
    sortNum?: number;
    rankd?: number;
    note?: string;
  }
}

/**
 * 获取行政区划树（懒加载）
 * @param pcode 父级编码，顶级为 -1
 */
async function getCityLazyTree(params: { pcode: string }) {
  return requestClient.get<Array<SystemCityApi.CityTreeNode>>(`${systemPrefixUrl}/core/city/lazyTree`, { params });
}

/**
 * 获取行政区划详情
 * @param id 行政区划 key
 */
async function getCityDetail(id: string) {
  return requestClient.get<SystemCityApi.CityForm>(`${systemPrefixUrl}/core/city/get`, { params: { id } });
}

/**
 * 保存行政区划
 */
async function saveCity(data: SystemCityApi.CityForm) {
  return requestClient.post(`${systemPrefixUrl}/core/city/save`, data);
}

/**
 * 删除行政区划
 * @param ids 行政区划 ID
 */
async function deleteCity(ids: string) {
  return requestClient.delete(`${systemPrefixUrl}/core/city/delete`, {
    params: { ids },
  });
}

export { deleteCity, getCityDetail, getCityLazyTree, saveCity };
