<template>
  <div class="customer-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>客户管理</span>
          <el-button type="primary" @click="handleAdd">新增客户</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="客户名称">
          <el-input v-model="searchForm.customerName" placeholder="请输入客户名称" clearable />
        </el-form-item>
        <el-form-item label="客户类型">
          <el-select v-model="searchForm.customerType" placeholder="请选择类型" clearable>
            <el-option label="患者" value="PATIENT" />
            <el-option label="合作机构" value="INSTITUTION" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="customerCode" label="客户编码" width="120" />
        <el-table-column prop="customerName" label="客户名称" />
        <el-table-column prop="customerType" label="客户类型" width="100">
          <template #default="scope">
            {{ scope.row.customerType === 'PATIENT' ? '患者' : '合作机构' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="isMember" label="是否会员" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isMember === 1 ? 'success' : 'info'">
              {{ scope.row.isMember === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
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
      width="700px"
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
            <el-form-item label="客户编码" prop="customerCode">
              <el-input v-model="formData.customerCode" placeholder="请输入客户编码" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户名称" prop="customerName">
              <el-input v-model="formData.customerName" placeholder="请输入客户名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="客户类型" prop="customerType">
              <el-select v-model="formData.customerType" placeholder="请选择客户类型" style="width: 100%">
                <el-option label="患者" value="PATIENT" />
                <el-option label="合作机构" value="INSTITUTION" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="身份证号" prop="idCard" v-if="formData.customerType === 'PATIENT'">
          <el-input v-model="formData.idCard" placeholder="请输入身份证号" maxlength="18" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入地址" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="是否会员" prop="isMember">
              <el-radio-group v-model="formData.isMember">
                <el-radio :value="1">是</el-radio>
                <el-radio :value="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="formData.isMember === 1">
            <el-form-item label="会员等级" prop="memberLevel">
              <el-select v-model="formData.memberLevel" placeholder="请选择会员等级" style="width: 100%">
                <el-option
                  v-for="item in memberLevelOptions"
                  :key="item.dictValue"
                  :label="item.dictName"
                  :value="item.dictValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="会员折扣" prop="memberDiscount" v-if="formData.isMember === 1">
          <el-input-number
            v-model="formData.memberDiscount"
            :precision="2"
            :min="0"
            :max="1"
            :step="0.01"
            style="width: 100%"
            placeholder="请输入会员折扣（0-1之间）"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted } from 'vue'
import { getCustomerList, getCustomerById, saveCustomer, updateCustomer, deleteCustomer } from '@/api/customer'
import { getDictByType } from '@/api/dict'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchForm = reactive({
  customerName: '',
  customerType: ''
})

const tableData = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增客户')
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: null,
  customerCode: '',
  customerName: '',
  customerType: 'PATIENT',
  idCard: '',
  phone: '',
  address: '',
  isMember: 0,
  memberLevel: '',
  memberDiscount: 1.0,
  status: 1
})

// 表单验证规则
const formRules = {
  customerCode: [
    { required: true, message: '请输入客户编码', trigger: 'blur' }
  ],
  customerName: [
    { required: true, message: '请输入客户名称', trigger: 'blur' }
  ],
  customerType: [
    { required: true, message: '请选择客户类型', trigger: 'change' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 字典选项
const memberLevelOptions = ref([])

// 加载字典数据
const loadDictData = async () => {
  try {
    const res = await getDictByType('MEMBER_LEVEL')
    memberLevelOptions.value = res.data || []
  } catch (error) {
    console.error('加载字典数据失败', error)
  }
}

const loadData = async () => {
  try {
    const res = await getCustomerList({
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
  searchForm.customerName = ''
  searchForm.customerType = ''
  handleSearch()
}

// 重置表单数据
const resetFormData = () => {
  formData.id = null
  formData.customerCode = ''
  formData.customerName = ''
  formData.customerType = 'PATIENT'
  formData.idCard = ''
  formData.phone = ''
  formData.address = ''
  formData.isMember = 0
  formData.memberLevel = ''
  formData.memberDiscount = 1.0
  formData.status = 1
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增客户'
  resetFormData()
  // 生成客户编码
  formData.customerCode = 'CUST' + Date.now()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑客户'
  resetFormData()
  
  try {
    const res = await getCustomerById(row.id)
    const customer = res.data
    
    formData.id = customer.id
    formData.customerCode = customer.customerCode || ''
    formData.customerName = customer.customerName || ''
    formData.customerType = customer.customerType || 'PATIENT'
    formData.idCard = customer.idCard || ''
    formData.phone = customer.phone || ''
    formData.address = customer.address || ''
    formData.isMember = customer.isMember !== undefined ? customer.isMember : 0
    formData.memberLevel = customer.memberLevel || ''
    formData.memberDiscount = customer.memberDiscount || 1.0
    formData.status = customer.status !== undefined ? customer.status : 1
    
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取客户详情失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该客户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCustomer(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    const submitData = { ...formData }
    
    if (isEdit.value) {
      await updateCustomer(submitData)
      ElMessage.success('更新成功')
    } else {
      await saveCustomer(submitData)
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
  loadDictData()
})
</script>

<style scoped>
.customer-container {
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

