<template>
  <div class="article-edit">
    <div class="page-header">
      <h1>{{ isEdit ? '编辑文章' : '新建文章' }}</h1>
      <div class="header-actions">
        <el-button @click="router.back()">取消</el-button>
        <el-button type="primary" @click="saveArticle(false)">保存草稿</el-button>
        <el-button type="success" @click="saveArticle(true)">发布</el-button>
      </div>
    </div>

    <div class="editor-layout">
      <div class="editor-main">
        <el-form label-position="top">
          <el-form-item label="标题">
            <el-input v-model="form.title" placeholder="请输入文章标题" size="large" />
          </el-form-item>

          <el-form-item label="摘要">
            <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="请输入文章摘要" />
          </el-form-item>

          <el-form-item label="封面图">
            <el-input v-model="form.cover_image" placeholder="输入图片 URL" />
          </el-form-item>

          <el-form-item label="正文 (Markdown)">
            <div class="markdown-editor">
              <textarea 
                v-model="form.content" 
                placeholder="使用 Markdown 编写文章内容..."
              ></textarea>
              <div class="editor-toolbar">
                <el-button size="small" @click="insertMarkdown('**', '**')">粗体</el-button>
                <el-button size="small" @click="insertMarkdown('*', '*')">斜体</el-button>
                <el-button size="small" @click="insertMarkdown('# ', '')">H1</el-button>
                <el-button size="small" @click="insertMarkdown('## ', '')">H2</el-button>
                <el-button size="small" @click="insertMarkdown('```javascript\n', '\n```')">代码</el-button>
                <el-button size="small" @click="insertMarkdown('[', '](url)')">链接</el-button>
                <el-button size="small" @click="insertMarkdown('![alt](', ')')">图片</el-button>
              </div>
            </div>
          </el-form-item>

          <div class="preview-section" v-if="form.content">
            <h3>预览</h3>
            <div class="markdown-body" v-html="previewContent"></div>
          </div>
        </el-form>
      </div>

      <aside class="editor-sidebar">
        <el-card>
          <template #header>
            <span>设置</span>
          </template>

          <el-form label-position="top">
            <el-form-item label="分类">
              <el-select v-model="form.category_id" placeholder="选择分类" style="width: 100%">
                <el-option 
                  v-for="cat in categories" 
                  :key="cat.id" 
                  :label="cat.name" 
                  :value="cat.id" 
                />
              </el-select>
            </el-form-item>

            <el-form-item label="标签 (逗号分隔)">
              <el-input v-model="tagsInput" placeholder="Vue, React, Node.js" />
            </el-form-item>

            <el-form-item label="发布状态">
              <el-switch v-model="form.published" active-text="已发布" inactive-text="草稿" />
            </el-form-item>
          </el-form>
        </el-card>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getArticle, createArticle, updateArticle, getCategories } from '../../api'
import { marked } from 'marked'
import hljs from 'highlight.js'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)

const form = ref({
  title: '',
  content: '',
  summary: '',
  category_id: null,
  cover_image: '',
  published: true
})

const tagsInput = ref('')
const categories = ref([])

marked.setOptions({
  highlight: (code, lang) => {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(code, { language: lang }).value
    }
    return hljs.highlightAuto(code).value
  }
})

const previewContent = computed(() => {
  return form.value.content ? marked(form.value.content) : ''
})

const fetchCategories = async () => {
  const res = await getCategories()
  categories.value = res.data
}

const fetchArticle = async () => {
  if (!isEdit.value) return
  const res = await getArticle(route.params.id)
  const article = res.data
  form.value = {
    title: article.title,
    content: article.content,
    summary: article.summary || '',
    category_id: article.category_id,
    cover_image: article.cover_image || '',
    published: article.published
  }
  // tags 可能是 JSON 字符串或数组
  const tags = typeof article.tags === 'string' ? JSON.parse(article.tags) : (article.tags || [])
  tagsInput.value = tags.join(', ')
}

const insertMarkdown = (before, after) => {
  const textarea = document.querySelector('.markdown-editor textarea')
  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const text = form.value.content
  
  form.value.content = text.substring(0, start) + before + text.substring(start, end) + after + text.substring(end)
  
  textarea.focus()
  textarea.setSelectionRange(start + before.length, end + before.length)
}

const saveArticle = async (publish) => {
  if (!form.value.title) {
    return ElMessage.warning('请输入文章标题')
  }
  if (!form.value.content) {
    return ElMessage.warning('请输入文章内容')
  }

  const data = {
    title: form.value.title,
    content: form.value.content,
    summary: form.value.summary,
    coverImage: form.value.cover_image,
    published: publish,
    tags: JSON.stringify(tagsInput.value.split(',').map(t => t.trim()).filter(t => t)),
    category: form.value.category_id ? { id: form.value.category_id } : null
  }

  try {
    if (isEdit.value) {
      await updateArticle(route.params.id, data)
      ElMessage.success('更新成功')
    } else {
      await createArticle(data)
      ElMessage.success('创建成功')
    }
    router.push('/admin')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  fetchCategories()
  fetchArticle()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.editor-layout {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 24px;
}

.editor-main {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 24px;
}

.markdown-editor {
  display: flex;
  flex-direction: column;
  border: 1px solid var(--border);
  border-radius: 8px;
  overflow: hidden;
}

.markdown-editor textarea {
  width: 100%;
  min-height: 400px;
  padding: 16px;
  border: none;
  resize: vertical;
  font-family: 'JetBrains Mono', monospace;
  font-size: 14px;
  line-height: 1.6;
}

.markdown-editor textarea:focus {
  outline: none;
}

.editor-toolbar {
  padding: 8px 16px;
  background: #F8FAFC;
  border-top: 1px solid var(--border);
  display: flex;
  gap: 8px;
}

.preview-section {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--border);
}

.preview-section h3 {
  margin-bottom: 16px;
  color: var(--text-secondary);
}

.preview-section .markdown-body {
  background: #F8FAFC;
  padding: 24px;
  border-radius: 8px;
  max-height: 400px;
  overflow-y: auto;
}

.editor-sidebar .el-card {
  position: sticky;
  top: 24px;
}

@media (max-width: 1024px) {
  .editor-layout {
    grid-template-columns: 1fr;
  }
}
</style>