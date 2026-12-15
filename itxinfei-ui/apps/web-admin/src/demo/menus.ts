export const demoMenus = [
  {
    code: 'DASHBOARD',
    functionName: '工作台',
    icon: 'lucide:layout-dashboard',
    isHide: false,
    sort: -1,
    target: '_self',
    url: '/dashboard',
    route: null,
    children: [
      {
        code: 'ANALYTICS',
        functionName: '分析页',
        icon: 'lucide:area-chart',
        isHide: false,
        sort: 0,
        target: '_self',
        url: '/dashboard/analytics',
        route: '/dashboard/analytics/index',
      },
      {
        code: 'WORKSPACE',
        functionName: '我的工作台',
        icon: 'lucide:layout-grid',
        isHide: false,
        sort: 1,
        target: '_self',
        url: '/dashboard/workspace',
        route: '/dashboard/workspace/index',
      },
    ],
  },
  {
    "code": "TENANT",
    "functionName": "租户管理",
    "icon": "lucide:cloud",
    "isHide": false,
    "sort": 0,
    "target": "_self",
    "url": "/tenant",
    "route": null,
    "children": [
      {
        "code": "SYSTEM_TENANT",
        "functionName": "租户管理",
        "icon": "lucide:building-2",
        "isHide": false,
        "sort": 0,
        "target": "_self",
        "url": "/core/tenant",
        "route": "/system/tenant/index"
      }
    ]
  },
  {
    "code": "ORG",
    "functionName": "组织权限",
    "icon": "lucide:users",
    "isHide": false,
    "sort": 1,
    "target": "_self",
    "url": "/org",
    "route": null,
    "children": [
      {
        "code": "SYSTEM_ORG",
        "functionName": "部门管理",
        "icon": "lucide:network",
        "isHide": false,
        "sort": 2,
        "target": "_self",
        "url": "/core/org",
        "route": "/system/org/index"
      },
      {
        "code": "POST",
        "functionName": "岗位管理",
        "icon": "lucide:badge-check",
        "isHide": false,
        "sort": 3,
        "target": "_self",
        "url": "/core/post",
        "route": "/system/post/index"
      },
      {
        "code": "SYSTEM_USER",
        "functionName": "用户管理",
        "icon": "lucide:user",
        "isHide": false,
        "sort": 3,
        "target": "_self",
        "url": "/core/user",
        "route": "/system/user/index"
      },
      {
        "code": "SYSTEM_ROLE",
        "functionName": "角色管理",
        "icon": "lucide:shield-check",
        "isHide": false,
        "sort": 4,
        "target": "_self",
        "url": "/core/role",
        "route": "/system/role/index"
      }
    ]
  },
  {
    "code": "SYSTEM",
    "functionName": "系统设置",
    "icon": "lucide:settings",
    "isHide": false,
    "sort": 3,
    "target": "_self",
    "url": "/system",
    "route": null,
    "children": [
      {
        "code": "SYSTEM_CLIENT",
        "functionName": "客户端管理",
        "icon": "lucide:smartphone",
        "isHide": false,
        "sort": 1,
        "target": "_self",
        "url": "/core/client",
        "route": "/system/client/index"
      },
      {
        "code": "SYSTEM_PARAMS",
        "functionName": "参数管理",
        "icon": "lucide:sliders-horizontal",
        "isHide": false,
        "sort": 6,
        "target": "_self",
        "url": "/core/param",
        "route": "/system/param/index"
      },
      {
        "code": "SYSTEM_DICT",
        "functionName": "数据字典",
        "icon": "lucide:book-open-text",
        "isHide": false,
        "sort": 8,
        "target": "_self",
        "url": "/core/dict",
        "route": "/system/dict/index"
      },
      {
        "code": "SYSTEM_GEN",
        "functionName": "代码生成",
        "icon": "lucide:file-code-2",
        "isHide": false,
        "sort": 9,
        "target": "_self",
        "url": "/core/gen",
        "route": "/system/gen/index"
      }
    ]
  },
  {
    "code": "RESOURCE",
    "functionName": "资源管理",
    "icon": "lucide:layers",
    "isHide": false,
    "sort": 4,
    "target": "_self",
    "url": "/resource",
    "route": null,
    "children": [
      {
        "code": "SYSTEM_FILE",
        "functionName": "文件管理",
        "icon": "lucide:folder-open",
        "isHide": false,
        "sort": 1,
        "target": "_self",
        "url": "/resource/file",
        "route": "/resource/file/index"
      },
      {
        "code": "SYSTEM_OSS",
        "functionName": "存储配置",
        "icon": "lucide:database",
        "isHide": false,
        "sort": 2,
        "target": "_self",
        "url": "/resource/oss",
        "route": "/resource/oss/index"
      },
      {
        "code": "SYSTEM_SMS",
        "functionName": "短信管理",
        "icon": "lucide:message-square-text",
        "isHide": false,
        "sort": 3,
        "target": "_self",
        "url": "/resource/sms",
        "route": "/resource/sms/index"
      }
    ]
  },
  {
    "code": "LOG",
    "functionName": "日志管理",
    "icon": "lucide:scroll-text",
    "isHide": false,
    "sort": 5,
    "target": "_self",
    "url": "/log",
    "route": null,
    "children": [
      {
        "code": "ERROR_LOG",
        "functionName": "错误日志",
        "icon": "lucide:circle-alert",
        "isHide": false,
        "sort": 5,
        "target": "_self",
        "url": "/log/error",
        "route": "/log/error/index"
      },
      {
        "code": "OPERATE_LOG",
        "functionName": "操作日志",
        "icon": "lucide:history",
        "isHide": false,
        "sort": 5,
        "target": "_self",
        "url": "/log/operate",
        "route": "/log/operate/index"
      }
    ]
  }
];
