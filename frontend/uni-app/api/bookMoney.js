import { get, post, put, del } from '@/utils/request'

export const addRecord = (data) => post('/bookMoney/add', data)
export const updateRecord = (data) => put('/bookMoney/update', data)
export const deleteRecord = (id) => del(`/bookMoney/${id}`)
export const getRecordDetail = (id) => get(`/bookMoney/${id}`)
export const getRecordPage = (data) => get('/bookMoney/page', data)
export const getMonthlyStats = (data) => get('/bookMoney/monthlyStats', data)
export const getCategoryStats = (data) => get('/bookMoney/categoryStats', data)
