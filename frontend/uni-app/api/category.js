import { get, post, put, del } from '@/utils/request'

export const getCategoryList = (data) => get('/category/list', data)
export const getCategoryDetail = (id) => get(`/category/${id}`)
export const addCategory = (data) => post('/category/add', data)
export const updateCategory = (data) => put('/category/update', data)
export const deleteCategory = (id) => del(`/category/${id}`)
export const getCategoryBaseList = (type) => get('/categoryBase/list', { type })
