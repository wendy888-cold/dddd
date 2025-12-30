<template>
  <div class="trace-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>药品溯源查询</span>
        </div>
      </template>

      <div class="search-section">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="电子监管码">
            <el-input
              v-model="searchForm.electronicCode"
              placeholder="请输入药品电子监管码"
              clearable
              style="width: 300px"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div v-if="traceInfo" class="trace-result">
        <el-divider>溯源结果</el-divider>
        
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in traceInfo"
            :key="index"
            :timestamp="formatDate(item.operationTime)"
            placement="top"
          >
            <el-card>
              <h4>{{ getOperationTypeText(item.operationType) }}</h4>
              <p><strong>操作人：</strong>{{ item.operatorName || '-' }}</p>
              <p><strong>操作节点：</strong>{{ item.nodeDescription || '-' }}</p>
              <p v-if="item.remark"><strong>备注：</strong>{{ item.remark }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <el-empty
        v-else-if="searched && !loading"
        description="未找到溯源信息，请检查电子监管码是否正确"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { getTraceByElectronicCode } from '@/api/trace'
import dayjs from 'dayjs'

const loading = ref(false)
const searched = ref(false)
const traceInfo = ref(null)

const searchForm = reactive({
  electronicCode: ''
})

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const getOperationTypeText = (type) => {
  const typeMap = {
    'PURCHASE_IN': '采购入库',
    'SALE_OUT': '销售出库',
    'STOCK_ADJUST': '库存调整',
    'TRANSFER': '库存调拨'
  }
  return typeMap[type] || type
}

const handleSearch = async () => {
  if (!searchForm.electronicCode) {
    return
  }

  loading.value = true
  searched.value = true
  traceInfo.value = null

  try {
    const res = await getTraceByElectronicCode(searchForm.electronicCode)
    if (res.code === 200 && res.data) {
      traceInfo.value = Array.isArray(res.data) ? res.data : [res.data]
    }
  } catch (error) {
    console.error('查询溯源信息失败:', error)
    traceInfo.value = null
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  searchForm.electronicCode = ''
  searched.value = false
  traceInfo.value = null
}
</script>

<style scoped>
.trace-container {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.search-section {
  margin-bottom: 30px;
}

.trace-result {
  margin-top: 20px;
}

.trace-result h4 {
  margin: 0 0 10px 0;
  color: #409eff;
}

.trace-result p {
  margin: 5px 0;
  color: #666;
}
</style>

