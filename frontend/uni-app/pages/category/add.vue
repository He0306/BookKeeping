<template>
  <view class="container">
    <!-- 头部标题 -->
    <view class="header">
      <text class="header-title">{{ isEdit ? '编辑分类' : '添加分类' }}</text>
      <text class="header-subtitle">{{ form.type === 1 ? '支出分类' : '收入分类' }}</text>
    </view>

    <!-- 图标选择 -->
    <view class="icon-section">
      <view class="section-title">
        <text class="title-text">选择图标</text>
        <text class="title-tip">点击选择一个图标</text>
      </view>
      <view class="icon-grid">
        <view 
          v-for="(icon, index) in iconList" 
          :key="index"
          class="icon-item"
          :class="{ selected: form.icon === icon }"
          @click="selectIcon(icon)"
        >
          <view class="icon-wrapper">
            <text class="icon-emoji">{{ icon }}</text>
          </view>
          <view v-if="form.icon === icon" class="selected-mark">
            <text class="mark-icon">✓</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 分类名称 -->
    <view class="form-section">
      <view class="form-item">
        <view class="form-label">
          <text class="label-icon">📝</text>
          <text class="label-text">分类名称</text>
        </view>
        <input 
          class="form-input" 
          v-model="form.name" 
          placeholder="请输入分类名称" 
          maxlength="10"
          placeholder-style="color: #ccc;"
        />
      </view>
      <view class="form-tip">
        <text>{{ form.name.length }}/10</text>
      </view>
    </view>

    <!-- 预览 -->
    <view class="preview-section">
      <view class="preview-title">预览效果</view>
      <view class="preview-item">
        <view class="preview-icon" :class="{ active: true }">
          <text class="preview-emoji">{{ form.icon || '?' }}</text>
        </view>
        <text class="preview-name">{{ form.name || '分类名称' }}</text>
      </view>
    </view>

    <!-- 底部按钮 -->
    <view class="bottom-actions">
      <view class="cancel-btn" @click="cancel">
        <text>取消</text>
      </view>
      <view class="submit-btn" @click="submit">
        <text>{{ isEdit ? '保存' : '添加' }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import { addCategory, updateCategory, getCategoryDetail } from '@/api/category'

export default {
  data() {
    return {
      form: {
        id: null,
        bookId: null,
        name: '',
        icon: '',
        type: 1, // 0-收入 1-支出
        status: '1'
      },
      isEdit: false,
      iconList: [
        // 支出类图标
        '🍽️', '🚗', '🛒', '🎮', '🏠', '📱', '💊', '📚', 
        '👔', '🧴', '🎁', '💸', '✈️', '🎬', '☕', '🍕',
        '🚌', '🚇', '🚕', '⛽', '🏥', '💇', '🎓', '📖',
        '👗', '👠', '💄', '🎨', '🎵', '🏋️', '⚽', '🎾',
        // 收入类图标
        '💰', '💼', '📈', '🧧', '🧾', '💵', '💴', '💶',
        '💷', '💳', '🏆', '🎯', '📊', '💹', '🤝', '🎉'
      ]
    }
  },
  onLoad(options) {
    if (options.bookId) {
      this.form.bookId = options.bookId
    }
    if (options.type) {
      this.form.type = parseInt(options.type)
    }
    if (options.id) {
      this.isEdit = true
      this.loadCategory(options.id)
    }
  },
  methods: {
    async loadCategory(id) {
      try {
        const category = await getCategoryDetail(id)
        this.form = { ...category }
      } catch (e) {
        console.error('加载分类失败', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },
    selectIcon(icon) {
      this.form.icon = icon
    },
    cancel() {
      uni.navigateBack()
    },
    async submit() {
      if (!this.form.name || !this.form.name.trim()) {
        uni.showToast({ title: '请输入分类名称', icon: 'none' })
        return
      }
      if (!this.form.icon) {
        uni.showToast({ title: '请选择图标', icon: 'none' })
        return
      }

      uni.showLoading({ title: '保存中...' })

      try {
        if (this.isEdit) {
          await updateCategory(this.form)
          uni.showToast({ title: '修改成功', icon: 'success' })
        } else {
          await addCategory(this.form)
          uni.showToast({ title: '添加成功', icon: 'success' })
        }
        setTimeout(() => {
          uni.navigateBack()
        }, 1000)
      } catch (e) {
        uni.hideLoading()
        uni.showToast({ 
          title: e.message || '保存失败', 
          icon: 'none' 
        })
        console.error('保存失败', e)
      }
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20rpx 30rpx 140rpx;
}

/* 头部 */
.header {
  text-align: center;
  padding: 40rpx 0;
}

.header-title {
  display: block;
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.header-subtitle {
  display: block;
  font-size: 26rpx;
  color: #999;
}

/* 图标选择区域 */
.icon-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25rpx;
}

.title-text {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.title-tip {
  font-size: 24rpx;
  color: #999;
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20rpx;
}

.icon-item {
  position: relative;
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-wrapper {
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.icon-item.selected .icon-wrapper {
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  box-shadow: 0 6rpx 20rpx rgba(39, 174, 96, 0.3);
  transform: scale(1.1);
}

.icon-emoji {
  font-size: 40rpx;
}

.selected-mark {
  position: absolute;
  right: -5rpx;
  top: -5rpx;
  width: 28rpx;
  height: 28rpx;
  background: #ff6b6b;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 8rpx rgba(255, 107, 107, 0.4);
}

.mark-icon {
  font-size: 16rpx;
  color: #fff;
  font-weight: bold;
}

/* 表单区域 */
.form-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

.form-item {
  display: flex;
  align-items: center;
  padding-bottom: 20rpx;
  border-bottom: 2rpx solid #f5f5f5;
}

.form-label {
  display: flex;
  align-items: center;
  min-width: 180rpx;
}

.label-icon {
  font-size: 32rpx;
  margin-right: 10rpx;
}

.label-text {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
}

.form-input {
  flex: 1;
  font-size: 30rpx;
  color: #333;
  text-align: right;
}

.form-tip {
  text-align: right;
  padding-top: 15rpx;
  font-size: 24rpx;
  color: #999;
}

/* 预览区域 */
.preview-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  padding: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

.preview-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 25rpx;
}

.preview-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30rpx 0;
}

.preview-icon {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15rpx;
  box-shadow: 0 8rpx 25rpx rgba(39, 174, 96, 0.3);
}

.preview-emoji {
  font-size: 50rpx;
}

.preview-name {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

/* 底部按钮 */
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
  gap: 20rpx;
}

.cancel-btn {
  flex: 1;
  background: #f5f5f5;
  color: #666;
  text-align: center;
  padding: 28rpx 0;
  border-radius: 50rpx;
  font-size: 32rpx;
  font-weight: bold;
  transition: all 0.3s;
}

.cancel-btn:active {
  background: #e0e0e0;
  transform: scale(0.98);
}

.submit-btn {
  flex: 2;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  color: #fff;
  text-align: center;
  padding: 28rpx 0;
  border-radius: 50rpx;
  font-size: 32rpx;
  font-weight: bold;
  box-shadow: 0 6rpx 20rpx rgba(39, 174, 96, 0.3);
  transition: all 0.3s;
}

.submit-btn:active {
  transform: scale(0.98);
  box-shadow: 0 4rpx 15rpx rgba(39, 174, 96, 0.4);
}
</style>
