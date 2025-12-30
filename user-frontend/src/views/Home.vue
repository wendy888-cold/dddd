<template>
  <div class="home-container">
    <!-- 视觉横幅区域 -->
    <div class="hero-banner">
      <div class="banner-content">
        <div class="banner-left">
          <div class="banner-text">
            <h2>智慧医药平台</h2>
            <p>为您提供安全、便捷的药品信息服务</p>
            <div class="banner-buttons">
              <el-button type="primary" size="large" @click="$router.push('/medicine')">
                浏览药品
              </el-button>
              <el-button size="large" @click="$router.push('/trace')">
                药品溯源
              </el-button>
            </div>
          </div>
        </div>
        <div class="banner-right">
          <div class="hexagon-grid">
            <div class="hexagon" v-for="i in 16" :key="i">
              <el-icon :size="24">
                <component :is="getIcon(i)" />
              </el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 功能卡片区域 -->
    <div class="features-section">
      <div class="section-title">
        <span>快速导航</span>
      </div>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" v-for="feature in features" :key="feature.path">
          <div class="feature-card" @click="$router.push(feature.path)">
            <div class="feature-icon" :style="{ background: feature.color }">
              <el-icon :size="32"><component :is="feature.icon" /></el-icon>
            </div>
            <div class="feature-info">
              <h3>{{ feature.title }}</h3>
              <p>{{ feature.desc }}</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 推荐药品区域 -->
    <div class="recommended-section">
      <div class="section-header">
        <span class="section-title-text">药品信息推荐</span>
        <el-button type="text" @click="$router.push('/medicine')">
          查看更多>>
        </el-button>
      </div>
      <el-row :gutter="20" v-loading="loading">
        <el-col :xs="12" :sm="8" :md="6" v-for="medicine in recommendedMedicines" :key="medicine.id">
          <div class="medicine-card" @click="handleViewDetail(medicine.id)">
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
              <h4>{{ medicine.name }}</h4>
              <p class="medicine-spec">规格: {{ medicine.specification || '-' }}</p>
              <div class="medicine-footer">
                <span class="medicine-price">¥{{ medicine.salePrice?.toFixed(2) || '0.00' }}</span>
                <span class="medicine-date">{{ formatDate(medicine.createTime) }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMedicineList } from '@/api/medicine'
import dayjs from 'dayjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const recommendedMedicines = ref([])

const features = [
  {
    title: '系统首页',
    desc: '返回首页',
    icon: ElementPlusIconsVue.House,
    path: '/home',
    color: '#409eff'
  },
  {
    title: '药品信息',
    desc: '浏览和搜索药品',
    icon: ElementPlusIconsVue.Medicine,
    path: '/medicine',
    color: '#67c23a'
  },
  {
    title: '我的处方',
    desc: '查看处方记录',
    icon: ElementPlusIconsVue.Document,
    path: '/prescription',
    color: '#e6a23c'
  },
  {
    title: '我的订单',
    desc: '查看订单信息',
    icon: ElementPlusIconsVue.ShoppingBag,
    path: '/order',
    color: '#f56c6c'
  },
  {
    title: '药品溯源',
    desc: '查询药品来源',
    icon: ElementPlusIconsVue.Search,
    path: '/trace',
    color: '#909399'
  },
  {
    title: '个人信息',
    desc: '管理个人资料',
    icon: ElementPlusIconsVue.User,
    path: '/profile',
    color: '#409eff'
  }
]

const iconMap = {
  TrendCharts: ElementPlusIconsVue.TrendCharts,
  Medicine: ElementPlusIconsVue.Medicine,
  Handshake: ElementPlusIconsVue.Handshake,
  User: ElementPlusIconsVue.User,
  Microphone: ElementPlusIconsVue.Microphone,
  Tooth: ElementPlusIconsVue.Tooth,
  Drip: ElementPlusIconsVue.Drip,
  OfficeBuilding: ElementPlusIconsVue.OfficeBuilding,
  Female: ElementPlusIconsVue.Female,
  Money: ElementPlusIconsVue.Money,
  FirstAidKit: ElementPlusIconsVue.FirstAidKit,
  Box: ElementPlusIconsVue.Box,
  Document: ElementPlusIconsVue.Document,
  DataAnalysis: ElementPlusIconsVue.DataAnalysis,
  Microscope: ElementPlusIconsVue.Microscope,
  Operation: ElementPlusIconsVue.Operation
}

const getIcon = (index) => {
  const iconNames = [
    'TrendCharts', 'Medicine', 'Handshake', 'User', 'Microphone',
    'Tooth', 'Drip', 'OfficeBuilding', 'Female', 'Money',
    'FirstAidKit', 'Box', 'Document', 'DataAnalysis', 'Microscope', 'Operation'
  ]
  const iconName = iconNames[(index - 1) % iconNames.length] || 'Medicine'
  return iconMap[iconName] || ElementPlusIconsVue.Medicine
}

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD')
}

const fetchRecommendedMedicines = async () => {
  loading.value = true
  try {
    const res = await getMedicineList({ page: 1, size: 4 })
    if (res.code === 200) {
      recommendedMedicines.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取推荐药品失败:', error)
  } finally {
    loading.value = false
  }
}

const handleViewDetail = (id) => {
  router.push(`/medicine/${id}`)
}

onMounted(() => {
  fetchRecommendedMedicines()
})
</script>

<style scoped>
.home-container {
  width: 100%;
}

.hero-banner {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  padding: 60px 0;
  margin-bottom: 30px;
  border-radius: 8px;
  position: relative;
  overflow: hidden;
}

.hero-banner::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40px;
  background: url("data:image/svg+xml,%3Csvg width='100' height='40' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M0,40 Q50,20 100,40 L100,40 L0,40 Z' fill='white'/%3E%3C/svg%3E") repeat-x;
  background-size: 100px 40px;
}

.banner-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  position: relative;
  z-index: 1;
}

.banner-left {
  flex: 1;
}

.banner-text h2 {
  font-size: 36px;
  color: #1976d2;
  margin-bottom: 15px;
  font-weight: 600;
}

.banner-text p {
  font-size: 18px;
  color: #424242;
  margin-bottom: 30px;
}

.banner-buttons {
  display: flex;
  gap: 15px;
}

.banner-right {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

.hexagon-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  max-width: 400px;
}

.hexagon {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1976d2;
  transition: all 0.3s;
  cursor: pointer;
}

.hexagon:hover {
  background: white;
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.features-section,
.recommended-section {
  margin-bottom: 40px;
}

.section-title {
  background: #409eff;
  color: white;
  padding: 15px 20px;
  border-radius: 4px 4px 0 0;
  font-size: 18px;
  font-weight: 500;
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #409eff;
  color: white;
  padding: 15px 20px;
  border-radius: 4px 4px 0 0;
  margin-bottom: 20px;
}

.section-title-text {
  font-size: 18px;
  font-weight: 500;
}

.feature-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.feature-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  color: white;
}

.feature-info h3 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
}

.feature-info p {
  margin: 0;
  color: #999;
  font-size: 14px;
}

.medicine-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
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
  font-size: 30px;
}

.medicine-info {
  padding: 15px;
}

.medicine-info h4 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.medicine-spec {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 14px;
}

.medicine-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.medicine-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.medicine-date {
  color: #999;
  font-size: 12px;
}

@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
  }

  .banner-text h2 {
    font-size: 28px;
  }

  .hexagon-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 8px;
    max-width: 300px;
  }

  .hexagon {
    width: 50px;
    height: 50px;
  }
}
</style>
