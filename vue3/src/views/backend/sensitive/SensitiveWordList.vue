<template>
  <div class="sensitive-word-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">敏感词管理</h2>
        <span class="page-desc">管理系统内容过滤的敏感词库</span>
      </div>
      <a-space>
        <a-button type="primary" class="btn-primary" @click="showAddModal">
          <PlusOutlined /> 添加敏感词
        </a-button>
        <a-button class="btn-default" @click="showBatchAddModal">
          <UploadOutlined /> 批量导入
        </a-button>
        <a-button 
          class="btn-danger" 
          :disabled="selectedRowKeys.length === 0"
          @click="handleBatchDelete"
        >
          <DeleteOutlined /> 批量删除
        </a-button>
      </a-space>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-input-search
        v-model:value="searchKeyword"
        placeholder="搜索敏感词"
        enter-button="搜索"
        class="search-input"
        @search="handleSearch"
      />
      <div class="search-stats">
        <span v-if="selectedRowKeys.length > 0" class="selected-count">
          已选择 <strong>{{ selectedRowKeys.length }}</strong> 项
        </span>
      </div>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <a-table
        :columns="columns"
        :data-source="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'word'">
            <span class="word-text">{{ record.word }}</span>
          </template>
          <template v-if="column.key === 'createTime'">
            <span class="time-text">{{ formatDateTime(record.createTime) }}</span>
          </template>
          <template v-if="column.key === 'action'">
            <a-popconfirm
              title="确定要删除这个敏感词吗？"
              @confirm="handleDelete(record.id)"
            >
              <a-button type="link" class="action-link danger">
                <DeleteOutlined /> 删除
              </a-button>
            </a-popconfirm>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 添加敏感词弹窗 -->
    <a-modal
      v-model:open="addModalVisible"
      title="添加敏感词"
      @ok="handleAddSubmit"
      @cancel="addModalVisible = false"
      class="add-modal"
    >
      <div class="add-form">
        <div class="form-label">敏感词</div>
        <a-input 
          v-model:value="addForm.word" 
          placeholder="请输入敏感词"
          :maxlength="50"
          show-count
        />
      </div>
    </a-modal>

    <!-- 批量导入弹窗 -->
    <a-modal
      v-model:open="batchAddModalVisible"
      title="批量导入敏感词"
      width="600px"
      @ok="handleBatchAddSubmit"
      @cancel="batchAddModalVisible = false"
      class="batch-modal"
    >
      <div class="batch-form">
        <div class="form-label">敏感词列表</div>
        <a-textarea
          v-model:value="batchAddForm.wordsText"
          placeholder="请输入敏感词，每行一个"
          :rows="10"
        />
        <div class="form-tip">
          <InfoCircleOutlined /> 每行输入一个敏感词，系统会自动去重
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { 
  PlusOutlined, 
  UploadOutlined, 
  DeleteOutlined,
  InfoCircleOutlined
} from '@ant-design/icons-vue'
import { 
  getSensitiveWordPage, 
  addSensitiveWord, 
  batchAddSensitiveWords,
  deleteSensitiveWord,
  batchDeleteSensitiveWords 
} from '@/api/SensitiveWordApi'

// 表格列定义
const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '敏感词', key: 'word' },
  { title: '创建时间', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 100, fixed: 'right' }
]

// 数据状态
const loading = ref(false)
const tableData = ref([])
const searchKeyword = ref('')
const selectedRowKeys = ref([])

// 分页配置
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

// 添加弹窗
const addModalVisible = ref(false)
const addForm = reactive({ word: '' })

// 批量导入弹窗
const batchAddModalVisible = ref(false)
const batchAddForm = reactive({ wordsText: '' })

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 加载数据
const fetchData = () => {
  loading.value = true
  getSensitiveWordPage({
    current: pagination.current,
    size: pagination.pageSize,
    keyword: searchKeyword.value || undefined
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

// 表格变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchData()
}

// 选择变化
const onSelectChange = (keys) => {
  selectedRowKeys.value = keys
}

// 显示添加弹窗
const showAddModal = () => {
  addForm.word = ''
  addModalVisible.value = true
}

// 提交添加
const handleAddSubmit = () => {
  if (!addForm.word.trim()) {
    message.warning('请输入敏感词')
    return
  }
  addSensitiveWord({ word: addForm.word.trim() }, {
    successMsg: '添加成功',
    onSuccess: () => {
      addModalVisible.value = false
      fetchData()
    }
  })
}

// 显示批量导入弹窗
const showBatchAddModal = () => {
  batchAddForm.wordsText = ''
  batchAddModalVisible.value = true
}

// 提交批量导入
const handleBatchAddSubmit = () => {
  if (!batchAddForm.wordsText.trim()) {
    message.warning('请输入敏感词')
    return
  }
  const words = batchAddForm.wordsText
    .split('\n')
    .map(w => w.trim())
    .filter(w => w.length > 0)
  
  if (words.length === 0) {
    message.warning('请输入有效的敏感词')
    return
  }

  batchAddSensitiveWords({ words }, {
    onSuccess: (res) => {
      message.success(`成功导入 ${res} 个敏感词`)
      batchAddModalVisible.value = false
      fetchData()
    }
  })
}

// 删除
const handleDelete = (id) => {
  deleteSensitiveWord(id, {
    successMsg: '删除成功',
    onSuccess: () => {
      fetchData()
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning('请选择要删除的敏感词')
    return
  }
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除选中的 ${selectedRowKeys.value.length} 个敏感词吗？`,
    okText: '确定',
    cancelText: '取消',
    okButtonProps: { danger: true },
    onOk: () => {
      batchDeleteSensitiveWords(selectedRowKeys.value, {
        onSuccess: (res) => {
          message.success(`成功删除 ${res} 个敏感词`)
          selectedRowKeys.value = []
          fetchData()
        }
      })
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.sensitive-word-page {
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
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-danger {
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--color-danger);
  border-color: var(--color-danger);
}

.btn-danger:hover:not(:disabled) {
  color: #fff;
  background: var(--color-danger);
  border-color: var(--color-danger);
}

.btn-danger:disabled {
  color: var(--color-text-disabled);
  border-color: var(--color-border);
}

.search-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--color-bg-card);
  padding: 16px 20px;
  border-radius: var(--radius-lg);
  margin-bottom: 20px;
  box-shadow: var(--shadow-sm);
}

.search-input {
  width: 320px;
}

.selected-count {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.selected-count strong {
  color: var(--color-primary);
}

.table-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.word-text {
  display: inline-block;
  padding: 2px 10px;
  background: var(--color-danger-bg);
  border-radius: var(--radius-full);
  color: var(--color-danger);
  font-size: 13px;
}

.time-text {
  font-size: 13px;
  color: var(--color-text-secondary);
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
.add-form,
.batch-form {
  padding: 10px 0;
}

.form-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.form-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 10px;
  font-size: 12px;
  color: var(--color-text-secondary);
}
</style>
