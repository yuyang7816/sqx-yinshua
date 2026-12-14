<script setup>
import { onMounted, ref } from 'vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import RichTextEditor from '@/components/common/RichTextEditor.vue'
import { usePhotoContent } from '@/composables/usePhotoContent'

const activeTab = ref('home')

const homeConfig = usePhotoContent('home_hero', '首页运营', 'home', {
  eyebrow: '',
  title: '',
  desc: '',
  vipTitle: '',
  vipDesc: '',
  caseMeta: '',
})

const agreementConfig = usePhotoContent('user_agreement', '隐私与协议', 'agreement', {
  title: '',
  content: '',
})

const aboutConfig = usePhotoContent('about_us', '关于我们', 'about', {
  title: '',
  content: '',
})

const customerConfig = usePhotoContent('customer_service', '客服配置', 'service', {
  title: '',
  desc: '',
  phoneEnabled: true,
  phone: '',
  wechatEnabled: false,
  wechatId: '',
  wechatQrCode: '',
  onlineEnabled: false,
})

const helpConfig = usePhotoContent('help_faq', '帮助中心', 'faq', [])

const inviteConfig = usePhotoContent('invite_config', '邀请配置', 'invite', {
  posterUrl: '',
  shareText: '',
  inviteRules: [
    '好友需通过邀请链接注册，并填写链接中的邀请码，邀请才算成功。',
    '邀请成功后，您将获得 1 次免费提现保存权益。',
    '已邀请成功的好友会同步展示在邀请好友列表中。',
  ],
})

function addInviteRule() {
  if (!Array.isArray(inviteConfig.form.inviteRules)) {
    inviteConfig.form.inviteRules = []
  }
  inviteConfig.form.inviteRules.push('')
}

function removeInviteRule(index) {
  inviteConfig.form.inviteRules.splice(index, 1)
}

function addHelpItem() {
  if (!Array.isArray(helpConfig.form.value)) {
    helpConfig.form.value = []
  }
  helpConfig.form.value.push({ title: '', content: '' })
}

function removeHelpItem(index) {
  helpConfig.form.value.splice(index, 1)
}

async function loadActiveTab() {
  if (activeTab.value === 'home') await homeConfig.load()
  if (activeTab.value === 'agreement') await agreementConfig.load()
  if (activeTab.value === 'about') await aboutConfig.load()
  if (activeTab.value === 'customer') await customerConfig.load()
  if (activeTab.value === 'help') await helpConfig.load()
  if (activeTab.value === 'invite') await inviteConfig.load()
}

async function saveActiveTab() {
  if (activeTab.value === 'home') await homeConfig.save()
  if (activeTab.value === 'agreement') await agreementConfig.save()
  if (activeTab.value === 'about') await aboutConfig.save()
  if (activeTab.value === 'customer') await customerConfig.save()
  if (activeTab.value === 'help') await helpConfig.save()
  if (activeTab.value === 'invite') await inviteConfig.save()
}

onMounted(loadActiveTab)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>内容配置</strong>
    </template>

    <el-tabs v-model="activeTab" @tab-change="loadActiveTab">
      <el-tab-pane label="首页运营" name="home">
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="首页运营配置说明"
          description="该配置控制用户端首页顶部营销卡片、会员 Banner 文案，以及案例区右侧统计文案；会员页顶部标题/描述也会读取这里的 vipTitle、vipDesc。"
          style="margin-bottom: 16px;"
        />
        <el-form v-loading="homeConfig.loading.value" label-width="120px" style="max-width: 720px;">
          <el-form-item label="顶部标签"><el-input v-model="homeConfig.form.eyebrow" placeholder="如：限时福利" /></el-form-item>
          <el-form-item label="首页主标题"><el-input v-model="homeConfig.form.title" /></el-form-item>
          <el-form-item label="首页描述"><el-input v-model="homeConfig.form.desc" type="textarea" :rows="3" /></el-form-item>
          <el-form-item label="会员标题"><el-input v-model="homeConfig.form.vipTitle" /></el-form-item>
          <el-form-item label="会员描述"><el-input v-model="homeConfig.form.vipDesc" /></el-form-item>
          <el-form-item label="案例统计文案"><el-input v-model="homeConfig.form.caseMeta" placeholder="如：已有 12,482 人修复成功" /></el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="homeConfig.saving.value" @click="saveActiveTab">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="隐私与协议" name="agreement">
        <el-form v-loading="agreementConfig.loading.value" label-width="120px" style="max-width: 960px;">
          <el-form-item label="标题"><el-input v-model="agreementConfig.form.title" /></el-form-item>
          <el-form-item label="正文">
            <RichTextEditor
              v-model="agreementConfig.form.content"
              placeholder="请输入隐私与协议正文，支持字体大小、加粗、对齐、列表等排版"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="agreementConfig.saving.value" @click="saveActiveTab">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="关于我们" name="about">
        <el-form v-loading="aboutConfig.loading.value" label-width="120px" style="max-width: 960px;">
          <el-form-item label="标题"><el-input v-model="aboutConfig.form.title" /></el-form-item>
          <el-form-item label="正文">
            <RichTextEditor
              v-model="aboutConfig.form.content"
              placeholder="请输入关于我们正文，支持字体大小、加粗、对齐、列表等排版"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="aboutConfig.saving.value" @click="saveActiveTab">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="客服配置" name="customer">
        <el-form v-loading="customerConfig.loading.value" label-width="140px" style="max-width: 760px;">
          <el-form-item label="页面标题"><el-input v-model="customerConfig.form.title" /></el-form-item>
          <el-form-item label="页面描述"><el-input v-model="customerConfig.form.desc" type="textarea" :rows="3" /></el-form-item>
          <el-divider content-position="left">电话联系</el-divider>
          <el-form-item label="启用电话客服"><el-switch v-model="customerConfig.form.phoneEnabled" /></el-form-item>
          <el-form-item label="客服电话"><el-input v-model="customerConfig.form.phone" placeholder="用户端点击可直接拨打" /></el-form-item>
          <el-divider content-position="left">微信联系</el-divider>
          <el-form-item label="启用微信客服"><el-switch v-model="customerConfig.form.wechatEnabled" /></el-form-item>
          <el-form-item label="微信号"><el-input v-model="customerConfig.form.wechatId" /></el-form-item>
          <el-form-item label="微信二维码">
            <ImageUpload v-model="customerConfig.form.wechatQrCode" tip="上传微信二维码，用户端将展示图片和微信号" />
          </el-form-item>
          <el-divider content-position="left">在线对话</el-divider>
          <el-form-item label="启用在线客服"><el-switch v-model="customerConfig.form.onlineEnabled" /></el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="customerConfig.saving.value" @click="saveActiveTab">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="邀请配置" name="invite">
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="邀请配置说明"
          description="该配置控制用户端邀请页顶部海报、分享文案，以及邀请说明列表；好友通过邀请链接注册成功后，邀请奖励才会发放。"
          style="margin-bottom: 16px;"
        />
        <el-form v-loading="inviteConfig.loading.value" label-width="120px" style="max-width: 720px;">
          <el-form-item label="邀请海报">
            <ImageUpload v-model="inviteConfig.form.posterUrl" tip="上传邀请页顶部展示的海报图片，建议宽度 750px 以上" />
          </el-form-item>
          <el-form-item label="邀请海报语">
            <el-input
              v-model="inviteConfig.form.shareText"
              type="textarea"
              :rows="5"
              placeholder="如：我在用 AI 相册修复老照片，效果很棒，邀请你一起体验！"
            />
          </el-form-item>
          <el-form-item label="邀请说明">
            <div class="invite-rules-editor">
              <el-button type="primary" plain @click="addInviteRule">新增说明</el-button>
              <el-empty v-if="!inviteConfig.form.inviteRules?.length" description="暂无邀请说明，请点击新增说明" />
              <el-card
                v-for="(item, index) in inviteConfig.form.inviteRules"
                :key="index"
                shadow="never"
                class="invite-rule-card"
              >
                <template #header>
                  <div class="help-card-header">
                    <span>说明 {{ index + 1 }}</span>
                    <el-button link type="danger" @click="removeInviteRule(index)">删除</el-button>
                  </div>
                </template>
                <el-input
                  v-model="inviteConfig.form.inviteRules[index]"
                  type="textarea"
                  :rows="2"
                  placeholder="请输入邀请说明，将展示在用户端邀请页"
                />
              </el-card>
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="inviteConfig.saving.value" @click="saveActiveTab">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="帮助中心" name="help">
        <div v-loading="helpConfig.loading.value">
          <el-button type="primary" plain @click="addHelpItem">新增问答</el-button>
          <el-empty v-if="!helpConfig.form.value.length" description="暂无帮助内容，请点击新增问答" />
          <el-card v-for="(item, index) in helpConfig.form.value" :key="index" shadow="never" style="margin-top: 16px;">
            <template #header>
              <div class="help-card-header">
                <span>问答 {{ index + 1 }}</span>
                <el-button link type="danger" @click="removeHelpItem(index)">删除</el-button>
              </div>
            </template>
            <el-form label-width="80px">
              <el-form-item label="标题"><el-input v-model="item.title" placeholder="问题标题" /></el-form-item>
              <el-form-item label="内容"><el-input v-model="item.content" type="textarea" :rows="4" placeholder="问题解答" /></el-form-item>
            </el-form>
          </el-card>
          <div style="margin-top: 16px;">
            <el-button type="primary" :loading="helpConfig.saving.value" @click="saveActiveTab">保存</el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<style scoped>
.help-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.invite-rules-editor {
  width: 100%;
}

.invite-rule-card {
  margin-top: 16px;
}
</style>
