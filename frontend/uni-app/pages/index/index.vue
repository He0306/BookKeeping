<template>
  <view class="container">
    <view class="header">
      <view class="header-top">
        <view class="book-selector" @click="switchBook">
          <text class="book-name">{{ currentBook.bookName || '选择账本' }}</text>
          <text class="arrow">▼</text>
        </view>
      </view>
      <view class="monthly-overview">
        <view class="overview-item">
          <text class="label">本月支出</text>
          <text class="value expense">¥{{ formatMoney(monthStats.totalExpense) }}</text>
        </view>
        <view class="overview-divider"></view>
        <view class="overview-item">
          <text class="label">本月收入</text>
          <text class="value income">¥{{ formatMoney(monthStats.totalIncome) }}</text>
        </view>
        <view class="overview-divider"></view>
        <view class="overview-item">
          <text class="label">本月结余</text>
          <text class="value" :class="monthStats.balance >= 0 ? 'income' : 'expense'">
            ¥{{ formatMoney(monthStats.balance) }}
          </text>
        </view>
      </view>
    </view>

    <view class="recent-section">
      <view class="section-header">
        <text class="section-title">近期账单</text>
        <text class="section-more" @click="goToList">查看全部</text>
      </view>

      <view v-if="recentRecords.length === 0" class="empty">
        <text>暂无记账记录</text>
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
    </view>
  </view>
</template>

<script>
import { myBookList } from '@/api/book'
import { getRecordPage, getMonthlyStats } from '@/api/bookMoney'
import { formatMoney, formatDate, getCurrentMonth } from '@/utils/util'

export default {
  data() {
    return {
      currentBook: {},
      books: [],
      monthStats: { totalIncome: 0, totalExpense: 0, balance: 0 },
      recentRecords: [],
      groupedRecords: {}
    }
  },
  onShow() {
    this.loadBooks()
  },
  methods: {
    formatMoney,
    async loadBooks() {
      try {
        const books = await myBookList()
        this.books = books || []
        if (this.books.length > 0) {
          const savedBookId = uni.getStorageSync('currentBookId')
          if (savedBookId) {
            const found = this.books.find(b => b.id === savedBookId)
            this.currentBook = found || this.books[0]
          } else {
            this.currentBook = this.books[0]
          }
          uni.setStorageSync('currentBookId', this.currentBook.id)
          this.loadData()
        }
      } catch (e) {
        console.error('加载账本失败', e)
      }
    },
    async loadData() {
      if (!this.currentBook.id) return
      try {
        const yearMonth = getCurrentMonth()
        const stats = await getMonthlyStats({ bookId: this.currentBook.id, yearMonth })
        this.monthStats = stats

        const pageData = await getRecordPage({ bookId: this.currentBook.id, pageNum: 1, pageSize: 10 })
        this.recentRecords = pageData.records || []
        this.groupRecords()
      } catch (e) {
        console.error('加载数据失败', e)
      }
    },
    groupRecords() {
      const groups = {}
      this.recentRecords.forEach(record => {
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
    switchBook() {
      if (this.books.length <= 1) return
      uni.showActionSheet({
        itemList: this.books.map(b => b.bookName),
        success: (res) => {
          this.currentBook = this.books[res.tapIndex]
          uni.setStorageSync('currentBookId', this.currentBook.id)
          this.loadData()
        }
      })
    },
    goToList() {
      uni.navigateTo({ url: '/pages/bookkeeping/list' })
    },
    goToDetail(id) {
      uni.navigateTo({ url: `/pages/bookkeeping/detail?id=${id}` })
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
}
.header {
  background: linear-gradient(135deg, #27ae60, #2ecc71);
  padding: 20rpx 30rpx 30rpx;
}
.header-top {
  margin-bottom: 20rpx;
}
.book-selector {
  display: flex;
  align-items: center;
}
.book-name {
  font-size: 32rpx;
  color: #fff;
  font-weight: bold;
}
.arrow {
  font-size: 20rpx;
  color: rgba(255,255,255,0.7);
  margin-left: 10rpx;
}
.monthly-overview {
  display: flex;
  background: rgba(255,255,255,0.15);
  border-radius: 16rpx;
  padding: 20rpx 0;
}
.overview-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.overview-divider {
  width: 2rpx;
  background: rgba(255,255,255,0.2);
}
.label {
  font-size: 22rpx;
  color: rgba(255,255,255,0.8);
  margin-bottom: 8rpx;
}
.value {
  font-size: 30rpx;
  color: #fff;
  font-weight: bold;
}
.value.income { color: #fff; }
.value.expense { color: #ffeaa7; }
.recent-section {
  padding: 20rpx 30rpx;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}
.section-more {
  font-size: 24rpx;
  color: #27ae60;
}
.empty {
  text-align: center;
  padding: 80rpx 0;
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
</style>
