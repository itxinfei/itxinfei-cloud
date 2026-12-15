import { describe, expect, it } from 'vitest';

import {
  buildFileTree,
  buildGenPayload,
  camelCase,
  createGenDraft,
  normalizeWarnings,
  pascalCase,
  upperSnakeCase,
} from '../helper';

describe('gen helper naming', () => {
  it('converts snake case names', () => {
    expect(pascalCase('sys_notice_info')).toBe('SysNoticeInfo');
    expect(camelCase('sys_notice_info')).toBe('sysNoticeInfo');
    expect(upperSnakeCase('sys_notice_info')).toBe('SYS_NOTICE_INFO');
    expect(camelCase('')).toBe('');
  });
});

describe('createGenDraft', () => {
  it('fills defaults from table and global config', () => {
    const draft = createGenDraft(
      {
        tableComment: '系统公告',
        tableName: 'sys_notice',
        columns: [{ columnName: 'notice_title' }, { columnName: 'status', listFlag: false }],
      } as any,
      {
        defaultClientCode: 'admin',
        defaultParentMenuCode: 'SYSTEM',
        modules: [{ name: 'system' }],
      },
    );

    expect(draft.values).toMatchObject({
      className: 'SysNotice',
      clientCode: 'admin',
      entityVar: 'sysNotice',
      logicDelete: true,
      menuCode: 'SYS_NOTICE',
      menuName: '系统公告',
      menuSqlMode: 'FULL',
      moduleName: 'system',
      parentMenuCode: 'SYSTEM',
      tenant: true,
    });
    expect(draft.columns[0]).toMatchObject({
      columnName: 'notice_title',
      formComponent: 'Input',
      javaField: 'noticeTitle',
      label: 'notice_title',
      listFlag: true,
      queryType: 'EQ',
    });
    expect(draft.columns[1]?.listFlag).toBe(false);
  });

  it('keeps backend provided config values', () => {
    const draft = createGenDraft(
      {
        className: 'Notice',
        clientCode: 'custom',
        entityVar: 'notice',
        moduleName: 'resource',
        tableName: 'sys_notice',
      } as any,
      { modules: [] },
    );

    expect(draft.values).toMatchObject({
      className: 'Notice',
      clientCode: 'custom',
      entityVar: 'notice',
      moduleName: 'resource',
    });
    expect(draft.values.parentMenuCode).toBe('');
  });
});

describe('buildGenPayload', () => {
  it('normalizes options and strips viewer-only column fields', () => {
    const payload = buildGenPayload(
      'sys_notice',
      {
        className: 'Notice',
        entityVar: 'notice',
        menuCode: 'SYS_NOTICE',
        menuName: '公告',
        sort: 12,
      },
      [
        {
          columnName: 'notice_title',
          dictTypeCode: '',
          formComponent: 'Input',
          formFlag: true,
          javaField: 'noticeTitle',
          javaType: 'String',
          label: '标题',
          listFlag: true,
          queryFlag: true,
          queryType: 'LIKE',
          required: true,
          tsType: 'string',
        },
      ],
    );

    expect(payload.options).toEqual({
      dataScope: false,
      enableSwitch: false,
      grantRoles: [],
      grantTenantCode: undefined,
      logicDelete: true,
      menuSqlMode: 'FULL',
      tenant: true,
    });
    expect(payload.columns[0]).toEqual({
      columnName: 'notice_title',
      dictTypeCode: undefined,
      formComponent: 'Input',
      formFlag: true,
      javaField: 'noticeTitle',
      label: '标题',
      listFlag: true,
      queryFlag: true,
      queryType: 'LIKE',
      required: true,
    });
    expect(payload.columns[0]).not.toHaveProperty('javaType');
    expect(payload.sort).toBe(12);
  });
});

describe('warnings and preview files', () => {
  it('normalizes warning shapes', () => {
    expect(normalizeWarnings(['NO_TENANT_COLUMN', { code: 'MENU_ONLY_MODE', message: 'only menu' }])).toEqual([
      { code: 'NO_TENANT_COLUMN' },
      { code: 'MENU_ONLY_MODE', message: 'only menu' },
    ]);
    expect(normalizeWarnings()).toEqual([]);
  });

  it('builds a grouped file tree', () => {
    const tree = buildFileTree([
      { content: '', path: 'apps/web-admin/src/api/notice.ts' },
      { content: '', path: 'apps/web-admin/src/views/notice/index.vue' },
      { content: '', path: 'README.txt' },
    ]);

    expect(tree.map((node) => node.label)).toEqual(['apps', 'README.txt']);
    expect(tree[0]?.children?.[0]?.label).toBe('web-admin');
    const srcNode = tree[0]?.children?.[0]?.children?.[0];
    const apiNode = srcNode?.children?.[0];
    expect(apiNode).toMatchObject({
      children: [{ label: 'notice.ts', path: 'apps/web-admin/src/api/notice.ts' }],
      label: 'api',
      path: 'apps/web-admin/src/api',
    });
  });
});
