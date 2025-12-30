<template>
  <div class="medicine-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>药品列表</span>
          <div>
            <el-button @click="handleDownloadTemplate">下载模板</el-button>
            <el-button @click="handleExport">导出Excel</el-button>
            <el-button type="success" @click="handleImport">Excel导入</el-button>
            <el-button type="primary" @click="handleAdd">新增药品</el-button>
          </div>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="药品名称">
          <el-input v-model="searchForm.medicineName" placeholder="请输入药品名称" clearable />
        </el-form-item>
        <el-form-item label="批准文号">
          <el-input v-model="searchForm.approvalNumber" placeholder="请输入批准文号" clearable />
        </el-form-item>
        <el-form-item label="生产厂家">
          <el-input v-model="searchForm.manufacturer" placeholder="请输入生产厂家" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%">
        <el-table-column label="图片" width="80" align="center">
          <template #default="scope">
            <el-image
              v-if="scope.row.image"
              :src="scope.row.image"
              style="width: 50px; height: 50px; cursor: pointer;"
              fit="cover"
              :preview-src-list="[scope.row.image]"
              :hide-on-click-modal="true"
            >
              <template #error>
                <div style="display: flex; align-items: center; justify-content: center; width: 100%; height: 100%; background: #f5f7fa; color: #909399; font-size: 12px;">
                  无图
                </div>
              </template>
            </el-image>
            <span v-else style="color: #909399; font-size: 12px;">无图</span>
          </template>
        </el-table-column>
        <el-table-column prop="medicineCode" label="药品编码" width="120" />
        <el-table-column prop="medicineName" label="药品名称" />
        <el-table-column prop="approvalNumber" label="批准文号" width="150" />
        <el-table-column prop="manufacturer" label="生产厂家" width="200" />
        <el-table-column prop="salePrice" label="售价" width="100">
          <template #default="scope">
            ¥{{ scope.row.salePrice }}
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
      width="800px"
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
            <el-form-item label="药品编码" prop="medicineCode">
              <el-input v-model="formData.medicineCode" placeholder="请输入药品编码" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药品名称" prop="medicineName">
              <el-input v-model="formData.medicineName" placeholder="请输入药品名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="批准文号" prop="approvalNumber">
              <el-input v-model="formData.approvalNumber" placeholder="请输入批准文号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="specification">
              <el-input v-model="formData.specification" placeholder="请输入规格" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="剂型" prop="dosageForm">
              <el-input v-model="formData.dosageForm" placeholder="请输入剂型，如：片剂、胶囊、注射液等" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产厂家" prop="manufacturer">
              <el-input v-model="formData.manufacturer" placeholder="请输入生产厂家" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="售价" prop="salePrice">
              <el-input-number
                v-model="formData.salePrice"
                :precision="2"
                :min="0"
                :step="0.01"
                style="width: 100%"
                placeholder="请输入售价"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-select v-model="formData.unit" placeholder="请选择单位" style="width: 100%">
                <el-option
                  v-for="item in unitOptions"
                  :key="item.dictValue"
                  :label="item.dictName"
                  :value="item.dictValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存单位" prop="stockUnit">
              <el-select v-model="formData.stockUnit" placeholder="请选择库存单位" style="width: 100%">
                <el-option
                  v-for="item in unitOptions"
                  :key="item.dictValue"
                  :label="item.dictName"
                  :value="item.dictValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="药品描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入药品描述"
          />
        </el-form-item>
        <el-form-item label="适用症" prop="indication">
          <el-input
            v-model="formData.indication"
            type="textarea"
            :rows="3"
            placeholder="请输入适用症，如：感冒、发烧、头痛等，多个适用症用逗号分隔"
          />
        </el-form-item>
        <el-form-item label="药品图片" prop="image">
          <div style="display: flex; gap: 10px; align-items: flex-start;">
            <el-input 
              v-model="formData.image" 
              placeholder="请输入图片URL（支持http/https链接）"
              style="flex: 1"
              @blur="validateImageUrl"
            >
              <template #append>
                <el-button @click="previewImage" :disabled="!formData.image">预览</el-button>
              </template>
            </el-input>
          </div>
          <div v-if="formData.image" style="margin-top: 10px;">
            <el-image
              :src="formData.image"
              style="width: 200px; height: 200px; border: 1px solid #dcdfe6; border-radius: 4px;"
              fit="contain"
              :preview-src-list="[formData.image]"
              :hide-on-click-modal="true"
            >
              <template #error>
                <div style="display: flex; align-items: center; justify-content: center; width: 100%; height: 100%; color: #909399;">
                  <span>图片加载失败</span>
                </div>
              </template>
            </el-image>
          </div>
          <div style="margin-top: 5px; font-size: 12px; color: #909399;">
            <p>提示：可以使用以下方式获取图片URL：</p>
            <ul style="margin: 5px 0; padding-left: 20px;">
              <li>使用免费图床服务（如：imgur.com、sm.ms、图床等）</li>
              <li>使用CDN图片链接</li>
              <li>使用公开的药品图片URL</li>
            </ul>
          </div>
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
import { getMedicineList, getMedicineById, saveMedicine, updateMedicine, deleteMedicine, importMedicine, exportMedicine, downloadTemplate } from '@/api/medicine'
import { getDictByType } from '@/api/dict'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchForm = reactive({
  medicineName: '',
  approvalNumber: '',
  manufacturer: ''
})

const tableData = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增药品')
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: null,
  medicineCode: '',
  medicineName: '',
  approvalNumber: '',
  specification: '',
  dosageForm: '',
  manufacturer: '',
  categoryId: null,
  salePrice: 0,
  unit: '盒',
  stockUnit: '盒',
  description: '',
  indication: '',
  image: '',
  status: 1
})

// 表单验证规则
const formRules = {
  medicineCode: [
    { required: true, message: '请输入药品编码', trigger: 'blur' }
  ],
  medicineName: [
    { required: true, message: '请输入药品名称', trigger: 'blur' }
  ],
  salePrice: [
    { required: true, message: '请输入售价', trigger: 'blur' },
    { type: 'number', min: 0, message: '售价必须大于等于0', trigger: 'blur' }
  ],
  unit: [
    { required: true, message: '请选择单位', trigger: 'change' }
  ],
  stockUnit: [
    { required: true, message: '请选择库存单位', trigger: 'change' }
  ]
}

// 字典选项
const unitOptions = ref([])

// 加载字典数据
const loadDictData = async () => {
  try {
    const res = await getDictByType('UNIT')
    unitOptions.value = res.data || []
  } catch (error) {
    console.error('加载字典数据失败', error)
  }
}

const loadData = async () => {
  try {
    const res = await getMedicineList({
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
  searchForm.medicineName = ''
  searchForm.approvalNumber = ''
  searchForm.manufacturer = ''
  handleSearch()
}

// 重置表单数据
const resetFormData = () => {
  formData.id = null
  formData.medicineCode = ''
  formData.medicineName = ''
  formData.approvalNumber = ''
  formData.specification = ''
  formData.dosageForm = ''
  formData.manufacturer = ''
  formData.categoryId = null
  formData.salePrice = 0
  formData.unit = '盒'
  formData.stockUnit = '盒'
  formData.description = ''
  formData.indication = ''
  formData.image = ''
  formData.status = 1
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增药品'
  resetFormData()
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑药品'
  resetFormData()
  
  try {
    // 获取药品详情
    const res = await getMedicineById(row.id)
    const medicine = res.data
    
    // 填充表单数据
    formData.id = medicine.id
    formData.medicineCode = medicine.medicineCode || ''
    formData.medicineName = medicine.medicineName || ''
    formData.approvalNumber = medicine.approvalNumber || ''
    formData.specification = medicine.specification || ''
    formData.dosageForm = medicine.dosageForm || ''
    formData.manufacturer = medicine.manufacturer || ''
    formData.categoryId = medicine.categoryId || null
    formData.salePrice = medicine.salePrice || 0
    formData.unit = medicine.unit || '盒'
    formData.stockUnit = medicine.stockUnit || '盒'
    formData.description = medicine.description || ''
    formData.indication = medicine.indication || ''
    formData.image = medicine.image || ''
    formData.status = medicine.status !== undefined ? medicine.status : 1
    
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取药品详情失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该药品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteMedicine(row.id)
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
      await updateMedicine(submitData)
      ElMessage.success('更新成功')
    } else {
      await saveMedicine(submitData)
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

// 验证图片URL
const validateImageUrl = () => {
  if (!formData.image) return
  
  // 简单的URL格式验证
  const urlPattern = /^https?:\/\/.+\.(jpg|jpeg|png|gif|webp|bmp)(\?.*)?$/i
  if (!urlPattern.test(formData.image)) {
    // 如果不是标准图片URL格式，给出提示但不阻止提交
    console.warn('图片URL格式可能不正确，请确保是有效的图片链接')
  }
}

// 预览图片
const previewImage = () => {
  if (!formData.image) {
    ElMessage.warning('请先输入图片URL')
    return
  }
  // el-image组件已经支持预览功能，这里可以添加额外的预览逻辑
}

// Excel导入
const handleImport = () => {
  // 创建文件输入元素
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.xlsx,.xls'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    if (!file) return
    
    if (!file.name.endsWith('.xlsx') && !file.name.endsWith('.xls')) {
      ElMessage.error('请选择Excel文件（.xlsx或.xls格式）')
      return
    }
    
    try {
      ElMessage.info('正在导入，请稍候...')
      const res = await importMedicine(file)
      ElMessage.success(res.message || '导入成功')
      loadData()
    } catch (error) {
      ElMessage.error(error.message || '导入失败')
    }
  }
  input.click()
}

// Excel导出
const handleExport = async () => {
  try {
    ElMessage.info('正在导出，请稍候...')
    const blob = await exportMedicine()
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `药品数据_${new Date().getTime()}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    // 错误消息已经在拦截器中显示
  }
}

// 下载Excel模板
const handleDownloadTemplate = async () => {
  try {
    const blob = await downloadTemplate()
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '药品导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('模板下载成功')
  } catch (error) {
    console.error('模板下载失败:', error)
    // 错误消息已经在拦截器中显示
  }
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
.medicine-container {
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


