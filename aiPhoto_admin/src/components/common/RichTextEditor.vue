<script setup>
import { computed } from 'vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  placeholder: {
    type: String,
    default: '请输入内容',
  },
  minHeight: {
    type: String,
    default: '320px',
  },
})

const emit = defineEmits(['update:modelValue'])

const toolbarOptions = [
  [{ header: [1, 2, 3, 4, false] }],
  [{ size: ['small', false, 'large', 'huge'] }],
  ['bold', 'italic', 'underline', 'strike'],
  [{ color: [] }, { background: [] }],
  [{ align: [] }],
  [{ list: 'ordered' }, { list: 'bullet' }],
  [{ indent: '-1' }, { indent: '+1' }],
  ['blockquote', 'link'],
  ['clean'],
]

const editorOptions = computed(() => ({
  placeholder: props.placeholder,
  modules: {
    toolbar: toolbarOptions,
  },
}))

function escapeHtml(text) {
  return String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

function ensureHtmlContent(content) {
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

function normalizeEditorValue(value) {
  const text = String(value || '').trim()
  if (!text || text === '<p><br></p>' || text === '<p></p>') {
    return ''
  }
  return value
}

const content = computed({
  get() {
    return ensureHtmlContent(props.modelValue)
  },
  set(value) {
    emit('update:modelValue', normalizeEditorValue(value))
  },
})
</script>

<template>
  <div class="rich-text-editor">
    <QuillEditor
      v-model:content="content"
      content-type="html"
      theme="snow"
      :options="editorOptions"
    />
  </div>
</template>

<style scoped>
.rich-text-editor {
  width: 100%;
}

.rich-text-editor :deep(.ql-toolbar.ql-snow) {
  border-radius: 8px 8px 0 0;
}

.rich-text-editor :deep(.ql-container.ql-snow) {
  border-radius: 0 0 8px 8px;
  min-height: v-bind(minHeight);
  font-size: 14px;
}

.rich-text-editor :deep(.ql-editor) {
  min-height: v-bind(minHeight);
  line-height: 1.8;
}
</style>
