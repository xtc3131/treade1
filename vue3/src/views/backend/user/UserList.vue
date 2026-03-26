<template>
  <div class="user-list-page">
    <!-- 搜索区域 -->
    <div class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="用户名">
          <a-input 
            v-model:value="searchForm.username" 
            placeholder="请输入用户名" 
            allow-clear 
            style="width: 160px"
          />
        </a-form-item>
        <a-form-item label="邮箱">
          <a-input 
            v-model:value="searchForm.email" 
            placeholder="请输入邮箱" 
            allow-clear 
            style="width: 180px"
          />
        </a-form-item>
        <a-form-item label="用户类型">
          <a-select 
            v-model:value="searchForm.userType" 
            placeholder="全部" 
            allow-clear 
            style="width: 120px"
          >
            <a-select-option value="USER">普通用户</a-select-option>
            <a-select-option value="ADMIN">管理员</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="状态">
          <a-select 
            v-model:value="searchForm.status" 
            placeholder="全部" 
            allow-clear 
            style="width: 100px"
          >
            <a-select-option value="1">正常</a-select-option>
            <a-select-option value="0">禁用</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">
              <SearchOutlined /> 查询
            </a-button>
            <a-button @click="handleReset">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar" v-if="selectedRowKeys.length > 0">
      <a-alert type="info" show-icon>
        <template #message>
          已选择 <span class="selected-count">{{ selectedRowKeys.length }}</span> 项
          <a-button type="link" size="small" @click="selectedRowKeys = []">取消选择</a-button>
        </template>
      </a-alert>
      <a-button type="primary" danger @click="handleBatchDelete">
        <DeleteOutlined /> 批量删除
      </a-button>
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <a-table
        :columns="columns"
        :data-source="userList"
        :loading="loading"
        :pagination="pagination"
        :row-selection="{ selectedRowKeys, onChange: onSelectChange }"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'avatar'">
            <a-avatar :size="36" class="user-avatar">
              {{ record.username?.charAt(0)?.toUpperCase() }}
            </a-avatar>
          </template>
          <template v-if="column.key === 'userType'">
            <span :class="['type-tag', record.userType === 'ADMIN' ? 'admin' : 'user']">
              {{ record.userType === 'ADMIN' ? '管理员' : '普通用户' }}
            </span>
          </template>
          <template v-if="column.key === 'status'">
            <span :class="['status-dot', record.status === '1' ? 'active' : 'disabled']"></span>
            {{ record.status === '1' ? '正常' : '禁用' }}
          </template>
          <template v-if="column.key === 'createTime'">
            {{ formatDate(record.createTime) }}
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button 
                v-if="record.status === '1'" 
                type="link" 
                size="small" 
                danger
                @click="handleToggleStatus(record, '0')"
              >
                禁用
              </a-button>
              <a-button 
                v-else 
                type="link" 
                size="small"
                class="enable-btn"
                @click="handleToggleStatus(record, '1')"
              >
                启用
              </a-button>
              <a-button type="link" size="small" @click="handleResetPassword(record)">
                重置密码
              </a-button>
              <a-popconfirm
                title="确定删除该用户吗？"
                @confirm="handleDelete(record.id)"
              >
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 重置密码弹窗 -->
    <a-modal
      v-model:open="resetPasswordVisible"
      title="重置密码"
      @ok="handleResetPasswordSubmit"
      @cancel="resetPasswordVisible = false"
      :confirmLoading="resetLoading"
    >
      <a-form :model="resetForm" layout="vertical">
        <a-form-item label="用户">
          <a-input :value="resetForm.username" disabled />
        </a-form-item>
        <a-form-item label="新密码" required>
          <a-input-password v-model:value="resetForm.newPassword" placeholder="请输入新密码" />
        </a-form-item>
        <a-form-item label="确认密码" required>
          <a-input-password v-model:value="resetForm.confirmPassword" placeholder="请再次输入新密码" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { SearchOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import { getUserPage, deleteUser, updateUserStatus, adminResetPassword, batchDeleteUsers } from '@/api/UserApi'

const searchForm = reactive({
  username: '',
  email: '',
  userType: undefined,
  status: undefined
})

const userList = ref([])
const loading = ref(false)
const selectedRowKeys = ref([])

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

const resetPasswordVisible = ref(false)
const resetLoading = ref(false)
const resetForm = reactive({
  userId: null,
  username: '',
  newPassword: '',
  confirmPassword: ''
})

const columns = [
  { title: '头像', key: 'avatar', width: 70 },
  { title: '用户名', dataIndex: 'username', key: 'username' },
  { title: '邮箱', dataIndex: 'email', key: 'email', ellipsis: true },
  { title: '手机号', dataIndex: 'phone', key: 'phone' },
  { title: '用户类型', key: 'userType', width: 100 },
  { title: '状态', key: 'status', width: 90 },
  { title: '注册时间', key: 'createTime', width: 110 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' }
]

const fetchUserList = () => {
  loading.value = true
  const params = {
    username: searchForm.username || undefined,
    email: searchForm.email || undefined,
    userType: searchForm.userType || undefined,
    status: searchForm.status || undefined,
    currentPage: pagination.current,
    size: pagination.pageSize
  }

  getUserPage(params, {
    onSuccess: (res) => {
      userList.value = res.records || []
      pagination.total = res.total || 0
      loading.value = false
    },
    onError: () => {
      loading.value = false
    }
  })
}

const handleSearch = () => {
  pagination.current = 1
  fetchUserList()
}

const handleReset = () => {
  searchForm.username = ''
  searchForm.email = ''
  searchForm.userType = undefined
  searchForm.status = undefined
  pagination.current = 1
  fetchUserList()
}

const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchUserList()
}

const onSelectChange = (keys) => {
  selectedRowKeys.value = keys
}

const handleToggleStatus = (record, status) => {
  const statusText = status === '1' ? '启用' : '禁用'
  updateUserStatus(record.id, status, {
    successMsg: `${statusText}成功`,
    onSuccess: () => {
      fetchUserList()
    }
  })
}

const handleResetPassword = (record) => {
  resetForm.userId = record.id
  resetForm.username = record.username
  resetForm.newPassword = ''
  resetForm.confirmPassword = ''
  resetPasswordVisible.value = true
}

const handleResetPasswordSubmit = () => {
  if (!resetForm.newPassword) {
    message.error('请输入新密码')
    return
  }
  if (resetForm.newPassword.length < 6) {
    message.error('密码长度不能少于6位')
    return
  }
  if (resetForm.newPassword !== resetForm.confirmPassword) {
    message.error('两次输入的密码不一致')
    return
  }

  resetLoading.value = true
  adminResetPassword(resetForm.userId, resetForm.newPassword, {
    successMsg: '密码重置成功',
    onSuccess: () => {
      resetLoading.value = false
      resetPasswordVisible.value = false
    },
    onError: () => {
      resetLoading.value = false
    }
  })
}

const handleDelete = (id) => {
  deleteUser(id, {
    successMsg: '删除成功',
    onSuccess: () => {
      fetchUserList()
    }
  })
}

const handleBatchDelete = () => {
  Modal.confirm({
    title: '确认删除',
    content: `确定删除选中的 ${selectedRowKeys.value.length} 个用户吗？`,
    onOk: () => {
      batchDeleteUsers(selectedRowKeys.value, {
        successMsg: '批量删除成功',
        onSuccess: () => {
          selectedRowKeys.value = []
          fetchUserList()
        }
      })
    }
  })
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  fetchUserList()
})
</script>

<style scoped>
.user-list-page {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

/* 搜索卡片 */
.search-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-lg);
}

/* 操作栏 */
.action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-md) var(--spacing-lg);
}

.selected-count {
  color: var(--color-primary);
  font-weight: var(--font-weight-semibold);
}

/* 表格卡片 */
.table-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: var(--spacing-lg);
}

/* 用户头像 */
.user-avatar {
  background: var(--color-primary);
  color: #fff;
  font-weight: var(--font-weight-medium);
}

/* 类型标签 */
.type-tag {
  padding: 2px 8px;
  border-radius: var(--radius-xs);
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-medium);
}

.type-tag.admin {
  background: var(--color-info-bg);
  color: var(--color-info);
}

.type-tag.user {
  background: var(--color-bg-active);
  color: var(--color-text-secondary);
}

/* 状态点 */
.status-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  margin-right: 6px;
}

.status-dot.active {
  background: var(--color-success);
}

.status-dot.disabled {
  background: var(--color-danger);
}

/* 启用按钮 */
.enable-btn {
  color: var(--color-success);
}

.enable-btn:hover {
  color: var(--color-success-light);
}
</style>
