<template>
  <div class="sale-order-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>销售单</span>
          <el-button type="primary" @click="handleAdd">新增销售单</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="销售单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入销售单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待出库" value="PENDING" />
            <el-option label="已出库" value="OUTBOUND" />
            <el-option label="已退货" value="RETURNED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="orderNo" label="销售单号" width="150" />
        <el-table-column prop="customerName" label="客户" />
        <el-table-column prop="prescriptionNo" label="处方编号" width="150" />
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实付金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.actualAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button v-if="scope.row.status === 'PENDING'" type="success" size="small" @click="handleOutbound(scope.row)">出库</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="1000px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="客户" prop="customerId">
              <el-select
                v-model="formData.customerId"
                filterable
                remote
                :remote-method="searchCustomers"
                placeholder="请选择或搜索客户"
                style="width: 100%"
                :loading="customerLoading"
                @change="handleCustomerChange"
              >
                <el-option
                  v-for="item in customerOptions"
                  :key="item.id"
                  :label="`${item.customerName} (${item.customerType === 'PATIENT' ? '患者' : '合作机构'})`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="处方" prop="prescriptionId">
              <el-select
                v-model="formData.prescriptionId"
                filterable
                remote
                :remote-method="searchPrescriptions"
                placeholder="请选择或搜索处方（可选）"
                style="width: 100%"
                :loading="prescriptionLoading"
                clearable
                @change="handlePrescriptionChange"
              >
                <el-option
                  v-for="item in prescriptionOptions"
                  :key="item.id"
                  :label="`${item.prescriptionNo} - ${item.customerName}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select
                v-model="formData.warehouseId"
                placeholder="请选择仓库"
                style="width: 100%"
                @change="handleWarehouseChange"
              >
                <el-option
                  v-for="item in warehouseOptions"
                  :key="item.id"
                  :label="item.warehouseName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格类型" prop="priceType">
              <el-radio-group v-model="formData.priceType">
                <el-radio value="RETAIL">零售价</el-radio>
                <el-radio value="MEMBER">会员价</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider>销售明细</el-divider>
        <el-table :data="formData.items" border style="width: 100%; margin-bottom: 10px">
          <el-table-column label="药品" width="200">
            <template #default="scope">
              <el-select
                v-model="scope.row.medicineId"
                filterable
                remote
                :remote-method="(query) => searchMedicines(query, scope.$index)"
                placeholder="请选择药品"
                style="width: 100%"
                :loading="medicineLoading"
                @change="handleMedicineChange(scope.$index)"
              >
                <el-option
                  v-for="item in medicineOptions"
                  :key="item.id"
                  :label="`${item.medicineName} (${item.specification || ''})`"
                  :value="item.id"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="库存批次" width="180">
            <template #default="scope">
              <el-select
                v-model="scope.row.stockId"
                placeholder="请选择批次"
                style="width: 100%"
                :disabled="!scope.row.medicineId || !formData.warehouseId"
                @change="handleStockChange(scope.$index)"
              >
                <el-option
                  v-for="stock in scope.row.stockOptions"
                  :key="stock.id"
                  :label="`${stock.batchNumber || '无批次'} (可用:${stock.availableQuantity})`"
                  :value="stock.id"
                  :disabled="stock.availableQuantity <= 0 || stock.isExpired === 1"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="100">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.quantity"
                :min="1"
                :max="scope.row.maxQuantity || 9999"
                style="width: 100%"
                @change="calculateItemTotal(scope.$index)"
              />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="100">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.unitPrice"
                :precision="2"
                :min="0"
                :step="0.01"
                style="width: 100%"
                @change="calculateItemTotal(scope.$index)"
              />
            </template>
          </el-table-column>
          <el-table-column label="总价" width="100">
            <template #default="scope">
              ¥{{ (scope.row.totalPrice || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="备注" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.remark" placeholder="备注" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="scope">
              <el-button type="danger" size="small" @click="removeItem(scope.$index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button type="primary" @click="addItem" style="margin-bottom: 20px">添加药品</el-button>
        
        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="8">
            <el-form-item label="总金额">
              <span style="font-size: 18px; font-weight: bold; color: #409EFF">
                ¥{{ formData.totalAmount.toFixed(2) }}
              </span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="折扣金额">
              <el-input-number
                v-model="formData.discountAmount"
                :precision="2"
                :min="0"
                :max="formData.totalAmount"
                :step="0.01"
                style="width: 100%"
                @change="calculateActualAmount"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="实付金额">
              <span style="font-size: 18px; font-weight: bold; color: #67C23A">
                ¥{{ formData.actualAmount.toFixed(2) }}
              </span>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getSaleOrderList, getSaleOrderById, saveSaleOrder, outboundSaleOrder } from '@/api/sale'
import { getCustomerList, getCustomerById } from '@/api/customer'
import { getPrescriptionList, getPrescriptionById } from '@/api/prescription'
import { getMedicineList, getMedicineById } from '@/api/medicine'
import { getStockList } from '@/api/stock'
import { getWarehouseList } from '@/api/warehouse'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const searchForm = reactive({
  orderNo: '',
  status: ''
})

const tableData = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增销售单')
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: null,
  orderNo: '',
  customerId: null,
  prescriptionId: null,
  warehouseId: null,
  priceType: 'RETAIL',
  totalAmount: 0,
  discountAmount: 0,
  actualAmount: 0,
  remark: '',
  items: []
})

// 表单验证规则
const formRules = {
  customerId: [
    { required: true, message: '请选择客户', trigger: 'change' }
  ],
  warehouseId: [
    { required: true, message: '请选择仓库', trigger: 'change' }
  ]
}

// 选项数据
const customerOptions = ref([])
const customerLoading = ref(false)
const prescriptionOptions = ref([])
const prescriptionLoading = ref(false)
const medicineOptions = ref([])
const medicineLoading = ref(false)
const warehouseOptions = ref([])
const selectedCustomer = ref(null)

const getStatusText = (status) => {
  const map = {
    'PENDING': '待出库',
    'OUTBOUND': '已出库',
    'RETURNED': '已退货',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'OUTBOUND': 'success',
    'RETURNED': 'info',
    'CANCELLED': 'danger'
  }
  return map[status] || ''
}

// 搜索客户
const searchCustomers = async (query) => {
  if (!query) {
    customerOptions.value = []
    return
  }
  customerLoading.value = true
  try {
    const res = await getCustomerList({
      page: 1,
      size: 20,
      customerName: query
    })
    customerOptions.value = res.data.records || []
  } catch (error) {
    ElMessage.error('搜索客户失败')
  } finally {
    customerLoading.value = false
  }
}

// 客户选择变化
const handleCustomerChange = async (customerId) => {
  if (!customerId) {
    selectedCustomer.value = null
    formData.priceType = 'RETAIL'
    return
  }
  
  try {
    const res = await getCustomerById(customerId)
    selectedCustomer.value = res.data
    
    // 根据客户是否会员自动设置价格类型
    if (selectedCustomer.value.isMember === 1) {
      formData.priceType = 'MEMBER'
    } else {
      formData.priceType = 'RETAIL'
    }
    
    // 更新已选择药品的价格
    formData.items.forEach((item, index) => {
      if (item.medicineId) {
        updateItemPrice(index)
      }
    })
  } catch (error) {
    ElMessage.error('获取客户信息失败')
  }
}

// 搜索处方
const searchPrescriptions = async (query) => {
  if (!query) {
    prescriptionOptions.value = []
    return
  }
  prescriptionLoading.value = true
  try {
    const res = await getPrescriptionList({
      page: 1,
      size: 20,
      prescriptionNo: query,
      status: 'APPROVED' // 只显示已审核的处方
    })
    prescriptionOptions.value = res.data.records || []
  } catch (error) {
    ElMessage.error('搜索处方失败')
  } finally {
    prescriptionLoading.value = false
  }
}

// 处方选择变化
const handlePrescriptionChange = async (prescriptionId) => {
  if (!prescriptionId) {
    return
  }
  
  try {
    const res = await getPrescriptionById(prescriptionId)
    const prescription = res.data
    
    // 如果处方有明细，可以自动填充到销售明细中
    if (prescription.items && prescription.items.length > 0) {
      ElMessageBox.confirm('是否根据处方明细自动填充销售明细？', '提示', {
        confirmButtonText: '是',
        cancelButtonText: '否',
        type: 'info'
      }).then(() => {
        formData.items = []
        prescription.items.forEach(item => {
          formData.items.push({
            medicineId: item.medicineId,
            quantity: item.quantity,
            unitPrice: 0,
            totalPrice: 0,
            stockId: null,
            stockOptions: [],
            maxQuantity: 0,
            remark: item.remark || ''
          })
        })
        
        // 加载每个药品的信息和库存
        formData.items.forEach((item, index) => {
          loadMedicineInfo(index)
        })
      })
    }
  } catch (error) {
    ElMessage.error('获取处方信息失败')
  }
}

// 仓库选择变化
const handleWarehouseChange = () => {
  // 重新加载所有明细项的库存选项
  formData.items.forEach((item, index) => {
    if (item.medicineId) {
      loadStockOptions(index)
    }
  })
}

// 搜索药品
const searchMedicines = async (query, index) => {
  if (!query) {
    medicineOptions.value = []
    return
  }
  medicineLoading.value = true
  try {
    const res = await getMedicineList({
      page: 1,
      size: 20,
      medicineName: query
    })
    medicineOptions.value = res.data.records || []
  } catch (error) {
    ElMessage.error('搜索药品失败')
  } finally {
    medicineLoading.value = false
  }
}

// 药品选择变化
const handleMedicineChange = async (index) => {
  const item = formData.items[index]
  if (!item.medicineId) {
    return
  }
  
  await loadMedicineInfo(index)
  await loadStockOptions(index)
}

// 加载药品信息
const loadMedicineInfo = async (index) => {
  const item = formData.items[index]
  try {
    const res = await getMedicineById(item.medicineId)
    const medicine = res.data
    
    // 更新价格
    updateItemPrice(index, medicine)
  } catch (error) {
    ElMessage.error('获取药品信息失败')
  }
}

// 更新明细项价格
const updateItemPrice = (index, medicine = null) => {
  const item = formData.items[index]
  if (!item.medicineId) return
  
  if (!medicine) {
    // 从medicineOptions中查找
    medicine = medicineOptions.value.find(m => m.id === item.medicineId)
  }
  
  if (medicine) {
    if (formData.priceType === 'MEMBER' && selectedCustomer.value && selectedCustomer.value.isMember === 1) {
      // 会员价：使用售价 * 会员折扣
      const discount = selectedCustomer.value.memberDiscount || 1.0
      item.unitPrice = parseFloat((medicine.salePrice * discount).toFixed(2))
    } else {
      // 零售价
      item.unitPrice = parseFloat(medicine.salePrice || 0)
    }
    calculateItemTotal(index)
  }
}

// 加载库存选项
const loadStockOptions = async (index) => {
  const item = formData.items[index]
  if (!item.medicineId || !formData.warehouseId) {
    item.stockOptions = []
    return
  }
  
  try {
    const res = await getStockList({
      page: 1,
      size: 100,
      warehouseId: formData.warehouseId,
      medicineId: item.medicineId
    })
    
    // 过滤掉过期和不可用的库存
    item.stockOptions = (res.data.records || []).filter(stock => 
      stock.isExpired === 0 && stock.availableQuantity > 0
    )
    
    // 计算最大可用数量
    const totalAvailable = item.stockOptions.reduce((sum, stock) => sum + stock.availableQuantity, 0)
    item.maxQuantity = totalAvailable
  } catch (error) {
    ElMessage.error('加载库存失败')
    item.stockOptions = []
  }
}

// 库存批次选择变化
const handleStockChange = (index) => {
  const item = formData.items[index]
  if (item.stockId) {
    const stock = item.stockOptions.find(s => s.id === item.stockId)
    if (stock) {
      item.maxQuantity = stock.availableQuantity
      if (item.quantity > item.maxQuantity) {
        item.quantity = item.maxQuantity
      }
    }
  } else {
    // 如果没有选择批次，使用所有可用库存的总和
    const totalAvailable = item.stockOptions.reduce((sum, stock) => sum + stock.availableQuantity, 0)
    item.maxQuantity = totalAvailable
  }
  calculateItemTotal(index)
}

// 计算明细项总价
const calculateItemTotal = (index) => {
  const item = formData.items[index]
  item.totalPrice = parseFloat(((item.unitPrice || 0) * (item.quantity || 0)).toFixed(2))
  calculateTotalAmount()
}

// 计算总金额
const calculateTotalAmount = () => {
  formData.totalAmount = formData.items.reduce((sum, item) => sum + (item.totalPrice || 0), 0)
  calculateActualAmount()
}

// 计算实付金额
const calculateActualAmount = () => {
  formData.actualAmount = parseFloat((formData.totalAmount - formData.discountAmount).toFixed(2))
  if (formData.actualAmount < 0) {
    formData.actualAmount = 0
  }
}

// 添加明细项
const addItem = () => {
  formData.items.push({
    medicineId: null,
    stockId: null,
    quantity: 1,
    unitPrice: 0,
    totalPrice: 0,
    stockOptions: [],
    maxQuantity: 0,
    remark: ''
  })
}

// 删除明细项
const removeItem = (index) => {
  formData.items.splice(index, 1)
  calculateTotalAmount()
}

const loadData = async () => {
  try {
    const res = await getSaleOrderList({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

// 加载仓库列表
const loadWarehouses = async () => {
  try {
    const res = await getWarehouseList({})
    warehouseOptions.value = res.data.records || []
  } catch (error) {
    // 如果API不存在，使用默认值
    warehouseOptions.value = [{ id: 1, warehouseName: '主仓库' }]
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.orderNo = ''
  searchForm.status = ''
  handleSearch()
}

// 重置表单数据
const resetFormData = () => {
  formData.id = null
  formData.orderNo = ''
  formData.customerId = null
  formData.prescriptionId = null
  formData.warehouseId = null
  formData.priceType = 'RETAIL'
  formData.totalAmount = 0
  formData.discountAmount = 0
  formData.actualAmount = 0
  formData.remark = ''
  formData.items = []
  customerOptions.value = []
  prescriptionOptions.value = []
  medicineOptions.value = []
  selectedCustomer.value = null
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增销售单'
  resetFormData()
  addItem() // 默认添加一行
  dialogVisible.value = true
}

const handleView = async (row) => {
  // 查看功能可以复用编辑逻辑，但设置为只读
  ElMessage.info('查看功能开发中')
}

const handleOutbound = async (row) => {
  ElMessageBox.confirm('确定要出库该销售单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await outboundSaleOrder(row.id, userStore.userInfo.id)
      ElMessage.success('出库成功')
      loadData()
    } catch (error) {
      ElMessage.error('出库失败')
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    // 验证明细项
    if (!formData.items || formData.items.length === 0) {
      ElMessage.warning('请至少添加一个销售明细')
      return
    }
    
    for (let i = 0; i < formData.items.length; i++) {
      const item = formData.items[i]
      if (!item.medicineId) {
        ElMessage.warning(`第${i + 1}行请选择药品`)
        return
      }
      if (!item.quantity || item.quantity < 1) {
        ElMessage.warning(`第${i + 1}行请输入正确的数量`)
        return
      }
      if (item.quantity > item.maxQuantity) {
        ElMessage.warning(`第${i + 1}行数量超过可用库存`)
        return
      }
      if (!item.unitPrice || item.unitPrice <= 0) {
        ElMessage.warning(`第${i + 1}行请输入正确的单价`)
        return
      }
    }
    
    const submitData = {
      ...formData,
      status: 'PENDING',
      creatorId: userStore.userInfo.id
    }
    
    await saveSaleOrder(submitData)
    ElMessage.success('新增成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error('新增失败')
    }
  }
}

const handleDialogClose = () => {
  resetFormData()
}

const handleSizeChange = () => {
  loadData()
}

const handlePageChange = () => {
  loadData()
}

onMounted(() => {
  loadData()
  loadWarehouses()
})
</script>

<style scoped>
.sale-order-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
