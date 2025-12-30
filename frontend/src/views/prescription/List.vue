<template>
  <div class="prescription-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>处方管理</span>
          <el-button type="primary" @click="handleAdd">新增处方</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="处方编号">
          <el-input v-model="searchForm.prescriptionNo" placeholder="请输入处方编号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" value="PENDING" />
            <el-option label="已审核" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已作废" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="prescriptionNo" label="处方编号" width="150" />
        <el-table-column prop="customerName" label="患者" />
        <el-table-column prop="doctorName" label="医生" width="120" />
        <el-table-column prop="diagnosis" label="诊断" />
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
            <el-button v-if="scope.row.status === 'PENDING'" type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="scope.row.status === 'PENDING'" type="success" size="small" @click="handleAudit(scope.row)">审核</el-button>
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
      width="900px"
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
            <el-form-item label="患者" prop="customerId">
              <el-select
                v-model="formData.customerId"
                filterable
                remote
                :remote-method="searchCustomers"
                placeholder="请选择或搜索患者"
                style="width: 100%"
                :loading="customerLoading"
              >
                <el-option
                  v-for="item in customerOptions"
                  :key="item.id"
                  :label="item.customerName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="医生姓名" prop="doctorName">
              <el-input v-model="formData.doctorName" placeholder="请输入医生姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="医院名称" prop="hospitalName">
              <el-input v-model="formData.hospitalName" placeholder="请输入医院名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="诊断" prop="diagnosis">
              <el-input v-model="formData.diagnosis" placeholder="请输入诊断" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider>处方明细</el-divider>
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
          <el-table-column label="数量" width="100">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.quantity"
                :min="1"
                style="width: 100%"
              />
            </template>
          </el-table-column>
          <el-table-column label="用法用量" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.usage" placeholder="用法用量" />
            </template>
          </el-table-column>
          <el-table-column label="频次" width="120">
            <template #default="scope">
              <el-input v-model="scope.row.frequency" placeholder="频次" />
            </template>
          </el-table-column>
          <el-table-column label="疗程" width="120">
            <template #default="scope">
              <el-input v-model="scope.row.duration" placeholder="疗程" />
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
import { ref, reactive, onMounted } from 'vue'
import { getPrescriptionList, getPrescriptionById, savePrescription, updatePrescription } from '@/api/prescription'
import { getCustomerList } from '@/api/customer'
import { getMedicineList } from '@/api/medicine'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const searchForm = reactive({
  prescriptionNo: '',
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
const dialogTitle = ref('新增处方')
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: null,
  prescriptionNo: '',
  customerId: null,
  doctorName: '',
  hospitalName: '',
  diagnosis: '',
  items: []
})

// 表单验证规则
const formRules = {
  customerId: [
    { required: true, message: '请选择患者', trigger: 'change' }
  ],
  doctorName: [
    { required: true, message: '请输入医生姓名', trigger: 'blur' }
  ]
}

// 客户和药品选项
const customerOptions = ref([])
const customerLoading = ref(false)
const medicineOptions = ref([])
const medicineLoading = ref(false)

const getStatusText = (status) => {
  const map = {
    'PENDING': '待审核',
    'APPROVED': '已审核',
    'REJECTED': '已拒绝',
    'CANCELLED': '已作废'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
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
      customerName: query,
      customerType: 'PATIENT'
    })
    customerOptions.value = res.data.records || []
  } catch (error) {
    ElMessage.error('搜索客户失败')
  } finally {
    customerLoading.value = false
  }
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
const handleMedicineChange = (index) => {
  // 可以在这里填充药品的其他信息
}

// 添加明细项
const addItem = () => {
  formData.items.push({
    medicineId: null,
    quantity: 1,
    usage: '',
    frequency: '',
    duration: '',
    remark: ''
  })
}

// 删除明细项
const removeItem = (index) => {
  formData.items.splice(index, 1)
}

const loadData = async () => {
  try {
    const res = await getPrescriptionList({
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

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.prescriptionNo = ''
  searchForm.status = ''
  handleSearch()
}

// 重置表单数据
const resetFormData = () => {
  formData.id = null
  formData.prescriptionNo = ''
  formData.customerId = null
  formData.doctorName = ''
  formData.hospitalName = ''
  formData.diagnosis = ''
  formData.items = []
  customerOptions.value = []
  medicineOptions.value = []
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增处方'
  resetFormData()
  addItem() // 默认添加一行
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑处方'
  resetFormData()
  
  try {
    const res = await getPrescriptionById(row.id)
    const prescription = res.data
    
    formData.id = prescription.id
    formData.prescriptionNo = prescription.prescriptionNo || ''
    formData.customerId = prescription.customerId || null
    formData.doctorName = prescription.doctorName || ''
    formData.hospitalName = prescription.hospitalName || ''
    formData.diagnosis = prescription.diagnosis || ''
    formData.items = prescription.items || []
    
    // 加载客户信息
    if (prescription.customerId) {
      const customerRes = await getCustomerList({
        page: 1,
        size: 1,
        customerName: prescription.customerName
      })
      if (customerRes.data.records.length > 0) {
        customerOptions.value = [customerRes.data.records[0]]
      }
    }
    
    if (formData.items.length === 0) {
      addItem()
    }
    
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取处方详情失败')
  }
}

const handleView = (row) => {
  handleEdit(row)
  // 可以设置为只读模式
}

const handleAudit = (row) => {
  ElMessage.info('审核功能开发中')
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    // 验证明细项
    if (!formData.items || formData.items.length === 0) {
      ElMessage.warning('请至少添加一个处方明细')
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
    }
    
    const submitData = {
      ...formData,
      creatorId: userStore.userInfo.id
    }
    
    if (isEdit.value) {
      await updatePrescription(submitData)
      ElMessage.success('更新成功')
    } else {
      await savePrescription(submitData)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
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
})
</script>

<style scoped>
.prescription-container {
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
