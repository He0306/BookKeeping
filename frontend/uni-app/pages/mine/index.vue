<template>
  <view class="container">
    <!-- 用户信息卡片 -->
    <view class="user-card" @click="handleLogin">
      <view class="user-header">
        <image 
          class="avatar" 
          :src="userInfo.avatarUrl || '/static/default-avatar.png'" 
          mode="aspectFill" 
        />
        <view class="user-info">
          <text class="nickname">{{ userInfo.nickName || '点击登录' }}</text>
          <text class="login-tip" v-if="!userInfo.id">登录后享受完整功能</text>
          <text class="login-tip" v-else>欢迎使用记账本</text>
        </view>
        <text class="arrow">›</text>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="section-title">我的功能</view>
      <view class="menu-list">
        <view class="menu-item" @click="goPage('/pages/book/list')">
          <view class="menu-left">
            <text class="menu-icon">📚</text>
            <text class="menu-text">我的账本</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goPage('/pages/bookkeeping/list')">
          <view class="menu-left">
            <text class="menu-icon">📋</text>
            <text class="menu-text">全部账单</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToStatistics">
          <view class="menu-left">
            <text class="menu-icon">📊</text>
            <text class="menu-text">统计报表</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 设置菜单 -->
    <view class="menu-section">
      <view class="section-title">设置</view>
      <view class="menu-list">
        <view class="menu-item" @click="clearCache">
          <view class="menu-left">
            <text class="menu-icon">🗑️</text>
            <text class="menu-text">清除缓存</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item">
          <view class="menu-left">
            <text class="menu-icon">ℹ️</text>
            <text class="menu-text">关于我们</text>
          </view>
          <text class="menu-version">v1.0.0</text>
        </view>
      </view>
    </view>

    <!-- 退出登录按钮 -->
    <view v-if="userInfo.id" class="logout-btn" @click="logout">
      <text>退出登录</text>
    </view>
  </view>
</template>

<script>
import { getUserInfo, login } from '@/api/user'

export default {
  data() {
    return {
      userInfo: {}
    }
  },
  onShow() {
    this.loadUserInfo()
  },
  methods: {
    async loadUserInfo() {
      const token = uni.getStorageSync('token')
      if (!token) {
        this.userInfo = {}
        return
      }
      
      try {
        const info = await getUserInfo()
        this.userInfo = info
        uni.setStorageSync('userInfo', info)
      } catch (e) {
        console.error('获取用户信息失败', e)
        // 如果token失效，清除本地存储
        if (e.code === 405) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          this.userInfo = {}
        }
      }
    },
    
    handleLogin() {
      // 如果已登录，不做任何操作
      if (this.userInfo.id) {
        return
      }
      
      // 微信小程序登录
      this.wxLogin()
    },
    
    wxLogin() {
      uni.showLoading({ title: '登录中...' })
      
      // 先获取用户信息授权
      uni.getUserProfile({
        desc: '用于完善用户资料',
        success: (profileRes) => {
          console.log('获取用户信息成功', profileRes)
          
          // 再进行微信登录
          uni.login({
            provider: 'weixin',
            success: async (loginRes) => {
              console.log('微信登录成功', loginRes)
              
              try {
                // 调用后端登录接口
                const result = await login({
                  code: loginRes.code,
                  nickName: profileRes.userInfo.nickName,
                  avatarUrl: profileRes.userInfo.avatarUrl,
                  gender: profileRes.userInfo.gender
                })
                
                // 保存token和用户信息
                uni.setStorageSync('token', result.token)
                uni.setStorageSync('userInfo', result.user || result)
                
                this.userInfo = result.user || result
                
                // 检查并初始化默认账本
                await this.initDefaultBook()
                
                uni.hideLoading()
                
                uni.showToast({ 
                  title: '登录成功', 
                  icon: 'success' 
                })
              } catch (e) {
                uni.hideLoading()
                console.error('登录失败', e)
                uni.showModal({
                  title: '登录失败',
                  content: e.message || '请检查网络连接或后端服务是否启动',
                  showCancel: false
                })
              }
            },
            fail: (err) => {
              uni.hideLoading()
              console.error('微信登录失败', err)
              uni.showToast({ 
                title: '微信登录失败', 
                icon: 'none' 
              })
            }
          })
        },
        fail: (err) => {
          uni.hideLoading()
          console.error('获取用户信息失败', err)
          uni.showToast({ 
            title: '需要授权才能登录', 
            icon: 'none' 
          })
        }
      })
    },
    
    async initDefaultBook() {
      try {
        // 检查是否已有账本
        const { myBookList } = await import('@/api/book')
        const books = await myBookList()
        
        if (books && books.length > 0) {
          // 如果有账本，使用第一个作为默认账本
          const defaultBook = books[0]
          uni.setStorageSync('currentBookId', defaultBook.id)
          console.log('使用现有账本:', defaultBook.bookName)
        } else {
          // 如果没有账本，创建默认账本
          const { createBook } = await import('@/api/book')
          const newBook = await createBook({
            bookName: '我的账本',
            bookAvatar: '',
            userAudit: 0,
            showSearch: 0
          })
          uni.setStorageSync('currentBookId', newBook.id)
          console.log('创建默认账本成功:', newBook.bookName)
        }
      } catch (e) {
        console.error('初始化账本失败', e)
        // 不影响登录流程，用户可以后续手动创建
      }
    },
    
    goPage(url) {
      // 检查是否需要登录
      if (!this.userInfo.id) {
        uni.showModal({
          title: '提示',
          content: '请先登录',
          showCancel: false,
          success: () => {
            this.handleLogin()
          }
        })
        return
      }
      
      // 判断是否是tabBar页面
      const tabBarPages = [
        '/pages/index/index',
        '/pages/statistics/index',
        '/pages/bookkeeping/add',
        '/pages/book/list',
        '/pages/mine/index'
      ]
      
      if (tabBarPages.includes(url)) {
        uni.switchTab({ url })
      } else {
        uni.navigateTo({ url })
      }
    },
    
    goToStatistics() {
      // 统计页面是tabbar页面，使用switchTab
      if (!this.userInfo.id) {
        uni.showModal({
          title: '提示',
          content: '请先登录',
          showCancel: false,
          success: () => {
            this.handleLogin()
          }
        })
        return
      }
      
      uni.switchTab({ url: '/pages/statistics/index' })
    },
    
    clearCache() {
      uni.showModal({
        title: '提示',
        content: '确定要清除缓存吗？',
        success: (res) => {
          if (res.confirm) {
            uni.clearStorageSync()
            this.userInfo = {}
            uni.showToast({ 
              title: '缓存已清除', 
              icon: 'success' 
            })
          }
        }
      })
    },
    
    logout() {
      uni.showModal({
        title: '提示',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            uni.removeStorageSync('token')
            uni.removeStorageSync('userInfo')
            this.userInfo = {}
            uni.showToast({ 
              title: '已退出登录', 
              icon: 'success' 
            })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20rpx 30rpx;
}

/* 用户信息卡片 */
.user-card {
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  border-radius: 30rpx;
  padding: 40rpx 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(39, 174, 96, 0.3);
}

.user-header {
  display: flex;
  align-items: center;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  margin-right: 25rpx;
  background: rgba(255, 255, 255, 0.3);
  border: 4rpx solid rgba(255, 255, 255, 0.5);
}

.user-info {
  flex: 1;
}

.nickname {
  display: block;
  font-size: 36rpx;
  color: #fff;
  font-weight: bold;
  margin-bottom: 8rpx;
}

.login-tip {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.9);
}

.arrow {
  font-size: 40rpx;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 300;
}

/* 菜单区域 */
.menu-section {
  margin-bottom: 30rpx;
}

.section-title {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 15rpx;
  padding-left: 10rpx;
  font-weight: 500;
}

.menu-list {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx 25rpx;
  border-bottom: 1rpx solid #f5f5f5;
  transition: background 0.3s;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:active {
  background: #f8f8f8;
}

.menu-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.menu-icon {
  font-size: 40rpx;
  margin-right: 20rpx;
}

.menu-text {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
}

.menu-arrow {
  font-size: 36rpx;
  color: #ccc;
  font-weight: 300;
}

.menu-version {
  font-size: 26rpx;
  color: #999;
}

/* 退出登录按钮 */
.logout-btn {
  background: rgba(255, 255, 255, 0.95);
  color: #ff6b6b;
  text-align: center;
  padding: 28rpx 0;
  border-radius: 30rpx;
  font-size: 32rpx;
  font-weight: bold;
  margin-top: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.logout-btn:active {
  transform: scale(0.98);
  background: #f5f5f5;
}
</style>
