<template>
  <div class="resources">
    <h2>资源预约</h2>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="公共资源" name="resources">
        <el-row style="margin-bottom: 20px;">
          <el-button type="primary" @click="showAddResourceDialog">添加资源</el-button>
        </el-row>
        <el-alert
          title="优先级说明：铂金(4级) > 金牌(3级) > 银牌(2级) > 铜牌(1级)，系统自动按等级确认预约"
          type="info"
          :closable="false"
          style="margin-bottom: 20px;">
        </el-alert>
        <el-row :gutter="20">
          <el-col :span="12" v-for="resource in resources" :key="resource.id">
            <el-card shadow="hover" style="margin-bottom: 20px;">
              <div slot="header" style="font-weight: bold;">
                <i :class="getResourceIcon(resource.type)"></i> {{ resource.name }}
                <el-tag v-if="resource.requiresPriority" type="warning" style="margin-left: 10px;">需按等级预约</el-tag>
              </div>
              <p>{{ resource.description }}</p>
              <p>类型: {{ resource.type }}</p>
              <div v-if="resource.requiresPriority" style="color: #E6A23C; font-size: 12px;">
                <i class="el-icon-warning"></i> 提示：等级越高，预约优先级越高
              </div>
              <div style="margin-top: 15px;">
                <el-button type="primary" size="small" @click="showBookingDialog(resource)">预约</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="预约记录" name="bookings">
        <el-alert
          title="优先级规则：系统自动按等级确认预约，高等级优先获得资源使用权"
          type="info"
          :closable="false"
          style="margin-bottom: 20px;">
        </el-alert>
        <el-table :data="bookings" style="width: 100%" :default-sort="{prop: 'priority', order: 'descending'}">
          <el-table-column prop="resourceName" label="资源名称" width="120"></el-table-column>
          <el-table-column prop="residentName" label="预约人" width="100"></el-table-column>
          <el-table-column prop="priority" label="优先级" width="100" sortable>
            <template slot-scope="scope">
              <el-tag :type="getPriorityType(scope.row.priority)">{{ scope.row.priority }}级</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="startTime" label="开始时间" show-overflow-tooltip width="160"></el-table-column>
          <el-table-column prop="endTime" label="结束时间" show-overflow-tooltip width="160"></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 'CONFIRMED' ? 'success' : 'warning'">
                {{ scope.row.status === 'CONFIRMED' ? '已确认' : '待处理' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="说明" show-overflow-tooltip>
            <template slot-scope="scope">
              <span v-if="scope.row.status === 'CONFIRMED'" style="color: #67C23A;">
                <i class="el-icon-success"></i> 等级优先级已生效，预约已确认
              </span>
              <span v-else style="color: #E6A23C;">
                <i class="el-icon-time"></i> 等待高优先级预约处理
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" show-overflow-tooltip width="160"></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="添加资源" :visible.sync="addResourceDialogVisible" width="500px">
      <el-form :model="newResource" label-width="100px">
        <el-form-item label="资源名称">
          <el-input v-model="newResource.name"></el-input>
        </el-form-item>
        <el-form-item label="资源类型">
          <el-input v-model="newResource.type" placeholder="例如：会议室、活动室"></el-input>
        </el-form-item>
        <el-form-item label="资源描述">
          <el-input type="textarea" v-model="newResource.description"></el-input>
        </el-form-item>
        <el-form-item label="按等级预约">
          <el-switch v-model="newResource.requiresPriority"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addResourceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createResource">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="预约资源" :visible.sync="bookingDialogVisible" width="550px">
      <el-form :model="bookingForm" label-width="100px">
        <el-form-item label="资源名称">
          <span>{{ selectedResource && selectedResource.name }}</span>
          <el-tag v-if="selectedResource && selectedResource.requiresPriority" type="warning" style="margin-left: 10px;">需按等级预约</el-tag>
        </el-form-item>
        <el-form-item label="选择居民">
          <el-select v-model="bookingForm.residentId" placeholder="请选择居民" style="width: 100%;" @change="onResidentChange">
            <el-option v-for="r in residents" :key="r.id" :value="r.id">
              <span>{{ r.name }}</span>
              <span style="color: #909399; margin-left: 10px;">{{ getLevelName(r.level) }} - 优先级{{ getLevelPriority(r.level) }}级</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="selectedResident" label="居民权益">
          <el-tag size="mini" type="info" style="margin: 2px;" v-for="p in selectedResident.privileges" :key="p">{{ p }}</el-tag>
        </el-form-item>
        <el-form-item v-if="selectedResident" label="预约优先级">
          <el-tag :type="getPriorityType(getLevelPriority(selectedResident.level))">
            {{ getLevelPriority(selectedResident.level) }}级 ({{ getLevelName(selectedResident.level) }})
          </el-tag>
          <span v-if="selectedResource && selectedResource.requiresPriority" style="color: #E6A23C; margin-left: 10px; font-size: 12px;">
            <i class="el-icon-info"></i> 等级越高，预约成功率越高
          </span>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="bookingForm.startTime" type="datetime" placeholder="选择开始时间" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="bookingForm.endTime" type="datetime" placeholder="选择结束时间" style="width: 100%;"></el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="bookingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createBooking">提交预约</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { resourceApi, residentApi } from '../api'

export default {
  name: 'Resources',
  data() {
    return {
      activeTab: 'resources',
      resources: [],
      bookings: [],
      residents: [],
      addResourceDialogVisible: false,
      bookingDialogVisible: false,
      selectedResource: null,
      selectedResident: null,
      newResource: {
        name: '',
        type: '',
        description: '',
        requiresPriority: true
      },
      bookingForm: {
        residentId: '',
        startTime: '',
        endTime: ''
      }
    }
  },
  mounted() {
    this.loadResources()
    this.loadBookings()
    this.loadResidents()
  },
  methods: {
    async loadResources() {
      try {
        const res = await resourceApi.getAll()
        this.resources = res.data.data || []
      } catch (error) {
        this.$message.error('加载资源列表失败')
      }
    },
    async loadBookings() {
      try {
        const res = await resourceApi.getAllBookings()
        this.bookings = res.data.data || []
      } catch (error) {
        this.$message.error('加载预约记录失败')
      }
    },
    async loadResidents() {
      try {
        const res = await residentApi.getAll()
        this.residents = res.data.data || []
      } catch (error) {
        console.error('加载居民列表失败')
      }
    },
    showAddResourceDialog() {
      this.newResource = { name: '', type: '', description: '', requiresPriority: true }
      this.addResourceDialogVisible = true
    },
    async createResource() {
      if (!this.newResource.name) {
        this.$message.warning('请输入资源名称')
        return
      }
      try {
        await resourceApi.createResource(this.newResource)
        this.$message.success('资源添加成功')
        this.addResourceDialogVisible = false
        this.loadResources()
      } catch (error) {
        this.$message.error('资源添加失败')
      }
    },
    showBookingDialog(resource) {
      this.selectedResource = resource
      this.selectedResident = null
      this.bookingForm = { residentId: '', startTime: '', endTime: '' }
      this.bookingDialogVisible = true
    },
    onResidentChange(residentId) {
      this.selectedResident = this.residents.find(r => r.id === residentId) || null
    },
    async createBooking() {
      if (!this.bookingForm.residentId) {
        this.$message.warning('请选择居民')
        return
      }
      try {
        const res = await resourceApi.createBooking({
          resourceId: this.selectedResource.id,
          residentId: this.bookingForm.residentId,
          startTime: this.bookingForm.startTime ? this.bookingForm.startTime.toISOString() : '',
          endTime: this.bookingForm.endTime ? this.bookingForm.endTime.toISOString() : ''
        })
        const booking = res.data.data
        if (booking.status === 'CONFIRMED') {
          this.$message.success(`预约成功！${this.selectedResident.name} (${this.getLevelName(this.selectedResident.level)} ${this.getLevelPriority(this.selectedResident.level)}级) 已成功预约`)
        } else {
          this.$message.success('预约已提交，系统将按居民等级优先级排序处理')
        }
        this.bookingDialogVisible = false
        this.loadBookings()
      } catch (error) {
        this.$message.error('预约失败')
      }
    },
    getResourceIcon(type) {
      const icons = {
        'ROOM': 'el-icon-office-building',
        'FACILITY': 'el-icon-guide',
        '会议室': 'el-icon-office-building',
        '活动室': 'el-icon-guide'
      }
      return icons[type] || 'el-icon-document'
    },
    getPriorityType(priority) {
      if (priority >= 4) return 'success'
      if (priority >= 2) return 'warning'
      return 'info'
    },
    getLevelName(level) {
      const names = {
        'BRONZE': '铜牌',
        'SILVER': '银牌',
        'GOLD': '金牌',
        'PLATINUM': '铂金'
      }
      return names[level] || level
    },
    getLevelPriority(level) {
      const priorities = {
        'BRONZE': 1,
        'SILVER': 2,
        'GOLD': 3,
        'PLATINUM': 4
      }
      return priorities[level] || 1
    }
  }
}
</script>

<style scoped>
.resources {
  padding: 0;
}
</style>
