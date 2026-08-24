const QUESTION_TYPE_LABELS = {
  technical: '技术题',
  behavioral: '行为题',
}

const QUESTION_LEVEL_LABELS = {
  junior: '初级',
  intermediate: '中级',
  senior: '高级',
}

function displayValue(value, labels, emptyText) {
  if (value === undefined || value === null || String(value).trim() === '') return emptyText
  const original = String(value).trim()
  return labels[original.toLowerCase()] || original
}

export function questionTypeLabel(value) {
  return displayValue(value, QUESTION_TYPE_LABELS, '未提供题型')
}

export function questionLevelLabel(value) {
  return displayValue(value, QUESTION_LEVEL_LABELS, '未提供')
}
