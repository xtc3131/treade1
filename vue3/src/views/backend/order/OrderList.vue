<template>
  <div class="order-list-page">
    <!-- 搜索区域 -->
    <div class="search-section">
      <a-form layout="inline" class="search-form">
        <a-form-item label="关键词">
          <a-input
            v-model:value="searchForm.keyword"
            placeholder="订单号/物品名称"
            allow-clear
            class="search-input"
          />
        </a-form-item>
        <a-form-item label="订单状态">
          <a-select
            v-model:value="searchForm.status"
            placeholder="全部状态"
            allow-clear
            class="search-select"
          >
            <a-select-option :value="0">待支付</a-select-option>
            <a-select-option :value="1">待收货</a-select-option>
            <a-select-option :value="2">已完成</a-select-option>
            <a-select-option :value="3">已取消</a-select-option>
            <a-select-option :value="4">已退款</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="配送方式">
          <a-select
            v-model:value="searchForm.deliveryType"
            placeholder="全部方式"
            allow-clear
            class="search-select"
          >
            <a-select-option :value="1">自提</a-select-option>
            <a-select-option :value="2">配送</a-select-option>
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
          <template v-if="column.key === 'goods'">
            <div class="goods-cell">
              <img :src="record.goodsImage" class="goods-thumb" />
              <span class="goods-title">{{ record.goodsTitle }}</span>
            </div>
          </template>
          <template v-else-if="column.key === 'amount'">
            <span class="price-text">¥{{ record.totalAmount }}</span>
          </template>
          <template v-else-if="column.key === 'deliveryType'">
            <span :class="['delivery-tag', record.deliveryType === 1 ? 'tag-blue' : 'tag-green']">
              {{ record.deliveryTypeName }}
            </span>
          </template>
          <template v-else-if="column.key === 'status'">
            <span :class="['status-tag', getStatusClass(record.status)]">
              {{ record.statusName }}
            </span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-button type="link" class="action-link" @click="showDetail(record)">
              <EyeOutlined /> 查看
            </a-button>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 详情弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      title="订单详情"
      width="700px"
      :footer="null"
      class="detail-modal"
    >
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-header">
          <div class="order-no">订单号：{{ currentOrder.orderNo }}</div>
          <span :class="['status-tag', getStatusClass(currentOrder.status)]">
            {{ currentOrder.statusName }}
          </span>
        </div>

        <div class="detail-section">
          <div class="section-title">商品信息</div>
          <div class="goods-info">
            <img :src="currentOrder.goodsImage" class="goods-image" />
            <div class="goods-content">
              <div class="goods-name">{{ currentOrder.goodsTitle }}</div>
              <div class="goods-price">
                <span class="label">商品价格：</span>
                <span class="price-text">¥{{ currentOrder.goodsPrice }}</span>
              </div>
              <div class="goods-delivery">
                <span class="label">配送费：</span>
                <span>¥{{ currentOrder.deliveryFee }}</span>
              </div>
            </div>
          </div>
          <div class="total-amount">
            <span class="label">订单总额：</span>
            <span class="price-text large">¥{{ currentOrder.totalAmount }}</span>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">交易双方</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">买家：</span>
              <span>{{ currentOrder.buyerName }}</span>
            </div>
            <div class="info-item">
              <span class="label">卖家：</span>
              <span>{{ currentOrder.sellerName }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">配送信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">配送方式：</span>
              <span>{{ currentOrder.deliveryTypeName }}</span>
            </div>
            <div class="info-item">
              <span class="label">支付方式：</span>
              <span>{{ currentOrder.payTypeName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系人：</span>
              <span>{{ currentOrder.contactName }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系电话：</span>
              <span>{{ currentOrder.contactPhone }}</span>
            </div>
            <div class="info-item full">
              <span class="label">收货地址：</span>
              <span>{{ currentOrder.address }}</span>
            </div>
            <div class="info-item full">
              <span class="label">约定时间：</span>
              <span>{{ currentOrder.deliveryTime || '-' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">时间信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span>{{ currentOrder.createTime }}</span>
            </div>
            <div class="info-item">
              <span class="label">支付时间：</span>
              <span>{{ currentOrder.payTime || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">收货时间：</span>
              <span>{{ currentOrder.receiveTime || '-' }}</span>
            </div>
          </div>
        </div>

        <div v-if="currentOrder.cancelReason" class="detail-section">
          <div class="section-title">取消原因</div>
          <div class="cancel-reason">{{ currentOrder.cancelReason }}</div>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { SearchOutlined, EyeOutlined } from '@ant-design/icons-vue'
import { getAdminOrders } from '@/api/OrderApi'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const currentOrder = ref(null)

const searchForm = reactive({
  keyword: '',
  status: undefined,
  deliveryType: undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '订单号', dataIndex: 'orderNo', key: 'orderNo', width: 180 },
  { title: '物品', key: 'goods', width: 250 },
  { title: '买家', dataIndex: 'buyerName', key: 'buyerName', width: 100 },
  { title: '卖家', dataIndex: 'sellerName', key: 'sellerName', width: 100 },
  { title: '金额', key: 'amount', width: 100 },
  { title: '配送方式', key: 'deliveryType', width: 100 },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 100, fixed: 'right' }
]

function fetchOrders() {
  loading.value = true
  getAdminOrders({
    current: pagination.current,
    size: pagination.pageSize,
    keyword: searchForm.keyword || undefined,
    status: searchForm.status,
    deliveryType: searchForm.deliveryType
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

function getStatusClass(status) {
  const classes = { 
    0: 'status-warning', 
    1: 'status-processing', 
    2: 'status-success', 
    3: 'status-default', 
    4: 'status-error' 
  }
  return classes[status] || 'status-default'
}

function handleSearch() {
  pagination.current = 1
  fetchOrders()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.status = undefined
  searchForm.deliveryType = undefined
  pagination.current = 1
  fetchOrders()
}

function handleTableChange(pag) {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchOrders()
}

function showDetail(record) {
  currentOrder.value = record
  detailVisible.value = true
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-list-page {
  padding: 0;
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

.goods-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.goods-thumb {
  width: 44px;
  height: 44px;
  object-fit: cover;
  border-radius: var(--radius-md);
}

.goods-title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 180px;
  color: var(--color-text-primary);
}

.price-text {
  color: var(--color-primary);
  font-family: var(--font-family-price);
  font-weight: 600;
}

.price-text.large {
  font-size: 20px;
}

.delivery-tag,
.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
}

.tag-blue {
  background: var(--color-info-bg);
  color: var(--color-info);
}

.tag-green {
  background: var(--color-success-bg);
  color: var(--color-success);
}

.status-warning {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.status-processing {
  background: var(--color-info-bg);
  color: var(--color-info);
}

.status-success {
  background: var(--color-success-bg);
  color: var(--color-success);
}

.status-default {
  background: var(--color-bg-active);
  color: var(--color-text-secondary);
}

.status-error {
  background: var(--color-danger-bg);
  color: var(--color-danger);
}

.action-link {
  color: var(--color-info);
  padding: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 详情弹窗 */
.order-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border);
  margin-bottom: 20px;
}

.order-no {
  font-size: 16px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.detail-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid var(--color-primary);
}

.goods-info {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: var(--color-bg-page);
  border-radius: var(--radius-md);
}

.goods-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: var(--radius-md);
}

.goods-content {
  flex: 1;
}

.goods-name {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.goods-price,
.goods-delivery {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 4px;
}

.total-amount {
  margin-top: 12px;
  text-align: right;
  font-size: 14px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  font-size: 13px;
  color: var(--color-text-primary);
}

.info-item.full {
  grid-column: span 2;
}

.info-item .label {
  color: var(--color-text-secondary);
}

.cancel-reason {
  padding: 12px;
  background: var(--color-danger-bg);
  border-radius: var(--radius-md);
  color: var(--color-danger);
  font-size: 13px;
}
</style>
