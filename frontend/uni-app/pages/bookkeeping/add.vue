<template>
  <view class="container">
    <!-- 账本选择 -->
    <view class="book-selector" @click="showBookPicker">
      <view class="book-info">
        <text class="book-icon">📚</text>
        <text class="book-name">{{ currentBookName }}</text>
      </view>
      <text class="arrow">›</text>
    </view>

    <!-- 收入/支出切换 -->
    <view class="type-switch">
      <view class="switch-item" :class="{ active: form.type === 0 }" @click="switchType(0)">
        <text class="switch-text">收入</text>
      </view>
      <view class="switch-item" :class="{ active: form.type === 1 }" @click="switchType(1)">
        <text class="switch-text">支出</text>
      </view>
    </view>

    <!-- 金额输入区域 -->
    <view class="amount-section">
      <view class="amount-wrapper">
        <text class="currency">¥</text>
        <input 
          class="amount-input" 
          type="digit" 
          v-model="amountStr" 
          placeholder="0.00" 
          :placeholder-style="'color: #ddd; font-size: 64rpx;'"
          @input="onAmountInput" 
        />
      </view>
      <view class="amount-tip">{{ form.type === 1 ? '今日已支出' : '今日已收入' }} ¥{{ todayTotal }}</view>
    </view>

    <!-- 分类选择区域 -->
    <view class="category-section">
      <view class="section-header">
        <text class="section-title">选择分类</text>
        <view class="add-category-btn" @click="goToAddCategory">
          <text class="add-icon">+</text>
          <text class="add-text">添加分类</text>
        </view>
      </view>
      <scroll-view scroll-x class="category-scroll" show-scrollbar="false">
        <view class="category-list">
          <view 
            v-for="cat in categories" 
            :key="cat.id" 
            class="category-item"
            :class="{ selected: form.categoryId === cat.id }" 
            @click="selectCategory(cat)"
          >
            <view class="cat-icon-wrapper">
              <view class="cat-icon" :class="{ active: form.categoryId === cat.id }">
                <text class="icon-text">{{ cat.icon || cat.name.charAt(0) }}</text>
              </view>
              <view v-if="form.categoryId === cat.id" class="selected-badge">
                <text class="badge-icon">✓</text>
              </view>
            </view>
            <text class="cat-name" :class="{ active: form.categoryId === cat.id }">{{ cat.name }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 详细信息 -->
    <view class="form-section">
      <view class="form-item" @click="showDatePicker">
        <view class="form-left">
          <text class="form-icon">📅</text>
          <text class="form-label">日期</text>
        </view>
        <picker mode="date" :value="form.bookTime" @change="onDateChange">
          <view class="form-right">
            <text class="form-value">{{ form.bookTime || '选择日期' }}</text>
            <text class="arrow">›</text>
          </view>
        </picker>
      </view>
      
      <view class="form-item">
        <view class="form-left">
          <text class="form-icon">📝</text>
          <text class="form-label">备注</text>
        </view>
        <input 
          class="form-input" 
          v-model="form.remark" 
          placeholder="添加备注信息..." 
          placeholder-style="color: #ccc;"
        />
      </view>
    </view>

    <!-- 底部按钮 -->
    <view class="bottom-actions">
      <view class="cancel-btn" @click="cancel">
        <text>取消</text>
      </view>
      <view class="submit-btn" @click="submit">
        <text>{{ isEdit ? '更新' : '保存' }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getCategoryList } from '@/api/category'
import { addRecord, updateRecord, getRecordDetail } from '@/api/bookMoney'
import { myBookList } from '@/api/book'
import { formatDate } from '@/utils/util'

export default {
  data() {
    return {
      form: {
        id: null,
        bookId: null,
        categoryId: null,
        categoryName: '',
        type: 1,
        money: 0,
        bookTime: '',
        remark: ''
      },
      amountStr: '',
      categories: [],
      isEdit: false,
      todayTotal: '0.00',
      bookList: [],
      currentBookName: '选择账本'
    }
  },
  onLoad(options) {
    this.form.bookTime = formatDate(new Date(), 'YYYY-MM-DD')

    if (options.id) {
      this.isEdit = true
      this.loadRecord(options.id)
    }

    // 加载账本列表
    this.loadBookList()
    this.loadTodayTotal()
  },
  methods: {
    async loadBookList() {
      try {
        const books = await myBookList()
        this.bookList = books || []
        
        if (this.bookList.length === 0) {
          uni.showModal({
            title: '提示',
            content: '请先创建一个账本',
            showCancel: false,
            success: () => {
              uni.switchTab({ url: '/pages/book/list' })
            }
          })
          return
        }
        
        // 获取当前账本ID
        let bookId = uni.getStorageSync('currentBookId')
        
        // 如果没有，使用第一个账本
        if (!bookId && this.bookList.length > 0) {
          bookId = this.bookList[0].id
          uni.setStorageSync('currentBookId', bookId)
        }
        
        this.form.bookId = bookId
        
        // 设置当前账本名称
        const currentBook = this.bookList.find(b => b.id === bookId)
        if (currentBook) {
          this.currentBookName = currentBook.bookName
        }
        
        // 加载分类
        this.loadCategories()
      } catch (e) {
        console.error('加载账本列表失败', e)
        uni.showToast({
          title: '加载账本失败',
          icon: 'none'
        })
      }
    },
    
    showBookPicker() {
      if (this.bookList.length === 0) {
        uni.showToast({
          title: '暂无账本',
          icon: 'none'
        })
        return
      }
      
      const bookNames = this.bookList.map(b => b.bookName)
      const currentIndex = this.bookList.findIndex(b => b.id === this.form.bookId)
      
      uni.showActionSheet({
        itemList: bookNames,
        success: (res) => {
          const selectedBook = this.bookList[res.tapIndex]
          this.form.bookId = selectedBook.id
          this.currentBookName = selectedBook.bookName
          uni.setStorageSync('currentBookId', selectedBook.id)
          
          // 切换账本后重新加载分类
          this.form.categoryId = null
          this.form.categoryName = ''
          this.loadCategories()
          
          uni.showToast({
            title: `已切换到${selectedBook.bookName}`,
            icon: 'success'
          })
        }
      })
    },
    
    async loadCategories() {
      // 确保有bookId才调用接口
      if (!this.form.bookId) {
        console.warn('没有bookId，无法加载分类')
        this.categories = []
        return
      }
      
      try {
        const list = await getCategoryList({ 
          bookId: this.form.bookId, 
          type: this.form.type 
        })
        this.categories = list || []
        
        // 如果没有分类，提示用户添加
        if (this.categories.length === 0) {
          uni.showToast({
            title: '暂无分类，请先添加',
            icon: 'none',
            duration: 2000
          })
        }
      } catch (e) {
        console.error('加载分类失败', e)
        this.categories = []
        uni.showToast({
          title: '加载分类失败',
          icon: 'none'
        })
      }
    },
    async loadRecord(id) {
      try {
        const record = await getRecordDetail(id)
        this.form = { ...record }
        this.amountStr = String(record.money)
        this.form.bookTime = formatDate(record.bookTime, 'YYYY-MM-DD')
        this.loadCategories()
      } catch (e) {
        console.error('加载记录失败', e)
      }
    },
    async loadTodayTotal() {
      // TODO: 实现今日统计接口
      this.todayTotal = '0.00'
    },
    switchType(type) {
      this.form.type = type
      this.form.categoryId = null
      this.form.categoryName = ''
      this.loadCategories()
      this.loadTodayTotal()
    },
    selectCategory(cat) {
      this.form.categoryId = cat.id
      this.form.categoryName = cat.name
    },
    onAmountInput(e) {
      let value = e.detail.value
      // 限制只能输入数字和小数点
      value = value.replace(/[^\d.]/g, '')
      // 只保留第一个小数点
      const parts = value.split('.')
      if (parts.length > 2) {
        value = parts[0] + '.' + parts.slice(1).join('')
      }
      // 限制小数点后两位
      if (parts.length === 2 && parts[1].length > 2) {
        value = parts[0] + '.' + parts[1].substring(0, 2)
      }
      this.amountStr = value
      this.form.money = parseFloat(value) || 0
    },
    onDateChange(e) {
      this.form.bookTime = e.detail.value
    },
    showDatePicker() {
      // 触发picker
    },
    goToAddCategory() {
      if (!this.form.bookId) {
        uni.showToast({
          title: '请先创建账本',
          icon: 'none'
        })
        return
      }
      
      uni.navigateTo({
        url: `/pages/category/add?bookId=${this.form.bookId}&type=${this.form.type}`
      })
    },
    cancel() {
      uni.navigateBack()
    },
    async submit() {
      if (!this.form.money || this.form.money <= 0) {
        uni.showToast({ title: '请输入金额', icon: 'none' })
        return
      }
      if (!this.form.categoryId) {
        uni.showToast({ title: '请选择分类', icon: 'none' })
        return
      }
      
      uni.showLoading({ title: '保存中...' })
      
      try {
        // 格式化日期为 yyyy-MM-dd HH:mm:ss
        const submitData = {
          ...this.form,
          bookTime: this.form.bookTime + ' 00:00:00'
        }
        
        if (this.isEdit) {
          await updateRecord(submitData)
          uni.showToast({ title: '修改成功', icon: 'success' })
        } else {
          await addRecord(submitData)
          uni.showToast({ title: '记账成功', icon: 'success' })
        }
        setTimeout(() => {
          uni.switchTab({ url: '/pages/index/index' })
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
  },
  onShow() {
    // 从添加分类页面返回时刷新分类列表
    this.loadCategories()
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 30rpx 30rpx 140rpx;
}

/* 账本选择器 */
.book-selector {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  padding: 25rpx 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.book-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.book-icon {
  font-size: 36rpx;
  margin-right: 15rpx;
}

.book-name {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
}

.arrow {
  font-size: 36rpx;
  color: #ccc;
  font-weight: 300;
}

/* 收入/支出切换 */
.type-switch {
  display: flex;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50rpx;
  padding: 8rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.switch-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  border-radius: 42rpx;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.switch-text {
  font-size: 30rpx;
  color: #666;
  font-weight: 500;
  transition: all 0.3s;
}

.switch-item.active {
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  box-shadow: 0 4rpx 12rpx rgba(39, 174, 96, 0.3);
}

.switch-item.active .switch-text {
  color: #fff;
  font-weight: bold;
}

/* 金额输入区域 */
.amount-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  padding: 50rpx 40rpx 35rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

.amount-wrapper {
  display: flex;
  align-items: baseline;
  justify-content: center;
  margin-bottom: 20rpx;
  min-height: 120rpx;
  padding: 10rpx 0;
}

.currency {
  font-size: 48rpx;
  color: #27ae60;
  font-weight: bold;
  margin-right: 15rpx;
  line-height: 1.5;
  align-self: flex-start;
  padding-top: 10rpx;
}

.amount-input {
  font-size: 72rpx;
  font-weight: bold;
  color: #333;
  width: 450rpx;
  text-align: left;
  line-height: 1.4;
  height: 100rpx;
}

.amount-tip {
  text-align: center;
  font-size: 24rpx;
  color: #999;
  padding-top: 5rpx;
}

/* 分类选择区域 */
.category-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25rpx;
}

.section-title {
  font-size: 30rpx;
  color: #333;
  font-weight: bold;
}

.add-category-btn {
  display: flex;
  align-items: center;
  padding: 10rpx 20rpx;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  border-radius: 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(39, 174, 96, 0.2);
}

.add-icon {
  font-size: 28rpx;
  color: #fff;
  margin-right: 6rpx;
  font-weight: bold;
}

.add-text {
  font-size: 24rpx;
  color: #fff;
}

.category-scroll {
  white-space: nowrap;
}

.category-list {
  display: inline-flex;
  padding: 10rpx 0;
}

.category-item {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  margin-right: 35rpx;
  padding: 10rpx;
  transition: all 0.3s;
}

.cat-icon-wrapper {
  position: relative;
  margin-bottom: 12rpx;
}

.cat-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.cat-icon.active {
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  box-shadow: 0 6rpx 20rpx rgba(39, 174, 96, 0.3);
  transform: scale(1.1);
}

.icon-text {
  font-size: 36rpx;
  color: #666;
}

.cat-icon.active .icon-text {
  color: #fff;
}

.selected-badge {
  position: absolute;
  right: -5rpx;
  top: -5rpx;
  width: 32rpx;
  height: 32rpx;
  background: #ff6b6b;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 8rpx rgba(255, 107, 107, 0.4);
}

.badge-icon {
  font-size: 18rpx;
  color: #fff;
  font-weight: bold;
}

.cat-name {
  font-size: 24rpx;
  color: #666;
  transition: all 0.3s;
}

.cat-name.active {
  color: #27ae60;
  font-weight: bold;
}

/* 表单区域 */
.form-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  padding: 10rpx 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

.form-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.form-item:last-child {
  border-bottom: none;
}

.form-left {
  display: flex;
  align-items: center;
}

.form-icon {
  font-size: 36rpx;
  margin-right: 15rpx;
}

.form-label {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
}

.form-right {
  display: flex;
  align-items: center;
}

.form-value {
  font-size: 28rpx;
  color: #666;
  margin-right: 10rpx;
}

.arrow {
  font-size: 36rpx;
  color: #ccc;
  font-weight: 300;
}

.form-input {
  text-align: right;
  font-size: 28rpx;
  color: #333;
  flex: 1;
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
