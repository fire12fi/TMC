import Vue from 'vue'
import VueRouter from 'vue-router'

// 解决重复点击路由报错问题
const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => err)
}

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'Manager',
    component: () => import('../views/Manager.vue'),
    redirect: '/login',
    children: [
      { path: '403', name: 'Auth', meta: { name: '无权限' }, component: () => import('../views/manager/Auth.vue') },
      { path: 'home', name: 'ManagerHome', meta: { name: '数据看板' }, component: () => import('../views/manager/Dashboard.vue') },
      { path: 'admin', name: 'Admin', meta: { name: '管理员信息', requireAdmin: true }, component: () => import('../views/manager/Admin.vue') },
      { path: 'user', name: 'User', meta: { name: '用户信息', requireAdmin: true }, component: () => import('../views/manager/User.vue') },
      { path: 'type', name: 'Type', meta: { name: '商品分类信息' }, component: () => import('../views/manager/Type.vue') },
      { path: 'goods', name: 'goods', meta: { name: '中药商品信息' }, component: () => import('../views/manager/ChineseMedicine.vue') },
      { path: 'commentlist', name: 'commentlist', meta: { name: '用户评价' }, component: () => import('../views/manager/CommentList.vue') },
      { path: 'person', name: 'ManagerPerson', meta: { name: '个人信息' }, component: () => import('../views/manager/Person.vue') },
      { path: 'carousel', name: 'Carousel', meta: { name: '轮播图信息' }, component: () => import('../views/manager/Carousel.vue') },
      { path: 'collect', name: 'ManagerCollect', meta: { name: '收藏信息' }, component: () => import('../views/manager/Collect.vue') },
      { path: 'order', name: 'ManagerOrder', meta: { name: '订单信息' }, component: () => import('../views/manager/Order.vue') },
      { path: 'qualificationManager', name: 'QualificationManager', meta: { name: '资质信息' }, component: () => import('../views/manager/QualificationManager.vue') },
      { path: 'refund', name: 'RefundManager', meta: { name: '退货审核' }, component: () => import('../views/manager/RefundManager.vue') }
    ]
  },
  // ====================== 【独立药师路由】 ======================
  {
    path: '/doctor',
    name: 'DoctorLayout',
    component: () => import('../views/doctor/DoctorLayout.vue'), // 布局页
    redirect: '/doctor/home',
    children: [
      {
        path: 'home',
        name: 'DoctorHome',
        meta: { name: '药师工作台' },
        component: () => import('../views/doctor/DoctorHome.vue') // 工作台首页
      },
      {
        path: 'consultreply',
        name: 'ConsultReply',
        meta: { name: '处方审核与回复' },
        component: () => import('../views/doctor/ConsultReply.vue') // 咨询页
      },
      {
        path: 'person',
        name: 'DoctorPerson',
        meta: { name: '个人信息' },
        component: () => import('../views/doctor/Person.vue') // 个人信息页
      },

    ]
  },
  { path: '/front', name: 'Front', component: () => import('../views/front/Front.vue'),
    redirect: '/front/login',
    children: [
      { path: 'home', name: 'FrontHome', meta: { name: '首页信息' }, component: () => import('../views/front/Home.vue') },
      { path: 'goods', name: 'Goods', meta: { name: '商品信息' }, component: () => import('../views/front/Goods.vue') },
      { path: 'goodsdetail/:id', name: 'GoodsDetail', meta: { name: '商品详情' }, component: () => import('../views/front/GoodsDetail.vue') },
      { path: 'person', name: 'FrontPerson', meta: { name: '个人信息' }, component: () => import('../views/front/Person.vue') },
      { path: 'password', name: 'Password', meta: { name: '修改密码' }, component: () => import('../views/front/Password.vue') },
      { path: 'collect', name: 'FrontCollect', meta: { name: '收藏信息' }, component: () => import('../views/front/Collect.vue') },
      { path: 'order', name: 'FrontOrder', meta: { name: '订单信息' }, component: () => import('../views/front/Order.vue') },
      { path: 'qualifications', name: 'Qualification', meta: { name: '资质信息' }, component: () => import('../views/front/Qualifications.vue') },
      {path: '/pay', name: 'Pay', meta: { name: '支付信息' }, component: () => import('@/views/front/Pay.vue')},
      {path: 'consult', name: 'Consult', meta: { name: '咨询信息' }, component: () => import('@/views/front/Consult.vue')},
      {path: 'refund', name: 'FrontRefund', meta: { name: '退货记录' }, component: () => import('@/views/front/Refund.vue')},
      {path: 'aichat', name: 'AiChat', meta: { name: 'AI导购助手' }, component: () => import('@/views/front/AiChat.vue')}


    ]
  },
  { path: '/forgotPassword', name: 'ForgotPassword', meta: { name: '忘记密码' }, component: () => import('../views/front/ForgotPassword.vue') },
  { path: '/login', name: 'Login', meta: { name: '登录' }, component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', meta: { name: '注册' }, component: () => import('../views/Register.vue') },

  { path: '*', name: 'page-404', meta: { name: '无法访问' }, component: () => import('../views/404.vue')},
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 全局前置守卫
// 全局前置守卫
router.beforeEach((to, from, next) => {
  let user = {};
  try {
    user = JSON.parse(localStorage.getItem('user') || '{}');
  } catch (e) {
    localStorage.removeItem('user');
  }

  const whiteList = ['/login', '/404', '/register'];
  const hasValidToken = user.token && user.token !== '';
  const isLoggedIn = user.role && hasValidToken;

  // 1. 白名单直接放行
  if (whiteList.includes(to.path)) {
    return next();
  }

  // 2. 未登录 → 跳登录
  if (!isLoggedIn) {
    localStorage.removeItem('user');
    return next(`/login?redirect=${to.fullPath}`);
  }

  // ===================== 【核心：药师角色永久放行】 =====================
  if (user.role === 'DOCTOR') {
    // 药师访问任何页面都允许，不会被踢走
    return next();
  }

  // 3. 管理员 / 普通用户正常逻辑
  if (to.path === '/') {
    next(user.role === 'ADMIN' ? '/home' : '/front/home');
  } else {
    next();
  }
});

export default router
