<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.medicineCount || 0 }}</div>
            <div class="stat-label">药品总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalStockQuantity || 0 }}</div>
            <div class="stat-label">库存总量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.nearExpiryCount || 0 }}</div>
            <div class="stat-label">临期药品</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.pendingPurchaseCount || 0 }}</div>
            <div class="stat-label">待审核采购单</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 销售统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="12">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #67C23A">¥{{ formatAmount(statistics.todaySales) }}</div>
            <div class="stat-label">今日销售额</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #E6A23C">¥{{ formatAmount(statistics.monthSales) }}</div>
            <div class="stat-label">本月销售额</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>销售趋势（近7天）</span>
              <el-radio-group v-model="saleChartType" size="small" @change="loadSaleDailyData">
                <el-radio-button value="amount">金额</el-radio-button>
                <el-radio-button value="count">数量</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="saleDailyChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>销售趋势（近6个月）</span>
            </div>
          </template>
          <div ref="saleMonthlyChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>药品销售排行（Top 10）</span>
            </div>
          </template>
          <div ref="topMedicineChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>库存统计（Top 10）</span>
            </div>
          </template>
          <div ref="stockChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { 
  getDashboardStatistics, 
  getSaleDailyStatistics, 
  getSaleMonthlyStatistics,
  getTopMedicineStatistics,
  getStockStatistics 
} from '@/api/statistics'
import { ElMessage } from 'element-plus'

const statistics = reactive({
  medicineCount: 0,
  totalStockQuantity: 0,
  nearExpiryCount: 0,
  pendingPurchaseCount: 0,
  todaySales: 0,
  monthSales: 0
})

const saleChartType = ref('amount')

// 图表引用
const saleDailyChartRef = ref(null)
const saleMonthlyChartRef = ref(null)
const topMedicineChartRef = ref(null)
const stockChartRef = ref(null)

// 图表实例
let saleDailyChart = null
let saleMonthlyChart = null
let topMedicineChart = null
let stockChart = null

// 格式化金额
const formatAmount = (amount) => {
  if (!amount) return '0.00'
  return parseFloat(amount).toFixed(2)
}

// 加载仪表盘统计数据
const loadDashboardData = async () => {
  try {
    const res = await getDashboardStatistics()
    console.log('仪表盘统计数据:', res.data)
    Object.assign(statistics, res.data || {})
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败: ' + (error.message || '未知错误'))
  }
}

// 加载销售日报数据
const loadSaleDailyData = async () => {
  // 确保图表容器已初始化
  if (!saleDailyChartRef.value) {
    console.warn('销售日报图表容器未找到')
    return
  }
  
  // 初始化图表（如果还未初始化）
  if (!saleDailyChart) {
    saleDailyChart = echarts.init(saleDailyChartRef.value)
  }
  
  try {
    const res = await getSaleDailyStatistics({})
    const data = res.data || {}
    
    if (saleDailyChart) {
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          }
        },
        legend: {
          data: saleChartType.value === 'amount' ? ['销售额'] : ['订单数']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: (data.dates && data.dates.length > 0) ? data.dates : ['暂无数据']
        },
        yAxis: {
          type: 'value',
          name: saleChartType.value === 'amount' ? '金额(元)' : '数量(单)'
        },
        series: [
          {
            name: saleChartType.value === 'amount' ? '销售额' : '订单数',
            type: 'line',
            smooth: true,
            data: saleChartType.value === 'amount' 
              ? ((data.amounts && data.amounts.length > 0) ? data.amounts.map(a => parseFloat(a)) : [0])
              : ((data.counts && data.counts.length > 0) ? data.counts : [0]),
            itemStyle: {
              color: '#409EFF'
            },
            areaStyle: {
              color: {
                type: 'linear',
                x: 0,
                y: 0,
                x2: 0,
                y2: 1,
                colorStops: [
                  { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
                  { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
                ]
              }
            }
          }
        ]
      }
      saleDailyChart.setOption(option)
      console.log('销售日报图表已更新', data)
    }
  } catch (error) {
    console.error('加载销售日报数据失败:', error)
    // 即使失败也显示空图表
    if (saleDailyChart) {
      saleDailyChart.setOption({
        title: {
          text: '暂无数据',
          left: 'center',
          top: 'middle',
          textStyle: { color: '#999', fontSize: 14 }
        },
        xAxis: { type: 'category', data: [] },
        yAxis: { type: 'value' },
        series: []
      })
    }
    ElMessage.error('加载销售日报数据失败: ' + (error.message || '未知错误'))
  }
}

// 加载销售月报数据
const loadSaleMonthlyData = async () => {
  if (!saleMonthlyChartRef.value) {
    console.warn('销售月报图表容器未找到')
    return
  }
  
  if (!saleMonthlyChart) {
    saleMonthlyChart = echarts.init(saleMonthlyChartRef.value)
  }
  
  try {
    const res = await getSaleMonthlyStatistics({})
    const data = res.data || {}
    
    if (saleMonthlyChart) {
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        legend: {
          data: ['销售额', '订单数']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: (data.months && data.months.length > 0) ? data.months : ['暂无数据']
        },
        yAxis: [
          {
            type: 'value',
            name: '销售额(元)',
            position: 'left'
          },
          {
            type: 'value',
            name: '订单数',
            position: 'right'
          }
        ],
        series: [
          {
            name: '销售额',
            type: 'bar',
            data: (data.amounts && data.amounts.length > 0) ? data.amounts.map(a => parseFloat(a)) : [0],
            itemStyle: {
              color: '#67C23A'
            }
          },
          {
            name: '订单数',
            type: 'line',
            yAxisIndex: 1,
            data: (data.counts && data.counts.length > 0) ? data.counts : [0],
            itemStyle: {
              color: '#E6A23C'
            }
          }
        ]
      }
      saleMonthlyChart.setOption(option)
      console.log('销售月报图表已更新', data)
    }
  } catch (error) {
    console.error('加载销售月报数据失败:', error)
    if (saleMonthlyChart) {
      saleMonthlyChart.setOption({
        title: {
          text: '暂无数据',
          left: 'center',
          top: 'middle',
          textStyle: { color: '#999', fontSize: 14 }
        },
        xAxis: { type: 'category', data: [] },
        yAxis: [{ type: 'value' }, { type: 'value' }],
        series: []
      })
    }
    ElMessage.error('加载销售月报数据失败: ' + (error.message || '未知错误'))
  }
}

// 加载药品销售排行数据
const loadTopMedicineData = async () => {
  if (!topMedicineChartRef.value) {
    console.warn('药品销售排行图表容器未找到')
    return
  }
  
  if (!topMedicineChart) {
    topMedicineChart = echarts.init(topMedicineChartRef.value)
  }
  
  try {
    const res = await getTopMedicineStatistics(10)
    const data = res.data?.topMedicines || []
    
    if (topMedicineChart) {
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          name: '销售额(元)'
        },
        yAxis: {
          type: 'category',
          data: data.length > 0 
            ? data.map(item => item.medicineName || '未知药品')
            : ['暂无数据'],
          inverse: true
        },
        series: [
          {
            name: '销售额',
            type: 'bar',
            data: data.length > 0
              ? data.map(item => parseFloat(item.amount || 0))
              : [0],
            itemStyle: {
              color: '#409EFF'
            },
            label: {
              show: true,
              position: 'right',
              formatter: (params) => '¥' + params.value.toFixed(2)
            }
          }
        ]
      }
      topMedicineChart.setOption(option)
      console.log('药品销售排行图表已更新', data)
    }
  } catch (error) {
    console.error('加载药品销售排行数据失败:', error)
    if (topMedicineChart) {
      topMedicineChart.setOption({
        title: {
          text: '暂无数据',
          left: 'center',
          top: 'middle',
          textStyle: { color: '#999', fontSize: 14 }
        },
        xAxis: { type: 'value' },
        yAxis: { type: 'category', data: [] },
        series: []
      })
    }
    ElMessage.error('加载药品销售排行数据失败: ' + (error.message || '未知错误'))
  }
}

// 加载库存统计数据
const loadStockData = async () => {
  if (!stockChartRef.value) {
    console.warn('库存统计图表容器未找到')
    return
  }
  
  if (!stockChart) {
    stockChart = echarts.init(stockChartRef.value)
  }
  
  try {
    const res = await getStockStatistics()
    const data = res.data?.topStocks || []
    
    if (stockChart) {
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          name: '库存数量'
        },
        yAxis: {
          type: 'category',
          data: data.length > 0
            ? data.map(item => item.medicineName || '未知药品')
            : ['暂无数据'],
          inverse: true
        },
        series: [
          {
            name: '库存数量',
            type: 'bar',
            data: data.length > 0
              ? data.map(item => item.quantity || 0)
              : [0],
            itemStyle: {
              color: '#67C23A'
            },
            label: {
              show: true,
              position: 'right'
            }
          }
        ]
      }
      stockChart.setOption(option)
      console.log('库存统计图表已更新', data)
    }
  } catch (error) {
    console.error('加载库存统计数据失败:', error)
    if (stockChart) {
      stockChart.setOption({
        title: {
          text: '暂无数据',
          left: 'center',
          top: 'middle',
          textStyle: { color: '#999', fontSize: 14 }
        },
        xAxis: { type: 'value' },
        yAxis: { type: 'category', data: [] },
        series: []
      })
    }
    ElMessage.error('加载库存统计数据失败: ' + (error.message || '未知错误'))
  }
}

// 窗口大小变化时重新调整图表
const handleResize = () => {
  saleDailyChart?.resize()
  saleMonthlyChart?.resize()
  topMedicineChart?.resize()
  stockChart?.resize()
}

onMounted(async () => {
  console.log('Dashboard 组件已挂载')
  
  // 等待DOM渲染完成
  await nextTick()
  console.log('图表容器引用:', {
    saleDaily: saleDailyChartRef.value,
    saleMonthly: saleMonthlyChartRef.value,
    topMedicine: topMedicineChartRef.value,
    stock: stockChartRef.value
  })
  
  // 加载数据
  await loadDashboardData()
  await loadSaleDailyData()
  await loadSaleMonthlyData()
  await loadTopMedicineData()
  await loadStockData()
  
  window.addEventListener('resize', handleResize)
})

// 组件卸载时清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  saleDailyChart?.dispose()
  saleMonthlyChart?.dispose()
  topMedicineChart?.dispose()
  stockChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.stat-item {
  padding: 20px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
