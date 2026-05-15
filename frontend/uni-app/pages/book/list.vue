<template>
  <view class="container">
    <view class="search-bar">
      <input class="search-input" v-model="keyword" placeholder="搜索公开账本..." @confirm="search" />
      <text class="search-btn" @click="search">搜索</text>
    </view>

    <view class="section-header">
      <text class="section-title">我的账本</text>
      <text class="create-btn" @click="goCreate">+ 新建</text>
    </view>

    <view v-if="myBooks.length === 0" class="empty">
      <text>还没有账本，点击右上角创建一个吧</text>
    </view>

    <view v-for="book in myBooks" :key="book.id" class="book-card" @click="goDetail(book.id)">
      <view class="book-avatar">
        <text>{{ book.bookName.charAt(0) }}</text>
      </view>
      <view class="book-info">
        <text class="book-name">{{ book.bookName }}</text>
        <text class="book-desc">{{ book.showSearch === 1 ? '公开账本' : '私密账本' }}</text>
      </view>
      <text class="book-arrow">></text>
    </view>

    <view v-if="searchResults.length > 0" class="search-section">
      <view class="section-header">
        <text class="section-title">搜索结果</text>
      </view>
      <view v-for="book in searchResults" :key="book.id" class="book-card" @click="joinBook(book.id)">
        <view class="book-avatar">
          <text>{{ book.bookName.charAt(0) }}</text>
        </view>
        <view class="book-info">
          <text class="book-name">{{ book.bookName }}</text>
        </view>
        <text class="join-btn">加入</text>
      </view>
    </view>
  </view>
</template>

<script>
import { myBookList, searchBook } from '@/api/book'
import { joinBook as join } from '@/api/bookUser'

export default {
  data() {
    return {
      myBooks: [],
      keyword: '',
      searchResults: []
    }
  },
  onShow() {
    this.loadMyBooks()
  },
  methods: {
    async loadMyBooks() {
      try {
        this.myBooks = await myBookList() || []
      } catch (e) {
        console.error('加载账本失败', e)
      }
    },
    async search() {
      if (!this.keyword.trim()) return
      try {
        this.searchResults = await searchBook(this.keyword.trim())
      } catch (e) {
        console.error('搜索失败', e)
      }
    },
    goCreate() {
      uni.navigateTo({ url: '/pages/book/create' })
    },
    goDetail(id) {
      uni.navigateTo({ url: `/pages/book/detail?id=${id}` })
    },
    async joinBook(bookId) {
      try {
        await join(bookId)
        uni.showToast({ title: '加入成功', icon: 'success' })
        this.loadMyBooks()
        this.searchResults = []
      } catch (e) {
        console.error('加入失败', e)
      }
    }
  }
}
</script>

<style scoped>
.container {
  padding: 20rpx 30rpx;
}
.search-bar {
  display: flex;
  background: #fff;
  border-radius: 40rpx;
  padding: 10rpx 20rpx;
  margin-bottom: 30rpx;
}
.search-input {
  flex: 1;
  font-size: 26rpx;
  padding: 10rpx 0;
}
.search-btn {
  font-size: 26rpx;
  color: #27ae60;
  padding: 10rpx 0;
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
.create-btn {
  font-size: 26rpx;
  color: #27ae60;
}
.empty {
  text-align: center;
  padding: 80rpx 0;
  color: #999;
}
.book-card {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 24rpx 20rpx;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
}
.book-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #e8f8ef;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  font-size: 32rpx;
  color: #27ae60;
  font-weight: bold;
}
.book-info {
  flex: 1;
}
.book-name {
  font-size: 30rpx;
  color: #333;
  font-weight: bold;
}
.book-desc {
  font-size: 22rpx;
  color: #999;
  margin-top: 4rpx;
}
.book-arrow {
  font-size: 28rpx;
  color: #ccc;
}
.join-btn {
  font-size: 24rpx;
  color: #fff;
  background: #27ae60;
  padding: 8rpx 24rpx;
  border-radius: 20rpx;
}
.search-section {
  margin-top: 30rpx;
}
</style>
