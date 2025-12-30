<template>
  <div class="expiry-container">
    <el-card>
      <template #header>
        <span>临期预警</span>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="临期药品" name="near">
          <el-table :data="nearExpiryData" border style="width: 100%">
            <el-table-column prop="medicineName" label="药品名称" />
            <el-table-column prop="batchNumber" label="批次号" width="120" />
            <el-table-column prop="expiryDate" label="有效期至" width="120" />
            <el-table-column prop="quantity" label="库存数量" width="100" />
            <el-table-column label="剩余天数" width="100">
              <template #default="scope">
                {{ getRemainingDays(scope.row.expiryDate) }} 天
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="过期药品" name="expired">
          <el-table :data="expiredData" border style="width: 100%">
            <el-table-column prop="medicineName" label="药品名称" />
            <el-table-column prop="batchNumber" label="批次号" width="120" />
            <el-table-column prop="expiryDate" label="有效期至" width="120" />
            <el-table-column prop="quantity" label="库存数量" width="100" />
            <el-table-column label="过期天数" width="100">
              <template #default="scope">
                {{ getExpiredDays(scope.row.expiryDate) }} 天
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNearExpiryStocks, getExpiredStocks } from '@/api/stock'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const activeTab = ref('near')
const nearExpiryData = ref([])
const expiredData = ref([])

const loadNearExpiryData = async () => {
  try {
    const res = await getNearExpiryStocks({ page: 1, size: 100 })
    nearExpiryData.value = res.data.records
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadExpiredData = async () => {
  try {
    const res = await getExpiredStocks({ page: 1, size: 100 })
    expiredData.value = res.data.records
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const getRemainingDays = (expiryDate) => {
  if (!expiryDate) return 0
  const days = dayjs(expiryDate).diff(dayjs(), 'day')
  return days > 0 ? days : 0
}

const getExpiredDays = (expiryDate) => {
  if (!expiryDate) return 0
  const days = dayjs().diff(dayjs(expiryDate), 'day')
  return days > 0 ? days : 0
}

onMounted(() => {
  loadNearExpiryData()
  loadExpiredData()
})
</script>

<style scoped>
.expiry-container {
  padding: 20px;
}
</style>


