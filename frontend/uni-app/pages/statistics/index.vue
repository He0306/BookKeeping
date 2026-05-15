<template>
  <view class="container">
    <view class="month-selector">
      <view class="month-arrow" @click="prevMonth">◀</view>
      <text class="month-text">{{ currentMonth }}</text>
      <view class="month-arrow" @click="nextMonth">▶</view>
    </view>

    <view class="summary-cards">
      <view class="summary-card">
        <text class="card-label">总支出</text>
        <text class="card-value expense">¥{{ formatMoney(stats.totalExpense) }}</text>
      </view>
      <view class="summary-card">
        <text class="card-label">总收入</text>
        <text class="card-value income">¥{{ formatMoney(stats.totalIncome) }}</text>
      </view>
      <view class="summary-card">
        <text class="card-label">结余</text>
        <text class="card-value" :class="stats.balance >= 0 ? 'income' : 'expense'">
          ¥{{ formatMoney(stats.balance) }}
        </text>
      </view>
    </view>

    <view class="chart-section">
      <view class="section-header">
        <text class="section-title">支出分类统计</text>
      </view>
      <view v-if="expenseStats.length === 0" class="empty">
        <text>暂无支出数据</text>
      </view>
      <view v-else>
        <view v-for="(item, index) in expenseStats" :key="index" class="chart-item">
          <view class="chart-info">
            <text class="chart-name">{{ item.categoryName }}</text>
            <text class="chart-amount">¥{{ formatMoney(item.total) }}</text>
          </view>
          <view class="chart-bar-bg">
            <view class="chart-bar" :style="{ width: getBarWidth(item.total, maxExpense) + '%' }"></view>
          </view>
        </view>
      </view>
    </view>

    <view class="chart-section">
      <view class="section-header">
        <text class="section-title">收入分类统计</text>
      </view>
      <view v-if="incomeStats.length === 0" class="empty">
        <text>暂无收入数据</text>
      </view>
      <view v-else>
        <view v-for="(item, index) in incomeStats" :key="index" class="chart-item">
          <view class="chart-info">
            <text class="chart-name">{{ item.categoryName }}</text>
            <text class="chart-amount income">¥{{ formatMoney(item.total) }}</text>
          </view>
          <view class="chart-bar-bg">
            <view class="chart-bar income-bar" :style="{ width: getBarWidth(item.total, maxIncome) + '%' }"></view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getMonthlyStats, getCategoryStats } from '@/api/bookMoney'
import { formatMoney, getCurrentMonth } from '@/utils/util'

export default {
  data() {
    return {
      currentMonth: getCurrentMonth(),
      stats: { totalIncome: 0, totalExpense: 0, balance: 0 },
      expenseStats: [],
      incomeStats: [],
      maxExpense: 1,
      maxIncome: 1
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    formatMoney,
    async loadData() {
      const bookId = uni.getStorageSync('currentBookId')
      if (!bookId) return
      try {
        const stats = await getMonthlyStats({ bookId, yearMonth: this.currentMonth })
        this.stats = stats

        const expenseData = await getCategoryStats({
          bookId,
          startDate: this.currentMonth + '-01',
          endDate: this.currentMonth + '-31',
          type: 1
        })
        this.expenseStats = expenseData || []
        this.maxExpense = Math.max(1, ...this.expenseStats.map(i => i.total))

        const incomeData = await getCategoryStats({
          bookId,
          startDate: this.currentMonth + '-01',
          endDate: this.currentMonth + '-31',
          type: 0
        })
        this.incomeStats = incomeData || []
        this.maxIncome = Math.max(1, ...this.incomeStats.map(i => i.total))
      } catch (e) {
        console.error('加载统计数据失败', e)
      }
    },
    getBarWidth(value, max) {
      return Math.round((value / max) * 100)
    },
    prevMonth() {
      const [year, month] = this.currentMonth.split('-').map(Number)
      const d = new Date(year, month - 2, 1)
      const y = d.getFullYear()
      const m = String(d.getMonth() + 1).padStart(2, '0')
      this.currentMonth = `${y}-${m}`
      this.loadData()
    },
    nextMonth() {
      const [year, month] = this.currentMonth.split('-').map(Number)
      const d = new Date(year, month, 1)
      const y = d.getFullYear()
      const m = String(d.getMonth() + 1).padStart(2, '0')
      this.currentMonth = `${y}-${m}`
      this.loadData()
    }
  }
}
</script>

<style scoped>
.container {
  padding: 20rpx 30rpx;
}
.month-selector {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20rpx 0;
  margin-bottom: 20rpx;
}
.month-arrow {
  font-size: 28rpx;
  color: #27ae60;
  padding: 10rpx 20rpx;
}
.month-text {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin: 0 30rpx;
}
.summary-cards {
  display: flex;
  gap: 16rpx;
  margin-bottom: 30rpx;
}
.summary-card {
  flex: 1;
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  text-align: center;
}
.card-label {
  font-size: 22rpx;
  color: #999;
  display: block;
  margin-bottom: 8rpx;
}
.card-value {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}
.card-value.income { color: #27ae60; }
.card-value.expense { color: #e74c3c; }
.chart-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}
.section-header {
  margin-bottom: 16rpx;
}
.section-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}
.empty {
  text-align: center;
  padding: 40rpx 0;
  color: #999;
  font-size: 24rpx;
}
.chart-item {
  margin-bottom: 16rpx;
}
.chart-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8rpx;
}
.chart-name {
  font-size: 24rpx;
  color: #666;
}
.chart-amount {
  font-size: 24rpx;
  color: #e74c3c;
  font-weight: bold;
}
.chart-amount.income {
  color: #27ae60;
}
.chart-bar-bg {
  height: 12rpx;
  background: #f0f0f0;
  border-radius: 6rpx;
  overflow: hidden;
}
.chart-bar {
  height: 100%;
  background: #e74c3c;
  border-radius: 6rpx;
  transition: width 0.5s;
}
.chart-bar.income-bar {
  background: #27ae60;
}
</style>
