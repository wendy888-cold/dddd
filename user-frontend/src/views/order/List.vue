<template>
  <div class="order-list-container">
    <!-- 页面标题横幅 -->
    <div class="page-banner">
      <div class="banner-title">我的订单</div>
    </div>

    <!-- 状态标签 -->
    <div class="status-tabs">
      <el-button
        v-for="status in statusList"
        :key="status.value"
        :type="activeStatus === status.value ? 'primary' : ''"
        :plain="activeStatus !== status.value"
        @click="handleStatusChange(status.value)"
        class="status-btn"
      >
        {{ status.label }}
      </el-button>
    </div>

    <!-- 订单列表 -->
    <div class="order-table-wrapper" v-loading="loading">
      <el-table
        :data="orderList"
        style="width: 100%"
        stripe
        :header-cell-style="{ background: '#f5f7fa', color: '#333', fontWeight: 'bold' }"
      >
        <el-table-column prop="orderNumber" label="订单编号" width="180" />
        <el-table-column label="商品" width="300">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image
                :src="getProductImage(row)"
                fit="cover"
                class="product-image"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="product-info">
                <div class="product-name">{{ getProductName(row) }}</div>
                <div class="product-spec">{{ getProductSpec(row) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="价格" width="100" align="center">
          <template #default="{ row }">
            ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="数量" width="80" align="center">
          <template #default="{ row }">
            {{ getTotalQuantity(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总价" width="100" align="center">
          <template #default="{ row }">
            ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120">
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button
                v-if="row.status === 'PENDING'"
                type="success"
                size="small"
                @click="handlePay(row)"
              >
                支付
              </el-button>
              <el-button
                v-if="row.status === 'PENDING'"
                type="danger"
                size="small"
                @click="handleCancel(row)"
              >
                取消
              </el-button>
              <el-button
                type="primary"
                link
                size="small"
                @click="handleViewDetail(row.id)"
              >
                查看详情
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && orderList.length === 0" description="暂无订单数据" />

    <!-- 分页 -->
    <div class="pagination" v-if="orderList.length > 0">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, prev, pager, next, sizes, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getSaleOrderList } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orderList = ref([])
const activeStatus = ref('PENDING')

const statusList = [
  { label: '未支付', value: 'PENDING' },
  { label: '已支付', value: 'PAID' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已退款', value: 'REFUNDED' },
  { label: '已取消', value: 'CANCELLED' }
]

const searchForm = reactive({
  orderNumber: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const getProductImage = (order) => {
  if (order.items && order.items.length > 0) {
    return order.items[0].medicineImage || '/placeholder-medicine.png'
  }
  return '/placeholder-medicine.png'
}

const getProductName = (order) => {
  if (order.items && order.items.length > 0) {
    return order.items[0].medicineName || '药品名称'
  }
  return '药品名称'
}

const getProductSpec = (order) => {
  if (order.items && order.items.length > 0) {
    return order.items[0].specification || '规格'
  }
  return '规格'
}

const getTotalQuantity = (order) => {
  if (order.items && order.items.length > 0) {
    return order.items.reduce((sum, item) => sum + (item.quantity || 0), 0)
  }
  return 1
}

const fetchOrderList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm,
      status: activeStatus.value,
      customerId: userStore.userId
    }
    const res = await getSaleOrderList(params)
    if (res.code === 200) {
      orderList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleStatusChange = (status) => {
  activeStatus.value = status
  pagination.page = 1
  fetchOrderList()
}

const handlePay = async (order) => {
  try {
    await ElMessageBox.confirm('确定要支付该订单吗？', '支付确认', {
      confirmButtonText: '确定支付',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('支付功能开发中...')
    // 这里可以调用支付接口
  } catch (error) {
    // 用户取消
  }
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '取消确认', {
      confirmButtonText: '确定取消',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('订单已取消')
    fetchOrderList()
  } catch (error) {
    // 用户取消
  }
}

const handleViewDetail = (id) => {
  router.push(`/order/${id}`)
}

const handleSizeChange = () => {
  fetchOrderList()
}

const handlePageChange = () => {
  fetchOrderList()
}

onMounted(() => {
  fetchOrderList()
})
</script>

<style scoped>
.order-list-container {
  width: 100%;
}

.page-banner {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: white;
  padding: 30px 20px;
  margin: -20px -20px 20px -20px;
  border-radius: 0;
  position: relative;
  overflow: hidden;
}

.page-banner::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 200px;
  height: 200px;
  background: url("data:image/svg+xml,%3Csvg width='200' height='200' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M0,0 Q100,50 200,0 L200,200 Q100,150 0,200 Z' fill='rgba(255,255,255,0.1)'/%3E%3C/svg%3E");
  background-size: cover;
}

.banner-title {
  font-size: 28px;
  font-weight: 600;
  position: relative;
  z-index: 1;
}

.status-tabs {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.status-btn {
  margin: 0;
  padding: 10px 20px;
  border-radius: 4px;
}

.order-table-wrapper {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  background: #f5f5f5;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #909399;
  font-size: 20px;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
  font-weight: 500;
}

.product-spec {
  font-size: 12px;
  color: #999;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .status-tabs {
    gap: 8px;
  }

  .status-btn {
    font-size: 12px;
    padding: 8px 12px;
  }

  .product-cell {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
