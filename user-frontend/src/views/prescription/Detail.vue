<template>
  <div class="prescription-detail-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-button type="text" @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span>处方详情</span>
        </div>
      </template>

      <div v-if="prescriptionInfo" class="detail-content">
        <el-descriptions :column="2" border title="基本信息">
          <el-descriptions-item label="处方编号">
            {{ prescriptionInfo.prescriptionNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag v-if="prescriptionInfo.status === 'PENDING'" type="warning">待审核</el-tag>
            <el-tag v-else-if="prescriptionInfo.status === 'APPROVED'" type="success">已审核</el-tag>
            <el-tag v-else-if="prescriptionInfo.status === 'CANCELLED'" type="danger">已作废</el-tag>
            <span v-else>{{ prescriptionInfo.status }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="患者姓名">
            {{ prescriptionInfo.patientName }}
          </el-descriptions-item>
          <el-descriptions-item label="身份证号">
            {{ prescriptionInfo.patientIdCard }}
          </el-descriptions-item>
          <el-descriptions-item label="诊断">
            {{ prescriptionInfo.diagnosis || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(prescriptionInfo.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="审核时间" v-if="prescriptionInfo.auditTime">
            {{ formatDate(prescriptionInfo.auditTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="审核备注" v-if="prescriptionInfo.auditRemark">
            {{ prescriptionInfo.auditRemark }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div class="items-section">
          <h3>处方药品</h3>
          <el-table :data="prescriptionInfo.items || []" border>
            <el-table-column prop="medicineName" label="药品名称" width="200" />
            <el-table-column prop="specification" label="规格" width="120" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="dosage" label="用法用量" width="200" />
            <el-table-column prop="remark" label="备注" />
          </el-table>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getPrescriptionById } from '@/api/prescription'
import dayjs from 'dayjs'

const route = useRoute()

const loading = ref(false)
const prescriptionInfo = ref(null)

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const fetchPrescriptionDetail = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getPrescriptionById(id)
    if (res.code === 200) {
      prescriptionInfo.value = res.data
    }
  } catch (error) {
    console.error('获取处方详情失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchPrescriptionDetail()
})
</script>

<style scoped>
.prescription-detail-container {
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

