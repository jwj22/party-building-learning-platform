<template>
  <div class="admin-layout">
    <!-- 左侧导航栏 -->
    <div class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <div class="logo-text">
            <div class="main-title">{{ systemName }}</div>
            <div class="sub-title">{{ roleName }}</div>
          </div>
        </div>
      </div>

      <div class="sidebar-menu">
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/home' }"
          @click="$router.push('/admin/home')"
        >
          <i class="el-icon-house"></i>
          <span>首页</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/studentManagement' }"
          @click="$router.push('/admin/studentManagement')"
        >
          <i class="el-icon-user"></i>
          <span>学生管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/clubManagerManagement' }"
          @click="$router.push('/admin/clubManagerManagement')"
        >
          <i class="el-icon-s-custom"></i>
          <span>负责人管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/adminManagement' }"
          @click="$router.push('/admin/adminManagement')"
        >
          <i class="el-icon-s-tools"></i>
          <span>管理员管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/clubCategoryManagement' }"
          @click="$router.push('/admin/clubCategoryManagement')"
        >
          <i class="el-icon-document-copy"></i>
          <span>板块分类管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/clubManagement' }"
          @click="$router.push('/admin/clubManagement')"
        >
          <i class="el-icon-circle-check"></i>
          <span>板块管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/clubApplicationManagement' }"
          @click="$router.push('/admin/clubApplicationManagement')"
        >
          <i class="el-icon-document-checked"></i>
          <span>加入审批</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/activityManagement' }"
          @click="$router.push('/admin/activityManagement')"
        >
          <i class="el-icon-tickets"></i>
          <span>活动管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/clubEstablishmentManagement' }"
          @click="$router.push('/admin/clubEstablishmentManagement')"
        >
          <i class="el-icon-edit-outline"></i>
          <span>材料提交审核管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/activityParticipantManagement' }"
          @click="$router.push('/admin/activityParticipantManagement')"
        >
          <i class="el-icon-s-check"></i>
          <span>活动报名审批</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/forumManagement' }"
          @click="$router.push('/admin/forumManagement')"
        >
          <i class="el-icon-chat-line-round"></i>
          <span>板块论坛管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/forumReplyManagement' }"
          @click="$router.push('/admin/forumReplyManagement')"
        >
          <i class="el-icon-chat-dot-round"></i>
          <span>板块帖子评论管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/newsManagement' }"
          @click="$router.push('/admin/newsManagement')"
        >
          <i class="el-icon-document"></i>
          <span>党建知识学习管理</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/announcementManagement' }"
          @click="$router.push('/admin/announcementManagement')"
        >
          <i class="el-icon-bell"></i>
          <span>公告管理</span>
        </div>
        <!-- 新增题库管理菜单 -->
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/bankManagement' || $route.path.startsWith('/admin/questionManagement') }"
          @click="$router.push('/admin/bankManagement')"
        >
          <i class="el-icon-notebook-2"></i>
          <span>题库管理</span>
        </div>
		<div
		  class="menu-item"
		  :class="{ active: $route.path === '/admin/StudentStatistics' }"
		  @click="$router.push('/admin/StudentStatistics')"
		>
		  <i class="el-icon-data-line"></i>
		  <span>数据统计</span>
		</div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/profile' }"
          @click="$router.push('/admin/profile')"
        >
          <i class="el-icon-s-unfold"></i>
          <span>个人中心</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/changePassword' }"
          @click="$router.push('/admin/changePassword')"
        >
          <i class="el-icon-key"></i>
          <span>修改密码</span>
        </div>
        <div
          class="menu-item"
          :class="{ active: $route.path === '/admin/systemSettings' }"
          @click="$router.push('/admin/systemSettings')"
        >
          <i class="el-icon-setting"></i>
          <span>系统设置</span>
        </div>
      </div>

      <div class="sidebar-footer">
        <el-button type="danger" size="small" plain @click="handleLogout" style="width: 100%;">
          退出登录
        </el-button>
      </div>
    </div>

    <div class="main-container">
      <div class="top-bar">
        <div class="page-title">
          <h2>{{ getPageTitle() }}</h2>
          <p>{{ getPageDesc() }}</p>
        </div>
        <div class="admin-info">
          <span class="welcome-text">欢迎，{{ userInfo.username }}</span>
          <el-avatar :size="45" icon="el-icon-user-solid"></el-avatar>
        </div>
      </div>
      <div class="content-wrapper">
        <router-view></router-view>
      </div>
    </div>
  </div>
</template>

<script>
import { getSystemConfigs } from '../api/system'

export default {
  name: 'AdminLayout',
  data() {
    return {
      userInfo: {
        username: ''
      },
      systemName: '板块管理系统',
      roleName: '管理员端',
      titleMap: {
        '/admin/home': '首页',
        '/admin/studentManagement': '学生管理',
        '/admin/clubManagerManagement': '负责人管理',
        '/admin/adminManagement': '管理员管理',
        '/admin/clubCategoryManagement': '板块分类管理',
        '/admin/clubManagement': '板块管理',
        '/admin/clubApplicationManagement': '加入审批',
        '/admin/activityManagement': '活动管理',
        '/admin/clubEstablishmentManagement': '材料审核管理',
        '/admin/forumManagement': '板块论坛管理',
        '/admin/forumReplyManagement': '板块帖子评论管理',
        '/admin/newsManagement': '党建知识学习管理',
        '/admin/announcementManagement': '公告管理',
        '/admin/bankManagement': '题库管理',
        '/admin/profile': '个人中心',
        '/admin/changePassword': '修改密码',
        '/admin/systemSettings': '系统设置',
		'/admin/statistics': '学习数据统计'
      },
      descMap: {
        '/admin/home': '欢迎来到管理员中心',
        '/admin/systemSettings': '系统参数和配置管理',
        '/admin/studentManagement': '管理系统学生用户信息',
        '/admin/clubManagerManagement': '管理系统负责人用户信息',
        '/admin/adminManagement': '管理系统管理员用户信息',
        '/admin/clubCategoryManagement': '管理系统板块分类信息',
        '/admin/clubManagement': '管理系统板块信息',
        '/admin/clubApplicationManagement': '审批学生加入板块申请',
        '/admin/activityManagement': '管理系统活动信息',
        '/admin/clubEstablishmentManagement': '审批学生材料提交申请',
        '/admin/forumManagement': '管理系统板块论坛帖子',
        '/admin/forumReplyManagement': '管理系统板块帖子评论',
        '/admin/newsManagement': '管理党建知识学习信息',
        '/admin/announcementManagement': '管理系统公告',
        '/admin/bankManagement': '创建和管理知识题库，添加/编辑/删除题目',
        '/admin/profile': '管理你的个人信息',
        '/admin/changePassword': '更改登录密码',
		'/admin/statistics': '学生答题情况、正确率趋势、排行分析'
      }
    };
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo');
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr);
      } else {
        this.$router.push('/');
      }
    },
    loadSystemTitle() {
      getSystemConfigs()
        .then(response => {
          const result = response.data
          if (result.success) {
            const configs = result.data || {}
            const pageSystemName = configs['system.pageSystemName'] || '板块管理系统'
            this.systemName = pageSystemName
          }
        })
        .catch(error => {
          console.error('加载系统配置错误:', error)
          this.systemName = '板块管理系统'
        })
    },
    getPageTitle() {
      return this.titleMap[this.$route.path] || '页面';
    },
    getPageDesc() {
      return this.descMap[this.$route.path] || '';
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          localStorage.removeItem('token');
          localStorage.removeItem('userInfo');
          this.$notify({
            title: '成功',
            message: '已退出登录',
            type: 'success',
            duration: 2000
          });
          this.$router.push('/');
        })
        .catch(() => {});
    }
  },
  mounted() {
    this.loadUserInfo();
    this.loadSystemTitle();
  }
};
</script>

<style scoped>
/* 主布局容器 */
.admin-layout {
  display: flex;
  height: 100vh;
  background: #f0f2f5;
}

/* ======================== 左侧导航栏 ======================== */

.sidebar {
  width: 250px;
  height: 100vh;
  background: linear-gradient(180deg, #2c5f2d 0%, #1e4620 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
  color: white;
}

/* 导航栏头部 */
.sidebar-header {
  padding: 25px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pet-icon {
  font-size: 32px;
  margin: 0;
}

.logo-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.main-title {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.2;
  white-space: nowrap;
}

.sub-title {
  font-size: 10px;
  font-weight: 400;
  opacity: 0.9;
  line-height: 1;
  white-space: nowrap;
}

/* 菜单列表容器 */
.sidebar-menu {
  flex: 1;
  padding: 20px 0;
  overflow-y: auto;
  scrollbar-width: thin;
}

/* 单个菜单项 */
.menu-item {
  display: flex;
  align-items: center;
  padding: 10px 20px;
  margin: 3px 12px;
  gap: 10px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.menu-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.menu-item.active {
  color: white;
  background: rgba(255, 255, 255, 0.15);
  font-weight: 600;
}

.menu-item i {
  font-size: 18px;
  margin: 0;
}

/* 导航栏底部 */
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
}

/* ======================== 右侧主体区域 ======================== */

.main-container {
  flex: 1;
  height: 100vh;
  padding: 30px;
  overflow-y: auto;
  background: #f0f2f5;
}

/* 顶部标题栏 */
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  margin-bottom: 30px;
}

.page-title h2 {
  color: #2c5f2d;
  font-size: 26px;
  font-weight: 600;
  margin: 0 0 5px 0;
  line-height: 1.2;
}

.page-title p {
  color: #999;
  font-size: 14px;
  margin: 0;
  line-height: 1.4;
}

/* 管理员信息 */
.admin-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.welcome-text {
  color: #333;
  font-size: 15px;
  font-weight: 500;
}

/* 内容展示区 */
.content-wrapper {
  min-height: 100%;
}

/* ======================== 响应式设计 ======================== */

@media (max-width: 1400px) {
  .sidebar {
    width: 220px;
  }

  .pet-icon {
    font-size: 28px;
  }

  .logo-text {
    font-size: 15px;
  }

  .menu-item {
    font-size: 13px;
    padding: 9px 18px;
    margin: 3px 10px;
    gap: 8px;
  }

  .menu-item i {
    font-size: 16px;
  }

  .page-title h2 {
    font-size: 24px;
  }

  .welcome-text {
    font-size: 14px;
  }
}

@media (max-width: 1200px) {
  .sidebar {
    width: 200px;
  }

  .pet-icon {
    font-size: 26px;
  }

  .logo-text {
    font-size: 14px;
  }

  .menu-item {
    font-size: 12px;
    padding: 8px 15px;
    margin: 3px 8px;
    gap: 7px;
  }

  .menu-item i {
    font-size: 15px;
  }

  .page-title h2 {
    font-size: 22px;
  }

  .page-title p {
    font-size: 13px;
  }

  .welcome-text {
    font-size: 13px;
  }

  .top-bar {
    padding: 15px 20px;
  }
}

@media (max-width: 992px) {
  .sidebar {
    width: 180px;
  }

  .pet-icon {
    font-size: 24px;
  }

  .logo-text {
    font-size: 13px;
  }

  .menu-item {
    font-size: 11px;
    padding: 7px 12px;
    margin: 3px 6px;
    gap: 6px;
  }

  .menu-item i {
    font-size: 14px;
  }

  .page-title h2 {
    font-size: 20px;
  }

  .main-container {
    padding: 20px;
  }

  .top-bar {
    margin-bottom: 20px;
  }
}

@media (max-width: 768px) {
  .sidebar {
    display: none;
  }

  .admin-layout {
    flex-direction: column;
  }

  .main-container {
    width: 100%;
    height: auto;
    padding: 15px;
  }

  .top-bar {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .admin-info {
    width: 100%;
    justify-content: space-between;
  }

  .page-title h2 {
    font-size: 18px;
  }

  .page-title p {
    font-size: 12px;
  }

  .welcome-text {
    font-size: 12px;
  }
}
</style>

