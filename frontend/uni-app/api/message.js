import { get } from '@/utils/request'

export const getMessageList = (type) => get('/message/list', { type })
