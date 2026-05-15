import { get, post, put, del } from '@/utils/request'

export const createBook = (data) => post('/book/create', data)
export const myBookList = () => get('/book/myList')
export const getBookDetail = (id) => get(`/book/${id}`)
export const updateBook = (data) => put('/book/update', data)
export const deleteBook = (id) => del(`/book/${id}`)
export const searchBook = (keyword) => get('/book/search', { keyword })
