<template>
  <div class="audit">
    <h2>审核管理</h2>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="异常积分审核" name="audit">
        <el-table :data="auditItems" style="width: 100%">
          <el-table-column prop="residentName" label="居民姓名"></el-table-column>
          <el-table-column prop="points" label="积分数量">
            <template slot-scope="scope">
              <span style="color: #F56C6C; font-weight: bold;">+{{ scope.row.points }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="异常原因" show-overflow-tooltip></el-table-column>
          <el-table-column prop="status" label="状态">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" show-overflow-tooltip></el-table-column>
          <el-table-column prop="auditor" label="审核人" v-if="false"></el-table-column>
          <el-table-column label="操作" width="250">
            <template slot-scope="scope">
              <el-button v-if="scope.row.status === 'PENDING'" size="small" type="success" @click="processAudit(scope.row, true)">通过</el-button>
              <el-button v-if="scope.row.status === 'PENDING'" size="small" type="danger" @click="processAudit(scope.row, false)">拒绝</el-button>
              <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="申诉处理" name="appeals">
        <el-table :data="appeals" style="width: 100%">
          <el-table-column prop="residentName" label="申诉人"></el-table-column>
          <el-table-column prop="deductedPoints" label="被扣积分">
            <template slot-scope="scope">
              <span style="color: #F56C6C; font-weight: bold;">-{{ scope.row.deductedPoints }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="申诉原因" show-overflow-tooltip></el-table-column>
          <el-table-column prop="status" label="状态">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="申诉时间" show-overflow-tooltip></el-table-column>
          <el-table-column label="操作" width="250">
            <template slot-scope="scope">
              <el-button v-if="scope.row.status === 'PENDING'" size="small" type="success" @click="processAppeal(scope.row, true)">通过</el-button>
              <el-button v-if="scope.row.status === 'PENDING'" size="small" type="danger" @click="processAppeal(scope.row, false)">拒绝</el-button>
              <el-tag v-else type="info" v-if="scope.row.status === 'APPROVED'">积分已恢复</el-tag>
              <el-tag v-else type="info" v-else-if="scope.row.status === 'REJECTED'">已拒绝</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="处理审核" :visible.sync="auditDialogVisible" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="居民姓名">
          <span>{{ selectedAuditItem && selectedAuditItem.residentName }}</span>
        </el-form-item>
        <el-form-item label="异常积分">
          <span style="color: #F56C6C; font-weight: bold;">+{{ (selectedAuditItem && selectedAuditItem.points) || 0 }}</span>
        </el-form-item>
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio :label="true">通过</el-radio>
            <el-radio :label="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input type="textarea" v-model="auditForm.auditRemark"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交</el-button>
      </div>
    </el-dialog>

    <el-dialog title="处理申诉" :visible.sync="appealDialogVisible" width="500px">
      <el-form :model="appealForm" label-width="100px">
        <el-form-item label="申诉人">
          <span>{{ selectedAppeal && selectedAppeal.residentName }}</span>
        </el-form-item>
        <el-form-item label="被扣积分">
          <span style="color: #F56C6C; font-weight: bold;">-{{ (selectedAppeal && selectedAppeal.deductedPoints) || 0 }}</span>
        </el-form-item>
        <el-form-item label="申诉原因">
          <span>{{ selectedAppeal && selectedAppeal.reason }}</span>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-radio-group v-model="appealForm.approved">
            <el-radio :label="true">通过（恢复积分）</el-radio>
            <el-radio :label="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input type="textarea" v-model="appealForm.auditRemark"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="appealDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppeal">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { auditApi } from '../api'

export default {
  name: 'Audit',
  data() {
    return {
      activeTab: 'audit',
      auditItems: [],
      appeals: [],
      auditDialogVisible: false,
      appealDialogVisible: false,
      selectedAuditItem: null,
      selectedAppeal: null,
      auditForm: {
        approved: true,
        auditRemark: ''
      },
      appealForm: {
        approved: true,
        auditRemark: ''
      }
    }
  },
  mounted() {
    this.loadAuditItems()
    this.loadAppeals()
  },
  methods: {
    async loadAuditItems() {
      try {
        const res = await auditApi.getAllAuditItems()
        this.auditItems = res.data.data || []
      } catch (error) {
        this.$message.error('加载审核项失败')
      }
    },
    async loadAppeals() {
      try {
        const res = await auditApi.getAllAppeals()
        this.appeals = res.data.data || []
      } catch (error) {
        this.$message.error('加载申诉列表失败')
      }
    },
    processAudit(item, approved) {
      this.selectedAuditItem = item
      this.auditForm = { approved, auditRemark: '' }
      this.auditDialogVisible = true
    },
    async submitAudit() {
      try {
        await auditApi.processAudit(this.selectedAuditItem.id, {
          approved: this.auditForm.approved,
          auditor: '系统管理员',
          auditRemark: this.auditForm.auditRemark
        })
        this.$message.success('审核完成')
        this.auditDialogVisible = false
        this.loadAuditItems()
      } catch (error) {
        this.$message.error('审核失败')
      }
    },
    processAppeal(item, approved) {
      this.selectedAppeal = item
      this.appealForm = { approved, auditRemark: '' }
      this.appealDialogVisible = true
    },
    async submitAppeal() {
      try {
        await auditApi.processAppeal(this.selectedAppeal.id, {
          approved: this.appealForm.approved,
          auditor: '系统管理员',
          auditRemark: this.appealForm.auditRemark
        })
        if (this.appealForm.approved) {
          this.$message.success('申诉通过，积分已恢复')
        } else {
          this.$message.success('申诉已拒绝')
        }
        this.appealDialogVisible = false
        this.loadAppeals()
      } catch (error) {
        this.$message.error('处理失败')
      }
    },
    getStatusType(status) {
      const types = {
        'PENDING': 'warning',
        'APPROVED': 'success',
        'REJECTED': 'danger'
      }
      return types[status] || ''
    }
  }
}
</script>

<style scoped>
.audit {
  padding: 0;
}
</style>
