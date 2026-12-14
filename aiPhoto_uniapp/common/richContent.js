function escapeHtml(text) {
  return String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

export function formatRichContent(content) {
  if (!content || typeof content !== 'string') {
    return ''
  }
  const trimmed = content.trim()
  if (!trimmed) {
    return ''
  }
  if (/<[a-z][\s\S]*>/i.test(trimmed)) {
    return content
  }
  return trimmed
    .split(/\n+/)
    .map((line) => `<p>${escapeHtml(line)}</p>`)
    .join('')
}
