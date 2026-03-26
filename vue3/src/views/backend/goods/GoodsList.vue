<template>
  <div class="goods-list-page">
    <!-- 搜索区域 -->
    <div class="search-card">
      <a-form layout="inline">
        <a-form-item label="分类">
          <a-select
            v-model:value="searchForm.categoryId"
            placeholder="全部分类"
            style="width: 140px"
            allowClear
          >
            <a-select-option v-for="cat in categoryList" :key="cat.id" :value="cat.id">
              {{ cat.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="物品状态">
          <a-select
            v-model:value="searchForm.status"
            placeholder="全部状态"
            style="width: 120px"
            allowClear
          >
            <a-select-option :value="0">在售</a-select-option>
            <a-select-option :value="1">已下架</a-select-option>
            <a-select-option :value="2">已售出</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="审核状态">
          <a-select
            v-model:value="searchForm.auditStatus"
            placeholder="全部"
            style="width: 120px"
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
            style="width: 160px"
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
        :scroll="{ x: 1200 }"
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
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusText(record.status) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'auditStatus'">
            <a-tag :color="getAuditStatusColor(record.auditStatus)">
              {{ getAuditStatusText(record.auditStatus) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'isTop'">
            <a-tag v-if="record.isTop === 1" color="gold">置顶</a-tag>
            <span v-else>-</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="showDetail(record)">查看</a-button>
              <a-button type="link" size="small" @click="handleToggleTop(record)">
                {{ record.isTop === 1 ? '取消置顶' : '置顶' }}
              </a-button>
              <a-popconfirm title="确定删除该物品吗？" @confirm="handleDelete(record)">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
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
          <a-descriptions-item label="浏览量">{{ currentGoods.viewCount }}</a-descriptions-item>
          <a-descriptions-item label="物品状态">
            <a-tag :color="getStatusColor(currentGoods.status)">{{ getStatusText(currentGoods.status) }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="审核状态">
            <a-tag :color="getAuditStatusColor(currentGoods.auditStatus)">{{ getAuditStatusText(currentGoods.auditStatus) }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="是否置顶">
            <a-tag v-if="currentGoods.isTop === 1" color="gold">置顶</a-tag>
            <span v-else>否</span>
          </a-descriptions-item>
          <a-descriptions-item label="发布时间">{{ currentGoods.createTime }}</a-descriptions-item>
          <a-descriptions-item label="物品描述" :span="2">{{ currentGoods.description }}</a-descriptions-item>
        </a-descriptions>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminGoodsList, adminDeleteGoods, toggleGoodsTop } from '@/api/GoodsApi'
import { getCategoryList } from '@/api/CategoryApi'
import { getFullFileUrl } from '@/utils/fileUtils'

const getImageUrl = (path) => getFullFileUrl(path)

const loading = ref(false)
const tableData = ref([])
const categoryList = ref([])
const searchForm = reactive({ categoryId: null, status: null, auditStatus: null, keyword: '' })

const pagination = reactive({
  current: 1, pageSize: 10, total: 0,
  showSizeChanger: true, showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '图片', key: 'images', width: 80 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true, width: 180 },
  { title: '价格', key: 'price', width: 100 },
  { title: '分类', dataIndex: 'categoryName', key: 'categoryName', width: 100 },
  { title: '发布者', dataIndex: 'username', key: 'username', width: 100 },
  { title: '物品状态', key: 'status', width: 90 },
  { title: '审核状态', key: 'auditStatus', width: 90 },
  { title: '置顶', key: 'isTop', width: 70 },
  { title: '浏览量', dataIndex: 'viewCount', key: 'viewCount', width: 80 },
  { title: '发布时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 180, fixed: 'right' }
]

const detailVisible = ref(false)
const currentGoods = ref(null)

onMounted(() => { fetchCategories(); fetchData() })

function fetchCategories() {
  getCategoryList({ onSuccess: (res) => { categoryList.value = res || [] } })
}

function fetchData() {
  loading.value = true
  getAdminGoodsList({
    current: pagination.current, size: pagination.pageSize,
    categoryId: searchForm.categoryId, status: searchForm.status,
    auditStatus: searchForm.auditStatus, keyword: searchForm.keyword || undefined
  }, {
    onSuccess: (res) => { tableData.value = res.records || []; pagination.total = res.total || 0; loading.value = false },
    onError: () => { loading.value = false }
  })
}

function handleSearch() { pagination.current = 1; fetchData() }
function handleReset() { searchForm.categoryId = null; searchForm.status = null; searchForm.auditStatus = null; searchForm.keyword = ''; pagination.current = 1; fetchData() }
function handleTableChange(pag) { pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchData() }
function showDetail(record) { currentGoods.value = record; detailVisible.value = true }
function handleToggleTop(record) { toggleGoodsTop(record.id, { successMsg: record.isTop === 1 ? '已取消置顶' : '已置顶', onSuccess: () => { fetchData() } }) }
function handleDelete(record) { adminDeleteGoods(record.id, { successMsg: '删除成功', onSuccess: () => { fetchData() } }) }
function getStatusText(status) { return { 0: '在售', 1: '已下架', 2: '已售出' }[status] || '未知' }
function getStatusColor(status) { return { 0: 'green', 1: 'default', 2: 'blue' }[status] || 'default' }
function getAuditStatusText(status) { return { 0: '待审核', 1: '已通过', 2: '已拒绝' }[status] || '未知' }
function getAuditStatusColor(status) { return { 0: 'orange', 1: 'green', 2: 'red' }[status] || 'default' }
</script>

<style scoped>
.goods-list-page { display: flex; flex-direction: column; gap: 16px; }
.search-card { background: #fff; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.06); padding: 16px; }
.table-card { background: #fff; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.06); padding: 16px; }
.price { font-family: 'DIN Alternate', sans-serif; font-weight: 600; color: #FF6B35; }
.no-image { width: 56px; height: 56px; background: #f5f5f5; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 12px; color: #999; }
.goods-detail .detail-images { display: flex; flex-wrap: wrap; gap: 8px; }
.goods-detail .no-images { color: #999; padding: 20px; text-align: center; background: #f5f5f5; border-radius: 8px; }
</style>
