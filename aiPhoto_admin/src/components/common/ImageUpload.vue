<script setup>
import { computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { uploadFileApi } from '@/api/modules/system-config'
import { resolveImageUrl } from '@/utils/tool'

const props = defineProps({
  modelValue: { type: String, default: '' },
  limit: { type: Number, default: 1 },
  tip: { type: String, default: '支持 jpg、png、webp，仅可上传 1 张图片' },
})

const emit = defineEmits(['update:modelValue'])

const fileList = computed(() => {
  if (!props.modelValue) {
    return []
  }
  return [{
    name: 'image',
    url: resolveImageUrl(props.modelValue),
  }]
})

const canUpload = computed(() => !props.modelValue)

async function handleUpload(options) {
  if (props.modelValue) {
    ElMessage.warning('仅支持上传 1 张图片，请先删除当前图片')
    options.onError?.(new Error('only one image allowed'))
    return
  }
  try {
    const res = await uploadFileApi(options.file)
    const url = res?.path || res?.url || res?.relativePath || ''
    if (!url) {
      ElMessage.error('上传失败，未返回图片地址')
      options.onError?.(new Error('empty upload path'))
      return
    }
    emit('update:modelValue', url)
    options.onSuccess?.(res)
  } catch (error) {
    options.onError?.(error)
  }
}

function handleRemove() {
  emit('update:modelValue', '')
}

function handleExceed() {
  ElMessage.warning('仅支持上传 1 张图片，请先删除当前图片')
}
</script>

<template>
  <div class="image-upload">
    <el-upload
      class="image-upload__uploader"
      :class="{ 'is-full': !canUpload }"
      list-type="picture-card"
      :file-list="fileList"
      :http-request="handleUpload"
      :on-remove="handleRemove"
      :on-exceed="handleExceed"
      accept="image/*"
      :limit="limit"
    >
      <el-icon v-if="canUpload"><Plus /></el-icon>
    </el-upload>
    <p v-if="tip" class="image-upload__tip">{{ tip }}</p>
  </div>
</template>

<style scoped>
.image-upload :deep(.is-full .el-upload--picture-card) {
  display: none;
}

.image-upload__tip {
  margin: 8px 0 0;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}
</style>
