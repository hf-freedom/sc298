<template>
  <div class="activities">
    <h2>活动管理</h2>
    <el-row style="margin-bottom: 20px;">
      <el-button type="primary" @click="showAddDialog">创建活动</el-button>
    </el-row>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="活动列表" name="activities">
        <el-table :data="activities" style="width: 100%">
          <el-table-column prop="name" label="活动名称"></el-table-column>
          <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
          <el-table-column prop="pointsReward" label="积分奖励"></el-table-column>
          <el-table-column prop="startTime" label="开始时间" show-overflow-tooltip></el-table-column>
          <el-table-column prop="endTime" label="结束时间" show-overflow-tooltip></el-table-column>
          <el-table-column prop="currentParticipants" label="参与人数">
            <template slot-scope="scope">
              {{ scope.row.currentParticipants }}/{{ scope.row.maxParticipants }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button size="small" type="success" @click="participateActivity(scope.row)">参与</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="快速操作" name="quick">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card shadow="hover">
              <div slot="header" style="font-weight: bold; color: #67C23A;">
                <i class="el-icon-plus"></i> 积分获取
              </div>
              <div style="margin-bottom: 20px;">
                <el-form :model="volunteerForm" label-width="100px">
                  <el-form-item label="选择居民">
                    <el-select v-model="volunteerForm.residentId" placeholder="请选择居民" style="width: 100%;">
                      <el-option v-for="r in residents" :key="r.id" :label="r.name" :value="r.id"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item label="服务类型">
                    <el-input v-model="volunteerForm.volunteerType" placeholder="例如：社区巡逻"></el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="success" @click="doVolunteer">志愿服务 (+100)</el-button>
                  </el-form-item>
                </el-form>
              </div>
              <div>
                <el-form :model="feeForm" label-width="100px">
                  <el-form-item label="选择居民">
                    <el-select v-model="feeForm.residentId" placeholder="请选择居民" style="width: 100%;">
                      <el-option v-for="r in residents" :key="r.id" :label="r.name" :value="r.id"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item label="费用类型">
                    <el-input v-model="feeForm.feeType" placeholder="例如：物业费"></el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="success" @click="doPayFee">缴纳费用 (+50)</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card shadow="hover">
              <div slot="header" style="font-weight: bold; color: #F56C6C;">
                <i class="el-icon-minus"></i> 积分扣除
              </div>
              <div style="margin-bottom: 20px;">
                <el-form :model="parkingForm" label-width="100px">
                  <el-form-item label="选择居民">
                    <el-select v-model="parkingForm.residentId" placeholder="请选择居民" style="width: 100%;">
                      <el-option v-for="r in residents" :key="r.id" :label="r.name" :value="r.id"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="danger" @click="doIllegalParking">违规停车 (-100)</el-button>
                  </el-form-item>
                </el-form>
              </div>
              <div>
                <el-form :model="complaintForm" label-width="100px">
                  <el-form-item label="选择居民">
                    <el-select v-model="complaintForm.residentId" placeholder="请选择居民" style="width: 100%;">
                      <el-option v-for="r in residents" :key="r.id" :label="r.name" :value="r.id"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item label="投诉原因">
                    <el-input v-model="complaintForm.reason" placeholder="请输入投诉原因"></el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="danger" @click="doComplaint">投诉成立 (-200)</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="创建活动" :visible.sync="addDialogVisible" width="600px">
      <el-form :model="newActivity" label-width="100px">
        <el-form-item label="活动名称">
          <el-input v-model="newActivity.name"></el-input>
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input type="textarea" v-model="newActivity.description"></el-input>
        </el-form-item>
        <el-form-item label="积分奖励">
          <el-input-number v-model="newActivity.pointsReward" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="newActivity.startTime" type="datetime" placeholder="选择开始时间" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="newActivity.endTime" type="datetime" placeholder="选择结束时间" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="最大参与人数">
          <el-input-number v-model="newActivity.maxParticipants" :min="1"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createActivity">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="参与活动" :visible.sync="participateDialogVisible" width="400px">
      <el-form :model="participateForm" label-width="80px">
        <el-form-item label="选择居民">
          <el-select v-model="participateForm.residentId" placeholder="请选择居民" style="width: 100%;">
            <el-option v-for="r in residents" :key="r.id" :label="r.name" :value="r.id"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="participateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doParticipate">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { activityApi, residentApi } from '../api'

export default {
  name: 'Activities',
  data() {
    return {
      activeTab: 'activities',
      activities: [],
      residents: [],
      addDialogVisible: false,
      participateDialogVisible: false,
      newActivity: {
        name: '',
        description: '',
        pointsReward: 50,
        startTime: '',
        endTime: '',
        maxParticipants: 50
      },
      participateForm: {
        residentId: ''
      },
      selectedActivity: null,
      volunteerForm: { residentId: '', volunteerType: '' },
      feeForm: { residentId: '', feeType: '' },
      parkingForm: { residentId: '' },
      complaintForm: { residentId: '', reason: '' }
    }
  },
  mounted() {
    this.loadActivities()
    this.loadResidents()
  },
  methods: {
    async loadActivities() {
      try {
        const res = await activityApi.getAll()
        this.activities = res.data.data || []
      } catch (error) {
        this.$message.error('加载活动列表失败')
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
    showAddDialog() {
      this.addDialogVisible = true
    },
    async createActivity() {
      if (!this.newActivity.name) {
        this.$message.warning('请输入活动名称')
        return
      }
      try {
        await activityApi.create({
          ...this.newActivity,
          startTime: this.newActivity.startTime ? this.newActivity.startTime.toISOString() : '',
          endTime: this.newActivity.endTime ? this.newActivity.endTime.toISOString() : ''
        })
        this.$message.success('活动创建成功')
        this.addDialogVisible = false
        this.loadActivities()
      } catch (error) {
        this.$message.error('活动创建失败')
      }
    },
    participateActivity(activity) {
      this.selectedActivity = activity
      this.participateForm.residentId = ''
      this.participateDialogVisible = true
    },
    async doParticipate() {
      if (!this.participateForm.residentId) {
        this.$message.warning('请选择居民')
        return
      }
      try {
        await activityApi.participate(this.selectedActivity.id, this.participateForm.residentId)
        this.$message.success('参与成功，积分已增加')
        this.participateDialogVisible = false
        this.loadActivities()
      } catch (error) {
        this.$message.error(error.message || '参与失败')
      }
    },
    async doVolunteer() {
      if (!this.volunteerForm.residentId || !this.volunteerForm.volunteerType) {
        this.$message.warning('请填写完整信息')
        return
      }
      try {
        await activityApi.volunteer(this.volunteerForm.residentId, this.volunteerForm.volunteerType)
        this.$message.success('志愿服务积分已添加')
        this.volunteerForm = { residentId: '', volunteerType: '' }
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    async doPayFee() {
      if (!this.feeForm.residentId || !this.feeForm.feeType) {
        this.$message.warning('请填写完整信息')
        return
      }
      try {
        await activityApi.payFee(this.feeForm.residentId, this.feeForm.feeType)
        this.$message.success('缴费积分已添加')
        this.feeForm = { residentId: '', feeType: '' }
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    async doIllegalParking() {
      if (!this.parkingForm.residentId) {
        this.$message.warning('请选择居民')
        return
      }
      try {
        await activityApi.illegalParking(this.parkingForm.residentId)
        this.$message.success('违规停车积分已扣除')
        this.parkingForm = { residentId: '' }
      } catch (error) {
        this.$message.error(error.message || '操作失败')
      }
    },
    async doComplaint() {
      if (!this.complaintForm.residentId || !this.complaintForm.reason) {
        this.$message.warning('请填写完整信息')
        return
      }
      try {
        await activityApi.complaint(this.complaintForm.residentId, this.complaintForm.reason)
        this.$message.success('投诉成立，积分已扣除')
        this.complaintForm = { residentId: '', reason: '' }
      } catch (error) {
        this.$message.error(error.message || '操作失败')
      }
    }
  }
}
</script>

<style scoped>
.activities {
  padding: 0;
}
</style>
