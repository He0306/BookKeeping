import { get, post, del } from '@/utils/request'

export const getBookUserList = (bookId) => get('/bookUser/list', { bookId })
export const joinBook = (bookId) => post('/bookUser/join', { bookId })
export const quitBook = (bookId) => del('/bookUser/quit', { bookId })
