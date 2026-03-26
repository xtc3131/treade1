<template>
  <div class="feedback-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">反馈管理</h2>
        <span class="page-desc">查看和处理用户提交的反馈意见</span>
      </div>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-space size="middle">
        <a-select
          v-model:value="searchForm.type"
          placeholder="反馈类型"
          class="search-select"
          allow-clear
          @change="handleSearch"
        >
          <a-select-option :value="1">配送问题</a-select-option>
          <a-select-option :value="2">支付问题</a-select-option>
          <a-select-option :value="3">认证问题</a-select-option>
          <a-select-option :value="4">举报</a-select-option>
          <a-select-option :value="5">其他</a-select-option>
        </a-select>
        <a-select
          v-model:value="searchForm.status"
          placeholder="处理状态"
          class="search-select"
          allow-clear
          @change="handleSearch"
        >
          <a-select-option :value="0">待处理</a-select-option>
          <a-select-option :value="1">处理中</a-select-option>
          <a-select-option :value="2">已处理</a-select-option>
        </a-select>
        <a-button class="btn-default" @click="handleReset">重置</a-button>
      </a-space>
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
          <template v-if="column.key === 'type'">
            <span :class="['type-tag', getTypeClass(record.type)]">
              {{ record.typeName }}
            </span>
          </template>
          <template v-else-if="column.key === 'content'">
            <span class="content-preview">{{ getContentPreview(record.content) }}</span>
          </template>
          <template v-else-if="column.key === 'status'">
            <span :class="['status-tag', getStatusClass(record.status)]">
              {{ record.statusName }}
            </span>
          </template>
          <template v-else-if="column.key === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" class="action-link" @click="showDetail(record)">
                <EyeOutlined /> 查看
              </a-button>
              <a-button 
                v-if="record.status !== 2" 
                type="link" 
                class="action-link primary"
                @click="showReplyModal(record)"
              >
                <MessageOutlined /> 回复
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 详情弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      title="反馈详情"
      :footer="null"
      width="600px"
      class="detail-modal"
    >
      <div v-if="currentFeedback" class="feedback-detail">
        <div class="detail-header">
          <div class="user-info">
            <UserOutlined class="user-icon" />
            <span class="username">{{ currentFeedback.username }}</span>
          </div>
          <span :class="['status-tag', getStatusClass(currentFeedback.status)]">
            {{ currentFeedback.statusName }}
          </span>
        </div>

        <div class="detail-meta">
          <span :class="['type-tag', getTypeClass(currentFeedback.type)]">
            {{ currentFeedback.typeName }}
          </span>
          <span class="time">{{ formatTime(currentFeedback.createTime) }}</span>
        </div>

        <div class="detail-content">
          <div class="content-text">{{ currentFeedback.content }}</div>
        </div>

        <div v-if="feedbackImages.length > 0" class="detail-images">
          <div class="images-title">附件图片</div>
          <div class="image-list">
            <a-image
              v-for="(img, index) in feedbackImages"
              :key="index"
              :src="img"
              :width="100"
              :height="100"
              class="feedback-image"
            />
          </div>
        </div>

        <div v-if="currentFeedback.reply" class="reply-section">
          <div class="reply-title">
            <CheckCircleOutlined class="reply-icon" />
            管理员回复
          </div>
          <div class="reply-content">
            <div class="reply-text">{{ currentFeedback.reply }}</div>
            <div class="reply-time">{{ formatTime(currentFeedback.replyTime) }}</div>
          </div>
        </div>

        <div v-if="currentFeedback.status !== 2" class="detail-actions">
          <a-button type="primary" class="btn-primary" @click="showReplyFromDetail">
            <MessageOutlined /> 回复反馈
          </a-button>
        </div>
      </div>
    </a-modal>

    <!-- 回复弹窗 -->
    <a-modal
      v-model:open="replyVisible"
      title="回复反馈"
      @ok="handleReply"
      :confirm-loading="replyLoading"
      class="reply-modal"
    >
      <div class="reply-form">
        <div class="feedback-preview">
          <div class="preview-label">用户反馈</div>
          <div class="preview-content">{{ currentFeedback?.content }}</div>
        </div>
        <div class="reply-input">
          <div class="input-label">回复内容</div>
          <a-textarea
            v-model:value="replyContent"
            placeholder="请输入回复内容"
            :rows="4"
            :maxlength="500"
            show-count
          />
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { 
  EyeOutlined, 
  MessageOutlined, 
  UserOutlined,
  CheckCircleOutlined
} from '@ant-design/icons-vue'
import { getFeedbackPage, replyFeedback } from '@/api/FeedbackApi'
import { getFullFileUrl } from '@/utils/fileUtils'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const replyVisible = ref(false)
const replyLoading = ref(false)
const currentFeedback = ref(null)
const replyContent = ref('')

// 计算当前反馈的图片列表
const feedbackImages = computed(() => {
  if (!currentFeedback.value || !currentFeedback.value.images) return []
  if (Array.isArray(currentFeedback.value.images)) {
    return currentFeedback.value.images.map(img => getFullFileUrl(img))
  }
  try {
    const images = JSON.parse(currentFeedback.value.images)
    return images.map(img => getFullFileUrl(img))
  } catch (e) {
    return []
  }
})

const searchForm = reactive({
  type: undefined,
  status: undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '提交用户', dataIndex: 'username', key: 'username', width: 120 },
  { title: '反馈类型', key: 'type', width: 100 },
  { title: '反馈内容', key: 'content', ellipsis: true },
  { title: '状态', key: 'status', width: 100 },
  { title: '提交时间', key: 'createTime', width: 160 },
  { title: '操作', key: 'action', width: 140, fixed: 'right' }
]

const typeClasses = { 
  1: 'type-delivery', 
  2: 'type-payment', 
  3: 'type-auth', 
  4: 'type-report', 
  5: 'type-other' 
}

const statusClasses = { 
  0: 'status-pending', 
  1: 'status-processing', 
  2: 'status-done' 
}

const getTypeClass = (type) => typeClasses[type] || 'type-other'
const getStatusClass = (status) => statusClasses[status] || 'status-pending'

const getContentPreview = (content) => {
  if (!content) return ''
  return content.length > 30 ? content.substring(0, 30) + '...' : content
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const fetchData = () => {
  loading.value = true
  getFeedbackPage({
    current: pagination.current,
    size: pagination.pageSize,
    type: searchForm.type,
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

const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchData()
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.type = undefined
  searchForm.status = undefined
  pagination.current = 1
  fetchData()
}

const showDetail = (record) => {
  currentFeedback.value = record
  detailVisible.value = true
}

const showReplyModal = (record) => {
  currentFeedback.value = record
  replyContent.value = ''
  replyVisible.value = true
}

const showReplyFromDetail = () => {
  replyContent.value = ''
  detailVisible.value = false
  replyVisible.value = true
}

const handleReply = () => {
  if (!replyContent.value.trim()) {
    message.warning('请输入回复内容')
    return
  }

  replyLoading.value = true
  replyFeedback({
    id: currentFeedback.value.id,
    reply: replyContent.value
  }, {
    successMsg: '回复成功',
    onSuccess: () => {
      replyVisible.value = false
      replyLoading.value = false
      fetchData()
    },
    onError: () => {
      replyLoading.value = false
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.feedback-list-page {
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

.search-section {
  background: var(--color-bg-card);
  padding: 16px 20px;
  border-radius: var(--radius-lg);
  margin-bottom: 20px;
  box-shadow: var(--shadow-sm);
}

.search-select {
  width: 140px;
}

.btn-default {
  border-radius: var(--radius-md);
}

.table-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.type-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
}

.type-delivery {
  background: var(--color-info-bg);
  color: var(--color-info);
}

.type-payment {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.type-auth {
  background: rgba(155, 89, 182, 0.1);
  color: #9b59b6;
}

.type-report {
  background: var(--color-danger-bg);
  color: var(--color-danger);
}

.type-other {
  background: var(--color-bg-active);
  color: var(--color-text-secondary);
}

.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
}

.status-pending {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.status-processing {
  background: var(--color-info-bg);
  color: var(--color-info);
}

.status-done {
  background: var(--color-success-bg);
  color: var(--color-success);
}

.content-preview {
  color: var(--color-text-secondary);
}

.action-link {
  padding: 0;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
}

.action-link.primary {
  color: var(--color-primary);
}

/* 详情弹窗 */
.feedback-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-icon {
  font-size: 20px;
  color: var(--color-text-secondary);
}

.username {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.time {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.detail-content {
  padding: 16px;
  background: var(--color-bg-page);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
}

.content-text {
  white-space: pre-wrap;
  line-height: 1.6;
  color: var(--color-text-primary);
}

.detail-images {
  margin-bottom: 16px;
}

.images-title {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.feedback-image {
  border-radius: var(--radius-md);
  object-fit: cover;
}

.reply-section {
  background: var(--color-success-bg);
  border-radius: var(--radius-md);
  padding: 16px;
  margin-bottom: 16px;
}

.reply-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-success);
  margin-bottom: 10px;
}

.reply-icon {
  font-size: 16px;
}

.reply-content {
  padding-left: 22px;
}

.reply-text {
  white-space: pre-wrap;
  line-height: 1.6;
  color: var(--color-text-primary);
}

.reply-time {
  margin-top: 8px;
  font-size: 12px;
  color: var(--color-text-secondary);
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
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

/* 回复弹窗 */
.reply-form {
  padding: 10px 0;
}

.feedback-preview {
  margin-bottom: 20px;
}

.preview-label,
.input-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.preview-content {
  padding: 12px;
  background: var(--color-bg-page);
  border-radius: var(--radius-md);
  white-space: pre-wrap;
  line-height: 1.6;
  color: var(--color-text-primary);
}
</style>
