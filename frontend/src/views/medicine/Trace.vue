<template>
  <div class="trace-container">
    <el-card>
      <template #header>
        <span>药品溯源</span>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="电子监管码">
          <el-input v-model="searchForm.electronicCode" placeholder="请输入电子监管码" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-timeline v-if="traceData.length > 0">
        <el-timeline-item
          v-for="(item, index) in traceData"
          :key="index"
          :timestamp="item.operationTime"
          placement="top"
        >
          <el-card>
            <h4>{{ getTraceTypeText(item.traceType) }}</h4>
            <p>药品：{{ item.medicineName }}</p>
            <p>批次号：{{ item.batchNumber }}</p>
            <p>数量：{{ item.quantity }}</p>
            <p>操作人：{{ item.operatorName }}</p>
            <p>来源：{{ item.fromNode }} → 目标：{{ item.toNode }}</p>
            <p v-if="item.remark">备注：{{ item.remark }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <el-empty v-else description="暂无溯源记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { getTraceByElectronicCode } from '@/api/trace'
import { ElMessage } from 'element-plus'

const searchForm = reactive({
  electronicCode: ''
})

const traceData = ref([])

const getTraceTypeText = (type) => {
  const map = {
    'PURCHASE_IN': '采购入库',
    'SALE_OUT': '销售出库',
    'RETURN_IN': '退货入库',
    'TRANSFER': '调拨',
    'ADJUSTMENT': '调整'
  }
  return map[type] || type
}

const handleSearch = async () => {
  if (!searchForm.electronicCode) {
    ElMessage.warning('请输入电子监管码')
    return
  }
  try {
    const res = await getTraceByElectronicCode(searchForm.electronicCode)
    traceData.value = res.data || []
    if (traceData.value.length === 0) {
      ElMessage.info('未找到溯源记录')
    }
  } catch (error) {
    ElMessage.error('查询失败')
  }
}

const handleReset = () => {
  searchForm.electronicCode = ''
  traceData.value = []
}
</script>

<style scoped>
.trace-container {
  padding: 20px;
}

.search-form {
  margin-bottom: 20px;
}
</style>

