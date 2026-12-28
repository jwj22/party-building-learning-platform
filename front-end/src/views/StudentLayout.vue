<template>
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="navbar-content">
        <!-- 左侧：Logo 和项目名称 -->
        <div class="logo">
          <div class="logo-text">
            <div class="main-title">{{ systemName }}</div>
            <div class="sub-title">{{ roleName }}</div>
          </div>
        </div>

        <!-- 中间：导航菜单（PC 端显示） -->
        <div class="nav-menu">
          <div
            class="nav-item"
            :class="{ active: isActive('/student/home') }"
            @click="goTo('/student/home')"
          >
            <i class="el-icon-s-home"></i>
            <span>首页</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/clubList') || isActive(/\/student\/clubDetail/) }"
            @click="goTo('/student/clubList')"
          >
            <i class="el-icon-circle-check"></i>
            <span>板块一览</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/myClubs') }"
            @click="goTo('/student/myClubs')"
          >
            <i class="el-icon-folder-opened"></i>
            <span>加入的板块</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/activityList') || isActive(/\/student\/activityDetail/) }"
            @click="goTo('/student/activityList')"
          >
            <i class="el-icon-tickets"></i>
            <span>活动一览</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/forumList') || isActive(/\/student\/forumDetail/) }"
            @click="goTo('/student/forumList')"
          >
            <i class="el-icon-chat-line-round"></i>
            <span>板块论坛</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/newsList') || isActive(/\/student\/newsDetail/) }"
            @click="goTo('/student/newsList')"
          >
            <i class="el-icon-document"></i>
            <span>板块资讯</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/announcementList') }"
            @click="goTo('/student/announcementList')"
          >
            <i class="el-icon-bell"></i>
            <span>公告列表</span>
          </div>
                    <div
            class="nav-item"
            :class="{ active: isActive('/student/clubEstablishmentList') || isActive('/student/newClubApplication') }"
            @click="goTo('/student/clubEstablishmentList')"
          >
            <i class="el-icon-edit-outline"></i>
            <span>板块成立申请</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/myReplies') }"
            @click="goTo('/student/myReplies')"
          >
            <i class="el-icon-chat-dot-round"></i>
            <span>我的评论</span>
          </div>
                    <div
            class="nav-item"
            :class="{ active: isActive('/student/applicationList') }"
            @click="goTo('/student/applicationList')"
          >
            <i class="el-icon-document"></i>
            <span>板块申请记录</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/activityParticipantList') }"
            @click="goTo('/student/activityParticipantList')"
          >
            <i class="el-icon-tickets"></i>
            <span>活动申请记录</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/profile') }"
            @click="goTo('/student/profile')"
          >
            <i class="el-icon-user"></i>
            <span>个人中心</span>
          </div>
          <div
            class="nav-item"
            :class="{ active: isActive('/student/changePassword') }"
            @click="goTo('/student/changePassword')"
          >
            <i class="el-icon-key"></i>
            <span>修改密码</span>
          </div>
        </div>

        <!-- 移动端汉堡菜单按钮 -->
        <div class="mobile-menu-btn" @click="drawerVisible = true">
          <i class="el-icon-menu"></i>
        </div>

        <!-- 右侧：用户信息和下拉菜单 -->
        <div class="user-info">
          <span class="username">{{ userInfo.username }}</span>
          <el-dropdown @command="handleDropdownCommand">
            <span class="el-dropdown-link">
              <i class="el-icon-arrow-down"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="logout">
                <i class="el-icon-switch-button"></i>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- 移动端侧边抽屉 -->
    <el-drawer
      :visible.sync="drawerVisible"
      direction="ltr"
      :show-close="false"
      class="mobile-drawer"
    >
      <div class="drawer-content">
        <!-- 用户信息卡片 -->
        <div class="drawer-user-info">
          <i class="el-icon-user-solid" style="font-size: 40px; color: white;"></i>
          <div class="drawer-username">{{ userInfo.username }}</div>
        </div>

        <!-- 导航菜单列表 -->
        <div class="drawer-nav-menu">
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/home') }"
            @click="handleDrawerNav('/student/home')"
          >
            <i class="el-icon-s-home"></i>
            <span>首页</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/clubList') || isActive(/\/student\/clubDetail/) }"
            @click="handleDrawerNav('/student/clubList')"
          >
            <i class="el-icon-circle-check"></i>
            <span>板块一览</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/applicationList') }"
            @click="handleDrawerNav('/student/applicationList')"
          >
            <i class="el-icon-document"></i>
            <span>入团申请</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/myClubs') }"
            @click="handleDrawerNav('/student/myClubs')"
          >
            <i class="el-icon-folder-opened"></i>
            <span>我的板块</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/clubEstablishmentList') || isActive('/student/newClubApplication') }"
            @click="handleDrawerNav('/student/clubEstablishmentList')"
          >
            <i class="el-icon-edit-outline"></i>
            <span>板块成立申请</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/activityList') || isActive(/\/student\/activityDetail/) }"
            @click="handleDrawerNav('/student/activityList')"
          >
            <i class="el-icon-tickets"></i>
            <span>活动一览</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/forumList') || isActive(/\/student\/forumDetail/) }"
            @click="handleDrawerNav('/student/forumList')"
          >
            <i class="el-icon-chat-line-round"></i>
            <span>板块论坛</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/newsList') || isActive(/\/student\/newsDetail/) }"
            @click="handleDrawerNav('/student/newsList')"
          >
            <i class="el-icon-document"></i>
            <span>板块资讯</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/announcementList') }"
            @click="handleDrawerNav('/student/announcementList')"
          >
            <i class="el-icon-bell"></i>
            <span>公告列表</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/myReplies') }"
            @click="handleDrawerNav('/student/myReplies')"
          >
            <i class="el-icon-chat-dot-round"></i>
            <span>我的评论</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/activityParticipantList') }"
            @click="handleDrawerNav('/student/activityParticipantList')"
          >
            <i class="el-icon-tickets"></i>
            <span>活动申请记录</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/profile') }"
            @click="handleDrawerNav('/student/profile')"
          >
            <i class="el-icon-user"></i>
            <span>个人中心</span>
          </div>
          <div
            class="drawer-nav-item"
            :class="{ active: isActive('/student/changePassword') }"
            @click="handleDrawerNav('/student/changePassword')"
          >
            <i class="el-icon-key"></i>
            <span>修改密码</span>
          </div>
        </div>

        <!-- 退出登录按钮 -->
        <div class="drawer-logout-btn" @click="handleLogout">
          <i class="el-icon-switch-button"></i>
          <span>退出登录</span>
        </div>
      </div>
    </el-drawer>

    <!-- 主体内容区域 -->
    <div class="main-content">
      <router-view></router-view>
    </div>
  </div>
</template>

<script>
import { getUserProfile } from '../api/user'
import { getSystemConfigs } from '../api/system'

export default {
  name: 'StudentLayout',
  data() {
    return {
      userInfo: {
        username: ''
      },
      systemName: '板块管理系统',
      roleName: '学生端',
      drawerVisible: false,
      roleCheckTimer: null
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
    checkUserRole() {
      const userInfoStr = localStorage.getItem('userInfo');
      if (!userInfoStr) {
        return;
      }
      const localUserInfo = JSON.parse(userInfoStr);
      if (!localUserInfo.userId) {
        return;
      }
      getUserProfile(localUserInfo.userId)
        .then(response => {
          if (response.data.success) {
            const currentRole = response.data.data.role;
            const localRole = localUserInfo.role;
            if (localRole === '学生' && currentRole === '负责人') {
              this.stopRoleCheck();
              this.$message.warning('您的身份已变更为负责人，请重新登录');
              localStorage.removeItem('token');

              localStorage.removeItem('userInfo');
              this.$router.push('/');
            }
          }
        })
        .catch(error => {
          console.error('检查用户身份失败:', error);
        });
    },
    startRoleCheck() {
      this.stopRoleCheck();
      this.checkUserRole();
      this.roleCheckTimer = setInterval(() => {
        this.checkUserRole();
      }, 5000);
    },
    stopRoleCheck() {
      if (this.roleCheckTimer) {
        clearInterval(this.roleCheckTimer);
        this.roleCheckTimer = null;
      }
    },
    isActive(path) {
      if (path instanceof RegExp) {
        return path.test(this.$route.path);
      }
      return this.$route.path === path;
    },
    goTo(path) {
      if (this.$route.path !== path) {
        this.$router.push(path);
      }
    },
    handleDrawerNav(path) {
      this.drawerVisible = false;
      if (this.$route.path !== path) {
        this.$router.push(path);
      }
    },
    handleDropdownCommand(command) {
      if (command === 'logout') {
        this.handleLogout();
      }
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
    this.startRoleCheck();
  },
  activated() {
    this.startRoleCheck();
  },
  beforeDestroy() {
    this.stopRoleCheck();
  },
  deactivated() {
    this.stopRoleCheck();
  }
};
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 顶部导航栏 */
.top-navbar {
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 70px;
}

.navbar-content {
  width: 100%;
  padding: 0 30px;
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* Logo 区域 */
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: white;
  flex-shrink: 0;
}

.pet-icon {
  font-size: 28px;
}

.logo-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.main-title {
  font-size: 16px;
  font-weight: 600;
  line-height: 1.2;
}

.sub-title {
  font-size: 11px;
  font-weight: 400;
  opacity: 0.9;
  line-height: 1;
}

/* 导航菜单 */
.nav-menu {
  display: flex;
  gap: 6px;
  flex: 1;
  justify-content: center;
  max-width: 1200px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  color: rgba(255, 255, 255, 0.8);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 13px;
  white-space: nowrap;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.1);
  color: white;
}

.nav-item.active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  font-weight: 600;
}

.nav-item i {
  font-size: 16px;
}

/* 用户信息区域 */
.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  color: white;
  flex-shrink: 0;
}

.username {
  font-size: 15px;
  font-weight: 500;
}

.el-dropdown-link {
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
}

/* 移动端菜单按钮 */
.mobile-menu-btn {
  display: none;
  align-items: center;
  justify-content: center;
  width: 45px;
  height: 45px;
  color: white;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
  margin-left: auto;
}

.mobile-menu-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.mobile-menu-btn i {
  font-size: 28px;
}

/* 侧边抽屉 */
.mobile-drawer >>> .el-drawer__header {
  display: none;
}

.mobile-drawer >>> .el-drawer__body {
  padding: 0;
}

.drawer-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #1e3a8a 0%, #3b82f6 100%);
}

.drawer-user-info {
  padding: 30px 20px 25px;
  text-align: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.drawer-username {
  color: white;
  font-size: 16px;
  font-weight: 600;
  margin-top: 12px;
}

.drawer-nav-menu {
  flex: 1;
  padding: 15px 0;
  overflow-y: auto;
}

.drawer-nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  color: rgba(255, 255, 255, 0.9);
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  white-space: nowrap;
}

.drawer-nav-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.drawer-nav-item.active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  font-weight: 600;
  border-left: 4px solid white;
  padding-left: 16px;
}

.drawer-nav-item i {
  font-size: 18px;
  width: 20px;
  text-align: center;
  flex-shrink: 0;
}

.drawer-nav-item span {
  flex-shrink: 0;
  overflow: hidden;
  text-overflow: ellipsis;
}

.drawer-logout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 15px;
  margin: 15px;
  background: rgba(255, 255, 255, 0.15);
  color: white;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  font-weight: 600;
}

.drawer-logout-btn:hover {
  background: rgba(255, 255, 255, 0.25);
}

/* 主体内容区域 */
.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px;
}

/* 响应式设计 */
@media (max-width: 1800px) {
  .main-title {
    font-size: 15px;
  }
  .sub-title {
    font-size: 10px;
  }
  .nav-menu {
    gap: 4px;
  }
  .nav-item {
    font-size: 12px;
    padding: 7px 10px;
  }
}

@media (max-width: 1600px) {
  .navbar-content {
    padding: 0 20px;
  }
  .main-title {
    font-size: 14px;
  }
  .sub-title {
    font-size: 9px;
  }
  .nav-menu {
    gap: 3px;
  }
  .nav-item {
    font-size: 10px;
    padding: 5px 6px;
  }
  .username {
    font-size: 12px;
  }
}

@media (max-width: 1400px) {
  .username {
    display: none;
  }
}

@media (max-width: 1200px) {
  .nav-menu {
    display: none;
  }
  .mobile-menu-btn {
    display: flex;
  }
  .user-info {
    display: none;
  }
}

@media (max-width: 768px) {
  .navbar-content {
    padding: 0 15px;
    height: 60px;
  }
  .top-navbar {
    height: 60px;
  }
  .main-content {
    padding: 20px 15px;
  }
}
</style>

