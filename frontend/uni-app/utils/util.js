export const formatMoney = (money) => {
  if (money === null || money === undefined) return '0.00'
  return Number(money).toFixed(2)
}

export const formatDate = (date, format = 'YYYY-MM-DD') => {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

export const getCurrentMonth = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  return `${year}-${month}`
}

export const getMonthRange = (yearMonth) => {
  const [year, month] = yearMonth.split('-')
  const startDate = `${year}-${month}-01`
  const lastDay = new Date(year, month, 0).getDate()
  const endDate = `${year}-${month}-${String(lastDay).padStart(2, '0')}`
  return { startDate, endDate }
}
