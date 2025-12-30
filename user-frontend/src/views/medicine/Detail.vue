<template>
  <div class="medicine-detail-container">
    <!-- 返回按钮 -->
    <div class="detail-header">
      <el-button type="primary" @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <div v-if="medicineInfo" class="detail-content" v-loading="loading">
      <!-- 左侧：药品信息 -->
      <div class="detail-left">
        <div class="medicine-title">
          <h2>{{ medicineInfo.name || '药品名称' + medicineInfo.id }}</h2>
          <div class="title-actions">
            <el-icon class="star-icon"><Star /></el-icon>
            <span class="collection-text">已收藏({{ collectionCount }})</span>
          </div>
        </div>

        <div class="medicine-attributes">
          <div class="attr-item price-item">
            <span class="attr-label">价格</span>
            <span class="attr-value price-value">¥{{ medicineInfo.salePrice?.toFixed(2) || '99.9' }}</span>
          </div>
          <div class="attr-item">
            <span class="attr-label">单限</span>
            <span class="attr-value">5</span>
          </div>
          <div class="attr-item">
            <span class="attr-label">库存</span>
            <span class="attr-value">{{ stockCount }}</span>
          </div>
          <div class="attr-item">
            <span class="attr-label">药品种类</span>
            <span class="attr-value">{{ medicineInfo.categoryName || '药品种类' + medicineInfo.id }}</span>
          </div>
          <div class="attr-item">
            <span class="attr-label">规格</span>
            <span class="attr-value">{{ medicineInfo.specification || '规格' + medicineInfo.id }}</span>
          </div>
          <div class="attr-item">
            <span class="attr-label">生产地址</span>
            <span class="attr-value">{{ formatDate(medicineInfo.createTime) }}</span>
          </div>
          <div class="attr-item">
            <span class="attr-label">生产单位</span>
            <span class="attr-value">{{ medicineInfo.manufacturer || '生产单位' + medicineInfo.id }}</span>
          </div>
          <div class="attr-item">
            <span class="attr-label">供应商</span>
            <span class="attr-value">{{ medicineInfo.supplier || '供应商' + medicineInfo.id }}</span>
          </div>
        </div>

        <div class="quantity-selector">
          <span class="quantity-label">数量：</span>
          <el-button @click="decreaseQuantity" :disabled="quantity <= 1">-</el-button>
          <el-input-number v-model="quantity" :min="1" :max="5" style="width: 80px; margin: 0 10px" />
          <el-button @click="increaseQuantity" :disabled="quantity >= 5">+</el-button>
        </div>

        <div class="action-buttons">
          <el-button type="success" size="large" @click="handleAddToCart">
            添加到购物车
          </el-button>
          <el-button type="primary" size="large" @click="handleBuyNow">
            立即购买
          </el-button>
        </div>
      </div>

      <!-- 右侧：药品图片 -->
      <div class="detail-right">
        <div class="medicine-image-wrapper">
          <el-image
            :src="medicineInfo.image || '/placeholder-medicine.png'"
            fit="contain"
            :lazy="true"
            class="medicine-image"
          >
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
                <p>药品图片</p>
              </div>
            </template>
          </el-image>
        </div>
      </div>
    </div>

    <!-- 药品详情区域 -->
    <div class="detail-section" v-if="medicineInfo">
      <div class="section-header">
        <span>药品详情</span>
      </div>
      <div class="section-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="药品名称">
            {{ medicineInfo.name }}
          </el-descriptions-item>
          <el-descriptions-item label="批准文号">
            {{ medicineInfo.approvalNumber || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="国药准字">
            {{ medicineInfo.nationalDrugCode || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="生产厂家">
            {{ medicineInfo.manufacturer }}
          </el-descriptions-item>
          <el-descriptions-item label="规格">
            {{ medicineInfo.specification }}
          </el-descriptions-item>
          <el-descriptions-item label="单位">
            {{ medicineInfo.unit }}
          </el-descriptions-item>
          <el-descriptions-item label="剂型">
            {{ medicineInfo.dosageForm || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="分类">
            {{ medicineInfo.categoryName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ medicineInfo.description || '暂无描述' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMedicineById } from '@/api/medicine'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const medicineInfo = ref(null)
const quantity = ref(1)
const collectionCount = ref(6)
const stockCount = ref(98)

const formatDate = (date) => {
  if (!date) return dayjs().format('YYYY-MM-DD')
  return dayjs(date).format('YYYY-MM-DD')
}

const fetchMedicineDetail = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getMedicineById(id)
    if (res.code === 200) {
      medicineInfo.value = res.data
    }
  } catch (error) {
    console.error('获取药品详情失败:', error)
  } finally {
    loading.value = false
  }
}

const decreaseQuantity = () => {
  if (quantity.value > 1) {
    quantity.value--
  }
}

const increaseQuantity = () => {
  if (quantity.value < 5) {
    quantity.value++
  }
}

const handleAddToCart = () => {
  ElMessage.success(`已添加 ${quantity.value} 件商品到购物车`)
}

const handleBuyNow = () => {
  ElMessage.info('立即购买功能开发中...')
}

onMounted(() => {
  fetchMedicineDetail()
})
</script>

<style scoped>
.medicine-detail-container {
  width: 100%;
}

.detail-header {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-content {
  display: flex;
  gap: 30px;
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.detail-left {
  flex: 1;
}

.detail-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.medicine-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e6e6e6;
}

.medicine-title h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
  font-weight: 600;
}

.title-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #e6a23c;
}

.star-icon {
  font-size: 20px;
}

.collection-text {
  font-size: 14px;
}

.medicine-attributes {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.attr-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.price-item {
  grid-column: 1 / -1;
}

.attr-label {
  color: #666;
  font-size: 14px;
}

.attr-value {
  color: #333;
  font-size: 16px;
  font-weight: 500;
}

.price-value {
  color: #f56c6c;
  font-size: 28px;
  font-weight: bold;
}

.quantity-selector {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
}

.quantity-label {
  margin-right: 15px;
  color: #666;
  font-size: 14px;
}

.action-buttons {
  display: flex;
  gap: 15px;
}

.action-buttons .el-button {
  flex: 1;
  height: 50px;
  font-size: 16px;
}

.medicine-image-wrapper {
  width: 100%;
  max-width: 400px;
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.medicine-image {
  width: 100%;
  height: 400px;
}

.image-slot {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #909399;
  font-size: 40px;
}

.image-slot p {
  margin-top: 10px;
  font-size: 14px;
}

.detail-section {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.section-header {
  background: #409eff;
  color: white;
  padding: 15px 20px;
  font-size: 18px;
  font-weight: 500;
}

.section-content {
  padding: 20px;
}

@media (max-width: 768px) {
  .detail-content {
    flex-direction: column;
  }

  .medicine-attributes {
    grid-template-columns: 1fr;
  }

  .price-item {
    grid-column: 1;
  }

  .action-buttons {
    flex-direction: column;
  }
}
</style>
