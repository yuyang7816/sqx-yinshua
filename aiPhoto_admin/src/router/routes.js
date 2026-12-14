export const protectedRoutes = [
  {
    path: '/404',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue'),
    meta: { title: '页面不存在', hidden: true },
  },
  {
    path: '/dashboard',
    name: 'dashboard',
    component: () => import('@/views/DashboardView.vue'),
    meta: { title: '数据统计', icon: 'DataBoard', affix: true },
  },
  {
    path: '/users',
    name: 'users',
    component: () => import('@/views/user/UserListView.vue'),
    meta: { title: 'C端用户', icon: 'User' },
  },
  {
    path: '/business/photo-invite',
    name: 'business-photo-invite',
    component: () => import('@/views/business/PhotoInviteManageView.vue'),
    meta: { title: '邀请管理', icon: 'User' },
  },
  {
    path: '/photo-repair',
    name: 'photo-repair',
    redirect: '/business/photo-services',
    meta: { title: '修复业务', icon: 'Files' },
    children: [
      {
        path: '/business/photo-services',
        name: 'business-photo-services',
        component: () => import('@/views/business/PhotoServiceView.vue'),
        meta: { title: '修复服务' },
      },
      {
        path: '/business/photo-tasks',
        name: 'business-photo-tasks',
        component: () => import('@/views/business/PhotoRepairTaskView.vue'),
        meta: { title: '修复任务' },
      },
      {
        path: '/business/photo-records',
        name: 'business-photo-records',
        component: () => import('@/views/business/PhotoRepairRecordView.vue'),
        meta: { title: '修复记录' },
      },
      {
        path: '/business/photo-print',
        name: 'business-photo-print',
        component: () => import('@/views/business/PhotoPrintView.vue'),
        meta: { title: '冲印商品' },
      },
    ],
  },
  {
    path: '/photo-order',
    name: 'photo-order',
    redirect: '/business/photo-orders',
    meta: { title: '订单中心', icon: 'Files' },
    children: [
      {
        path: '/business/photo-orders',
        name: 'business-photo-orders',
        component: () => import('@/views/business/PhotoOrderView.vue'),
        meta: { title: '业务订单' },
      },
      {
        path: '/business/photo-refund-apply',
        name: 'business-photo-refund-apply',
        component: () => import('@/views/business/PhotoRefundApplyView.vue'),
        meta: { title: '售后管理' },
      },
    ],
  },
  {
    path: '/vip-manage',
    name: 'vip-manage',
    redirect: '/business/vip-plans',
    meta: { title: '会员管理', icon: 'Files' },
    children: [
      {
        path: '/business/vip-plans',
        name: 'business-vip-plans',
        component: () => import('@/views/business/VipPlanView.vue'),
        meta: { title: '会员套餐' },
      },
      {
        path: '/business/vip-rights',
        name: 'business-vip-rights',
        component: () => import('@/views/business/VipRightsView.vue'),
        meta: { title: '会员权益' },
      },
      {
        path: '/business/vip-orders',
        name: 'business-vip-orders',
        component: () => import('@/views/business/PhotoVipOrderView.vue'),
        meta: { title: '会员购买记录' },
      },
    ],
  },
  {
    path: '/photo-review',
    name: 'photo-review',
    redirect: '/business/photo-reviews',
    meta: { title: '评价与案例', icon: 'Files' },
    children: [
      {
        path: '/business/photo-reviews',
        name: 'business-photo-reviews',
        component: () => import('@/views/business/PhotoReviewView.vue'),
        meta: { title: '修复评价' },
      },
      {
        path: '/business/photo-cases',
        name: 'business-photo-cases',
        component: () => import('@/views/business/PhotoCaseView.vue'),
        meta: { title: '首页案例' },
      },
    ],
  },
  {
    path: '/business/photo-feedback',
    name: 'business-photo-feedback',
    component: () => import('@/views/business/PhotoFeedbackView.vue'),
    meta: { title: '意见反馈', icon: 'Files' },
  },
  {
    path: '/business/photo-content',
    name: 'business-photo-content',
    component: () => import('@/views/business/PhotoContentView.vue'),
    meta: { title: '内容配置', icon: 'Files' },
  },
  {
    path: '/business/message-list',
    name: 'business-message-list',
    component: () => import('@/views/business/MessageListView.vue'),
    meta: { title: '消息列表', icon: 'Files' },
  },
  {
    path: '/finance',
    name: 'finance',
    redirect: '/finance/withdraw',
    meta: { title: '财务管理', icon: 'Wallet' },
    children: [
      {
        path: '/finance/withdraw',
        name: 'finance-withdraw',
        component: () => import('@/views/business/FinanceWithdrawView.vue'),
        meta: { title: '提现管理' },
      },
      {
        path: '/finance/user-wallet',
        name: 'finance-user-wallet',
        component: () => import('@/views/business/UserWalletView.vue'),
        meta: { title: '用户钱包' },
      },
      {
        path: '/finance/wallet-transaction',
        name: 'finance-wallet-transaction',
        component: () => import('@/views/business/UserWalletTransactionView.vue'),
        meta: { title: '资金明细' },
      },
    ],
  },
  {
    path: '/system-configs',
    name: 'system-configs-top',
    component: () => import('@/views/system/SystemConfigView.vue'),
    meta: { title: '系统配置', icon: 'Setting', permission: 'sys:config:list' },
  },
  {
    path: '/system',
    name: 'system',
    redirect: '/system/admins',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: '/system/admins',
        name: 'system-admins',
        component: () => import('@/views/system/AdminManagerView.vue'),
        meta: { title: '管理员管理', permission: 'sys:user:list' },
      },
      {
        path: '/system/roles',
        name: 'system-roles',
        component: () => import('@/views/system/RoleManagerView.vue'),
        meta: { title: '角色管理', permission: 'sys:role:list' },
      },
      {
        path: '/system/menus',
        name: 'system-menus',
        component: () => import('@/views/system/MenuManagerView.vue'),
        meta: { title: '菜单管理', permission: 'sys:menu:list' },
      },
      {
        path: '/system/permissions',
        name: 'system-permissions',
        component: () => import('@/views/system/PermissionManagerView.vue'),
        meta: { title: '权限管理', permission: 'sys:menu:list' },
      },
      {
        path: '/system/dicts',
        name: 'system-dicts',
        component: () => import('@/views/system/DictManagerView.vue'),
        meta: { title: '字典管理', permission: 'sys:dict:list' },
      },
      {
        path: '/system/sms-templates',
        name: 'system-sms-templates',
        component: () => import('@/views/business/SmsTemplateView.vue'),
        meta: { title: '短信模板' },
      },
      {
        path: '/system/logs',
        name: 'system-logs',
        component: () => import('@/views/system/LogManagerView.vue'),
        meta: { title: '操作日志', permission: 'sys:log:list' },
      },
    ],
  },
]

export const whiteRoutes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录' },
  },
]
