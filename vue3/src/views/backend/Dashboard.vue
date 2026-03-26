<template>
  <div class="dashboard-page">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon users">
          <UserOutlined />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalUsers }}</div>
          <div class="stat-label">总用户数</div>
          <div class="stat-extra">今日新增 <span class="highlight">{{ stats.todayNewUsers }}</span></div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon auth">
          <SafetyCertificateOutlined />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.pendingAuth }}</div>
          <div class="stat-label">待审核认证</div>
          <div class="stat-extra">已认证 <span class="highlight">{{ stats.authenticatedUsers }}</span></div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon goods">
          <ShoppingOutlined />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.onSaleGoods }}</div>
          <div class="stat-label">在售物品</div>
          <div class="stat-extra">待审核 <span class="highlight">{{ stats.pendingGoods }}</span></div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon amount">
          <MoneyCollectOutlined />
        </div>
        <div class="stat-content">
          <div class="stat-value price">¥{{ formatAmount(stats.totalAmount) }}</div>
          <div class="stat-label">总交易额</div>
          <div class="stat-extra">已完成 <span class="highlight">{{ stats.completedOrders }}</span> 单</div>
        </div>
      </div>
    </div>

    <!-- 第二行统计 -->
    <div class="stats-grid secondary">
      <div class="stat-card small">
        <div class="stat-icon orders">
          <FileTextOutlined />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalOrders }}</div>
          <div class="stat-label">总订单数</div>
        </div>
      </div>

      <div class="stat-card small">
        <div class="stat-icon feedback">
          <MessageOutlined />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.pendingFeedback }}</div>
          <div class="stat-label">待处理反馈</div>
        </div>
      </div>

      <div class="stat-card small">
        <div class="stat-icon total-goods">
          <AppstoreOutlined />
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalGoods }}</div>
          <div class="stat-label">总物品数</div>
        </div>
      </div>

      <div class="quick-actions-card">
        <div class="actions-title">快捷操作</div>
        <div class="actions-list">
          <a-button type="primary" @click="goTo('/admin/auth')">
            <SafetyCertificateOutlined /> 认证审核
          </a-button>
          <a-button @click="goTo('/admin/goods/audit')">
            <AuditOutlined /> 物品审核
          </a-button>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="chart-header">
          <h3 class="chart-title">近7天订单趋势</h3>
        </div>
        <div ref="orderChartRef" class="chart-container"></div>
      </div>

      <div class="chart-card">
        <div class="chart-header">
          <h3 class="chart-title">近7天用户注册趋势</h3>
        </div>
        <div ref="userChartRef" class="chart-container"></div>
      </div>
    </div>

    <!-- 分布统计 -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="chart-header">
          <h3 class="chart-title">物品分类分布</h3>
        </div>
        <div ref="categoryChartRef" class="chart-container"></div>
      </div>

      <div class="chart-card">
        <div class="chart-header">
          <h3 class="chart-title">订单状态分布</h3>
        </div>
        <div ref="orderStatusChartRef" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { 
  UserOutlined, 
  SafetyCertificateOutlined, 
  ShoppingOutlined, 
  MoneyCollectOutlined,
  FileTextOutlined,
  MessageOutlined,
  AppstoreOutlined,
  AuditOutlined
} from '@ant-design/icons-vue'
import { getDashboardStats } from '@/api/DashboardApi'

const router = useRouter()
const loading = ref(false)

const orderChartRef = ref(null)
const userChartRef = ref(null)
const categoryChartRef = ref(null)
const orderStatusChartRef = ref(null)

let orderChart = null
let userChart = null
let categoryChart = null
let orderStatusChart = null

const stats = reactive({
  totalUsers: 0,
  todayNewUsers: 0,
  pendingAuth: 0,
  authenticatedUsers: 0,
  totalGoods: 0,
  pendingGoods: 0,
  onSaleGoods: 0,
  totalOrders: 0,
  todayOrders: 0,
  completedOrders: 0,
  totalAmount: 0,
  pendingFeedback: 0,
  orderTrend: [],
  userTrend: [],
  categoryStats: [],
  orderStatusStats: []
})

onMounted(() => {
  fetchStats()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (orderChart) orderChart.dispose()
  if (userChart) userChart.dispose()
  if (categoryChart) categoryChart.dispose()
  if (orderStatusChart) orderStatusChart.dispose()
})

function handleResize() {
  if (orderChart) orderChart.resize()
  if (userChart) userChart.resize()
  if (categoryChart) categoryChart.resize()
  if (orderStatusChart) orderStatusChart.resize()
}

function formatAmount(amount) {
  if (!amount) return '0.00'
  return Number(amount).toFixed(2)
}

function fetchStats() {
  loading.value = true
  getDashboardStats({
    onSuccess: (res) => {
      Object.assign(stats, res)
      loading.value = false
      nextTick(() => {
        initCharts()
      })
    },
    onError: () => {
      loading.value = false
    }
  })
}

function initCharts() {
  initOrderTrendChart()
  initUserTrendChart()
  initCategoryChart()
  initOrderStatusChart()
}

function initOrderTrendChart() {
  if (!orderChartRef.value) return
  if (orderChart) orderChart.dispose()
  
  orderChart = echarts.init(orderChartRef.value)
  const dates = stats.orderTrend.map(item => item.date)
  const counts = stats.orderTrend.map(item => item.count)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#E8E8E8',
      borderWidth: 1,
      textStyle: { color: '#2C3E50' },
      formatter: '{b}<br/>订单数: {c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: '#E8E8E8' } },
      axisLabel: { color: '#7F8C8D' }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#F0F0F0' } },
      axisLabel: { color: '#7F8C8D' }
    },
    series: [{
      name: '订单数',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { color: '#3498DB', width: 3 },
      itemStyle: { color: '#3498DB' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(52, 152, 219, 0.2)' },
          { offset: 1, color: 'rgba(52, 152, 219, 0.02)' }
        ])
      },
      data: counts
    }]
  }
  orderChart.setOption(option)
}

function initUserTrendChart() {
  if (!userChartRef.value) return
  if (userChart) userChart.dispose()
  
  userChart = echarts.init(userChartRef.value)
  const dates = stats.userTrend.map(item => item.date)
  const counts = stats.userTrend.map(item => item.count)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#E8E8E8',
      borderWidth: 1,
      textStyle: { color: '#2C3E50' },
      formatter: '{b}<br/>注册数: {c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: '#E8E8E8' } },
      axisLabel: { color: '#7F8C8D' }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#F0F0F0' } },
      axisLabel: { color: '#7F8C8D' }
    },
    series: [{
      name: '注册数',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { color: '#2ECC71', width: 3 },
      itemStyle: { color: '#2ECC71' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(46, 204, 113, 0.2)' },
          { offset: 1, color: 'rgba(46, 204, 113, 0.02)' }
        ])
      },
      data: counts
    }]
  }
  userChart.setOption(option)
}

function initCategoryChart() {
  if (!categoryChartRef.value) return
  if (categoryChart) categoryChart.dispose()
  
  categoryChart = echarts.init(categoryChartRef.value)
  const data = stats.categoryStats.map(item => ({
    name: item.name,
    value: item.count
  }))
  
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: '#fff',
      borderColor: '#E8E8E8',
      borderWidth: 1,
      textStyle: { color: '#2C3E50' },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#7F8C8D' }
    },
    color: ['#FF6B35', '#3498DB', '#2ECC71', '#F39C12', '#9B59B6', '#1ABC9C'],
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: '500'
        }
      },
      labelLine: { show: false },
      data: data
    }]
  }
  categoryChart.setOption(option)
}

function initOrderStatusChart() {
  if (!orderStatusChartRef.value) return
  if (orderStatusChart) orderStatusChart.dispose()
  
  orderStatusChart = echarts.init(orderStatusChartRef.value)
  const colorMap = {
    '待支付': '#F39C12',
    '待收货': '#3498DB',
    '已完成': '#2ECC71',
    '已取消': '#BDC3C7'
  }
  const data = stats.orderStatusStats.map(item => ({
    name: item.name,
    value: item.count,
    itemStyle: { color: colorMap[item.name] || '#3498DB' }
  }))
  
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: '#fff',
      borderColor: '#E8E8E8',
      borderWidth: 1,
      textStyle: { color: '#2C3E50' },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#7F8C8D' }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: '500'
        }
      },
      labelLine: { show: false },
      data: data
    }]
  }
  orderStatusChart.setOption(option)
}

function goTo(path) {
  router.push(path)
}
</script>

<style scoped>
.dashboard-page {
  padding: 0;
}

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.stats-grid.secondary {
  margin-bottom: var(--spacing-xl);
}

.stat-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-xl);
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-lg);
}

.stat-card.small {
  padding: var(--spacing-lg);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  flex-shrink: 0;
}

.stat-card.small .stat-icon {
  width: 40px;
  height: 40px;
  font-size: 18px;
}

.stat-icon.users {
  background: var(--color-info-bg);
  color: var(--color-info);
}

.stat-icon.auth {
  background: var(--color-warning-bg);
  color: var(--color-warning);
}

.stat-icon.goods {
  background: var(--color-success-bg);
  color: var(--color-success);
}

.stat-icon.amount {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.stat-icon.orders {
  background: #F3E8FF;
  color: #9333EA;
}

.stat-icon.feedback {
  background: #FCE7F3;
  color: #DB2777;
}

.stat-icon.total-goods {
  background: #CCFBF1;
  color: #0D9488;
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-family: var(--font-family-price);
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--color-text-primary);
  line-height: 1.2;
}

.stat-card.small .stat-value {
  font-size: var(--font-size-2xl);
}

.stat-value.price {
  color: var(--color-primary);
}

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.stat-extra {
  font-size: var(--font-size-xs);
  color: var(--color-text-placeholder);
  margin-top: var(--spacing-sm);
}

.stat-extra .highlight {
  color: var(--color-primary);
  font-weight: var(--font-weight-medium);
}

/* 快捷操作卡片 */
.quick-actions-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-lg);
}

.actions-title {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-md);
}

.actions-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

/* 图表区域 */
.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.chart-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-lg);
}

.chart-header {
  margin-bottom: var(--spacing-md);
}

.chart-title {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-primary);
  margin: 0;
}

.chart-container {
  height: 280px;
  width: 100%;
}

/* 响应式 */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .charts-row {
    grid-template-columns: 1fr;
  }
}
</style>
