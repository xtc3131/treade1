<template>
  <div class="auth-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">认证审核</h2>
        <span class="page-desc">审核用户提交的校园身份认证申请</span>
      </div>
      <div class="header-stats">
        <div class="stat-item pending">
          <span class="stat-value">{{ pagination.total }}</span>
          <span class="stat-label">待审核</span>
        </div>
      </div>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <a-table
        :columns="columns"
        :data-source="tableData"
        :loading="loading"
        :pagination="pagination"
        @change="handleTableChange"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'userInfo'">
            <div class="user-info">
              <div class="user-name">{{ record.username }}</div>
              <div class="user-id">{{ record.studentNo }}</div>
            </div>
          </template>
          <template v-if="column.key === 'identityType'">
            <span :class="['identity-tag', record.identityType === 1 ? 'tag-student' : 'tag-teacher']">
              {{ record.identityTypeDesc }}
            </span>
          </template>
          <template v-if="column.key === 'authStatus'">
            <span :class="['status-tag', getStatusClass(record.authStatus)]">
              {{ record.authStatusDesc }}
            </span>
          </template>
          <template v-if="column.key === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" class="action-link" @click="showDetail(record)">
                <EyeOutlined /> 查看
              </a-button>
              <a-button type="link" class="action-link success" @click="handleApprove(record)">
                <CheckCircleOutlined /> 通过
              </a-button>
              <a-button type="link" class="action-link danger" @click="showRejectModal(record)">
                <CloseCircleOutlined /> 拒绝
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 详情弹窗 -->
    <a-modal 
      v-model:open="detailVisible" 
      title="认证详情" 
      :footer="null" 
      width="520px"
      class="detail-modal"
    >
      <div v-if="currentRecord" class="auth-detail">
        <div class="detail-header">
          <div class="user-avatar">
            <UserOutlined />
          </div>
          <div class="user-main">
            <div class="user-name">{{ currentRecord.realName }}</div>
            <span :class="['identity-tag', currentRecord.identityType === 1 ? 'tag-student' : 'tag-teacher']">
              {{ currentRecord.identityTypeDesc }}
            </span>
          </div>
        </div>

        <div class="detail-content">
          <div class="info-row">
            <div class="info-item">
              <span class="label">用户名</span>
              <span class="value">{{ currentRecord.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">学号/工号</span>
              <span class="value">{{ currentRecord.studentNo }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item">
              <span class="label">学院</span>
              <span class="value">{{ currentRecord.college }}</span>
            </div>
            <div class="info-item">
              <span class="label">年级</span>
              <span class="value">{{ currentRecord.grade || '-' }}</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-item full">
              <span class="label">提交时间</span>
              <span class="value">{{ formatTime(currentRecord.createTime) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-actions">
          <a-button class="btn-default" @click="detailVisible = false">关闭</a-button>
          <a-button type="primary" class="btn-success" @click="handleApproveFromDetail">
            <CheckCircleOutlined /> 通过认证
          </a-button>
          <a-button class="btn-danger" @click="showRejectFromDetail">
            <CloseCircleOutlined /> 拒绝认证
          </a-button>
        </div>
      </div>
    </a-modal>

    <!-- 拒绝弹窗 -->
    <a-modal
      v-model:open="rejectVisible"
      title="拒绝认证"
      @ok="handleReject"
      :confirm-loading="rejectLoading"
      class="reject-modal"
    >
      <div class="reject-form">
        <div class="reject-tip">
          <ExclamationCircleOutlined class="tip-icon" />
          <span>请填写拒绝原因，将通知用户</span>
        </div>
        <a-textarea
          v-model:value="rejectReason"
          placeholder="请输入拒绝原因，如：信息不完整、证件照片不清晰等"
          :rows="4"
          :maxlength="200"
          show-count
        />
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { 
  EyeOutlined, 
  CheckCircleOutlined, 
  CloseCircleOutlined,
  UserOutlined,
  ExclamationCircleOutlined
} from '@ant-design/icons-vue'
import { getPendingAuthList, reviewAuth } from '@/api/AuthApi'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const rejectVisible = ref(false)
const rejectLoading = ref(false)
const currentRecord = ref(null)
const rejectReason = ref('')

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '用户信息', key: 'userInfo', width: 160 },
  { title: '姓名', dataIndex: 'realName', key: 'realName', width: 100 },
  { title: '学院', dataIndex: 'college', key: 'college', width: 150 },
  { title: '身份', key: 'identityType', width: 100 },
  { title: '状态', key: 'authStatus', width: 100 },
  { title: '提交时间', key: 'createTime', width: 160 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' }
]

function getStatusClass(status) {
  const classes = { 
    0: 'status-default', 
    1: 'status-processing', 
    2: 'status-success', 
    3: 'status-error' 
  }
  return classes[status] || 'status-default'
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

function fetchData() {
  loading.value = true
  getPendingAuthList({
    current: pagination.current,
    size: pagination.pageSize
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

function handleTableChange(pag) {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchData()
}

function showDetail(record) {
  currentRecord.value = record
  detailVisible.value = true
}

function handleApprove(record) {
  reviewAuth(record.id, { approved: true }, {
    successMsg: '认证已通过',
    onSuccess: () => {
      fetchData()
    }
  })
}

function handleApproveFromDetail() {
  reviewAuth(currentRecord.value.id, { approved: true }, {
    successMsg: '认证已通过',
    onSuccess: () => {
      detailVisible.value = false
      fetchData()
    }
  })
}

function showRejectModal(record) {
  currentRecord.value = record
  rejectReason.value = ''
  rejectVisible.value = true
}

function showRejectFromDetail() {
  rejectReason.value = ''
  detailVisible.value = false
  rejectVisible.value = true
}

function handleReject() {
  if (!rejectReason.value.trim()) {
    message.warning('请输入拒绝原因')
    return
  }
  rejectLoading.value = true
  reviewAuth(currentRecord.value.id, {
    approved: false,
    rejectReason: rejectReason.value
  }, {
    successMsg: '已拒绝该认证申请',
    onSuccess: () => {
      rejectVisible.value = false
      rejectLoading.value = false
      fetchData()
    },
    onError: () => {
      rejectLoading.value = false
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.auth-list-page {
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

.header-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 24px;
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.stat-item.pending {
  background: rgba(255, 107, 53, 0.1);
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  font-family: var(--font-family-price);
  color: var(--color-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.table-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 500;
  color: var(--color-text-primary);
}

.user-id {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.identity-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
}

.tag-student {
  background: rgba(52, 152, 219, 0.1);
  color: var(--color-info);
}

.tag-teacher {
  background: rgba(46, 204, 113, 0.1);
  color: var(--color-success);
}

.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
}

.status-default {
  background: var(--color-bg-card);
  color: var(--color-text-secondary);
}

.status-processing {
  background: rgba(52, 152, 219, 0.1);
  color: var(--color-info);
}

.status-success {
  background: rgba(46, 204, 113, 0.1);
  color: var(--color-success);
}

.status-error {
  background: rgba(231, 76, 60, 0.1);
  color: var(--color-danger);
}

.action-link {
  padding: 0;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
}

.action-link.success {
  color: var(--color-success);
}

.action-link.danger {
  color: var(--color-danger);
}

/* 详情弹窗 */
.auth-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--color-border);
}

.user-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: var(--color-bg-card);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: var(--color-text-secondary);
}

.user-main {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.user-main .user-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.detail-content {
  padding: 20px 0;
}

.info-row {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item.full {
  flex: none;
  width: 100%;
}

.info-item .label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.info-item .value {
  font-size: 14px;
  color: var(--color-text-primary);
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid var(--color-border);
}

.btn-default {
  border-radius: var(--radius-md);
}

.btn-success {
  background: var(--color-success);
  border-color: var(--color-success);
  color: #fff;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-success:hover {
  background: #27ae60;
  border-color: #27ae60;
}

.btn-danger {
  background: var(--color-danger);
  border-color: var(--color-danger);
  color: #fff;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-danger:hover {
  background: #c0392b;
  border-color: #c0392b;
  color: #fff;
}

/* 拒绝弹窗 */
.reject-form {
  padding: 10px 0;
}

.reject-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: rgba(255, 107, 53, 0.1);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
  color: var(--color-primary);
  font-size: 13px;
}

.tip-icon {
  font-size: 16px;
}
</style>
