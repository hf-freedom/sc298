<template>
  <div id="app">
    <el-container>
      <el-header style="background: #409EFF; color: white; font-size: 24px; padding: 0 20px; display: flex; align-items: center;">
        <span>社区积分治理系统</span>
      </el-header>
      <el-container>
        <el-aside width="200px" style="background: #f5f5f5;">
          <el-menu
            :default-active="activeMenu"
            class="el-menu-vertical"
            router
            background-color="#f5f5f5"
            text-color="#333"
            active-text-color="#409EFF"
          >
            <el-menu-item index="/">
              <i class="el-icon-s-home"></i>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/residents">
              <i class="el-icon-user"></i>
              <span>居民管理</span>
            </el-menu-item>
            <el-menu-item index="/activities">
              <i class="el-icon-date"></i>
              <span>活动管理</span>
            </el-menu-item>
            <el-menu-item index="/exchange">
              <i class="el-icon-goods"></i>
              <span>积分兑换</span>
            </el-menu-item>
            <el-menu-item index="/resources">
              <i class="el-icon-office-building"></i>
              <span>资源预约</span>
            </el-menu-item>
            <el-menu-item index="/audit">
              <i class="el-icon-check"></i>
              <span>审核管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main style="background: #fff; padding: 20px;">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App',
  computed: {
    activeMenu() {
      return this.$route.path
    }
  }
}
</script>

<style>
#app {
  font-family: 'Avenir', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  height: 100vh;
}
.el-header {
  line-height: 60px;
}
.el-menu-vertical {
  border-right: none;
}
</style>
