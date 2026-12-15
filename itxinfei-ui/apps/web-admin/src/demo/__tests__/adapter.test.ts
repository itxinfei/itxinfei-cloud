import { describe, expect, it } from 'vitest';

import { demoAdapter } from '../adapter';

async function call(url: string, params: Record<string, any> = {}, data?: any) {
  const response = (await demoAdapter({
    data,
    headers: {},
    method: 'get',
    params,
    url,
  } as any)) as any;
  return response.data;
}

describe('演示模式 mock 适配层', () => {
  it('菜单接口返回演示菜单树', async () => {
    const body = await call('/itxinfei-system/core/function/listMenuTree');
    expect(body.code).toBe(200);
    expect(Array.isArray(body.data)).toBe(true);
    expect(body.data.some((menu: any) => menu.code === 'DASHBOARD')).toBe(true);
  });

  it('字典类型树返回前端表格需要的字段', async () => {
    const body = await call('/itxinfei-system/core/dict/dictTypeTree');
    expect(body.data.length).toBeGreaterThan(0);
    expect(body.data[0]).toMatchObject({
      delEnabled: expect.any(Boolean),
      dictTypeCode: expect.any(String),
      dictTypeName: expect.any(String),
      isTree: expect.any(Boolean),
    });
  });

  it('字典项按类型过滤并保持分页结构', async () => {
    const body = await call('/itxinfei-system/core/dict/listByType', {
      dictTypeCode_eq: 'USER_STATUS',
      pageNum: 1,
      pageSize: 10,
    });
    expect(body.data.list).toHaveLength(2);
    expect(body.data.total).toBe(2);
  });

  it('角色树接口返回可选节点', async () => {
    const body = await call('/itxinfei-system/core/role/tree');
    expect(body.data[0]).toMatchObject({ id: expect.any(String), name: expect.any(String) });
  });

  it('租户列表使用 tenantName 字段', async () => {
    const body = await call('/itxinfei-system/core/tenant/list', { pageNum: 1, pageSize: 10 });
    expect(body.data.list[0].tenantName).toBeTruthy();
  });

  it('演示账号密码错误时返回失败响应', async () => {
    const body = await call(
      '/itxinfei-auth/auth/login',
      {},
      { grantType: 'password', loginId: 'admin', passWord: 'bad' },
    );
    expect(body.code).toBe(500);
    expect(body.message).toContain('admin / 123456');
  });

  it('文件上传返回明确的失败提示，避免误以为上传成功', async () => {
    for (const url of ['/itxinfei-resource/file/upload', '/itxinfei-user/core/user/importUser']) {
      const body = await call(url, {}, { fileName: 'demo.xlsx' });
      expect(body.code).toBe(500);
      expect(body.message).toContain('演示环境未接入文件存储');
    }
  });
});
