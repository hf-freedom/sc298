<template>
  <div class="exchange">
    <h2>积分兑换</h2>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="商品列表" name="products">
        <el-row style="margin-bottom: 20px;">
          <el-button type="primary" @click="showAddProductDialog">添加商品</el-button>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8" v-for="product in products" :key="product.id">
            <el-card shadow="hover" style="margin-bottom: 20px;">
              <div slot="header" style="font-weight: bold;">{{ product.name }}</div>
              <p>{{ product.description }}</p>
              <p style="color: #409EFF; font-weight: bold;">所需积分: {{ product.pointsRequired }}</p>
              <p>库存: {{ product.stock - product.lockedStock }}</p>
              <p>锁定库存: {{ product.lockedStock }}</p>
              <el-tag :type="product.status === 'AVAILABLE' ? 'success' : 'info'">{{ product.status }}</el-tag>
              <div style="margin-top: 15px;">
                <el-button type="primary" size="small" @click="showExchangeDialog(product)">立即兑换</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="兑换订单" name="orders">
        <el-table :data="orders" style="width: 100%">
          <el-table-column prop="productName" label="商品名称"></el-table-column>
          <el-table-column prop="residentName" label="兑换人"></el-table-column>
          <el-table-column prop="pointsUsed" label="消耗积分"></el-table-column>
          <el-table-column prop="quantity" label="数量"></el-table-column>
          <el-table-column prop="status" label="状态">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" show-overflow-tooltip></el-table-column>
          <el-table-column label="操作" width="200">
            <template slot-scope="scope">
              <el-button v-if="scope.row.status === 'LOCKED'" size="small" type="success" @click="showConfirmDialog(scope.row)">确认兑换</el-button>
              <el-button v-if="scope.row.status === 'LOCKED'" size="small" type="warning" @click="cancelOrder(scope.row)">取消锁定</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="添加商品" :visible.sync="addProductDialogVisible" width="500px">
      <el-form :model="newProduct" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="newProduct.name"></el-input>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input type="textarea" v-model="newProduct.description"></el-input>
        </el-form-item>
        <el-form-item label="所需积分">
          <el-input-number v-model="newProduct.pointsRequired" :min="1"></el-input-number>
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input-number v-model="newProduct.stock" :min="1"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="addProductDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createProduct">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="兑换商品" :visible.sync="exchangeDialogVisible" width="500px">
      <el-form :model="exchangeForm" label-width="100px">
        <el-form-item label="商品名称">
          <span>{{ selectedProduct && selectedProduct.name }}</span>
        </el-form-item>
        <el-form-item label="所需积分">
          <span>{{ (selectedProduct && selectedProduct.pointsRequired) || 0 }} /件</span>
        </el-form-item>
        <el-form-item label="可用库存">
          <span>{{ (selectedProduct && selectedProduct.stock - selectedProduct.lockedStock) || 0 }}</span>
        </el-form-item>
        <el-form-item label="选择居民">
          <el-select v-model="exchangeForm.residentId" placeholder="请选择居民" style="width: 100%;">
            <el-option v-for="r in residents" :key="r.id" :label="r.name + ' (可用:' + r.availablePoints + ')'" :value="r.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="兑换数量">
          <el-input-number v-model="exchangeForm.quantity" :min="1" :max="(selectedProduct && selectedProduct.stock - selectedProduct.lockedStock) || 0"></el-input-number>
        </el-form-item>
        <el-form-item label="总计积分">
          <span style="color: #F56C6C; font-weight: bold;">{{ ((selectedProduct && selectedProduct.pointsRequired) || 0) * exchangeForm.quantity }}</span>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="exchangeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="lockStock">锁定库存</el-button>
      </div>
    </el-dialog>

    <el-dialog title="确认兑换" :visible.sync="confirmDialogVisible" width="500px">
      <el-alert
        title="库存已锁定，请确认是否完成兑换"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;">
      </el-alert>
      <el-form label-width="100px">
        <el-form-item label="商品名称">
          <span>{{ selectedOrder && selectedOrder.productName }}</span>
        </el-form-item>
        <el-form-item label="兑换人">
          <span>{{ selectedOrder && selectedOrder.residentName }}</span>
        </el-form-item>
        <el-form-item label="兑换数量">
          <span>{{ (selectedOrder && selectedOrder.quantity) || 0 }}</span>
        </el-form-item>
        <el-form-item label="消耗积分">
          <span style="color: #F56C6C; font-weight: bold;">{{ (selectedOrder && selectedOrder.pointsUsed) || 0 }}</span>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-tag type="warning">已锁定库存</el-tag>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancelLock">取消锁定</el-button>
        <el-button type="primary" @click="confirmExchange">确认兑换</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { exchangeApi, residentApi } from '../api'

export default {
  name: 'Exchange',
  data() {
    return {
      activeTab: 'products',
      products: [],
      orders: [],
      residents: [],
      addProductDialogVisible: false,
      exchangeDialogVisible: false,
      confirmDialogVisible: false,
      selectedProduct: null,
      selectedOrder: null,
      newProduct: {
        name: '',
        description: '',
        pointsRequired: 100,
        stock: 50
      },
      exchangeForm: {
        residentId: '',
        quantity: 1
      }
    }
  },
  mounted() {
    this.loadProducts()
    this.loadOrders()
    this.loadResidents()
  },
  methods: {
    async loadProducts() {
      try {
        const res = await exchangeApi.getAllProducts()
        this.products = res.data.data || []
      } catch (error) {
        this.$message.error('加载商品列表失败')
      }
    },
    async loadOrders() {
      try {
        const res = await exchangeApi.getAllOrders()
        this.orders = res.data.data || []
      } catch (error) {
        this.$message.error('加载订单列表失败')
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
    showAddProductDialog() {
      this.newProduct = { name: '', description: '', pointsRequired: 100, stock: 50 }
      this.addProductDialogVisible = true
    },
    async createProduct() {
      if (!this.newProduct.name) {
        this.$message.warning('请输入商品名称')
        return
      }
      try {
        await exchangeApi.createProduct(this.newProduct)
        this.$message.success('商品添加成功')
        this.addProductDialogVisible = false
        this.loadProducts()
      } catch (error) {
        this.$message.error('商品添加失败')
      }
    },
    showExchangeDialog(product) {
      this.selectedProduct = product
      this.exchangeForm = { residentId: '', quantity: 1 }
      this.exchangeDialogVisible = true
    },
    async lockStock() {
      if (!this.exchangeForm.residentId) {
        this.$message.warning('请选择居民')
        return
      }
      try {
        const res = await exchangeApi.createOrder({
          residentId: this.exchangeForm.residentId,
          productId: this.selectedProduct.id,
          quantity: this.exchangeForm.quantity
        })
        this.$message.success('库存已锁定，请确认是否完成兑换')
        this.selectedOrder = res.data.data
        this.exchangeDialogVisible = false
        this.confirmDialogVisible = true
        this.loadProducts()
        this.loadOrders()
      } catch (error) {
        this.$message.error(error.response && error.response.data ? error.response.data.message : '库存锁定失败')
      }
    },
    showConfirmDialog(order) {
      this.selectedOrder = order
      this.confirmDialogVisible = true
    },
    async confirmExchange() {
      try {
        await exchangeApi.completeOrder(this.selectedOrder.id)
        this.$message.success('兑换成功！积分已扣除')
        this.confirmDialogVisible = false
        this.loadOrders()
        this.loadProducts()
      } catch (error) {
        this.$message.error('兑换失败')
      }
    },
    async cancelLock() {
      try {
        await exchangeApi.cancelOrder(this.selectedOrder.id)
        this.$message.success('已取消锁定，库存已释放')
        this.confirmDialogVisible = false
        this.loadOrders()
        this.loadProducts()
      } catch (error) {
        this.$message.error('取消失败')
      }
    },
    async cancelOrder(order) {
      try {
        await exchangeApi.cancelOrder(order.id)
        this.$message.success('已取消锁定，库存已释放')
        this.loadOrders()
        this.loadProducts()
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    getStatusType(status) {
      const types = {
        'LOCKED': 'warning',
        'COMPLETED': 'success',
        'CANCELLED': 'info'
      }
      return types[status] || ''
    },
    getStatusText(status) {
      const texts = {
        'LOCKED': '已锁定库存',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
      }
      return texts[status] || status
    }
  }
}
</script>

<style scoped>
.exchange {
  padding: 0;
}
</style>
