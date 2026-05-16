<template>
  <div class="residents">
    <h2>居民管理</h2>
    <el-row style="margin-bottom: 20px;">
      <el-button type="primary" @click="showAddDialog">添加居民</el-button>
    </el-row>
    <el-table :data="residents" style="width: 100%">
      <el-table-column prop="id" label="ID" width="120" show-overflow-tooltip></el-table-column>
      <el-table-column prop="name" label="姓名" width="80"></el-table-column>
      <el-table-column prop="phone" label="电话" width="120"></el-table-column>
      <el-table-column prop="totalPoints" label="总积分" width="80"></el-table-column>
      <el-table-column prop="availablePoints" label="可用积分" width="80"></el-table-column>
      <el-table-column prop="level" label="等级" width="100">
        <template slot-scope="scope">
          <el-tag :type="getLevelType(scope.row.level)">{{ getLevelName(scope.row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="rank" label="排名" width="80">
        <template slot-scope="scope">
          第{{ scope.row.rank }}名
        </template>
      </el-table-column>
      <el-table-column label="预约优先级" width="100">
        <template slot-scope="scope">
          <el-tag :type="getPriorityType(getLevelPriority(scope.row.level))">{{ getLevelPriority(scope.row.level) }}级</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前权益" min-width="200" show-overflow-tooltip>
        <template slot-scope="scope">
          <el-tag size="mini" type="info" style="margin: 2px;" v-for="p in scope.row.privileges" :key="p">{{ p }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template slot-scope="scope">
          <el-button size="small" @click="viewRecords(scope.row)">记录</el-button>
          <el-button size="small" type="success" @click="addPoints(scope.row)">加积分</el-button>
          <el-button size="small" type="danger" @click="deductPoints(scope.row)">扣积分</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="添加居民" :visible.sync="addDialogVisible" width="500px">
      <el-form :model="newResident" label-width="80px">
        <el-form-item label="姓名">
          <el-input v-model="newResident.name"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="newResident.phone"></el-input>
        </el-form-item>
        <el-form-item label="住址">
          <el-input v-model="newResident.address"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="addResident">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="积分记录" :visible.sync="recordsDialogVisible" width="800px">
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="type" label="类型"></el-table-column>
        <el-table-column prop="reason" label="原因" show-overflow-tooltip></el-table-column>
        <el-table-column prop="points" label="积分">
          <template slot-scope="scope">
            <span :style="{ color: scope.row.points > 0 ? '#67C23A' : '#F56C6C' }">
              {{ scope.row.points > 0 ? '+' : '' }}{{ scope.row.points }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态"></el-table-column>
        <el-table-column prop="createdAt" label="时间" show-overflow-tooltip></el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button @click="recordsDialogVisible = false">关闭</el-button>
        <el-button type="warning" @click="showAppealDialog">申诉</el-button>
      </div>
    </el-dialog>

    <el-dialog title="申诉" :visible.sync="appealDialogVisible" width="500px">
      <el-form :model="appealForm" label-width="80px">
        <el-form-item label="申诉原因">
          <el-input type="textarea" v-model="appealForm.reason"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="appealDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppeal">提交申诉</el-button>
      </div>
    </el-dialog>

    <el-dialog title="增加积分" :visible.sync="addPointsDialogVisible" width="500px">
      <el-form :model="pointsForm" label-width="100px">
        <el-form-item label="居民">
          <span>{{ selectedResident && selectedResident.name }}</span>
        </el-form-item>
        <el-form-item label="积分类型">
          <el-select v-model="pointsForm.type" placeholder="请选择积分类型" style="width: 100%">
            <el-option label="参与活动" value="ACTIVITY"></el-option>
            <el-option label="志愿服务" value="VOLUNTEER"></el-option>
            <el-option label="缴纳费用" value="PAYMENT"></el-option>
            <el-option label="其他奖励" value="OTHER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="积分数量">
          <el-input-number v-model="pointsForm.points" :min="1" :max="10000"></el-input-number>
          <span v-if="pointsForm.points >= 1000" style="color: #E6A23C; margin-left: 10px;">⚠️ 超过1000分将进入审核队列</span>
        </el-form-item>
        <el-form-item label="积分原因">
          <el-input type="textarea" v-model="pointsForm.reason" placeholder="请输入积分原因"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addPointsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddPoints">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="扣除积分" :visible.sync="deductPointsDialogVisible" width="500px">
      <el-form :model="pointsForm" label-width="100px">
        <el-form-item label="居民">
          <span>{{ selectedResident && selectedResident.name }}</span>
        </el-form-item>
        <el-form-item label="扣分类型">
          <el-select v-model="pointsForm.type" placeholder="请选择扣分类型" style="width: 100%">
            <el-option label="违规停车" value="ILLEGAL_PARKING"></el-option>
            <el-option label="投诉成立" value="COMPLAINT"></el-option>
            <el-option label="其他扣分" value="OTHER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="扣分数量">
          <el-input-number v-model="pointsForm.points" :min="1" :max="selectedResident ? selectedResident.availablePoints : 0"></el-input-number>
          <span style="color: #909399; margin-left: 10px;">可用积分: {{ selectedResident ? selectedResident.availablePoints : 0 }}</span>
        </el-form-item>
        <el-form-item label="扣分原因">
          <el-input type="textarea" v-model="pointsForm.reason" placeholder="请输入扣分原因"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="deductPointsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDeductPoints">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { residentApi, auditApi } from '../api'

export default {
  name: 'Residents',
  data() {
    return {
      residents: [],
      addDialogVisible: false,
      recordsDialogVisible: false,
      appealDialogVisible: false,
      addPointsDialogVisible: false,
      deductPointsDialogVisible: false,
      newResident: {
        name: '',
        phone: '',
        address: ''
      },
      records: [],
      selectedResident: null,
      selectedRecord: null,
      appealForm: {
        reason: ''
      },
      pointsForm: {
        type: '',
        points: 10,
        reason: ''
      }
    }
  },
  mounted() {
    this.loadResidents()
  },
  methods: {
    async loadResidents() {
      try {
        const res = await residentApi.getAll()
        this.residents = res.data.data || []
      } catch (error) {
        this.$message.error('加载居民列表失败')
      }
    },
    showAddDialog() {
      this.newResident = { name: '', phone: '', address: '' }
      this.addDialogVisible = true
    },
    async addResident() {
      if (!this.newResident.name) {
        this.$message.warning('请输入姓名')
        return
      }
      try {
        await residentApi.create(this.newResident)
        this.$message.success('添加成功')
        this.addDialogVisible = false
        this.loadResidents()
      } catch (error) {
        this.$message.error('添加失败')
      }
    },
    async viewRecords(resident) {
      this.selectedResident = resident
      try {
        const res = await residentApi.getRecords(resident.id)
        this.records = res.data.data || []
        this.recordsDialogVisible = true
      } catch (error) {
        this.$message.error('加载积分记录失败')
      }
    },
    addPoints(resident) {
      this.selectedResident = resident
      this.pointsForm = { type: '', points: 10, reason: '' }
      this.addPointsDialogVisible = true
    },
    async submitAddPoints() {
      if (!this.pointsForm.type) {
        this.$message.warning('请选择积分类型')
        return
      }
      if (!this.pointsForm.reason) {
        this.$message.warning('请输入积分原因')
        return
      }
      try {
        await residentApi.addPoints(this.selectedResident.id, this.pointsForm)
        if (this.pointsForm.points >= 1000) {
          this.$message.success('积分增加成功，已进入审核队列')
        } else {
          this.$message.success('积分增加成功')
        }
        this.addPointsDialogVisible = false
        this.loadResidents()
      } catch (error) {
        this.$message.error('积分增加失败')
      }
    },
    deductPoints(resident) {
      this.selectedResident = resident
      this.pointsForm = { type: '', points: 10, reason: '' }
      this.deductPointsDialogVisible = true
    },
    async submitDeductPoints() {
      if (!this.pointsForm.type) {
        this.$message.warning('请选择扣分类型')
        return
      }
      if (!this.pointsForm.reason) {
        this.$message.warning('请输入扣分原因')
        return
      }
      try {
        await residentApi.deductPoints(this.selectedResident.id, this.pointsForm)
        this.$message.success('积分扣除成功')
        this.deductPointsDialogVisible = false
        this.loadResidents()
      } catch (error) {
        this.$message.error('积分扣除失败')
      }
    },
    showAppealDialog() {
      this.appealForm.reason = ''
      this.appealDialogVisible = true
    },
    async submitAppeal() {
      if (!this.appealForm.reason) {
        this.$message.warning('请输入申诉原因')
        return
      }
      try {
        await auditApi.createAppeal({
          residentId: this.selectedResident.id,
          recordId: this.records.length > 0 ? this.records[0].id : '',
          reason: this.appealForm.reason
        })
        this.$message.success('申诉提交成功')
        this.appealDialogVisible = false
      } catch (error) {
        this.$message.error('申诉提交失败')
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
    },
    getPriorityType(priority) {
      if (priority >= 4) return 'success'
      if (priority >= 2) return 'warning'
      return 'info'
    }
  }
}
</script>

<style scoped>
.residents {
  padding: 0;
}
</style>
