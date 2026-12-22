<template>
  <div class="admin-layout">
    <!-- 左侧侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-brand">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
          <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" />
        </svg>
        <span>管理后台</span>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/admin" class="sidebar-item" exact-active-class="active">
          <span>后台概览</span>
        </router-link>
        <router-link to="/admin/users" class="sidebar-item" active-class="active">
          <span>用户管理</span>
        </router-link>
        <router-link to="/admin/categories" class="sidebar-item" active-class="active">
          <span>书籍分类管理</span>
        </router-link>
        <router-link to="/admin/books" class="sidebar-item" active-class="active">
          <span>二手书审核</span>
        </router-link>
        <router-link to="/admin/orders" class="sidebar-item" active-class="active">
          <span>订单查看</span>
        </router-link>
        <router-link to="/admin/messages" class="sidebar-item" active-class="active">
          <span>留言管理</span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="sidebar-user">
          <div class="user-avatar">{{ userStore?.user_name?.[0] || 'A' }}</div>
          <div class="user-info">
            <div class="user-name">{{ userStore?.user_name }}</div>
            <div class="user-role">管理员</div>
          </div>
        </div>
        <button class="sidebar-item logout-item" @click="handleLogout">
          <span>退出登录</span>
        </button>
      </div>
    </aside>

    <!-- 右侧主内容区 -->
    <main class="main-area">
      <router-view />
    </main>

    <!-- 主内容区在 slot 中 -->
  </div>
</template>

<script setup>
import { useAuth } from '../composables/useAuth'

const { currentUser: userStore, logout } = useAuth()

function handleLogout() {
  if (confirm('确定退出登录吗？')) logout()
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f5f6f8;
}

.sidebar {
  width: 240px;
  background: #fff;
  border-right: 1px solid #eee;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar-brand {
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 17px;
  font-weight: 600;
  color: #111;
  border-bottom: 1px solid #f0f0f0;
}

.sidebar-nav {
  flex: 1;
  padding: 12px;
  overflow-y: auto;
}

.sidebar-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  color: #555;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.15s;
  margin-bottom: 2px;
  border: none;
  background: none;
  width: 100%;
  text-align: left;
}

.sidebar-item:hover {
  background: #f5f6f8;
  color: #111;
}

.sidebar-item.active {
  background: #111;
  color: #fff;
}

.item-icon {
  font-size: 16px;
  width: 20px;
  text-align: center;
}

.sidebar-footer {
  padding: 12px;
  border-top: 1px solid #f0f0f0;
}

.sidebar-user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  margin-bottom: 4px;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #111;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #111;
}

.user-role {
  font-size: 12px;
  color: #999;
}

.logout-item {
  color: #999;
}

.logout-item:hover {
  color: #e53e3e;
  background: #fef2f2;
}

.main-area {
  flex: 1;
  margin-left: 240px;
  padding: 28px 32px;
  min-height: 100vh;
}

.sidebar-brand svg {
  display: none;
}
</style>
