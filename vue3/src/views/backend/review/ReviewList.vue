<template>
  <div class="review-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">评价管理</h2>
        <span class="page-desc">查看用户对交易的评价记录</span>
      </div>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-form layout="inline" :model="searchForm" class="search-form">
        <a-form-item label="买家用户名">
          <a-input 
            v-model:value="searchForm.buyerName" 
            placeholder="请输入买家用户名" 
            allow-clear 
            class="search-input"
          />
        </a-form-item>
        <a-form-item label="卖家用户名">
          <a-input 
            v-model:value="searchForm.sellerName" 
            placeholder="请输入卖家用户名" 
            allow-clear 
            class="search-input"
          />
        </a-form-item>
        <a-form-item label="评分范围">
          <a-space>
            <a-input-number 
              v-model:value="searchForm.minScore" 
              :min="1" 
              :max="5" 
              placeholder="最低" 
              class="score-input"
            />
            <span class="range-separator">-</span>
            <a-input-number 
              v-model:value="searchForm.maxScore" 
              :min="1" 
              :max="5" 
              placeholder="最高" 
              class="score-input"
            />
          </a-space>
        </a-form-item>
        <a-form-item label="评价时间">
          <a-range-picker 
            v-model:value="dateRange" 
            format="YYYY-MM-DD" 
            class="date-picker"
          />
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
          <template v-if="column.key === 'orderId'">
            <a class="order-link" @click="viewOrder(record.orderId)">
              {{ record.orderId }}
            </a>
          </template>
          <template v-if="column.key === 'integrityScore'">
            <div class="score-cell">
              <a-rate :value="record.integrityScore" disabled :count="5" class="mini-rate" />
            </div>
          </template>
          <template v-if="column.key === 'descriptionScore'">
            <div class="score-cell">
              <a-rate :value="record.descriptionScore" disabled :count="5" class="mini-rate" />
            </div>
          </template>
          <template v-if="column.key === 'deliveryScore'">
            <div class="score-cell">
              <a-rate :value="record.deliveryScore" disabled :count="5" class="mini-rate" />
            </div>
          </template>
          <template v-if="column.key === 'avgScore'">
            <span class="avg-score">{{ calculateAvgScore(record) }}</span>
          </template>
          <template v-if="column.key === 'content'">
            <a-tooltip v-if="record.content && record.content.length > 20" :title="record.content">
              <span class="content-text">{{ record.content.substring(0, 20) }}...</span>
            </a-tooltip>
            <span v-else class="content-text">{{ record.content || '-' }}</span>
          </template>
          <template v-if="column.key === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { SearchOutlined } from '@ant-design/icons-vue'
import { getAdminReviews } from '@/api/ReviewApi'

const loading = ref(false)
const tableData = ref([])
const dateRange = ref(null)

const searchForm = reactive({
  buyerName: '',
  sellerName: '',
  minScore: null,
  maxScore: null
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '订单号', key: 'orderId', width: 100 },
  { title: '买家', dataIndex: 'buyerName', key: 'buyerName', width: 100 },
  { title: '卖家', dataIndex: 'sellerName', key: 'sellerName', width: 100 },
  { title: '诚信度', key: 'integrityScore', width: 130 },
  { title: '描述相符', key: 'descriptionScore', width: 130 },
  { title: '配送服务', key: 'deliveryScore', width: 130 },
  { title: '综合', key: 'avgScore', width: 70 },
  { title: '评价内容', key: 'content', ellipsis: true },
  { title: '评价时间', key: 'createTime', width: 160 }
]

// 计算综合评分
function calculateAvgScore(record) {
  const avg = (record.integrityScore + record.descriptionScore + record.deliveryScore) / 3
  return avg.toFixed(1)
}

// 格式化日期
function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 格式化时间
function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 获取评价列表
function fetchReviews() {
  loading.value = true
  const params = {
    current: pagination.current,
    size: pagination.pageSize
  }
  if (searchForm.buyerName) {
    params.buyerName = searchForm.buyerName
  }
  if (searchForm.sellerName) {
    params.sellerName = searchForm.sellerName
  }
  if (searchForm.minScore) {
    params.minScore = searchForm.minScore
  }
  if (searchForm.maxScore) {
    params.maxScore = searchForm.maxScore
  }
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = formatDate(dateRange.value[0])
    params.endDate = formatDate(dateRange.value[1])
  }

  getAdminReviews(params, {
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

// 查询
function handleSearch() {
  pagination.current = 1
  fetchReviews()
}

// 重置
function handleReset() {
  searchForm.buyerName = ''
  searchForm.sellerName = ''
  searchForm.minScore = null
  searchForm.maxScore = null
  dateRange.value = null
  pagination.current = 1
  fetchReviews()
}

// 表格变化
function handleTableChange(pag) {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchReviews()
}

// 查看订单
function viewOrder(orderId) {
  message.info(`订单ID: ${orderId}`)
}

onMounted(() => {
  fetchReviews()
})
</script>

<style scoped>
.review-list-page {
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
  width: 150px;
}

.score-input {
  width: 80px;
}

.range-separator {
  color: var(--color-text-secondary);
}

.date-picker {
  width: 240px;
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

.table-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.order-link {
  color: var(--color-info);
  cursor: pointer;
}

.order-link:hover {
  text-decoration: underline;
}

.score-cell {
  display: flex;
  align-items: center;
}

.mini-rate {
  font-size: 12px;
}

:deep(.mini-rate .ant-rate-star) {
  margin-right: 2px;
}

.avg-score {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 36px;
  height: 24px;
  padding: 0 8px;
  background: var(--color-primary-bg);
  border-radius: var(--radius-full);
  color: var(--color-primary);
  font-family: var(--font-family-price);
  font-weight: 600;
  font-size: 13px;
}

.content-text {
  color: var(--color-text-secondary);
}
</style>
