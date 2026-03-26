<template>
  <div class="goods-audit-page">
    <!-- 搜索区域 -->
    <div class="search-card">
      <a-form layout="inline">
        <a-form-item label="审核状态">
          <a-select
            v-model:value="searchForm.auditStatus"
            placeholder="全部状态"
            style="width: 140px"
            allowClear
          >
            <a-select-option :value="0">待审核</a-select-option>
            <a-select-option :value="1">已通过</a-select-option>
            <a-select-option :value="2">已拒绝</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="关键词">
          <a-input
            v-model:value="searchForm.keyword"
            placeholder="搜索标题"
            style="width: 200px"
            allowClear
            @pressEnter="handleSearch"
          />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">搜索</a-button>
            <a-button @click="handleReset">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <a-table
        :columns="columns"
        :data-source="tableData"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'images'">
            <a-image
              v-if="record.images && record.images.length > 0"
              :src="getImageUrl(record.images[0])"
              :width="56"
              :height="56"
              style="border-radius: 6px; object-fit: cover"
            />
            <div v-else class="no-image">无图</div>
          </template>
          <template v-else-if="column.key === 'price'">
            <span class="price">¥{{ record.price?.toFixed(2) }}</span>
          </template>
          <template v-else-if="column.key === 'auditStatus'">
            <a-tag :color="getAuditStatusColor(record.auditStatus)">
              {{ getAuditStatusText(record.auditStatus) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="showDetail(record)">查看</a-button>
              <template v-if="record.auditStatus === 0">
                <a-button type="link" size="small" style="color: #2ECC71" @click="handleApprove(record)">通过</a-button>
                <a-button type="link" size="small" danger @click="showRejectModal(record)">拒绝</a-button>
              </template>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 物品详情弹窗 -->
    <a-modal v-model:open="detailVisible" title="物品详情" width="700px" :footer="null">
      <div v-if="currentGoods" class="goods-detail">
        <div class="detail-images">
          <a-image-preview-group>
            <a-image
              v-for="(img, index) in currentGoods.images"
              :key="index"
              :src="getImageUrl(img)"
              :width="100"
              :height="100"
              style="object-fit: cover; margin-right: 8px; border-radius: 8px"
            />
          </a-image-preview-group>
          <div v-if="!currentGoods.images?.length" class="no-images">暂无图片</div>
        </div>
        <a-descriptions :column="2" bordered size="small" style="margin-top: 16px">
          <a-descriptions-item label="物品标题" :span="2">{{ currentGoods.title }}</a-descriptions-item>
          <a-descriptions-item label="价格">¥{{ currentGoods.price?.toFixed(2) }}</a-descriptions-item>
          <a-descriptions-item label="分类">{{ currentGoods.categoryName }}</a-descriptions-item>
          <a-descriptions-item label="发布者">{{ currentGoods.username }}</a-descriptions-item>
          <a-descriptions-item label="学院">{{ currentGoods.college }}</a-descriptions-item>
          <a-descriptions-item label="取货地址" :span="2">{{ currentGoods.pickupAddress }}</a-descriptions-item>
          <a-descriptions-item label="支持配送">{{ currentGoods.supportDelivery ? '是' : '否' }}</a-descriptions-item>
          <a-descriptions-item label="审核状态">
            <a-tag :color="getAuditStatusColor(currentGoods.auditStatus)">{{ getAuditStatusText(currentGoods.auditStatus) }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="发布时间" :span="2">{{ currentGoods.createTime }}</a-descriptions-item>
          <a-descriptions-item label="物品描述" :span="2">{{ currentGoods.description }}</a-descriptions-item>
        </a-descriptions>
      </div>
    </a-modal>

    <!-- 拒绝原因弹窗 -->
    <a-modal v-model:open="rejectVisible" title="拒绝审核" @ok="handleReject" @cancel="rejectVisible = false">
      <a-form layout="vertical">
        <a-form-item label="拒绝原因" required>
          <a-textarea v-model:value="rejectReason" placeholder="请输入拒绝原因" :rows="4" :maxlength="200" showCount />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { getAuditGoodsList, auditGoods } from '@/api/GoodsApi'
import { getFullFileUrl } from '@/utils/fileUtils'

const getImageUrl = (path) => getFullFileUrl(path)

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ auditStatus: null, keyword: '' })

const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '图片', key: 'images', width: 80 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '价格', key: 'price', width: 100 },
  { title: '分类', dataIndex: 'categoryName', key: 'categoryName', width: 100 },
  { title: '发布者', dataIndex: 'username', key: 'username', width: 100 },
  { title: '审核状态', key: 'auditStatus', width: 100 },
  { title: '发布时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 160, fixed: 'right' }
]

const detailVisible = ref(false)
const currentGoods = ref(null)
const rejectVisible = ref(false)
const rejectReason = ref('')
const rejectingGoods = ref(null)

onMounted(() => { fetchData() })

function fetchData() {
  loading.value = true
  getAuditGoodsList({
    current: pagination.current, size: pagination.pageSize,
    auditStatus: searchForm.auditStatus, keyword: searchForm.keyword || undefined
  }, {
    onSuccess: (res) => { tableData.value = res.records || []; pagination.total = res.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

function handleSearch() { pagination.current = 1; fetchData() }
function handleReset() { searchForm.auditStatus = null; searchForm.keyword = ''; pagination.current = 1; fetchData() }
function handleTableChange(pag) { pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchData() }
function showDetail(record) { currentGoods.value = record; detailVisible.value = true }

function handleApprove(record) {
  Modal.confirm({
    title: '确认通过',
    content: `确定通过物品「${record.title}」的审核吗？`,
    onOk() {
      auditGoods(record.id, { approved: true }, { successMsg: '审核通过', onSuccess: () => { fetchData() } })
    }
  })
}

function showRejectModal(record) { rejectingGoods.value = record; rejectReason.value = ''; rejectVisible.value = true }

function handleReject() {
  if (!rejectReason.value.trim()) { message.warning('请输入拒绝原因'); return }
  auditGoods(rejectingGoods.value.id, { approved: false, rejectReason: rejectReason.value }, {
    successMsg: '已拒绝', onSuccess: () => { rejectVisible.value = false; fetchData() }
  })
}

function getAuditStatusText(status) { return { 0: '待审核', 1: '已通过', 2: '已拒绝' }[status] || '未知' }
function getAuditStatusColor(status) { return { 0: 'orange', 1: 'green', 2: 'red' }[status] || 'default' }
</script>

<style scoped>
.goods-audit-page { display: flex; flex-direction: column; gap: 16px; }
.search-card { background: #fff; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.06); padding: 16px; }
.table-card { background: #fff; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.06); padding: 16px; }
.price { font-family: 'DIN Alternate', sans-serif; font-weight: 600; color: #FF6B35; }
.no-image { width: 56px; height: 56px; background: #f5f5f5; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 12px; color: #999; }
.goods-detail .detail-images { display: flex; flex-wrap: wrap; gap: 8px; }
.goods-detail .no-images { color: #999; padding: 20px; text-align: center; background: #f5f5f5; border-radius: 8px; }
</style>
