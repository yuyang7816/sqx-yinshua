<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { getAppUserInfo } from '@/api/modules/app-user'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { resolveImageUrl } from '@/utils/tool'
import { useNotifyStore } from '@/stores/notify'

const notifyStore = useNotifyStore()

const loading = ref(false)
const detailLoading = ref(false)
const userLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const orderType = ref(null)
const orderStatus = ref(null)
const logisticsStatus = ref(null)
const orderNo = ref('')
const userPhone = ref('')
const userNickname = ref('')
const detailVisible = ref(false)
const userVisible = ref(false)
const detail = ref(null)
const userDetail = ref(null)
const remark = ref('')
const shipForm = ref({
  logisticsCompany: '',
  logisticsNo: '',
})
const printMakingStatus = ref('pending_make')
const isUpdatingPrintStatus = ref(false)
const isShipping = ref(false)
const logisticsVisible = ref(false)
const logisticsLoading = ref(false)
const logisticsInfo = ref(null)
const shipSectionRef = ref(null)

const canQueryLogistics = detail => {
  if (!detail || detail.orderType !== 'print') {
    return false
  }
  return ['doing', 'shipped', 'completed', 'done'].includes(detail.orderStatus)
}

const hasRepairImages = item => !!(item?.beforeImage || item?.afterImage)

const statusTextMap = {
  pending_pay: '待支付',
  doing: '制作中',
  shipped: '已发货',
  completed: '已收货',
  done: '已完成',
  canceled: '已取消',
  refunded: '已退款',
}

const printMakingStatusOptions = [
  { label: '待制作', value: 'pending_make' },
  { label: '冲印中', value: 'printing' },
  { label: '包装中', value: 'packaging' },
]

function formatStatus(row) {
  return row.statusText || statusTextMap[row.orderStatus] || row.orderStatus
}

function getStatusTagType(row) {
  const status = row.orderStatus
  if (status === 'pending_pay') return 'warning'
  if (status === 'doing' || status === 'processing') return 'primary'
  if (status === 'shipped') return 'info'
  if (status === 'completed' || status === 'done') return 'success'
  if (status === 'canceled') return 'danger'
  if (status === 'refunded') return 'danger'
  return 'info'
}

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function formatUserStatus(status) {
  return status === 1 ? '正常' : status === 2 ? '禁用' : '-'
}

function formatVipFlag(value) {
  return value === 1 ? '是' : '否'
}

function buildQueryParams() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    orderType: orderType.value || undefined,
    orderStatus: orderStatus.value || undefined,
    logisticsStatus: logisticsStatus.value || undefined,
    orderNo: orderNo.value.trim() || undefined,
    userPhone: userPhone.value.trim() || undefined,
    userNickname: userNickname.value.trim() || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/order/page', buildQueryParams())
      .then(resolveBusinessResponse)
      .then(resolvePageData)
    tableData.value = data.list
    total.value = data.total
    await notifyStore.refresh()
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  orderType.value = null
  orderStatus.value = null
  logisticsStatus.value = null
  orderNo.value = ''
  userPhone.value = ''
  userNickname.value = ''
  pageNum.value = 1
  loadData()
}

async function openUserDetail(row) {
  if (!row.userId) return
  userVisible.value = true
  userLoading.value = true
  userDetail.value = null
  try {
    userDetail.value = await getAppUserInfo(row.userId)
  } finally {
    userLoading.value = false
  }
}

function canShip(row) {
  return row.orderType === 'print' && row.orderStatus === 'doing'
}

async function openDetail(row, options = {}) {
  detailVisible.value = true
  detailLoading.value = true
  remark.value = ''
  shipForm.value = { logisticsCompany: '', logisticsNo: '' }
  try {
    detail.value = await post('admin/photo/order/info', { id: row.id }).then(resolveBusinessResponse)
    remark.value = detail.value.remark || ''
    shipForm.value.logisticsCompany = detail.value.logisticsCompany || ''
    shipForm.value.logisticsNo = detail.value.logisticsNo || ''
    printMakingStatus.value = detail.value.logisticsStatus || 'pending_make'
    if (options.shipFocus) {
      await nextTick()
      shipSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
  } finally {
    detailLoading.value = false
  }
}

async function updatePrintMakingStatus() {
  if (!detail.value?.id || !printMakingStatus.value) return
  isUpdatingPrintStatus.value = true
  try {
    await post('admin/photo/order/printStatus', {
      id: detail.value.id,
      logisticsStatus: printMakingStatus.value,
    }).then(resolveBusinessResponse)
    ElMessage.success('制作状态已更新')
    await openDetail({ id: detail.value.id })
    await loadData()
  } finally {
    isUpdatingPrintStatus.value = false
  }
}

async function shipPrintOrder() {
  if (!detail.value?.id) return
  if (!shipForm.value.logisticsCompany.trim() || !shipForm.value.logisticsNo.trim()) {
    ElMessage.warning('请填写物流公司和物流单号')
    return
  }
  isShipping.value = true
  try {
    await post('admin/photo/order/ship', {
      id: detail.value.id,
      logisticsCompany: shipForm.value.logisticsCompany.trim(),
      logisticsNo: shipForm.value.logisticsNo.trim(),
    }).then(resolveBusinessResponse)
    ElMessage.success('发货信息已提交')
    await openDetail({ id: detail.value.id })
    await loadData()
  } finally {
    isShipping.value = false
  }
}

async function completeOrder() {
  if (!detail.value?.id) return
  await ElMessageBox.confirm('确认将该订单标记为已完成？', '提示')
  await post('admin/photo/order/complete', { id: detail.value.id }).then(resolveBusinessResponse)
  ElMessage.success('订单已完结')
  await openDetail({ id: detail.value.id })
  await loadData()
}

async function closeOrder() {
  if (!detail.value?.id) return
  await ElMessageBox.confirm('确认关闭该待支付订单？', '提示')
  await post('admin/photo/order/close', { id: detail.value.id }).then(resolveBusinessResponse)
  ElMessage.success('订单已关闭')
  await openDetail({ id: detail.value.id })
  await loadData()
}

const canRefundOrder = detail => {
  if (!detail || detail.orderStatus === 'pending_pay' || detail.orderStatus === 'canceled' || detail.orderStatus === 'refunded') {
    return false
  }
  if (detail.refundApplyStatus === 'pending') {
    return false
  }
  return ['paid', 'doing', 'shipped', 'completed', 'done'].includes(detail.orderStatus)
}

async function refundOrder() {
  if (!detail.value?.id) return
  const { value } = await ElMessageBox.prompt('请输入退款原因（可选）', '订单退款', {
    confirmButtonText: '确认退款',
    cancelButtonText: '取消',
    inputPlaceholder: '例如：用户申请退款',
  })
  await post('admin/photo/order/refund', {
    id: detail.value.id,
    reason: value?.trim() || '',
    refundToBalance: detail.value.payChannel === 'balance',
  }).then(resolveBusinessResponse)
  ElMessage.success('退款已完成')
  await openDetail({ id: detail.value.id })
  await loadData()
}

async function saveRemark() {
  if (!detail.value?.id || !remark.value.trim()) {
    ElMessage.warning('请输入备注')
    return
  }
  await post('admin/photo/order/remark', {
    id: detail.value.id,
    remark: remark.value.trim(),
  }).then(resolveBusinessResponse)
  ElMessage.success('备注已保存')
  await openDetail({ id: detail.value.id })
}

async function queryLogistics() {
  if (!detail.value?.id) return
  logisticsVisible.value = true
  logisticsLoading.value = true
  logisticsInfo.value = null
  try {
    logisticsInfo.value = await post('admin/photo/order/logistics', { id: detail.value.id }).then(resolveBusinessResponse)
  } catch (error) {
    ElMessage.error(error?.message || '查询物流失败')
  } finally {
    logisticsLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>业务订单</strong></template>
    <el-form inline>
      <el-form-item label="订单号">
        <el-input v-model="orderNo" clearable placeholder="请输入订单号" style="width: 200px;" />
      </el-form-item>
      <el-form-item label="订单类型">
        <el-select v-model="orderType" clearable placeholder="全部" style="width: 140px;">
          <el-option label="修复订单" value="repair" />
          <el-option label="冲印订单" value="print" />
        </el-select>
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="orderStatus" clearable placeholder="全部" style="width: 140px;">
          <el-option label="待支付" value="pending_pay" />
          <el-option label="制作中" value="doing" />
          <el-option label="已发货" value="shipped" />
          <el-option label="已收货" value="completed" />
          <el-option label="已完成" value="done" />
          <el-option label="已取消" value="canceled" />
          <el-option label="已退款" value="refunded" />
        </el-select>
      </el-form-item>
      <el-form-item label="制作状态">
        <el-select v-model="logisticsStatus" clearable placeholder="全部" style="width: 140px;">
          <el-option label="待制作" value="pending_make" />
          <el-option label="冲印中" value="printing" />
          <el-option label="包装中" value="packaging" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户名">
        <el-input v-model="userNickname" clearable placeholder="请输入用户名" style="width: 160px;" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="userPhone" clearable placeholder="请输入手机号" style="width: 160px;" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="id" label="订单ID" width="90" />
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="userName" label="用户昵称" min-width="120">
        <template #default="{ row }">
          <el-button
            v-if="row.userId && row.userName"
            link
            type="primary"
            @click="openUserDetail(row)"
          >
            {{ row.userName }}
          </el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="用户手机号" min-width="130">
        <template #default="{ row }">{{ row.userPhone || '-' }}</template>
      </el-table-column>
      <el-table-column prop="orderTypeText" label="类型" width="100" />
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column label="修复前" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.beforeImage"
            :src="resolveImageUrl(row.beforeImage)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.beforeImage)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="修复后" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.afterImage"
            :src="resolveImageUrl(row.afterImage)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.afterImage)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="payAmount" label="实付金额" width="100">
        <template #default="{ row }">¥{{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row)" effect="dark" class="status-tag">
            {{ formatStatus(row) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton type="primary" @click="openDetail(row)">详情</TableActionButton>
            <TableActionButton v-if="canShip(row)" type="warning" @click="openDetail(row, { shipFocus: true })">
              去发货
            </TableActionButton>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
  </el-card>

  <el-drawer v-model="detailVisible" title="订单详情" size="560px">
    <div v-loading="detailLoading">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="用户昵称">
            <el-button
              v-if="detail.userId && detail.userName"
              link
              type="primary"
              @click="openUserDetail(detail)"
            >
              {{ detail.userName }}
            </el-button>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="用户手机号">{{ detail.userPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ detail.orderTypeText || detail.orderType }}</el-descriptions-item>
          <el-descriptions-item label="标题">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥{{ detail.payAmount }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(detail)" effect="dark" class="status-tag">
              {{ detail.statusText || detail.orderStatus }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付渠道">{{ detail.payChannel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="修复记录ID">{{ detail.recordId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ detail.payTime || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="hasRepairImages(detail)" class="block-section">
          <div class="block-title">修复前后对比</div>
          <div class="compare-images">
            <div class="compare-item">
              <span class="compare-label">修复前</span>
              <el-image
                v-if="detail.beforeImage"
                :src="resolveImageUrl(detail.beforeImage)"
                fit="cover"
                class="compare-image"
                :preview-src-list="[resolveImageUrl(detail.beforeImage), resolveImageUrl(detail.afterImage)].filter(Boolean)"
                preview-teleported
              />
              <span v-else>-</span>
            </div>
            <div class="compare-item">
              <span class="compare-label">修复后</span>
              <el-image
                v-if="detail.afterImage"
                :src="resolveImageUrl(detail.afterImage)"
                fit="cover"
                class="compare-image"
                :preview-src-list="[resolveImageUrl(detail.beforeImage), resolveImageUrl(detail.afterImage)].filter(Boolean)"
                :initial-index="1"
                preview-teleported
              />
              <span v-else>-</span>
            </div>
          </div>
        </div>

        <div v-if="detail.orderType === 'print'" class="block-section">
          <div class="block-title">冲印与收货信息</div>
          <el-descriptions :column="1" border>
            <el-descriptions-item v-if="detail.printItemCount > 1" label="照片数量">共 {{ detail.printItemCount }} 张</el-descriptions-item>
            <el-descriptions-item label="冲印规格">{{ detail.printSpec || '-' }}</el-descriptions-item>
            <el-descriptions-item label="收货人">{{ detail.receiverName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ detail.receiverPhone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="收货地址">{{ detail.fullAddress || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-table v-if="detail.printItems?.length" :data="detail.printItems" size="small" style="margin-top: 12px;">
            <el-table-column label="照片" min-width="180">
              <template #default="{ row }">
                <div class="print-item-cell">
                  <el-image
                    v-if="row.afterImage || row.beforeImage"
                    :src="resolveImageUrl(row.afterImage || row.beforeImage)"
                    fit="cover"
                    style="width: 48px; height: 48px; border-radius: 6px;"
                  />
                  <span>{{ row.recordTitle || `记录#${row.repairRecordId}` }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="规格" prop="itemSpec" min-width="120" />
            <el-table-column label="数量" prop="printQuantity" width="80" />
          </el-table>
        </div>

        <div v-if="detail.timeline?.length" class="block-section">
          <div class="block-title">状态时间线</div>
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in detail.timeline"
              :key="index"
              :timestamp="item.time"
              :type="item.done ? 'success' : 'info'"
            >
              {{ item.title }}
            </el-timeline-item>
          </el-timeline>
        </div>

        <div v-if="detail.orderType === 'print' && detail.orderStatus === 'doing'" class="block-section">
          <div class="block-title">制作状态</div>
          <el-form label-width="88px">
            <el-form-item label="当前状态">
              <el-tag type="primary">{{ detail.logisticsStatusText || detail.statusText || '制作中' }}</el-tag>
            </el-form-item>
            <el-form-item label="更新状态">
              <el-select v-model="printMakingStatus" style="width: 180px;">
                <el-option
                  v-for="item in printMakingStatusOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
              <el-button
                class="action-btn"
                type="primary"
                :loading="isUpdatingPrintStatus"
                @click="updatePrintMakingStatus"
              >
                保存制作状态
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <div v-if="detail.orderType === 'print' && detail.orderStatus === 'doing'" ref="shipSectionRef" class="block-section">
          <div class="block-title">填写发货信息</div>
          <el-form label-width="88px">
            <el-form-item label="物流公司">
              <el-input v-model="shipForm.logisticsCompany" placeholder="如：顺丰速运" />
            </el-form-item>
            <el-form-item label="物流单号">
              <el-input v-model="shipForm.logisticsNo" placeholder="请输入快递单号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="isShipping" @click="shipPrintOrder">确认发货</el-button>
              <el-button @click="queryLogistics">查询物流进度</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div v-if="detail.orderType === 'print' && detail.logisticsNo" class="block-section">
          <div class="block-title">物流信息</div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="物流公司">{{ detail.logisticsCompany || '-' }}</el-descriptions-item>
            <el-descriptions-item label="物流单号">{{ detail.logisticsNo }}</el-descriptions-item>
            <el-descriptions-item label="物流状态">{{ detail.logisticsStatusText || detail.logisticsStatus || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-button class="action-btn" @click="queryLogistics">查询物流轨迹</el-button>
        </div>

        <div v-else-if="canQueryLogistics(detail) && detail.orderStatus !== 'doing'" class="block-section">
          <el-button @click="queryLogistics">查询物流轨迹</el-button>
        </div>

        <div class="block-section">
          <div class="block-title">订单备注</div>
          <el-input v-model="remark" type="textarea" :rows="3" placeholder="输入运营备注" />
          <el-button class="action-btn" @click="saveRemark">保存备注</el-button>
        </div>

        <div class="action-row">
          <el-button
            v-if="detail.orderType !== 'print' || detail.orderStatus === 'shipped'"
            type="primary"
            @click="completeOrder"
          >
            标记完结
          </el-button>
          <el-button v-if="detail.orderStatus === 'pending_pay'" type="danger" plain @click="closeOrder">关闭订单</el-button>
          <el-button v-if="canRefundOrder(detail)" type="danger" @click="refundOrder">退款</el-button>
        </div>
        <el-alert
          v-if="detail.refundApplyStatus === 'pending'"
          class="refund-apply-tip"
          title="该订单有待审核的退款申请，请前往「售后管理」处理，不可在此直接退款"
          type="warning"
          :closable="false"
          show-icon
        />
      </template>
    </div>
  </el-drawer>

  <el-dialog v-model="logisticsVisible" title="物流轨迹" width="640px">
    <div v-loading="logisticsLoading">
      <template v-if="logisticsInfo">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="当前状态">{{ logisticsInfo.currentStatus || logisticsInfo.statusText }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ logisticsInfo.logisticsCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ logisticsInfo.logisticsNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ logisticsInfo.fullAddress || '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-timeline class="logistics-timeline">
          <el-timeline-item
            v-for="(item, index) in logisticsInfo.tracks || []"
            :key="index"
            :timestamp="item.time || '待更新'"
            :type="index === 0 ? 'primary' : 'info'"
          >
            {{ item.context }}
          </el-timeline-item>
        </el-timeline>
        <el-empty v-if="!logisticsInfo.tracks?.length" description="暂无物流轨迹" />
        <el-alert
          v-if="logisticsInfo.thirdPartyQuery === false && logisticsInfo.shipped && logisticsInfo.queryTip"
          class="logistics-tip"
          :title="logisticsInfo.queryTip"
          type="info"
          :closable="false"
          show-icon
        />
      </template>
    </div>
  </el-dialog>

  <el-drawer v-model="userVisible" title="用户详情" size="480px">
    <div v-loading="userLoading">
      <template v-if="userDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户ID">{{ userDetail.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户昵称">{{ displayValue(userDetail.userName) }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ displayValue(userDetail.phone) }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ displayValue(userDetail.statusText) }}</el-descriptions-item>
          <el-descriptions-item label="是否会员">{{ formatVipFlag(userDetail.isVip) }}</el-descriptions-item>
          <el-descriptions-item label="会员到期时间">{{ displayValue(userDetail.vipExpireTime) }}</el-descriptions-item>
          <el-descriptions-item label="注册来源">{{ displayValue(userDetail.platform) }}</el-descriptions-item>
          <el-descriptions-item label="邀请码">{{ displayValue(userDetail.invitationCode) }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ displayValue(userDetail.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-drawer>
</template>

<style scoped>
.print-item-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-card {
  margin-bottom: 16px;
}

.block-title {
  margin: 20px 0 12px;
  font-weight: 600;
  color: #5b4739;
}

.block-section {
  margin-top: 8px;
}

.compare-images {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.compare-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.compare-label {
  font-size: 13px;
  color: #909399;
}

.compare-image {
  width: 100%;
  height: 160px;
  border-radius: 8px;
}

.action-row,
.action-btn {
  margin-top: 16px;
}

.action-row {
  display: flex;
  gap: 12px;
}

.logistics-timeline {
  margin-top: 20px;
}

.logistics-tip {
  margin-top: 16px;
}

.refund-apply-tip {
  margin-top: 16px;
}

.status-tag {
  min-width: 72px;
  justify-content: center;
}
</style>
