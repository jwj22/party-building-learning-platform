import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import StudentLayout from '../views/StudentLayout.vue'
import AdminLayout from '../views/AdminLayout.vue'
import ClubManagerLayout from '../views/ClubManagerLayout.vue'
import ChangePassword from '../views/ChangePassword.vue'
import StudentProfile from '../views/StudentProfile.vue'
import StudentManagement from '../views/StudentManagement.vue'
import ClubManagerManagement from '../views/ClubManagerManagement.vue'
import AdminManagement from '../views/AdminManagement.vue'
import ClubCategoryManagement from '../views/ClubCategoryManagement.vue'
import ClubManagement from '../views/ClubManagement.vue'
import ClubApplicationManagement from '../views/ClubApplicationManagement.vue'
import StudentHome from '../views/StudentHome.vue'
import StudentClubList from '../views/StudentClubList.vue'
import StudentClubDetail from '../views/StudentClubDetail.vue'
import StudentApplicationList from '../views/StudentApplicationList.vue'
import StudentMyClubs from '../views/StudentMyClubs.vue'
import StudentNewClubApplication from '../views/StudentNewClubApplication.vue'
import StudentClubEstablishmentList from '../views/StudentClubEstablishmentList.vue'
import ActivityManagement from '../views/ActivityManagement.vue'
import AdminActivityManagement from '../views/AdminActivityManagement.vue'
import AdminClubEstablishmentManagement from '../views/AdminClubEstablishmentManagement.vue'
import ClubManagerProfile from '../views/ClubManagerProfile.vue'
import ClubManagerMyClubs from '../views/ClubManagerMyClubs.vue'
import ClubManagerClubDetail from '../views/ClubManagerClubDetail.vue'
import ClubManagerApplicationManagement from '../views/ClubManagerApplicationManagement.vue'
import ClubManagerMemberManagement from '../views/ClubManagerMemberManagement.vue'
import ClubManagerActivityParticipantManagement from '../views/ClubManagerActivityParticipantManagement.vue'
import StudentActivityList from '../views/StudentActivityList.vue'
import StudentActivityDetail from '../views/StudentActivityDetail.vue'
import AdminActivityParticipantManagement from '../views/AdminActivityParticipantManagement.vue'
import StudentForumList from '../views/StudentForumList.vue'
import StudentForumDetail from '../views/StudentForumDetail.vue'
import AdminForumManagement from '../views/AdminForumManagement.vue'
import AdminForumReplyManagement from '../views/AdminForumReplyManagement.vue'
import ClubManagerForumManagement from '../views/ClubManagerForumManagement.vue'
import ClubManagerNewsManagement from '../views/ClubManagerNewsManagement.vue'
import AdminNewsManagement from '../views/AdminNewsManagement.vue'
import StudentNewsList from '../views/StudentNewsList.vue'
import StudentNewsDetail from '../views/StudentNewsDetail.vue'
import AdminAnnouncementManagement from '../views/AdminAnnouncementManagement.vue'
import StudentAnnouncementList from '../views/StudentAnnouncementList.vue'
import ClubManagerAnnouncementList from '../views/ClubManagerAnnouncementList.vue'
import ClubManagerHome from '../views/ClubManagerHome.vue'
import AdminProfile from '../views/AdminProfile.vue'
import StudentMyReplies from '../views/StudentMyReplies.vue'
import StudentActivityParticipantList from '../views/StudentActivityParticipantList.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/student',
    component: StudentLayout,
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: StudentHome
      },
      {
        path: 'clubList',
        name: 'StudentClubList',
        component: StudentClubList
      },
      {
        path: 'clubDetail/:clubId',
        name: 'StudentClubDetail',
        component: StudentClubDetail
      },
      {
        path: 'applicationList',
        name: 'StudentApplicationList',
        component: StudentApplicationList
      },
      {
        path: 'myClubs',
        name: 'StudentMyClubs',
        component: StudentMyClubs
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: StudentProfile
      },
      {
        path: 'changePassword',
        name: 'StudentChangePassword',
        component: ChangePassword
      },
      {
        path: 'newClubApplication',
        name: 'StudentNewClubApplication',
        component: StudentNewClubApplication
      },
      {
        path: 'clubEstablishmentList',
        name: 'StudentClubEstablishmentList',
        component: StudentClubEstablishmentList
      },
      {
        path: 'activityList',
        name: 'StudentActivityList',
        component: StudentActivityList
      },
      {
        path: 'activityDetail/:activityId',
        name: 'StudentActivityDetail',
        component: StudentActivityDetail
      },
      {
        path: 'forumList',
        name: 'StudentForumList',
        component: StudentForumList
      },
      {
        path: 'forumDetail/:postId',
        name: 'StudentForumDetail',
        component: StudentForumDetail
      },
      {
        path: 'newsList',
        name: 'StudentNewsList',
        component: StudentNewsList
      },
      {
        path: 'newsDetail/:newsId',
        name: 'StudentNewsDetail',
        component: StudentNewsDetail
      },
      {
        path: 'announcementList',
        name: 'StudentAnnouncementList',
        component: StudentAnnouncementList
      },
      {
        path: 'myReplies',
        name: 'StudentMyReplies',
        component: StudentMyReplies
      },
      {
        path: 'activityParticipantList',
        name: 'StudentActivityParticipantList',
        component: StudentActivityParticipantList
      },
	  
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    children: [
      {
        path: 'home',
        name: 'AdminHome',
        component: { template: '<div style="text-align: center; padding: 40px;"><h1>首页</h1></div>' }
      },
      {
        path: 'studentManagement',
        name: 'StudentManagement',
        component: StudentManagement
      },
      {
        path: 'clubManagerManagement',
        name: 'ClubManagerManagement',
        component: ClubManagerManagement
      },
      {
        path: 'adminManagement',
        name: 'AdminManagement',
        component: AdminManagement
      },
      {
        path: 'clubCategoryManagement',
        name: 'ClubCategoryManagement',
        component: ClubCategoryManagement
      },
      {
        path: 'clubManagement',
        name: 'ClubManagement',
        component: ClubManagement
      },
      {
        path: 'clubApplicationManagement',
        name: 'ClubApplicationManagement',
        component: ClubApplicationManagement
      },
      {
        path: 'activityManagement',
        name: 'AdminActivityManagement',
        component: AdminActivityManagement
      },
      {
        path: 'clubEstablishmentManagement',
        name: 'AdminClubEstablishmentManagement',
        component: AdminClubEstablishmentManagement
      },
      {
        path: 'activityParticipantManagement',
        name: 'AdminActivityParticipantManagement',
        component: AdminActivityParticipantManagement
      },
      {
        path: 'forumManagement',
        name: 'AdminForumManagement',
        component: AdminForumManagement
      },
      {
        path: 'forumReplyManagement',
        name: 'AdminForumReplyManagement',
        component: AdminForumReplyManagement
      },
      {
        path: 'newsManagement',
        name: 'AdminNewsManagement',
        component: AdminNewsManagement
      },
      {
        path: 'announcementManagement',
        name: 'AdminAnnouncementManagement',
        component: AdminAnnouncementManagement
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: AdminProfile
      },
      {
        path: 'changePassword',
        name: 'AdminChangePassword',
        component: ChangePassword
      },
      {
        path: 'systemSettings',
        name: 'AdminSystemSettings',
        component: () => import('../views/AdminSystemSettings.vue')
      },
	  {
      path: 'bankManagement',
      name: 'BankManagement',
      component: () => import('@/views/BankList.vue'),
      meta: { title: '题库管理', roles: ['管理员', '社团长'] }
	  },
      {
      path: 'questionManagement/:bankId/:bankName',
      name: 'QuestionManagement',
      component: () => import('@/views/QuestionList.vue'),
      meta: { title: '题目管理', roles: ['管理员', '社团长'] }
      },
	  {
	    path: 'learningStatistics',
	    name: 'LearningStatistics',
	    component: () => import('@/views/StudentStatistics.vue'),
	    meta: { title: '学习数据统计', roles: ['管理员'] }
	  },
	  {
	    path: '/admin/studentStatistics',
	    name: 'StudentStatistics',
	    component: () => import('@/views/StudentStatistics'),
	  }
    ]
  },
  {
    path: '/clubManager',
    component: ClubManagerLayout,
    children: [
      {
        path: 'home',
        name: 'ClubManagerHome',
        component: ClubManagerHome
      },
      {
        path: 'profile',
        name: 'ClubManagerProfile',
        component: ClubManagerProfile
      },
      {
        path: 'changePassword',
        name: 'ClubManagerChangePassword',
        component: ChangePassword
      },
      {
        path: 'activityManagement',
        name: 'ActivityManagement',
        component: ActivityManagement
      },
      {
        path: 'myClubs',
        name: 'ClubManagerMyClubs',
        component: ClubManagerMyClubs
      },
      {
        path: 'clubDetail/:clubId',
        name: 'ClubManagerClubDetail',
        component: ClubManagerClubDetail
      },
      {
        path: 'applicationManagement',
        name: 'ClubManagerApplicationManagement',
        component: ClubManagerApplicationManagement
      },
      {
        path: 'memberManagement',
        name: 'ClubManagerMemberManagement',
        component: ClubManagerMemberManagement
      },
      {
        path: 'activityParticipantManagement',
        name: 'ClubManagerActivityParticipantManagement',
        component: ClubManagerActivityParticipantManagement
      },
      {
        path: 'forumManagement',
        name: 'ClubManagerForumManagement',
        component: ClubManagerForumManagement
      },
      {
        path: 'newsManagement',
        name: 'ClubManagerNewsManagement',
        component: ClubManagerNewsManagement
      },
      {
        path: 'announcementList',
        name: 'ClubManagerAnnouncementList',
        component: ClubManagerAnnouncementList
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 解决重复路由跳转报错问题
const originalPush = VueRouter.prototype.push
const originalReplace = VueRouter.prototype.replace

VueRouter.prototype.push = function push(location, onResolve, onReject) {
  if (onResolve || onReject) {
    return originalPush.call(this, location, onResolve, onReject)
  }
  return originalPush.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated') {
      throw err
    }
  })
}

VueRouter.prototype.replace = function replace(location, onResolve, onReject) {
  if (onResolve || onReject) {
    return originalReplace.call(this, location, onResolve, onReject)
  }
  return originalReplace.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated') {
      throw err
    }
  })
}


// 各角色登录后的首页
const ROLE_HOME = {
  '学生': '/student/home',
  '负责人': '/clubManager/home',
  '管理员': '/admin/home'
}

// 路由守卫：未登录只能访问登录/注册页，已登录不能跨角色访问其他端页面
router.beforeEach((to, from, next) => {
  if (to.path === '/' || to.path === '/register') {
    return next()
  }

  const token = localStorage.getItem('token')
  let userInfo = null
  try {
    userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  } catch (e) {
    userInfo = null
  }

  if (!token || !userInfo || !userInfo.role) {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    return next('/')
  }

  let requiredRole = null
  if (to.path.startsWith('/admin')) {
    requiredRole = '管理员'
  } else if (to.path.startsWith('/clubManager')) {
    requiredRole = '负责人'
  } else if (to.path.startsWith('/student')) {
    requiredRole = '学生'
  }

  if (requiredRole && userInfo.role !== requiredRole) {
    return next(ROLE_HOME[userInfo.role] || '/')
  }

  next()
})

export default router