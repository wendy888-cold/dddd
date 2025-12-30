<template>
  <div class="order-detail-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-button type="text" @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span>订单详情</span>
        </div>
      </template>

      <div v-if="orderInfo" class="detail-content">
        <el-descriptions :column="2" border title="订单信息">
          <el-descriptions-item label="订单号">
            {{ orderInfo.orderNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag v-if="orderInfo.status === 'PENDING'" type="warning">待出库</el-tag>
            <el-tag v-else-if="orderInfo.status === 'OUTBOUND'" type="success">已出库</el-tag>
            <el-tag v-else-if="orderInfo.status === 'CANCELLED'" type="danger">已取消</el-tag>
            <span v-else>{{ orderInfo.status }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="客户姓名">
            {{ orderInfo.customerName }}
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            ¥{{ orderInfo.totalAmount?.toFixed(2) }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(orderInfo.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="出库时间" v-if="orderInfo.outboundTime">
            {{ formatDate(orderInfo.outboundTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2" v-if="orderInfo.remark">
            {{ orderInfo.remark }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div class="items-section">
          <h3>订单明细</h3>
          <el-table :data="orderInfo.items || []" border>
            <el-table-column prop="medicineName" label="药品名称" width="200" />
            <el-table-column prop="specification" label="规格" width="120" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="unitPrice" label="单价" width="100">
              <template #default="{ row }">
                ¥{{ row.unitPrice?.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="小计" width="100">
              <template #default="{ row }">
                ¥{{ row.totalPrice?.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="electronicCode" label="电子监管码" />
          </el-table>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getSaleOrderById } from '@/api/order'
import dayjs from 'dayjs'

const route = useRoute()

const loading = ref(false)
const orderInfo = ref(null)

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const fetchOrderDetail = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getSaleOrderById(id)
    if (res.code === 200) {
      orderInfo.value = res.data
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<style scoped>
.order-detail-container {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: bold;
}

.detail-content {
  padding: 20px 0;
}

.items-section {
  margin-top: 20px;
}

.items-section h3 {
  margin-bottom: 15px;
  color: #333;
}
</style>

