<template>
  <view class="container" v-if="book">
    <view class="book-header">
      <view class="book-avatar">
        <text>{{ book.bookName.charAt(0) }}</text>
      </view>
      <text class="book-name">{{ book.bookName }}</text>
      <text class="book-desc">{{ book.showSearch === 1 ? '公开账本' : '私密账本' }}</text>
    </view>

    <view class="member-section">
      <view class="section-header">
        <text class="section-title">成员 ({{ members.length }})</text>
      </view>
      <view v-for="member in members" :key="member.id" class="member-item">
        <image class="member-avatar" :src="member.avatarUrl || '/static/default-avatar.png'" mode="aspectFill" />
        <text class="member-name">{{ member.nickName || '用户' + member.id }}</text>
      </view>
    </view>

    <view class="action-btns">
      <view class="btn edit-btn" @click="editBook">
        <text>编辑账本</text>
      </view>
      <view class="btn delete-btn" @click="deleteBook">
        <text>删除账本</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getBookDetail, updateBook, deleteBook as delBook } from '@/api/book'
import { getBookUserList } from '@/api/bookUser'

export default {
  data() {
    return {
      book: null,
      members: []
    }
  },
  onLoad(options) {
    if (options.id) {
      this.loadDetail(options.id)
    }
  },
  methods: {
    async loadDetail(id) {
      try {
        this.book = await getBookDetail(id)
        this.members = await getBookUserList(id) || []
      } catch (e) {
        console.error('加载详情失败', e)
      }
    },
    editBook() {
      uni.showModal({
        title: '编辑账本',
        editable: true,
        placeholderText: '请输入新名称',
        content: this.book.bookName,
        success: async (res) => {
          if (res.confirm && res.content) {
            try {
              await updateBook({ id: this.book.id, bookName: res.content })
              this.book.bookName = res.content
              uni.showToast({ title: '修改成功', icon: 'success' })
            } catch (e) {
              console.error('修改失败', e)
            }
          }
        }
      })
    },
    deleteBook() {
      uni.showModal({
        title: '提示',
        content: '确定要删除这个账本吗？所有记账数据将被清空！',
        success: async (res) => {
          if (res.confirm) {
            try {
              await delBook(this.book.id)
              uni.showToast({ title: '删除成功', icon: 'success' })
              setTimeout(() => {
                uni.switchTab({ url: '/pages/book/list' })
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
.book-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  margin-bottom: 30rpx;
}
.book-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: #e8f8ef;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
  font-size: 48rpx;
  color: #27ae60;
  font-weight: bold;
}
.book-name {
  font-size: 36rpx;
  color: #333;
  font-weight: bold;
  margin-bottom: 8rpx;
}
.book-desc {
  font-size: 24rpx;
  color: #999;
}
.member-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 30rpx;
}
.section-header {
  margin-bottom: 16rpx;
}
.section-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}
.member-item {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.member-item:last-child {
  border-bottom: none;
}
.member-avatar {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  margin-right: 16rpx;
  background: #f0f0f0;
}
.member-name {
  font-size: 26rpx;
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
