/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：Itxinfei 演示站 mock 适配层，拦截全部 axios 请求并由本地假数据应答。
 */
import type { AxiosAdapter, InternalAxiosRequestConfig } from '@vben/request';

import type { SystemGenApi } from '#/api/system/gen';

import { createDemoGenPreview, createDemoGenZip, demoGenConfig, getDemoGenTableDetail, getDemoGenTables } from './gen';
import { demoMenus } from './menus';

const ok = (data: any) => ({ code: 200, data, message: 'ok' });
const fail = (message: string) => ({ code: 500, data: null, message });

function reply(config: InternalAxiosRequestConfig, body: any) {
  return Promise.resolve({
    data: body,
    status: 200,
    statusText: 'OK',
    headers: {},
    config,
  } as any);
}

function readBody(config: InternalAxiosRequestConfig): Record<string, any> {
  const raw = config.data;
  if (!raw) return {};
  if (typeof raw === 'string') {
    try {
      return JSON.parse(raw);
    } catch {
      return {};
    }
  }
  return raw;
}

function readParams(config: InternalAxiosRequestConfig): Record<string, any> {
  const p: any = config.params ?? {};
  return p;
}

function paginate<T>(list: T[], params: Record<string, any>) {
  const pageNum = Number(params.pageNum ?? params.current ?? 1) || 1;
  const pageSize = Number(params.pageSize ?? params.size ?? 10) || 10;
  const start = (pageNum - 1) * pageSize;
  const rows = list.slice(start, start + pageSize);
  return {
    current: pageNum,
    size: pageSize,
    pages: Math.max(1, Math.ceil(list.length / pageSize)),
    total: list.length,
    list: rows,
    items: rows,
    records: rows,
    rows,
    result: rows,
    page: { total: list.length, currentPage: pageNum, pageSize },
  };
}

const orgs = [
  {
    id: '1000',
    name: '心飞软件',
    code: 'XFRJ',
    parentId: '0',
    sort: 0,
    type: 1,
    contactName: '心飞',
    contactPhone: '',
    hasChildren: true,
    children: [
      {
        id: '1100',
        name: '研发中心',
        code: 'RD',
        parentId: '1000',
        sort: 1,
        type: 1,
        contactName: '陈工',
        contactPhone: '138****6688',
        hasChildren: true,
        children: [
          { id: '1110', name: '平台组', code: 'RD-PLATFORM', parentId: '1100', sort: 1, type: 1, hasChildren: false },
          { id: '1120', name: '前端组', code: 'RD-FRONT', parentId: '1100', sort: 2, type: 1, hasChildren: false },
          { id: '1130', name: '测试组', code: 'RD-QA', parentId: '1100', sort: 3, type: 1, hasChildren: false },
        ],
      },
      {
        id: '1200',
        name: '产品中心',
        code: 'PD',
        parentId: '1000',
        sort: 2,
        type: 1,
        contactName: '李工',
        contactPhone: '139****8899',
        hasChildren: true,
        children: [
          { id: '1210', name: '产品组', code: 'PD-PRODUCT', parentId: '1200', sort: 1, type: 1, hasChildren: false },
        ],
      },
      {
        id: '1300',
        name: '运营中心',
        code: 'OP',
        parentId: '1000',
        sort: 3,
        type: 1,
        contactName: '王工',
        contactPhone: '137****9900',
        hasChildren: true,
        children: [
          { id: '1310', name: '客户成功组', code: 'OP-CS', parentId: '1300', sort: 1, type: 1, hasChildren: false },
        ],
      },
    ],
  },
];

const flatOrgs: any[] = [
  {
    id: '1000',
    name: '心飞软件',
    code: 'XFRJ',
    parentId: '0',
    sort: 0,
    type: 1,
    hasChildren: true,
    contactName: '心飞',
  },
  {
    id: '1100',
    name: '研发中心',
    code: 'RD',
    parentId: '1000',
    sort: 1,
    type: 1,
    hasChildren: true,
    contactName: '陈工',
  },
  { id: '1110', name: '平台组', code: 'RD-PLATFORM', parentId: '1100', sort: 1, type: 1, hasChildren: false },
  { id: '1120', name: '前端组', code: 'RD-FRONT', parentId: '1100', sort: 2, type: 1, hasChildren: false },
  { id: '1130', name: '测试组', code: 'RD-QA', parentId: '1100', sort: 3, type: 1, hasChildren: false },
  {
    id: '1200',
    name: '产品中心',
    code: 'PD',
    parentId: '1000',
    sort: 2,
    type: 1,
    hasChildren: true,
    contactName: '李工',
  },
  { id: '1210', name: '产品组', code: 'PD-PRODUCT', parentId: '1200', sort: 1, type: 1, hasChildren: false },
  {
    id: '1300',
    name: '运营中心',
    code: 'OP',
    parentId: '1000',
    sort: 3,
    type: 1,
    hasChildren: true,
    contactName: '王工',
  },
  { id: '1310', name: '客户成功组', code: 'OP-CS', parentId: '1300', sort: 1, type: 1, hasChildren: false },
];

const posts = [
  {
    id: '1',
    name: '架构师',
    code: 'ARCH',
    sort: 1,
    type: 1,
    status: 1,
    userNum: 2,
    remark: '平台技术负责人',
    createTime: '2024-03-11 09:12:00',
  },
  {
    id: '2',
    name: '后端工程师',
    code: 'BACKEND',
    sort: 2,
    type: 1,
    status: 1,
    userNum: 5,
    remark: 'Java 微服务开发',
    createTime: '2024-03-11 09:13:00',
  },
  {
    id: '3',
    name: '前端工程师',
    code: 'FRONTEND',
    sort: 3,
    type: 1,
    status: 1,
    userNum: 3,
    remark: 'Vue 3 前端开发',
    createTime: '2024-03-11 09:14:00',
  },
  {
    id: '4',
    name: '测试工程师',
    code: 'QA',
    sort: 4,
    type: 1,
    status: 1,
    userNum: 2,
    remark: '质量保障',
    createTime: '2024-03-11 09:15:00',
  },
  {
    id: '5',
    name: '产品经理',
    code: 'PM',
    sort: 5,
    type: 2,
    status: 1,
    userNum: 2,
    remark: '需求与方案',
    createTime: '2024-03-11 09:16:00',
  },
  {
    id: '6',
    name: '运维工程师',
    code: 'OPS',
    sort: 6,
    type: 2,
    status: 0,
    userNum: 1,
    remark: '部署与监控',
    createTime: '2024-03-11 09:17:00',
  },
];

const roleNames = ['超级管理员', '平台运维', '研发主管', '测试工程师', '产品经理', '只读访客'];

const users = [
  {
    id: '1',
    loginId: 'admin',
    nickName: '演示管理员',
    userName: '心飞',
    orgId: '1000',
    orgName: '心飞软件',
    postId: '1',
    postName: '架构师',
    roleName: '超级管理员',
    telephone: '138****0001',
    email: 'admin@itxinfei.local',
    activationStatus: true,
    onLine: 1,
    loginCount: 328,
    lastLoginTime: '2026-12-03 09:41:22',
    createTime: '2024-01-08 10:00:00',
  },
  {
    id: '2',
    loginId: 'chenyun',
    nickName: '陈云',
    userName: '陈云',
    orgId: '1110',
    orgName: '平台组',
    postId: '2',
    postName: '后端工程师',
    roleName: '研发主管',
    telephone: '138****0002',
    email: 'chenyun@itxinfei.local',
    activationStatus: true,
    onLine: 1,
    loginCount: 216,
    lastLoginTime: '2026-12-03 09:12:05',
    createTime: '2024-02-19 14:20:00',
  },
  {
    id: '3',
    loginId: 'liqian',
    nickName: '李倩',
    userName: '李倩',
    orgId: '1120',
    orgName: '前端组',
    postId: '3',
    postName: '前端工程师',
    roleName: '研发主管',
    telephone: '138****0003',
    email: 'liqian@itxinfei.local',
    activationStatus: true,
    onLine: 0,
    loginCount: 187,
    lastLoginTime: '2026-12-02 18:33:41',
    createTime: '2024-02-19 14:24:00',
  },
  {
    id: '4',
    loginId: 'wangtao',
    nickName: '王涛',
    userName: '王涛',
    orgId: '1110',
    orgName: '平台组',
    postId: '2',
    postName: '后端工程师',
    roleName: '测试工程师',
    telephone: '138****0004',
    email: 'wangtao@itxinfei.local',
    activationStatus: true,
    onLine: 0,
    loginCount: 142,
    lastLoginTime: '2026-12-02 15:08:10',
    createTime: '2024-04-02 09:31:00',
  },
  {
    id: '5',
    loginId: 'zhaomin',
    nickName: '赵敏',
    userName: '赵敏',
    orgId: '1130',
    orgName: '测试组',
    postId: '4',
    postName: '测试工程师',
    roleName: '测试工程师',
    telephone: '138****0005',
    email: 'zhaomin@itxinfei.local',
    activationStatus: true,
    onLine: 1,
    loginCount: 263,
    lastLoginTime: '2026-12-03 08:55:12',
    createTime: '2024-04-02 09:33:00',
  },
  {
    id: '6',
    loginId: 'sunlei',
    nickName: '孙磊',
    userName: '孙磊',
    orgId: '1210',
    orgName: '产品组',
    postId: '5',
    postName: '产品经理',
    roleName: '产品经理',
    telephone: '138****0006',
    email: 'sunlei@itxinfei.local',
    activationStatus: false,
    onLine: 0,
    loginCount: 74,
    lastLoginTime: '2026-11-21 11:20:33',
    createTime: '2024-06-15 16:40:00',
  },
  {
    id: '7',
    loginId: 'zhoujie',
    nickName: '周杰',
    userName: '周杰',
    orgId: '1310',
    orgName: '客户成功组',
    postId: '5',
    postName: '产品经理',
    roleName: '只读访客',
    telephone: '138****0007',
    email: 'zhoujie@itxinfei.local',
    activationStatus: true,
    onLine: 0,
    loginCount: 51,
    lastLoginTime: '2026-12-01 10:02:19',
    createTime: '2024-08-27 13:12:00',
  },
  {
    id: '8',
    loginId: 'wuyan',
    nickName: '吴燕',
    userName: '吴燕',
    orgId: '1310',
    orgName: '客户成功组',
    postId: '6',
    postName: '运维工程师',
    roleName: '平台运维',
    telephone: '138****0008',
    email: 'wuyan@itxinfei.local',
    activationStatus: true,
    onLine: 1,
    loginCount: 199,
    lastLoginTime: '2026-12-03 07:48:02',
    createTime: '2024-08-27 13:14:00',
  },
  {
    id: '9',
    loginId: 'xudong',
    nickName: '徐东',
    userName: '徐东',
    orgId: '1120',
    orgName: '前端组',
    postId: '3',
    postName: '前端工程师',
    roleName: '只读访客',
    telephone: '138****0009',
    email: 'xudong@itxinfei.local',
    activationStatus: true,
    onLine: 0,
    loginCount: 88,
    lastLoginTime: '2026-11-30 16:22:47',
    createTime: '2024-10-09 11:26:00',
  },
  {
    id: '10',
    loginId: 'heping',
    nickName: '何平',
    userName: '何平',
    orgId: '1110',
    orgName: '平台组',
    postId: '2',
    postName: '后端工程师',
    roleName: '平台运维',
    telephone: '138****0010',
    email: 'heping@itxinfei.local',
    activationStatus: true,
    onLine: 0,
    loginCount: 117,
    lastLoginTime: '2026-12-02 09:37:51',
    createTime: '2024-10-09 11:28:00',
  },
  {
    id: '11',
    loginId: 'gaoyuan',
    nickName: '高远',
    userName: '高远',
    orgId: '1130',
    orgName: '测试组',
    postId: '4',
    postName: '测试工程师',
    roleName: '测试工程师',
    telephone: '138****0011',
    email: 'gaoyuan@itxinfei.local',
    activationStatus: false,
    onLine: 0,
    loginCount: 39,
    lastLoginTime: '2026-11-18 14:05:26',
    createTime: '2025-01-06 10:15:00',
  },
  {
    id: '12',
    loginId: 'linxue',
    nickName: '林雪',
    userName: '林雪',
    orgId: '1210',
    orgName: '产品组',
    postId: '5',
    postName: '产品经理',
    roleName: '产品经理',
    telephone: '138****0012',
    email: 'linxue@itxinfei.local',
    activationStatus: true,
    onLine: 1,
    loginCount: 66,
    lastLoginTime: '2026-12-03 09:58:30',
    createTime: '2025-01-06 10:17:00',
  },
];

const roles = roleNames.map((name, i) => ({
  id: String(i + 1),
  code: ['SUPER_ADMIN', 'PLATFORM_OPS', 'RD_LEADER', 'QA', 'PM', 'GUEST'][i],
  name,
  remark: [
    '拥有全部菜单与按钮权限',
    '负责部署、监控与运维',
    '研发团队负责人',
    '质量保障与用例执行',
    '需求梳理与产品设计',
    '仅查看，不可编辑',
  ][i],
  sort: i + 1,
  createTime: '2024-01-08 10:05:00',
}));

const dicts = [
  {
    id: '1',
    name: '功能类型',
    code: 'FUNCTION_TYPE',
    status: 1,
    remark: '菜单 / 按钮 / 接口',
    createTime: '2024-01-08 10:20:00',
  },
  {
    id: '2',
    name: '用户状态',
    code: 'USER_STATUS',
    status: 1,
    remark: '启用 / 停用',
    createTime: '2024-01-08 10:21:00',
  },
  {
    id: '3',
    name: '数据权限范围',
    code: 'DATA_SCOPE',
    status: 1,
    remark: '全部 / 本部门 / 本人',
    createTime: '2024-01-08 10:22:00',
  },
];

const dictItems: Record<string, any[]> = {
  DATA_SCOPE: [
    {
      id: '301',
      name: '全部数据',
      code: 'ALL',
      isStop: false,
      params: { locale: '全部数据' },
      dictTypeCode: 'DATA_SCOPE',
    },
    {
      id: '302',
      name: '本部门数据',
      code: 'DEPT',
      isStop: false,
      params: { locale: '本部门数据' },
      dictTypeCode: 'DATA_SCOPE',
    },
    {
      id: '303',
      name: '本人数据',
      code: 'SELF',
      isStop: false,
      params: { locale: '本人数据' },
      dictTypeCode: 'DATA_SCOPE',
    },
  ],
  FUNCTION_TYPE: [
    { id: '101', name: '菜单', code: '1', isStop: false, params: { locale: '菜单' }, dictTypeCode: 'FUNCTION_TYPE' },
    { id: '102', name: '按钮', code: '2', isStop: false, params: { locale: '按钮' }, dictTypeCode: 'FUNCTION_TYPE' },
    { id: '103', name: '接口', code: '3', isStop: false, params: { locale: '接口' }, dictTypeCode: 'FUNCTION_TYPE' },
  ],
  USER_STATUS: [
    { id: '201', name: '启用', code: '1', isStop: false, params: { locale: '启用' }, dictTypeCode: 'USER_STATUS' },
    { id: '202', name: '停用', code: '0', isStop: false, params: { locale: '停用' }, dictTypeCode: 'USER_STATUS' },
  ],
};

const paramRows = [
  {
    id: '1',
    name: '系统名称',
    code: 'SYSTEM_NAME',
    value: 'Itxinfei 微服务快速开发平台',
    status: 1,
    note: '登录页与导航栏展示',
    createTime: '2024-01-08 10:30:00',
  },
  {
    id: '2',
    name: '登录失败锁定次数',
    code: 'LOGIN_FAIL_LIMIT',
    value: '5',
    status: 1,
    note: '连续失败 5 次锁定账号',
    createTime: '2024-01-08 10:31:00',
  },
  {
    id: '3',
    name: 'Token 有效期（分钟）',
    code: 'TOKEN_EXPIRE',
    value: '120',
    status: 1,
    note: '访问令牌过期时间',
    createTime: '2024-01-08 10:32:00',
  },
];

const clients = [
  {
    id: '1',
    name: '后台管理端',
    clientCode: 'admin',
    clientSecret: '******',
    accessTokenValidity: 7200,
    refreshTokenValidity: 86_400,
    params: { loginLimit: 1 },
    status: 1,
    remark: 'Itxinfei Cloud 管理端',
    createTime: '2024-01-08 10:40:00',
  },
  {
    id: '2',
    name: '移动端',
    clientCode: 'app',
    clientSecret: '******',
    accessTokenValidity: 7200,
    refreshTokenValidity: 2_592_000,
    params: { loginLimit: 3 },
    status: 1,
    remark: 'uni-app 移动端',
    createTime: '2024-01-08 10:41:00',
  },
];

const fileGroups = [
  { id: '10', name: '产品文档' },
  { id: '11', name: '部署资料' },
  { id: '12', name: '接口与测试' },
];

const storageTypeOptions = [
  { code: 'LOCAL', name: '本地存储' },
  { code: 'RUSTFS', name: 'RustFS' },
];

const files = [
  {
    id: '1',
    name: '产品需求说明书.pdf',
    mark: 'prd-8f2a',
    fileType: 'pdf',
    fileSize: 2_516_582,
    groupId: '10',
    createTime: '2026-12-01 15:20:00',
    params: { storageType: 'RustFS' },
  },
  {
    id: '2',
    name: '系统部署手册.pdf',
    mark: 'deploy-3c1b',
    fileType: 'pdf',
    fileSize: 1_887_436,
    groupId: '11',
    createTime: '2026-12-02 09:12:00',
    params: { storageType: 'RustFS' },
  },
  {
    id: '3',
    name: '接口清单.xlsx',
    mark: 'api-77de',
    fileType: 'xlsx',
    fileSize: 364_544,
    groupId: '12',
    createTime: '2026-12-02 16:40:00',
    params: { storageType: 'LOCAL' },
  },
  {
    id: '4',
    name: '数据库设计说明书.docx',
    mark: 'db-5f0c',
    fileType: 'docx',
    fileSize: 947_200,
    groupId: '10',
    createTime: '2026-12-02 14:05:00',
    params: { storageType: 'RustFS' },
  },
  {
    id: '5',
    name: '前端UI评审记录.pptx',
    mark: 'ui-9d21',
    fileType: 'pptx',
    fileSize: 5_242_880,
    groupId: '10',
    createTime: '2026-12-01 17:32:00',
    params: { storageType: 'RustFS' },
  },
  {
    id: '6',
    name: '冒烟测试用例.xlsx',
    mark: 'smoke-71ab',
    fileType: 'xlsx',
    fileSize: 212_992,
    groupId: '12',
    createTime: '2026-12-01 10:18:00',
    params: { storageType: 'LOCAL' },
  },
  {
    id: '7',
    name: '演示数据初始化脚本.zip',
    mark: 'seed-e4b8',
    fileType: 'zip',
    fileSize: 1_256_064,
    groupId: '11',
    createTime: '2026-11-30 20:09:00',
    params: { storageType: 'RustFS' },
  },
  {
    id: '8',
    name: 'Nacos配置备份.zip',
    mark: 'nacos-2c9f',
    fileType: 'zip',
    fileSize: 786_432,
    groupId: '11',
    createTime: '2026-11-30 09:41:00',
    params: { storageType: 'RustFS' },
  },
  {
    id: '9',
    name: '性能压测报告.pdf',
    mark: 'perf-6a13',
    fileType: 'pdf',
    fileSize: 3_355_443,
    groupId: '12',
    createTime: '2026-11-29 16:26:00',
    params: { storageType: 'RustFS' },
  },
  {
    id: '10',
    name: '变更记录.md',
    mark: 'changelog-b7d2',
    fileType: 'md',
    fileSize: 18_432,
    groupId: '10',
    createTime: '2026-11-28 11:03:00',
    params: { storageType: 'LOCAL' },
  },
  {
    id: '11',
    name: '第三方接口对接说明.pdf',
    mark: 'third-8e5d',
    fileType: 'pdf',
    fileSize: 1_153_433,
    groupId: '12',
    createTime: '2026-11-27 15:48:00',
    params: { storageType: 'LOCAL' },
  },
  {
    id: '12',
    name: '运维值班记录.csv',
    mark: 'ops-3f71',
    fileType: 'csv',
    fileSize: 97_280,
    createTime: '2026-11-26 08:55:00',
    params: { storageType: 'LOCAL' },
  },
];

const dictSelectData: Record<string, Array<{ label: string; value: string }>> = {
  SMS_CATEGORY: [
    { label: '阿里云短信', value: 'ali' },
    { label: '腾讯云短信', value: 'tencent' },
    { label: '本地测试', value: 'local' },
  ],
};

const ossConfigs = [
  {
    id: '1',
    name: 'RustFS 对象存储',
    code: 'rustfs',
    category: 'RUSTFS',
    accessKey: 'demo-access-key',
    secretKey: '****',
    bucketName: 'itxinfei-demo',
    region: 'local',
    isDefault: true,
    isSystem: true,
  },
  {
    id: '2',
    name: '本地磁盘存储',
    code: 'local',
    category: 'LOCAL',
    accessKey: 'local',
    secretKey: '****',
    bucketName: 'uploads',
    region: '',
    isDefault: false,
    isSystem: false,
  },
];

const smsConfigs = [
  {
    id: '1',
    name: '阿里云短信',
    code: 'aliyun',
    category: 'ali',
    accessKey: 'LTAI5tDemoKey****',
    secretKey: '****',
    template: 'SMS_208765432',
    sign: '心飞软件',
    regionId: 'cn-hangzhou',
    params: { category: 'ali' },
  },
  {
    id: '2',
    name: '腾讯云短信',
    code: 'tencent',
    category: 'tencent',
    accessKey: 'AKIDDemo****',
    secretKey: '****',
    template: '1567890',
    sign: '心飞软件',
    regionId: 'ap-guangzhou',
    params: { category: 'tencent' },
  },
  {
    id: '3',
    name: '本地测试短信',
    code: 'local',
    category: 'local',
    accessKey: 'local',
    secretKey: 'local',
    template: 'DEMO_TPL',
    sign: '心飞演示',
    params: { category: 'local' },
  },
];

const errorLogs = [
  {
    id: '1',
    serverName: 'itxinfei-system',
    serverIp: '192.168.20.12',
    env: 'dev',
    operIp: '192.168.20.88',
    operName: 'chenyun',
    clientCode: 'admin',
    url: '/itxinfei-system/core/user/loginInfo',
    method: 'GET',
    methodClass: 'com.itxinfei.system.service.impl.UserServiceImpl',
    methodName: 'loginInfo',
    lineNumber: 128,
    exceptionName: 'java.lang.NullPointerException',
    message: 'NullPointerException: user info cache miss',
    error:
      'java.lang.NullPointerException\n\tat com.itxinfei.system.service.impl.UserServiceImpl.loginInfo(UserServiceImpl.java:128)',
    param: '{"userId":"1"}',
    createTime: '2026-12-02 22:14:08',
  },
  {
    id: '2',
    serverName: 'itxinfei-auth',
    serverIp: '192.168.20.11',
    env: 'dev',
    operIp: '192.168.20.88',
    operName: 'admin',
    clientCode: 'admin',
    url: '/itxinfei-auth/auth/login',
    method: 'POST',
    methodClass: 'com.itxinfei.auth.controller.AuthController',
    methodName: 'login',
    lineNumber: 96,
    exceptionName: 'org.springframework.security.authentication.BadCredentialsException',
    message: '用户名或密码错误',
    error: 'org.springframework.security.authentication.BadCredentialsException: 用户名或密码错误',
    param: '{"loginId":"admin"}',
    createTime: '2026-12-02 20:31:52',
  },
  {
    id: '3',
    serverName: 'itxinfei-resource',
    serverIp: '192.168.20.13',
    env: 'test',
    operIp: '192.168.20.88',
    operName: 'wuyan',
    clientCode: 'admin',
    url: '/itxinfei-resource/file/upload',
    method: 'POST',
    methodClass: 'com.itxinfei.resource.service.OssService',
    methodName: 'upload',
    lineNumber: 74,
    exceptionName: 'java.net.ConnectException',
    message: 'ConnectException: rustfs connect timeout',
    error: 'java.net.ConnectException: Connection timed out',
    param: '{"fileName":"prd.pdf"}',
    createTime: '2026-12-01 11:05:33',
  },
];

const operateLogs = [
  {
    id: '1',
    title: '新增用户',
    businessType: 'INSERT',
    businessTypeStr: '新增',
    serverName: 'itxinfei-system',
    serverIp: '192.168.20.12',
    env: 'dev',
    operIp: '192.168.20.88',
    operName: 'admin',
    clientCode: 'admin',
    url: '/itxinfei-system/core/user/add',
    method: 'POST',
    methodClass: 'com.itxinfei.system.controller.UserController',
    methodName: 'add',
    param: '{"loginId":"linxue"}',
    returnContent: '{"code":200}',
    status: 1,
    params: { businessType: '新增', status: '成功' },
    errorMsg: '',
    createTime: '2026-12-03 09:12:03',
  },
  {
    id: '2',
    title: '修改角色权限',
    businessType: 'UPDATE',
    businessTypeStr: '修改',
    serverName: 'itxinfei-system',
    serverIp: '192.168.20.12',
    env: 'dev',
    operIp: '192.168.20.101',
    operName: 'chenyun',
    clientCode: 'admin',
    url: '/itxinfei-system/core/role/addFunction',
    method: 'POST',
    methodClass: 'com.itxinfei.system.controller.RoleController',
    methodName: 'addFunction',
    param: '{"roleId":"2"}',
    returnContent: '{"code":200}',
    status: 1,
    params: { businessType: '修改', status: '成功' },
    errorMsg: '',
    createTime: '2026-12-02 17:40:11',
  },
  {
    id: '3',
    title: '删除字典项',
    businessType: 'DELETE',
    businessTypeStr: '删除',
    serverName: 'itxinfei-system',
    serverIp: '192.168.20.12',
    env: 'dev',
    operIp: '192.168.20.88',
    operName: 'admin',
    clientCode: 'admin',
    url: '/itxinfei-system/core/dict/delete',
    method: 'DELETE',
    methodClass: 'com.itxinfei.system.controller.DictController',
    methodName: 'delete',
    param: '{"ids":"9"}',
    returnContent: '{"code":200}',
    status: 1,
    params: { businessType: '删除', status: '成功' },
    errorMsg: '',
    createTime: '2026-12-02 14:22:45',
  },
  {
    id: '4',
    title: '导出用户数据',
    businessType: 'EXPORT',
    businessTypeStr: '导出',
    serverName: 'itxinfei-system',
    serverIp: '192.168.20.12',
    env: 'dev',
    operIp: '192.168.20.133',
    operName: 'zhaomin',
    clientCode: 'admin',
    url: '/itxinfei-system/core/user/exportUser',
    method: 'GET',
    methodClass: 'com.itxinfei.system.controller.UserController',
    methodName: 'exportUser',
    param: '{}',
    returnContent: '{"code":500}',
    status: 0,
    params: { businessType: '导出', status: '失败' },
    errorMsg: '导出超时，请缩小查询范围后重试',
    createTime: '2026-12-01 10:48:20',
  },
];

const tenants = [
  {
    id: '1',
    tenantCode: '000000',
    tenantName: '心飞软件（演示租户）',
    domain: 'demo.itxinfei.cloud',
    contactName: '心飞',
    contactPhone: '138****0000',
    accountNumber: -1,
    expireTime: null,
    status: 1,
    createTime: '2024-01-08 10:50:00',
  },
  {
    id: '2',
    tenantCode: 'XFRJ',
    tenantName: '心飞软件',
    domain: 'xfsoft.local',
    contactName: '陈工',
    contactPhone: '138****6688',
    accountNumber: 200,
    expireTime: '2027-12-31 23:59:59',
    status: 1,
    createTime: '2024-03-01 09:00:00',
  },
];

const systemConfig = {
  anonymousRoleId: '0',
  enableDemo: true,
  enableForgetPassword: false,
  enableRegister: false,
  enableTenant: false,
  languageCodeHeader: 'Accept-Language',
  menuCodeHeader: 'itxinfei-menu-code',
  rootRoleId: '1',
  tenantCodeHeader: 'itxinfei-tenant-code',
};

const loginUser = {
  userId: '1',
  username: 'admin',
  realName: '心飞',
  nickName: '演示管理员',
  avatar: '',
  orgName: '心飞软件',
  postName: '架构师',
  roles: ['super'],
  homePath: '/dashboard/analytics',
  desc: '演示环境 · 心飞软件',
  token: 'demo-token',
};

function resolve(config: InternalAxiosRequestConfig): any {
  const url = config.url ?? '';
  const method = String(config.method ?? 'get').toLowerCase();
  const params = readParams(config);
  const body = readBody(config);

  if (url.includes('/core/gen/download')) {
    return reply(config, createDemoGenZip(body as SystemGenApi.GenConfigBO));
  }
  if (url.includes('/core/gen/config')) {
    return reply(config, ok(demoGenConfig));
  }
  if (url.includes('/core/gen/table/list')) {
    return reply(config, ok(getDemoGenTables(params)));
  }
  const genTableMatch = url.match(/\/core\/gen\/table\/([^/?]+)/);
  if (genTableMatch?.[1]) {
    return reply(config, ok(getDemoGenTableDetail(decodeURIComponent(genTableMatch[1]))));
  }
  if (url.includes('/core/gen/preview')) {
    return reply(config, ok(createDemoGenPreview(body as SystemGenApi.GenConfigBO)));
  }

  if (config.responseType === 'arraybuffer' || config.responseType === 'blob') {
    return reply(config, new ArrayBuffer(0));
  }

  if (url.includes('/core/system/configure')) {
    // 该接口走不做解包的 request 客户端，需要返回后端原始响应体
    return reply(config, { status: true, data: systemConfig, message: 'ok' });
  }
  if (url.includes('/core/tenant/configure')) {
    return reply(config, { status: true, data: { config: {}, tenantCode: null }, message: 'ok' });
  }
  if (url.includes('/auth/captcha')) {
    return reply(config, ok({ key: 'demo', image: '' }));
  }
  if (url.includes('/auth/login')) {
    if (body.grantType === 'refresh_token') {
      return reply(
        config,
        ok({ accessToken: 'demo-token', tokenType: 'Bearer', refreshToken: 'demo-refresh-token', expiresIn: 7200 }),
      );
    }
    if (body.loginId === 'admin' && body.passWord === '123456') {
      return reply(
        config,
        ok({ accessToken: 'demo-token', tokenType: 'Bearer', refreshToken: 'demo-refresh-token', expiresIn: 7200 }),
      );
    }
    return reply(config, fail('账号或密码不正确。演示账号：admin / 123456'));
  }
  if (url.includes('/auth/logout')) {
    return reply(config, ok(true));
  }
  if (url.includes('/core/user/loginInfo')) {
    return reply(config, ok(loginUser));
  }
  if (url.includes('/core/function/but/code')) {
    return reply(config, ok(['*']));
  }
  if (url.includes('/core/function/listMenuTree')) {
    return reply(config, ok(demoMenus));
  }

  if (url.includes('/core/user/list')) {
    return reply(config, ok(paginate(users, params)));
  }
  if (url.includes('/core/role/listTree')) {
    return reply(config, ok(roles.map((role) => ({ ...role, hasChildren: false, parentId: '0' }))));
  }
  if (url.includes('/core/role/tree')) {
    return reply(config, ok(roles.map((role) => ({ id: role.id, name: role.name }))));
  }
  if (url.includes('/core/role/list')) {
    return reply(config, ok(paginate(roles, params)));
  }
  if (url.includes('/core/org/tree') || url.includes('/core/org/listLazy')) {
    if (url.includes('listLazyByParent')) {
      const parentId = String(params.parentId ?? '');
      return reply(config, ok(flatOrgs.filter((o) => o.parentId === parentId)));
    }
    if (url.includes('listLazy')) {
      return reply(config, ok(flatOrgs.filter((o) => o.parentId === '0' || o.parentId === '1000')));
    }
    return reply(config, ok(orgs));
  }
  if (url.includes('/core/post/list')) {
    return reply(config, ok(paginate(posts, params)));
  }
  if (url.includes('/core/dict/dictSelect')) {
    const code = String(params.dictTypeCode ?? '');
    return reply(config, ok(dictSelectData[code] ?? []));
  }
  if (url.includes('/core/dict/dictTypeTree')) {
    return reply(
      config,
      ok(
        dicts.map((dict) => ({
          delEnabled: true,
          dictTypeCode: dict.code,
          dictTypeName: dict.name,
          id: dict.id,
          isTree: false,
        })),
      ),
    );
  }
  if (url.includes('/core/dict/listByType')) {
    const code = String(params.dictTypeCode_eq ?? '');
    return reply(config, ok(paginate(dictItems[code] ?? [], params)));
  }
  if (url.includes('/core/dict/list')) {
    return reply(config, ok(paginate(dicts, params)));
  }
  if (url.includes('/core/param/list')) {
    return reply(config, ok(paginate(paramRows, params)));
  }
  if (url.includes('/core/client/list')) {
    return reply(config, ok(paginate(clients, params)));
  }
  if (url.includes('/core/tenant/list')) {
    return reply(config, ok(paginate(tenants, params)));
  }
  if (url.includes('/file/group/list')) {
    return reply(config, ok(fileGroups));
  }
  if (url.includes('/file/storageType')) {
    return reply(config, ok(storageTypeOptions));
  }
  if (url.includes('/file/url/')) {
    return reply(config, ok('https://demo.local/files/preview.pdf'));
  }
  if (url.includes('/file/listPage') || url.includes('/file/list')) {
    const keyword = String(params.name ?? '').trim();
    const groupId = params.groupId_eq ? String(params.groupId_eq) : '';
    const storageType = params.storageType_eq ? String(params.storageType_eq) : '';
    const rows = files.filter((file) => {
      if (keyword && !file.name.includes(keyword)) return false;
      if (groupId && file.groupId !== groupId) return false;
      if (params.groupId_null && file.groupId) return false;
      if (storageType && file.params.storageType !== storageType) return false;
      return true;
    });
    return reply(config, ok(paginate(rows, params)));
  }
  if (url.includes('/oss/list')) {
    return reply(config, ok(paginate(ossConfigs, params)));
  }
  if (url.includes('/sms/list')) {
    return reply(config, ok(paginate(smsConfigs, params)));
  }
  if (url.includes('/log/error/list')) {
    return reply(config, ok(paginate(errorLogs, params)));
  }
  if (url.includes('/log/operate/list')) {
    return reply(config, ok(paginate(operateLogs, params)));
  }

  // 文件上传在演示环境没有真实存储：明确返回失败提示，避免“上传成功但内容丢失”
  if (url.includes('/file/upload') || url.includes('/core/user/importUser')) {
    return reply(config, fail('演示环境未接入文件存储，上传功能请下载源码后本地体验'));
  }

  // 其余写操作与查询统一返回成功空值，避免演示过程报错
  if (method === 'get') {
    return reply(config, ok(paginate([], params)));
  }
  return reply(config, ok(null));
}

export const demoAdapter: AxiosAdapter = (config) => resolve(config);

export function installDemoAdapter(clients: Array<{ instance: any }>) {
  for (const client of clients) {
    if (client?.instance?.defaults) {
      client.instance.defaults.adapter = demoAdapter;
    }
  }
}
