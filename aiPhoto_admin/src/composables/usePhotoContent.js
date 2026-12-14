import { reactive, ref, toRaw } from 'vue'
import { getPhotoContentApi, savePhotoContentApi } from '@/api/modules/photo-content'
import { showSuccess } from '@/utils/modal'

function cloneDefaultValue(defaultValue) {
  return typeof defaultValue === 'function' ? defaultValue() : JSON.parse(JSON.stringify(defaultValue))
}

export function usePhotoContent(configCode, configName, configType, defaultValue) {
  const loading = ref(false)
  const saving = ref(false)
  const configId = ref(null)
  const defaultSnapshot = cloneDefaultValue(defaultValue)
  const isArrayForm = Array.isArray(defaultSnapshot)
  const form = isArrayForm ? ref(cloneDefaultValue(defaultValue)) : reactive(cloneDefaultValue(defaultValue))

  async function load() {
    loading.value = true
    try {
      const data = await getPhotoContentApi(configCode)
      if (data?.id) {
        configId.value = data.id
      }
      if (data?.contentJson) {
        const parsed = JSON.parse(data.contentJson)
        if (isArrayForm) {
          form.value = Array.isArray(parsed) ? parsed : []
          return
        }
        Object.assign(form, cloneDefaultValue(defaultValue), parsed && typeof parsed === 'object' ? parsed : {})
      }
    } finally {
      loading.value = false
    }
  }

  async function save(extra = {}) {
    saving.value = true
    try {
      const payload = isArrayForm ? [...form.value] : { ...toRaw(form), ...extra }
      await savePhotoContentApi({
        id: configId.value,
        configCode,
        configName,
        configType,
        contentJson: JSON.stringify(payload),
        status: 1,
      })
      showSuccess('保存成功')
      await load()
    } finally {
      saving.value = false
    }
  }

  return {
    loading,
    saving,
    configId,
    form,
    load,
    save,
  }
}
