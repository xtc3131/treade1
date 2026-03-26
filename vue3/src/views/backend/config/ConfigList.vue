<template>
  <div class="config-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">系统配置</h2>
        <span class="page-desc">管理系统运行参数和配置项</span>
      </div>
    </div>

    <!-- 配置列表 -->
    <div class="config-section">
      <a-table
        :columns="columns"
        :data-source="configList"
        :loading="loading"
        :pagination="false"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'remark'">
            <div class="config-name">
              <SettingOutlined class="config-icon" />
              <span>{{ record.remark }}</span>
            </div>
          </template>
          <template v-if="column.key === 'configKey'">
            <code class="config-key">{{ record.configKey }}</code>
          </template>
          <template v-if="column.key === 'configValue'">
            <div class="value-cell">
              <a-input-number
                v-if="record.editing"
                v-model:value="record.editValue"
                :min="0"
                :max="999999"
                class="value-input"
              />
              <span v-else class="value-text">{{ record.configValue }}</span>
            </div>
          </template>
          <template v-if="column.key === 'updateTime'">
            <span class="time-text">{{ formatTime(record.updateTime) }}</span>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button
                v-if="!record.editing"
                type="link"
                class="action-link"
                @click="handleEdit(record)"
              >
                <EditOutlined /> 编辑
              </a-button>
              <template v-else>
                <a-button
                  type="link"
                  class="action-link success"
                  @click="handleSave(record)"
                  :loading="record.saving"
                >
                  <CheckOutlined /> 保存
                </a-button>
                <a-button
                  type="link"
                  class="action-link danger"
                  @click="handleCancel(record)"
                >
                  <CloseOutlined /> 取消
                </a-button>
              </template>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 配置说明 -->
    <div class="config-tips">
      <div class="tips-title">
        <InfoCircleOutlined /> 配置说明
      </div>
      <ul class="tips-list">
        <li>修改配置后将立即生效，请谨慎操作</li>
        <li>部分配置项修改后可能需要用户重新登录才能看到效果</li>
        <li>如有疑问，请联系技术支持</li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { 
  SettingOutlined, 
  EditOutlined, 
  CheckOutlined, 
  CloseOutlined,
  InfoCircleOutlined
} from '@ant-design/icons-vue'
import { getAllConfigs, updateConfig } from '@/api/ConfigApi'

const loading = ref(false)
const configList = ref([])

const columns = [
  { title: '配置项', key: 'remark', width: 200 },
  { title: '配置键', key: 'configKey', width: 200 },
  { title: '配置值', key: 'configValue', width: 200 },
  { title: '更新时间', key: 'updateTime', width: 180 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

function fetchConfigs() {
  loading.value = true
  getAllConfigs({
    onSuccess: (res) => {
      configList.value = (res || []).map(item => ({
        ...item,
        editing: false,
        editValue: item.configValue,
        saving: false
      }))
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

function handleEdit(record) {
  record.editing = true
  record.editValue = record.configValue
}

function handleCancel(record) {
  record.editing = false
  record.editValue = record.configValue
}

function handleSave(record) {
  if (record.editValue === null || record.editValue === undefined || record.editValue === '') {
    message.warning('配置值不能为空')
    return
  }
  
  record.saving = true
  updateConfig(record.configKey, String(record.editValue), {
    successMsg: '更新成功',
    onSuccess: () => {
      record.configValue = record.editValue
      record.editing = false
      record.saving = false
    },
    onError: () => {
      record.saving = false
    }
  })
}

onMounted(() => {
  fetchConfigs()
})
</script>

<style scoped>
.config-list-page {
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

.config-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: var(--shadow-sm);
}

.config-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.config-icon {
  color: var(--color-primary);
  font-size: 16px;
}

.config-key {
  padding: 2px 8px;
  background: var(--color-bg-hover);
  border-radius: var(--radius-sm);
  font-family: 'Monaco', 'Menlo', monospace;
  font-size: 12px;
  color: var(--color-text-secondary);
}

.value-cell {
  min-width: 120px;
}

.value-input {
  width: 150px;
}

.value-text {
  font-family: var(--font-family-price);
  font-weight: 500;
  color: var(--color-text-primary);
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

.action-link.success {
  color: var(--color-success);
}

.action-link.danger {
  color: var(--color-danger);
}

/* 配置说明 */
.config-tips {
  background: rgba(52, 152, 219, 0.05);
  border-radius: var(--radius-lg);
  padding: 16px 20px;
}

.tips-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-info);
  margin-bottom: 10px;
}

.tips-list {
  margin: 0;
  padding-left: 20px;
}

.tips-list li {
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.8;
}
</style>
