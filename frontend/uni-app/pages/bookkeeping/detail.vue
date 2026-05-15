<template>
  <view class="container" v-if="record">
    <view class="amount-card">
      <text class="amount-type">{{ record.type === 0 ? '收入' : '支出' }}</text>
      <text class="amount-value" :class="record.type === 0 ? 'income' : 'expense'">
        {{ record.type === 0 ? '+' : '-' }}¥{{ formatMoney(record.money) }}
      </text>
    </view>

    <view class="info-section">
      <view class="info-item">
        <text class="info-label">分类</text>
        <text class="info-value">{{ record.categoryName }}</text>
      </view>
      <view class="info-item">
        <text class="info-label">日期</text>
        <text class="info-value">{{ formatDate(record.bookTime, 'YYYY-MM-DD HH:mm') }}</text>
      </view>
      <view class="info-item" v-if="record.remark">
        <text class="info-label">备注</text>
        <text class="info-value">{{ record.remark }}</text>
      </view>
    </view>

    <view class="action-btns">
      <view class="btn edit-btn" @click="editRecord">
        <text>编辑</text>
      </view>
      <view class="btn delete-btn" @click="deleteRecord">
        <text>删除</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getRecordDetail, deleteRecord as delRecord } from '@/api/bookMoney'
import { formatMoney, formatDate } from '@/utils/util'

export default {
  data() {
    return {
      record: null
    }
  },
  onLoad(options) {
    if (options.id) {
      this.loadDetail(options.id)
    }
  },
  methods: {
    formatMoney,
    formatDate,
    async loadDetail(id) {
      try {
        this.record = await getRecordDetail(id)
      } catch (e) {
        console.error('加载详情失败', e)
      }
    },
    editRecord() {
      uni.navigateTo({ url: `/pages/bookkeeping/add?id=${this.record.id}` })
    },
    deleteRecord() {
      uni.showModal({
        title: '提示',
        content: '确定要删除这条记录吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await delRecord(this.record.id)
              uni.showToast({ title: '删除成功', icon: 'success' })
              setTimeout(() => {
                uni.navigateBack()
              }, 1000)
            } catch (e) {
              console.error('删除失败', e)
            }
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.container {
  padding: 30rpx;
}
.amount-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  text-align: center;
  margin-bottom: 30rpx;
}
.amount-type {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 10rpx;
}
.amount-value {
  font-size: 56rpx;
  font-weight: bold;
}
.amount-value.income { color: #27ae60; }
.amount-value.expense { color: #e74c3c; }
.info-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 0 20rpx;
  margin-bottom: 30rpx;
}
.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.info-item:last-child {
  border-bottom: none;
}
.info-label {
  font-size: 28rpx;
  color: #666;
}
.info-value {
  font-size: 28rpx;
  color: #333;
}
.action-btns {
  display: flex;
  gap: 20rpx;
}
.btn {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  border-radius: 40rpx;
  font-size: 30rpx;
  color: #fff;
}
.edit-btn {
  background: #27ae60;
}
.delete-btn {
  background: #e74c3c;
}
</style>
