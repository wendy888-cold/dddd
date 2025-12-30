<template>
  <div class="medicine-list-container">
    <!-- 页面标题横幅 -->
    <div class="page-banner">
      <div class="banner-title">药品信息</div>
    </div>

    <!-- 分类筛选 -->
    <div class="category-filter">
      <el-button
        v-for="category in categories"
        :key="category.value"
        :type="activeCategory === category.value ? 'primary' : ''"
        :plain="activeCategory !== category.value"
        @click="handleCategoryChange(category.value)"
        class="category-btn"
      >
        {{ category.label }}
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-section">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="药品名称:">
          <el-input
            v-model="searchForm.name"
            placeholder="药品名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="价格:">
          <el-input
            v-model="searchForm.minPrice"
            placeholder="最小价格"
            style="width: 120px"
          />
          <span style="margin: 0 10px">-</span>
          <el-input
            v-model="searchForm.maxPrice"
            placeholder="最大价格"
            style="width: 120px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">
            查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 排序选项 -->
    <div class="sort-section">
      <span class="sort-label">排序：</span>
      <el-button
        :type="sortBy === 'price' ? 'primary' : ''"
        :plain="sortBy !== 'price'"
        size="small"
        @click="handleSort('price')"
      >
        ¥ 价格
      </el-button>
      <el-button
        :type="sortBy === 'collection' ? 'primary' : ''"
        :plain="sortBy !== 'collection'"
        size="small"
        @click="handleSort('collection')"
      >
        <el-icon><Star /></el-icon>
        收藏数
      </el-button>
    </div>

    <!-- 药品卡片网格 -->
    <div class="medicine-grid" v-loading="loading">
      <div
        v-for="medicine in medicineList"
        :key="medicine.id"
        class="medicine-card"
        @click="handleViewDetail(medicine.id)"
      >
        <div class="medicine-image">
          <el-image
            :src="medicine.image || '/placeholder-medicine.png'"
            fit="cover"
            :lazy="true"
          >
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
        </div>
        <div class="medicine-info">
          <h4 class="medicine-name">{{ medicine.name }}</h4>
          <p class="medicine-generic">药品名称{{ medicine.id }}</p>
          <p class="medicine-spec">规格: {{ medicine.specification || '规格' + medicine.id }}</p>
          <div class="medicine-footer">
            <span class="medicine-price">¥{{ medicine.salePrice?.toFixed(2) || '99.9' }}</span>
            <div class="medicine-meta">
              <span class="medicine-date">发布时间: {{ formatDate(medicine.createTime) }}</span>
              <span class="medicine-collection">收藏量: {{ medicine.collectionCount || Math.floor(Math.random() * 10) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && medicineList.length === 0" description="暂无药品数据" />

    <!-- 分页 -->
    <div class="pagination" v-if="medicineList.length > 0">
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
import { getMedicineList } from '@/api/medicine'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const medicineList = ref([])
const activeCategory = ref('all')
const sortBy = ref('')

const categories = [
  { label: '全部', value: 'all' },
  { label: '药品种类1', value: '1' },
  { label: '药品种类2', value: '2' },
  { label: '药品种类3', value: '3' },
  { label: '药品种类4', value: '4' },
  { label: '药品种类5', value: '5' },
  { label: '药品种类6', value: '6' },
  { label: '药品种类7', value: '7' },
  { label: '药品种类8', value: '8' }
]

const searchForm = reactive({
  name: '',
  minPrice: '',
  maxPrice: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const formatDate = (date) => {
  if (!date) return dayjs().format('YYYY-MM-DD')
  return dayjs(date).format('YYYY-MM-DD')
}

const fetchMedicineList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    if (activeCategory.value !== 'all') {
      params.categoryId = activeCategory.value
    }

    const res = await getMedicineList(params)
    if (res.code === 200) {
      let data = res.data.records || []
      
      // 简单排序（实际应该由后端处理）
      if (sortBy.value === 'price') {
        data.sort((a, b) => (a.salePrice || 0) - (b.salePrice || 0))
      } else if (sortBy.value === 'collection') {
        data.sort((a, b) => (b.collectionCount || 0) - (a.collectionCount || 0))
      }
      
      medicineList.value = data
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取药品列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleCategoryChange = (category) => {
  activeCategory.value = category
  pagination.page = 1
  fetchMedicineList()
}

const handleSort = (type) => {
  sortBy.value = sortBy.value === type ? '' : type
  fetchMedicineList()
}

const handleSearch = () => {
  pagination.page = 1
  fetchMedicineList()
}

const handleReset = () => {
  searchForm.name = ''
  searchForm.minPrice = ''
  searchForm.maxPrice = ''
  activeCategory.value = 'all'
  sortBy.value = ''
  handleSearch()
}

const handleViewDetail = (id) => {
  router.push(`/medicine/${id}`)
}

const handleSizeChange = () => {
  fetchMedicineList()
}

const handlePageChange = () => {
  fetchMedicineList()
}

onMounted(() => {
  fetchMedicineList()
})
</script>

<style scoped>
.medicine-list-container {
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

.category-filter {
  margin-bottom: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.category-btn {
  margin: 0;
}

.search-section {
  background: white;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.search-form {
  margin: 0;
}

.sort-section {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.sort-label {
  color: #666;
  font-size: 14px;
}

.medicine-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.medicine-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.medicine-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.medicine-image {
  width: 100%;
  height: 200px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.medicine-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #909399;
  font-size: 40px;
}

.medicine-info {
  padding: 15px;
}

.medicine-name {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 16px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.medicine-generic {
  margin: 0 0 5px 0;
  color: #999;
  font-size: 12px;
}

.medicine-spec {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 14px;
}

.medicine-footer {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.medicine-price {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
}

.medicine-meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
  font-size: 12px;
  color: #999;
}

.medicine-date,
.medicine-collection {
  font-size: 12px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .medicine-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 15px;
  }

  .category-filter {
    gap: 8px;
  }

  .category-btn {
    font-size: 12px;
    padding: 8px 12px;
  }
}
</style>
