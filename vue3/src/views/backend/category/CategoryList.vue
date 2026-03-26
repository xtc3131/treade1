<template>
  <div class="category-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">分类管理</h2>
        <span class="page-desc">管理商品分类，支持启用/禁用状态切换</span>
      </div>
      <a-button type="primary" class="btn-primary" @click="handleAdd">
        <PlusOutlined /> 新增分类
      </a-button>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-form layout="inline" :model="searchForm" class="search-form">
        <a-form-item label="分类名称">
          <a-input 
            v-model:value="searchForm.name" 
            placeholder="请输入分类名称" 
            allow-clear 
            class="search-input"
          />
        </a-form-item>
        <a-form-item label="状态">
          <a-select 
            v-model:value="searchForm.status" 
            placeholder="请选择" 
            allow-clear 
            class="search-select"
          >
            <a-select-option :value="1">启用</a-select-option>
            <a-select-option :value="0">禁用</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" class="btn-primary" @click="handleSearch">
              <SearchOutlined /> 查询
            </a-button>
            <a-button class="btn-default" @click="handleReset">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <a-table
        :columns="columns"
        :data-source="categoryList"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'sort'">
            <span class="sort-badge">{{ record.sort }}</span>
          </template>
          <template v-if="column.key === 'status'">
            <span :class="['status-tag', record.status === 1 ? 'status-success' : 'status-error']">
              {{ record.status === 1 ? '启用' : '禁用' }}
            </span>
          </template>
          <template v-if="column.key === 'createTime'">
            {{ formatDate(record.createTime) }}
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" class="action-link" @click="handleEdit(record)">
                <EditOutlined /> 编辑
              </a-button>
              <a-button 
                v-if="record.status === 1" 
                type="link" 
                class="action-link warning"
                @click="handleToggleStatus(record)"
              >
                <StopOutlined /> 禁用
              </a-button>
              <a-button 
                v-else 
                type="link" 
                class="action-link success"
                @click="handleToggleStatus(record)"
              >
                <CheckCircleOutlined /> 启用
              </a-button>
              <a-popconfirm
                title="确定删除该分类吗？删除后不可恢复"
                @confirm="handleDelete(record.id)"
              >
                <a-button type="link" class="action-link danger">
                  <DeleteOutlined /> 删除
                </a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 新增/编辑分类弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑分类' : '新增分类'"
      @ok="handleSubmit"
      @cancel="handleCancel"
      :confirmLoading="submitLoading"
      class="category-modal"
    >
      <a-form 
        ref="formRef"
        :model="formData" 
        :rules="formRules"
        :label-col="{ span: 5 }" 
        :wrapper-col="{ span: 17 }"
        class="category-form"
      >
        <a-form-item label="分类名称" name="name">
          <a-input 
            v-model:value="formData.name" 
            placeholder="请输入分类名称" 
            :maxlength="20"
          />
        </a-form-item>
        <a-form-item label="排序" name="sort">
          <a-input-number 
            v-model:value="formData.sort" 
            :min="0" 
            :max="999"
            placeholder="数字越小越靠前"
            style="width: 100%"
          />
          <div class="form-tip">数字越小，排序越靠前</div>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { 
  PlusOutlined, 
  SearchOutlined, 
  EditOutlined, 
  DeleteOutlined,
  StopOutlined,
  CheckCircleOutlined
} from '@ant-design/icons-vue'
import { 
  getAdminCategoryList, 
  createCategory, 
  updateCategory, 
  toggleCategoryStatus, 
  deleteCategory 
} from '@/api/CategoryApi'

// 搜索表单
const searchForm = reactive({
  name: '',
  status: undefined
})

// 表格数据
const categoryList = ref([])
const loading = ref(false)

// 分页配置
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

// 弹窗相关
const modalVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const editId = ref(null)

// 表单数据
const formData = reactive({
  name: '',
  sort: 0
})

// 表单校验规则
const formRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 20, message: '分类名称长度为2-20个字符', trigger: 'blur' }
  ]
}

// 表格列配置
const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '分类名称', dataIndex: 'name', key: 'name' },
  { title: '排序', key: 'sort', width: 100 },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', key: 'createTime', width: 140 },
  { title: '操作', key: 'action', width: 220, fixed: 'right' }
]

// 获取分类列表
const fetchCategoryList = () => {
  loading.value = true
  const params = {
    current: pagination.current,
    size: pagination.pageSize,
    name: searchForm.name || undefined,
    status: searchForm.status
  }

  getAdminCategoryList(params, {
    onSuccess: (res) => {
      categoryList.value = res.records || []
      pagination.total = res.total || 0
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchCategoryList()
}

// 重置搜索
const handleReset = () => {
  searchForm.name = ''
  searchForm.status = undefined
  pagination.current = 1
  fetchCategoryList()
}

// 表格变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchCategoryList()
}

// 新增分类
const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  formData.name = ''
  formData.sort = 0
  modalVisible.value = true
}

// 编辑分类
const handleEdit = (record) => {
  isEdit.value = true
  editId.value = record.id
  formData.name = record.name
  formData.sort = record.sort
  modalVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    const params = {
      name: formData.name,
      sort: formData.sort
    }

    if (isEdit.value) {
      updateCategory(editId.value, params, {
        successMsg: '更新成功',
        onSuccess: () => {
          submitLoading.value = false
          modalVisible.value = false
          fetchCategoryList()
        },
        onError: () => {
          submitLoading.value = false
        }
      })
    } else {
      createCategory(params, {
        successMsg: '新增成功',
        onSuccess: () => {
          submitLoading.value = false
          modalVisible.value = false
          fetchCategoryList()
        },
        onError: () => {
          submitLoading.value = false
        }
      })
    }
  } catch (error) {
    console.log('表单校验失败:', error)
  }
}

// 取消弹窗
const handleCancel = () => {
  modalVisible.value = false
  formRef.value?.resetFields()
}

// 切换状态
const handleToggleStatus = (record) => {
  const statusText = record.status === 1 ? '禁用' : '启用'
  toggleCategoryStatus(record.id, {
    successMsg: `${statusText}成功`,
    onSuccess: () => {
      fetchCategoryList()
    }
  })
}

// 删除分类
const handleDelete = (id) => {
  deleteCategory(id, {
    successMsg: '删除成功',
    onSuccess: () => {
      fetchCategoryList()
    }
  })
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  fetchCategoryList()
})
</script>

<style scoped>
.category-list-page {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  flex-direction: column;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 4px 0;
}

.page-desc {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.btn-primary {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: #fff;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-primary:hover {
  background: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
  color: #fff;
}

.btn-default {
  border-radius: var(--radius-md);
}

.search-section {
  background: var(--color-bg-card);
  padding: 20px;
  border-radius: var(--radius-lg);
  margin-bottom: 20px;
  box-shadow: var(--shadow-sm);
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.search-input {
  width: 180px;
}

.search-select {
  width: 120px;
}

.table-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.sort-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
  height: 24px;
  padding: 0 8px;
  background: var(--color-bg-active);
  border-radius: var(--radius-full);
  font-size: 13px;
  color: var(--color-text-secondary);
}

.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
}

.status-success {
  background: var(--color-success-bg);
  color: var(--color-success);
}

.status-error {
  background: var(--color-danger-bg);
  color: var(--color-danger);
}

.action-link {
  padding: 0;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
}

.action-link.warning {
  color: var(--color-warning);
}

.action-link.success {
  color: var(--color-success);
}

.action-link.danger {
  color: var(--color-danger);
}

/* 弹窗样式 */
.category-form {
  padding: 20px 0;
}

.form-tip {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}
</style>
