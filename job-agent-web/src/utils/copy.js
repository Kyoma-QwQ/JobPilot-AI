import { questionLevelLabel, questionTypeLabel } from './questionMeta'

function numbered(title, list = []) {
  return [title, ...list.map((item, index) => `${index + 1}. ${item}`)]
}

export function resultToText(result) {
  const lines = ['JobPilot 分析结果', '']
  if (result.steps?.length) lines.push(`执行步骤：${result.steps.join(' → ')}`, '')
  if (result.job) {
    lines.push(`岗位名称：${result.job.jobName || '未提供'}`, '')
    lines.push(...numbered('核心技能', result.job.skill), '', ...numbered('工作职责', result.job.duty), '', ...numbered('任职要求', result.job.need), '')
  }
  if (result.question?.question?.length) {
    lines.push('面试题')
    result.question.question.forEach((item, index) => {
      lines.push(`${index + 1}. ${item.content || ''}`)
      lines.push(`类型：${questionTypeLabel(item.type)}；难度：${questionLevelLabel(item.level)}`)
      lines.push(`参考答案：${item.answer || '未提供'}`)
    })
    lines.push('')
  }
  if (result.prepare) {
    lines.push(...numbered('复习重点', result.prepare.point), '', ...numbered('准备建议', result.prepare.suggestion), '', ...numbered('面试技巧', result.prepare.tip))
  }
  return lines.join('\n').trim()
}

export async function copyText(text) {
  if (navigator.clipboard && window.isSecureContext) return navigator.clipboard.writeText(text)
  const input = document.createElement('textarea')
  input.value = text
  input.style.position = 'fixed'
  input.style.opacity = '0'
  document.body.appendChild(input)
  input.select()
  const success = document.execCommand('copy')
  input.remove()
  if (!success) throw new Error('copy failed')
}
