// 图片字段可能是逗号分隔的 URL 字符串，也可能是 JSON 数组字符串
export function splitImages(images) {
  if (!images) return []
  try {
    const arr = JSON.parse(images)
    if (Array.isArray(arr)) return arr.filter(Boolean)
  } catch (e) { /* 非 JSON，按逗号分隔处理 */ }
  return String(images).split(',').map(s => s.trim()).filter(Boolean)
}

export function poiTypeLabel(type) {
  return { scenic: '景点', food: '美食', hotel: '住宿', shopping: '购物' }[type] || type || '其他'
}

export function poiTypeIcon(type) {
  return { scenic: 'Picture', food: 'Food', hotel: 'House', shopping: 'ShoppingBag' }[type] || 'Location'
}

export function poiTypeTag(type) {
  return { scenic: 'success', food: 'warning', hotel: 'info', shopping: 'danger' }[type] || 'info'
}

export function companionLabel(type) {
  return { solo: '独自', couple: '情侣', family: '家庭', elderly: '长辈', pet: '带宠物' }[type] || type || '不限'
}

// 将后端返回图片地址中的 localhost/127.0.0.1 重写为当前 API 主机。
// 真机/App 场景下 localhost 指向手机自身，图片会 404，故需替换为后端真实地址。
export function resolveImageUrl(url) {
  if (!url) return url
  const base = import.meta.env.VITE_API_BASE || ''
  let origin = ''
  try { origin = new URL(base).origin } catch (e) { /* ignore */ }
  if (!origin) return url
  return String(url).replace(/https?:\/\/(localhost|127\.0\.0\.1)(:\d+)?/g, origin)
}
