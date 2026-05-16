<template>
  <div class="home">
    <h2>系统概览</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.residentCount }}</div>
            <div class="stat-label">居民总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.activityCount }}</div>
            <div class="stat-label">活动数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.productCount }}</div>
            <div class="stat-label">兑换商品</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stats.resourceCount }}</div>
            <div class="stat-label">公共资源</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <h3 style="margin-top: 30px;">居民排名</h3>
    <el-table :data="topResidents" style="width: 100%">
      <el-table-column prop="rank" label="排名" width="80">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.rank === 1" type="success">第1名</el-tag>
          <el-tag v-else-if="scope.row.rank === 2" type="warning">第2名</el-tag>
          <el-tag v-else-if="scope.row.rank === 3" type="danger">第3名</el-tag>
          <span v-else>第{{ scope.row.rank }}名</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名"></el-table-column>
      <el-table-column prop="totalPoints" label="总积分"></el-table-column>
      <el-table-column prop="level" label="等级">
        <template slot-scope="scope">
          <el-tag :type="getLevelType(scope.row.level)">{{ scope.row.level }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="住址"></el-table-column>
    </el-table>

    <h3 style="margin-top: 30px;">功能说明</h3>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>积分获取</span>
          </div>
          <ul>
            <li>参与社区活动 - 获得对应积分奖励</li>
            <li>志愿服务 - 每次获得100积分</li>
            <li>缴纳费用 - 每次获得50积分</li>
          </ul>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>积分扣除</span>
          </div>
          <ul>
            <li>违规停车 - 每次扣除100积分</li>
            <li>投诉成立 - 每次扣除200积分</li>
            <li>积分兑换 - 兑换商品消耗积分</li>
          </ul>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>等级权益</span>
          </div>
          <ul>
            <li>铜牌会员 - 基础预约权限</li>
            <li>银牌会员 - 优先预约权限</li>
            <li>金牌会员 - 专属活动权限</li>
            <li>铂金会员 - VIP通道特权</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { residentApi, activityApi, exchangeApi, resourceApi } from '../api'

export default {
  name: 'Home',
  data() {
    return {
      stats: {
        residentCount: 0,
        activityCount: 0,
        productCount: 0,
        resourceCount: 0
      },
      topResidents: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const [residents, activities, products, resources] = await Promise.all([
          residentApi.getAll(),
          activityApi.getAll(),
          exchangeApi.getAllProducts(),
          resourceApi.getAll()
        ])
        this.stats.residentCount = residents.data.data ? residents.data.data.length : 0
        this.stats.activityCount = activities.data.data ? activities.data.data.length : 0
        this.stats.productCount = products.data.data ? products.data.data.length : 0
        this.stats.resourceCount = resources.data.data ? resources.data.data.length : 0
        this.topResidents = (residents.data.data || []).slice(0, 10)
      } catch (error) {
        console.error('加载数据失败:', error)
      }
    },
    getLevelType(level) {
      const types = {
        'BRONZE': 'info',
        'SILVER': '',
        'GOLD': 'warning',
        'PLATINUM': 'danger'
      }
      return types[level] || ''
    }
  }
}
</script>

<style scoped>
.home {
  padding: 0;
}
.stat-item {
  text-align: center;
  padding: 20px 0;
}
.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #409EFF;
}
.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 10px;
}
.card-header {
  font-weight: bold;
  color: #409EFF;
}
ul {
  padding-left: 20px;
  margin: 0;
}
li {
  margin: 8px 0;
  font-size: 14px;
}
</style>
