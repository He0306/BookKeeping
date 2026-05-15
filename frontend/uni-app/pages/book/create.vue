<template>
  <view class="container">
    <view class="form-section">
      <view class="form-item">
        <text class="form-label">账本名称</text>
        <input class="form-input" v-model="form.bookName" placeholder="请输入账本名称" />
      </view>
      <view class="form-item">
        <text class="form-label">是否公开</text>
        <switch :checked="form.showSearch === 1" @change="onSwitchChange" color="#27ae60" />
      </view>
    </view>

    <view class="submit-btn" @click="submit">
      <text>创建账本</text>
    </view>
  </view>
</template>

<script>
import { createBook } from '@/api/book'

export default {
  data() {
    return {
      form: {
        bookName: '',
        showSearch: 0,
        userAudit: 0
      }
    }
  },
  methods: {
    onSwitchChange(e) {
      this.form.showSearch = e.detail.value ? 1 : 0
    },
    async submit() {
      if (!this.form.bookName.trim()) {
        uni.showToast({ title: '请输入账本名称', icon: 'none' })
        return
      }
      try {
        const book = await createBook(this.form)
        uni.setStorageSync('currentBookId', book.id)
        uni.showToast({ title: '创建成功', icon: 'success' })
        setTimeout(() => {
          uni.switchTab({ url: '/pages/index/index' })
        }, 1000)
      } catch (e) {
        console.error('创建失败', e)
      }
    }
  }
}
</script>

<style scoped>
.container {
  padding: 30rpx;
}
.form-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 0 20rpx;
  margin-bottom: 40rpx;
}
.form-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.form-item:last-child {
  border-bottom: none;
}
.form-label {
  font-size: 28rpx;
  color: #333;
}
.form-input {
  text-align: right;
  font-size: 28rpx;
  color: #333;
  flex: 1;
}
.submit-btn {
  background: #27ae60;
  color: #fff;
  text-align: center;
  padding: 24rpx 0;
  border-radius: 40rpx;
  font-size: 32rpx;
  font-weight: bold;
}
</style>
