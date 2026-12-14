export function formatAmount(value, withSymbol = true) {
  const amount = Number(value || 0)
  const text = amount.toFixed(2)
  return withSymbol ? `¥${text}` : text
}

export function formatDateTime(date = new Date()) {
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export function formatDate(date = new Date()) {
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

export function getBrandColor() {
  if (typeof window === 'undefined') return '#d3ab72'
  return getComputedStyle(document.documentElement).getPropertyValue('--brand').trim() || '#d3ab72'
}

export function getMutedColor() {
  if (typeof window === 'undefined') return '#918273'
  return getComputedStyle(document.documentElement).getPropertyValue('--muted').trim() || '#918273'
}

export function getInkColor() {
  if (typeof window === 'undefined') return '#5b4739'
  return getComputedStyle(document.documentElement).getPropertyValue('--ink').trim() || '#5b4739'
}

export function buildDateRange(preset, customRange = []) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const end = new Date(today)
  let start = new Date(today)

  if (preset === 'today') {
    start = new Date(today)
  } else if (preset === '7d') {
    start.setDate(start.getDate() - 6)
  } else if (preset === '30d') {
    start.setDate(start.getDate() - 29)
  } else if (preset === 'month') {
    start = new Date(today.getFullYear(), today.getMonth(), 1)
  } else if (preset === 'custom' && customRange?.length === 2) {
    start = new Date(customRange[0])
    end.setTime(new Date(customRange[1]).getTime())
    start.setHours(0, 0, 0, 0)
    end.setHours(0, 0, 0, 0)
  } else {
    start.setDate(start.getDate() - 6)
  }

  return {
    startDate: formatDate(start),
    endDate: formatDate(end),
  }
}

export function buildOrderIncomeTrendOption(dailyTrends = [], chartType = 'line') {
  const brand = getBrandColor()
  const muted = getMutedColor()
  const dates = dailyTrends.map((item) => item.date?.slice(5) || item.date)
  const orderCounts = dailyTrends.map((item) => Number(item.orderCount || 0))
  const paidAmounts = dailyTrends.map((item) => Number(item.paidAmount || 0))
  const isBar = chartType === 'bar'

  return {
    color: [brand, '#c69d60'],
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
    },
    legend: {
      data: ['订单数', '实付金额(元)'],
      top: 0,
      textStyle: { color: muted },
    },
    grid: {
      left: 48,
      right: 48,
      top: 48,
      bottom: 24,
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(115,128,149,0.25)' } },
      axisLabel: { color: muted },
    },
    yAxis: [
      {
        type: 'value',
        name: '订单数',
        axisLabel: { color: muted },
        splitLine: { lineStyle: { color: 'rgba(115,128,149,0.12)' } },
      },
      {
        type: 'value',
        name: '金额(元)',
        axisLabel: { color: muted },
        splitLine: { show: false },
      },
    ],
    series: [
      {
        name: '订单数',
        type: isBar ? 'bar' : 'line',
        smooth: true,
        data: orderCounts,
        barMaxWidth: 24,
        areaStyle: isBar ? undefined : { color: `${brand}22` },
        itemStyle: { color: brand },
      },
      {
        name: '实付金额(元)',
        type: isBar ? 'bar' : 'line',
        smooth: true,
        yAxisIndex: 1,
        data: paidAmounts,
        barMaxWidth: 24,
        areaStyle: isBar ? undefined : { color: 'rgba(230,162,60,0.12)' },
        itemStyle: { color: '#c69d60' },
      },
    ],
  }
}

export function buildSingleLineOption(title, dates = [], values = [], color) {
  const brand = color || getBrandColor()
  const muted = getMutedColor()
  return {
    color: [brand],
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 16, top: 24, bottom: 24 },
    xAxis: {
      type: 'category',
      data: dates,
      boundaryGap: false,
      axisLabel: { color: muted },
      axisLine: { lineStyle: { color: 'rgba(115,128,149,0.25)' } },
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: muted },
      splitLine: { lineStyle: { color: 'rgba(115,128,149,0.12)' } },
    },
    series: [
      {
        name: title,
        type: 'line',
        smooth: true,
        data: values,
        areaStyle: { color: `${brand}22` },
        itemStyle: { color: brand },
      },
    ],
  }
}

export function buildOrderStatusPieOption(statusStats = []) {
  const brand = getBrandColor()
  const muted = getMutedColor()
  const palette = [brand, '#b88445', '#36c66a', '#c69d60', '#918273', '#d6b27a', '#d9534f', '#5b4739']
  return {
    color: palette,
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
    },
    legend: {
      orient: 'vertical',
      right: 0,
      top: 'center',
      textStyle: { color: muted },
    },
    series: [
      {
        name: '订单状态',
        type: 'pie',
        radius: ['48%', '72%'],
        center: ['38%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2,
        },
        label: { show: false },
        data: statusStats.map((item) => ({
          name: item.label,
          value: Number(item.count || 0),
        })),
      },
    ],
  }
}
