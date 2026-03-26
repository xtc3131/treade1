<template>
  <div class="notice-manage-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">公告管理</h2>
        <span class="page-desc">发布和管理系统公告通知</span>
      </div>
      <a-button type="primary" class="btn-primary" @click="handleAdd">
        <PlusOutlined /> 新增公告
      </a-button>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-form layout="inline" class="search-form">
        <a-form-item label="标题">
          <a-input 
            v-model:value="searchForm.title" 
            placeholder="请输入标题" 
            allow-clear 
            class="search-input"
          />
        </a-form-item>
        <a-form-item label="状态">
          <a-select 
            v-model:value="searchForm.status" 
            placeholder="请选择状态" 
            allow-clear 
            class="search-select"
          >
            <a-select-option :value="1">已发布</a-select-option>
            <a-select-option :value="0">已下架</a-select-option>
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
        :data-source="tableData"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'title'">
            <div class="notice-title" @click="handleEdit(record)">
              {{ record.title }}
            </div>
          </template>
          <template v-if="column.key === 'status'">
            <a-switch
              :checked="record.status === 1"
              checked-children="发布"
              un-checked-children="下架"
              @change="handleStatusChange(record)"
            />
          </template>
          <template v-if="column.key === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" class="action-link" @click="handleEdit(record)">
                <EditOutlined /> 编辑
              </a-button>
              <a-popconfirm title="确定删除该公告吗？" @confirm="handleDelete(record.id)">
                <a-button type="link" class="action-link danger">
                  <DeleteOutlined /> 删除
                </a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      :confirm-loading="submitLoading"
      @ok="handleSubmit"
      @cancel="handleCancel"
      width="640px"
      class="notice-modal"
    >
      <a-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        :label-col="{ span: 4 }"
        :wrapper-col="{ span: 19 }"
        class="notice-form"
      >
        <a-form-item label="标题" name="title">
          <a-input 
            v-model:value="formData.title" 
            placeholder="请输入公告标题" 
            :maxlength="100"
            show-count
          />
        </a-form-item>
        <a-form-item label="内容" name="content">
          <a-textarea
            v-model:value="formData.content"
            placeholder="请输入公告内容"
            :rows="8"
            :maxlength="2000"
            show-count
          />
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
  DeleteOutlined 
} from '@ant-design/icons-vue'
import {
  getNoticePage,
  createNotice,
  updateNotice,
  toggleNoticeStatus,
  deleteNotice
} from '@/api/NoticeApi'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const modalVisible = ref(false)
const modalTitle = ref('新增公告')
const formRef = ref(null)
const isEdit = ref(false)
const editId = ref(null)

const searchForm = reactive({
  title: '',
  status: undefined
})

const formData = reactive({
  title: '',
  content: ''
})

const formRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '标题', key: 'title', ellipsis: true },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]

// 获取列表数据
const fetchData = () => {
  loading.value = true
  getNoticePage({
    current: pagination.current,
    size: pagination.pageSize,
    title: searchForm.title || undefined,
    status: searchForm.status
  }, {
    onSuccess: (res) => {
      tableData.value = res.records || []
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
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.title = ''
  searchForm.status = undefined
  pagination.current = 1
  fetchData()
}

// 表格变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchData()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  modalTitle.value = '新增公告'
  formData.title = ''
  formData.content = ''
  modalVisible.value = true
}

// 编辑
const handleEdit = (record) => {
  isEdit.value = true
  editId.value = record.id
  modalTitle.value = '编辑公告'
  formData.title = record.title
  formData.content = record.content
  modalVisible.value = true
}

// 提交
const handleSubmit = () => {
  formRef.value.validate().then(() => {
    submitLoading.value = true
    
    if (isEdit.value) {
      updateNotice({
        id: editId.value,
        title: formData.title,
        content: formData.content
      }, {
        successMsg: '更新成功',
        onSuccess: () => {
          modalVisible.value = false
          submitLoading.value = false
          fetchData()
        },
        onError: () => {
          submitLoading.value = false
        }
      })
    } else {
      createNotice({
        title: formData.title,
        content: formData.content
      }, {
        successMsg: '新增成功',
        onSuccess: () => {
          modalVisible.value = false
          submitLoading.value = false
          fetchData()
        },
        onError: () => {
          submitLoading.value = false
        }
      })
    }
  })
}

// 取消
const handleCancel = () => {
  modalVisible.value = false
  formRef.value?.resetFields()
}

// 切换状态
const handleStatusChange = (record) => {
  toggleNoticeStatus(record.id, {
    successMsg: record.status === 1 ? '已下架' : '已发布',
    onSuccess: () => {
      fetchData()
    }
  })
}

// 删除
const handleDelete = (id) => {
  deleteNotice(id, {
    successMsg: '删除成功',
    onSuccess: () => {
      fetchData()
    }
  })
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.notice-manage-page {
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
  width: 200px;
}

.search-select {
  width: 130px;
}

.table-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.notice-title {
  color: var(--color-text-primary);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.notice-title:hover {
  color: var(--color-primary);
}

.action-link {
  padding: 0;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
}

.action-link.danger {
  color: var(--color-danger);
}

/* 弹窗样式 */
.notice-form {
  padding: 20px 0;
}
</style>
