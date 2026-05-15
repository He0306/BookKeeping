<template>
  <view class="container">
    <view class="filter-bar">
      <picker mode="date" :value="startDate" @change="onStartDateChange">
        <text class="filter-text">{{ startDate || '开始日期' }}</text>
      </picker>
      <text class="filter-sep">至</text>
      <picker mode="date" :value="endDate" @change="onEndDateChange">
        <text class="filter-text">{{ endDate || '结束日期' }}</text>
      </picker>
      <view class="type-filter">
        <text :class="{ active: filterType === null }" @click="setFilterType(null)">全部</text>
        <text :class="{ active: filterType === 0 }" @click="setFilterType(0)">收入</text>
        <text :class="{ active: filterType === 1 }" @click="setFilterType(1)">支出</text>
      </view>
    </view>

    <view v-if="records.length === 0" class="empty">
      <text>暂无记录</text>
    </view>

    <view v-for="(group, date) in groupedRecords" :key="date" class="record-group">
      <view class="date-header">
        <text class="date-text">{{ date }}</text>
        <text class="date-summary">
          支出 ¥{{ formatMoney(group.expense) }} 收入 ¥{{ formatMoney(group.income) }}
        </text>
      </view>
      <view v-for="record in group.records" :key="record.id" class="record-item" @click="goToDetail(record.id)">
        <view class="record-icon" :style="{ backgroundColor: record.type === 0 ? '#e8f8ef' : '#fde8e8' }">
          <text>{{ record.categoryName ? record.categoryName.charAt(0) : '?' }}</text>
        </view>
        <view class="record-info">
          <text class="record-category">{{ record.categoryName }}</text>
          <text class="record-remark" v-if="record.remark">{{ record.remark }}</text>
        </view>
        <text class="record-money" :class="record.type === 0 ? 'income' : 'expense'">
          {{ record.type === 0 ? '+' : '-' }}¥{{ formatMoney(record.money) }}
        </text>
      </view>
    </view>

    <view v-if="hasMore" class="load-more" @click="loadMore">
      <text>加载更多</text>
    </view>
  </view>
</template>

<script>
import { getRecordPage } from '@/api/bookMoney'
import { formatMoney, formatDate } from '@/utils/util'

export default {
  data() {
    return {
      records: [],
      groupedRecords: {},
      pageNum: 1,
      pageSize: 20,
      hasMore: false,
      startDate: '',
      endDate: '',
      filterType: null
    }
  },
  onLoad() {
    this.loadRecords()
  },
  onPullDownRefresh() {
    this.pageNum = 1
    this.records = []
    this.loadRecords()
    uni.stopPullDownRefresh()
  },
  methods: {
    formatMoney,
    async loadRecords() {
      const bookId = uni.getStorageSync('currentBookId')
      if (!bookId) return
      try {
        const params = { bookId, pageNum: this.pageNum, pageSize: this.pageSize }
        if (this.filterType !== null) params.type = this.filterType
        if (this.startDate) params.startDate = this.startDate
        if (this.endDate) params.endDate = this.endDate

        const data = await getRecordPage(params)
        const newRecords = data.records || []
        this.records = this.pageNum === 1 ? newRecords : [...this.records, ...newRecords]
        this.hasMore = newRecords.length >= this.pageSize
        this.groupRecords()
      } catch (e) {
        console.error('加载记录失败', e)
      }
    },
    groupRecords() {
      const groups = {}
      this.records.forEach(record => {
        const date = formatDate(record.bookTime, 'MM月DD日')
        if (!groups[date]) {
          groups[date] = { records: [], income: 0, expense: 0 }
        }
        groups[date].records.push(record)
        if (record.type === 0) {
          groups[date].income += Number(record.money)
        } else {
          groups[date].expense += Number(record.money)
        }
      })
      this.groupedRecords = groups
    },
    loadMore() {
      this.pageNum++
      this.loadRecords()
    },
    onStartDateChange(e) {
      this.startDate = e.detail.value
      this.pageNum = 1
      this.records = []
      this.loadRecords()
    },
    onEndDateChange(e) {
      this.endDate = e.detail.value
      this.pageNum = 1
      this.records = []
      this.loadRecords()
    },
    setFilterType(type) {
      this.filterType = type
      this.pageNum = 1
      this.records = []
      this.loadRecords()
    },
    goToDetail(id) {
      uni.navigateTo({ url: `/pages/bookkeeping/detail?id=${id}` })
    }
  }
}
</script>

<style scoped>
.container {
  padding: 20rpx 30rpx;
}
.filter-bar {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 16rpx 20rpx;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
  flex-wrap: wrap;
}
.filter-text {
  font-size: 24rpx;
  color: #666;
}
.filter-sep {
  margin: 0 10rpx;
  color: #ccc;
}
.type-filter {
  display: flex;
  margin-left: 20rpx;
}
.type-filter text {
  font-size: 24rpx;
  color: #999;
  margin-left: 16rpx;
  padding: 4rpx 12rpx;
  border-radius: 20rpx;
}
.type-filter text.active {
  color: #27ae60;
  background: #e8f8ef;
}
.empty {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
}
.record-group {
  margin-bottom: 20rpx;
}
.date-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10rpx 0;
}
.date-text {
  font-size: 26rpx;
  color: #666;
  font-weight: bold;
}
.date-summary {
  font-size: 22rpx;
  color: #999;
}
.record-item {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 20rpx;
  border-radius: 12rpx;
  margin-bottom: 10rpx;
}
.record-icon {
  width: 70rpx;
  height: 70rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  font-size: 28rpx;
  color: #666;
}
.record-info {
  flex: 1;
}
.record-category {
  font-size: 28rpx;
  color: #333;
}
.record-remark {
  font-size: 22rpx;
  color: #999;
  margin-top: 4rpx;
}
.record-money {
  font-size: 30rpx;
  font-weight: bold;
}
.record-money.income { color: #27ae60; }
.record-money.expense { color: #e74c3c; }
.load-more {
  text-align: center;
  padding: 20rpx;
  color: #27ae60;
  font-size: 26rpx;
}
</style>
