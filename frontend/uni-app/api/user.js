import { get, post, put } from '@/utils/request'

// 将对象转换为URL参数字符串
function objectToUrlParams(obj) {
  const params = []
  Object.keys(obj).forEach(key => {
    if (obj[key] !== undefined && obj[key] !== null) {
      params.push(`${encodeURIComponent(key)}=${encodeURIComponent(obj[key])}`)
    }
  })
  return params.join('&')
}

// 微信登录使用表单格式
export const login = (data) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    const formData = objectToUrlParams(data)
    
    uni.request({
      url: 'http://localhost:8888/auth/login',
      method: 'POST',
      data: formData,
      header: {
        'Content-Type': 'application/x-www-form-urlencoded',
        'token': token || ''
      },
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data.data)
          } else {
            uni.showToast({ title: res.data.message || '登录失败', icon: 'none' })
            reject(res.data)
          }
        } else {
          uni.showToast({ title: '网络请求失败', icon: 'none' })
          reject(res)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络连接失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

export const getUserInfo = () => get('/user/info')
export const updateUser = (data) => put('/user/update', data)
export const getUserById = (id) => get(`/user/${id}`)
