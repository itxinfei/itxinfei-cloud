import type { SystemGenApi } from '#/api/system/gen';

const demoModules: SystemGenApi.GenModule[] = [
  {
    apiBase: '/core',
    apiPrefixEnv: 'VITE_SYSTEM_PREFIX_URL',
    name: 'system',
    packageName: 'com.itxinfei.system',
    viewDir: 'apps/web-admin/src/views/system',
  },
  {
    apiBase: '/core',
    apiPrefixEnv: 'VITE_RESOURCE_PREFIX_URL',
    name: 'resource',
    packageName: 'com.itxinfei.resource',
    viewDir: 'apps/web-admin/src/views/resource',
  },
];

export const demoGenConfig: SystemGenApi.GenConfig = {
  dataScopeEnabled: false,
  defaultClientCode: 'admin',
  defaultParentMenuCode: 'SYSTEM',
  excludedTablePrefixes: ['sys_', 'qrtz_'],
  modules: demoModules,
};

const demoTables: SystemGenApi.GenTable[] = [
  {
    className: 'Notice',
    entityVar: 'notice',
    menuCode: 'SYSTEM_NOTICE',
    menuName: '公告管理',
    moduleName: 'system',
    tableComment: '系统公告',
    tableName: 'sys_notice',
    columns: [
      {
        columnName: 'id',
        javaField: 'id',
        javaType: 'Long',
        label: '主键',
        listFlag: false,
        formFlag: false,
        queryType: 'EQ',
        required: true,
        tsType: 'number',
      },
      {
        columnName: 'tenant_code',
        javaField: 'tenantCode',
        javaType: 'String',
        label: '租户编码',
        queryFlag: true,
        queryType: 'EQ',
        tsType: 'string',
      },
      {
        columnName: 'notice_title',
        javaField: 'noticeTitle',
        javaType: 'String',
        label: '公告标题',
        queryFlag: true,
        queryType: 'LIKE',
        required: true,
        tsType: 'string',
      },
      {
        columnName: 'notice_type',
        dictTypeCode: 'NOTICE_TYPE',
        formComponent: 'Select',
        javaField: 'noticeType',
        javaType: 'String',
        label: '公告类型',
        queryFlag: true,
        queryType: 'EQ',
        tsType: 'string',
      },
      {
        columnName: 'notice_content',
        formComponent: 'Textarea',
        javaField: 'noticeContent',
        javaType: 'String',
        label: '公告内容',
        listFlag: false,
        tsType: 'string',
      },
      {
        columnName: 'status',
        formComponent: 'Switch',
        javaField: 'status',
        javaType: 'String',
        label: '状态',
        queryType: 'EQ',
        tsType: 'string',
      },
      {
        columnName: 'create_time',
        formComponent: 'DatePicker',
        formFlag: false,
        javaField: 'createTime',
        javaType: 'Date',
        label: '创建时间',
        listFlag: true,
        queryFlag: true,
        queryType: 'BETWEEN',
        tsType: 'string',
      },
      {
        columnName: 'del_flag',
        javaField: 'delFlag',
        javaType: 'String',
        label: '删除标记',
        listFlag: false,
        tsType: 'string',
      },
    ],
    warnings: [{ code: 'NO_UNIQUE_COLUMN', message: '演示数据：未检测到唯一索引字段' }],
  },
  {
    className: 'DemoOrder',
    entityVar: 'demoOrder',
    menuCode: 'DEMO_ORDER',
    menuName: '演示订单',
    moduleName: 'system',
    tableComment: '代码生成演示订单',
    tableName: 'demo_order',
    columns: [
      {
        columnName: 'id',
        javaField: 'id',
        javaType: 'Long',
        label: '主键',
        listFlag: false,
        formFlag: false,
        tsType: 'number',
      },
      {
        columnName: 'order_no',
        javaField: 'orderNo',
        javaType: 'String',
        label: '订单号',
        queryFlag: true,
        queryType: 'LIKE',
        required: true,
        tsType: 'string',
      },
      {
        columnName: 'customer_name',
        javaField: 'customerName',
        javaType: 'String',
        label: '客户名称',
        queryFlag: true,
        queryType: 'LIKE',
        tsType: 'string',
      },
      {
        columnName: 'amount',
        javaField: 'amount',
        javaType: 'BigDecimal',
        label: '订单金额',
        queryType: 'GE',
        tsType: 'number',
      },
      {
        columnName: 'create_time',
        javaField: 'createTime',
        javaType: 'Date',
        label: '创建时间',
        formFlag: false,
        tsType: 'string',
      },
    ],
    warnings: [
      { code: 'NO_TENANT_COLUMN', message: '演示数据：表缺少租户字段' },
      { code: 'NO_LOGIC_DELETE_COLUMN', message: '演示数据：表缺少逻辑删除字段' },
    ],
  },
];

export function getDemoGenTables(params: Record<string, any> = {}) {
  const tableName = String(params.tableName ?? '').trim();
  const tableComment = String(params.tableComment ?? '').trim();
  return demoTables
    .filter((table) => {
      if (tableName && !table.tableName.includes(tableName)) return false;
      if (tableComment && !(table.tableComment ?? '').includes(tableComment)) return false;
      return true;
    })
    .map((table) => ({
      tableComment: table.tableComment,
      tableName: table.tableName,
    }));
}

export function getDemoGenTableDetail(tableName: string): SystemGenApi.GenTable {
  const table = demoTables.find((item) => item.tableName === tableName);
  if (!table) {
    return {
      tableComment: '演示数据表',
      tableName,
      warnings: [{ code: 'NO_UNIQUE_COLUMN', message: '演示数据：未检测到唯一索引字段' }],
    };
  }
  return {
    ...table,
    columns: table.columns?.map((column) => ({ ...column })),
    warnings: table.warnings?.map((warning) => (typeof warning === 'string' ? { code: warning } : { ...warning })),
  };
}

function createReadme(body: SystemGenApi.GenConfigBO) {
  return [
    `${body.menuName || body.tableName} 代码生成演示包`,
    '',
    `表名：${body.tableName}`,
    `类名：${body.className || '-'}`,
    `实体变量：${body.entityVar || '-'}`,
    `菜单编码：${body.menuCode || '-'}`,
    `菜单脚本：sql/${body.tableName}_menu.sql`,
    '',
    '演示模式仅生成示例内容，真实文件请连接后端后下载。',
  ].join('\n');
}

function createMenuSql(body: SystemGenApi.GenConfigBO) {
  const menuCode = body.menuCode || body.tableName.toUpperCase();
  const menuName = body.menuName || body.tableName;
  return [
    `-- ${menuName} 菜单脚本（演示）`,
    'INSERT INTO sys_function (code, function_name, function_type, url, route, parent_code, sort)',
    `VALUES ('${menuCode}', '${menuName}', 1, '/core/${body.entityVar || body.tableName}', '/system/${body.entityVar || body.tableName}/index', '${body.parentMenuCode || 'SYSTEM'}', ${body.sort ?? 100});`,
    '',
    `INSERT INTO sys_function (code, function_name, function_type, parent_code) VALUES ('${menuCode}_QUERY', '查询', 0, '${menuCode}');`,
    `INSERT INTO sys_function (code, function_name, function_type, parent_code) VALUES ('${menuCode}_ADD', '新增', 0, '${menuCode}');`,
    `INSERT INTO sys_function (code, function_name, function_type, parent_code) VALUES ('${menuCode}_UPDATE', '修改', 0, '${menuCode}');`,
    `INSERT INTO sys_function (code, function_name, function_type, parent_code) VALUES ('${menuCode}_DELETE', '删除', 0, '${menuCode}');`,
  ].join('\n');
}

export function createDemoGenPreview(body: SystemGenApi.GenConfigBO): SystemGenApi.GenPreview {
  const entityVar = body.entityVar || 'demoEntity';
  const className = body.className || 'DemoEntity';
  const menuName = body.menuName || body.tableName;

  const files: SystemGenApi.GenPreviewFile[] = [
    {
      content: [
        "import { requestClient } from '#/api/request';",
        '',
        'const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;',
        '',
        `export namespace ${className}Api {`,
        `  export interface ${className} {`,
        '    [key: string]: any;',
        '    id: string;',
        '  }',
        '}',
        '',
        `async function get${className}List(params: Record<string, any>) {`,
        `  return requestClient.get(\`\${systemPrefixUrl}/core/${entityVar}/list\`, { params });`,
        '}',
        '',
        `export { get${className}List };`,
      ].join('\n'),
      language: 'typescript',
      path: `apps/web-admin/src/api/system/${entityVar}.ts`,
    },
    {
      content: [
        '<script lang="ts" setup>',
        `import { Page } from '@vben/common-ui';`,
        '',
        `// ${menuName} 列表页（演示文件）`,
        '</script>',
        '<template>',
        '  <Page auto-content-height>',
        `    <div class="p-4 text-sm">${menuName}</div>`,
        '  </Page>',
        '</template>',
      ].join('\n'),
      language: 'vue',
      path: `apps/web-admin/src/views/system/${entityVar}/index.vue`,
    },
    {
      content: [
        "import type { VbenFormSchema } from '#/adapter/form';",
        '',
        'export function useGridFormSchema(): VbenFormSchema[] {',
        '  return [];',
        '}',
      ].join('\n'),
      language: 'typescript',
      path: `apps/web-admin/src/views/system/${entityVar}/data.ts`,
    },
    {
      content: createMenuSql(body),
      language: 'sql',
      path: `sql/${body.tableName}_menu.sql`,
    },
    {
      content: createReadme(body),
      language: 'text',
      path: 'README.txt',
    },
  ];

  return {
    config: body,
    files,
    warnings: [
      { code: 'NO_ENABLE_COLUMN', message: '演示告警：表缺少启用状态字段' },
      { code: 'DATA_SCOPE_SQL_READY', message: '演示告警：数据权限 SQL 已生成' },
    ],
  };
}

const CRC32_POLYNOMIAL = 3_988_292_384;
const ZIP_CENTRAL_DIRECTORY_SIGNATURE = 33_639_248;
const ZIP_DOS_DATE = 33;
const ZIP_END_SIGNATURE = 101_010_256;
const ZIP_LOCAL_HEADER_SIGNATURE = 67_324_752;
const ZIP_UTF8_FLAG = 2048;

function crc32(bytes: Uint8Array) {
  let crc = -1;
  for (const byte of bytes) {
    let value = (crc ^ byte) & 255;
    for (let bit = 0; bit < 8; bit++) {
      value = value & 1 ? CRC32_POLYNOMIAL ^ (value >>> 1) : value >>> 1;
    }
    crc = (crc >>> 8) ^ value;
  }
  return (crc ^ -1) >>> 0;
}

/**
 * 演示模式生成一个仅存储（不压缩）的合法 zip
 */
export function createDemoGenZip(body: SystemGenApi.GenConfigBO) {
  const encoder = new TextEncoder();
  const files = createDemoGenPreview(body).files;
  const localChunks: Uint8Array[] = [];
  const centralChunks: Uint8Array[] = [];
  let offset = 0;

  for (const file of files) {
    const name = encoder.encode(file.path);
    const data = encoder.encode(file.content);
    const checksum = crc32(data);

    const local = new Uint8Array(30 + name.length + data.length);
    const localView = new DataView(local.buffer);
    localView.setUint32(0, ZIP_LOCAL_HEADER_SIGNATURE, true);
    localView.setUint16(4, 20, true);
    localView.setUint16(6, ZIP_UTF8_FLAG, true);
    localView.setUint16(12, ZIP_DOS_DATE, true);
    localView.setUint32(14, checksum, true);
    localView.setUint32(18, data.length, true);
    localView.setUint32(22, data.length, true);
    localView.setUint16(26, name.length, true);
    local.set(name, 30);
    local.set(data, 30 + name.length);
    localChunks.push(local);

    const central = new Uint8Array(46 + name.length);
    const centralView = new DataView(central.buffer);
    centralView.setUint32(0, ZIP_CENTRAL_DIRECTORY_SIGNATURE, true);
    centralView.setUint16(4, 20, true);
    centralView.setUint16(6, 20, true);
    centralView.setUint16(8, ZIP_UTF8_FLAG, true);
    centralView.setUint16(14, ZIP_DOS_DATE, true);
    centralView.setUint32(16, checksum, true);
    centralView.setUint32(20, data.length, true);
    centralView.setUint32(24, data.length, true);
    centralView.setUint16(28, name.length, true);
    centralView.setUint32(42, offset, true);
    central.set(name, 46);
    centralChunks.push(central);

    offset += local.length;
  }

  const centralSize = centralChunks.reduce((total, chunk) => total + chunk.length, 0);
  const end = new Uint8Array(22);
  const endView = new DataView(end.buffer);
  endView.setUint32(0, ZIP_END_SIGNATURE, true);
  endView.setUint16(8, files.length, true);
  endView.setUint16(10, files.length, true);
  endView.setUint32(12, centralSize, true);
  endView.setUint32(16, offset, true);

  const merged = new Uint8Array(
    [...localChunks, ...centralChunks, end].reduce((total, chunk) => total + chunk.length, 0),
  );
  let cursor = 0;
  for (const chunk of [...localChunks, ...centralChunks, end]) {
    merged.set(chunk, cursor);
    cursor += chunk.length;
  }

  return new Blob([merged], { type: 'application/zip' });
}
