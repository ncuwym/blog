<template>
  <div class="article-page">
    <div class="container">
      <div class="article-layout">
        <article class="article-main" v-if="article">
          <div class="article-header">
            <div class="article-meta">
              <router-link 
                v-if="article.category_slug" 
                :to="`/category/${article.category_slug}`"
                class="category"
              >
                {{ article.category_name }}
              </router-link>
              <span class="date">{{ formatDate(article.created_at) }}</span>
              <span class="views">👁 {{ article.views }} 阅读</span>
            </div>
            <h1 class="article-title">{{ article.title }}</h1>
            <div class="article-tags" v-if="article.tags && article.tags.length">
              <span v-for="tag in article.tags" :key="tag" class="tag">{{ tag }}</span>
            </div>
          </div>

          <div class="article-cover" v-if="article.cover_image">
            <img :src="article.cover_image" :alt="article.title">
          </div>

          <div class="markdown-body" v-html="renderedContent"></div>

          <div class="article-footer">
            <div class="nav-links">
              <router-link v-if="prevArticle" :to="`/article/${prevArticle.id}`" class="nav-link prev">
                <span class="label">← 上一篇</span>
                <span class="title">{{ prevArticle.title }}</span>
              </router-link>
              <router-link v-if="nextArticle" :to="`/article/${nextArticle.id}`" class="nav-link next">
                <span class="label">下一篇 →</span>
                <span class="title">{{ nextArticle.title }}</span>
              </router-link>
            </div>
          </div>

          <!-- Gitalk 评论 -->
          <div class="gitalk-container">
            <div id="gitalk-container"></div>
          </div>
        </article>

        <aside class="sidebar">
          <div class="card toc-card" v-if="article">
            <h3>目录</h3>
            <div class="toc" v-html="toc"></div>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { getArticle, getArticles, getConfig } from '../api'
import { marked } from 'marked'
import hljs from 'highlight.js'
import Gitalk from 'gitalk'
import 'gitalk/dist/gitalk.css'

const route = useRoute()

const article = ref(null)
const prevArticle = ref(null)
const nextArticle = ref(null)
const toc = ref('')

// Configure marked
marked.setOptions({
  highlight: (code, lang) => {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(code, { language: lang }).value
    }
    return hljs.highlightAuto(code).value
  },
  breaks: true
})

const renderedContent = computed(() => {
  if (!article.value) return ''
  return marked(article.value.content)
})

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const gitalkConfig = ref(null)

const initGitalk = async () => {
  try {
    const res = await getConfig()
    gitalkConfig.value = res.data
    
    // 如果没有配置 Gitalk，跳过
    if (!gitalkConfig.value.clientID || !gitalkConfig.value.repo) {
      console.warn('Gitalk not configured, skipping...')
      return
    }
    
    const gitalk = new Gitalk({
      clientID: gitalkConfig.value.clientID,
      clientSecret: 'GITALK_CLIENT_SECRET', // 生产环境建议通过后端代理
      repo: gitalkConfig.value.repo,
      owner: gitalkConfig.value.owner,
      admin: gitalkConfig.value.admin,
      id: location.pathname.substring(0, 50),
      distractionFreeMode: false,
      language: 'zh-CN'
    })

    gitalk.render('gitalk-container')
  } catch (e) {
    console.error('Failed to init Gitalk:', e)
  }
}

const fetchArticle = async () => {
  const res = await getArticle(route.params.id)
  article.value = res.data

  // Get prev/next articles
  const allRes = await getArticles({ limit: 100 })
  const articles = allRes.data.articles
  const idx = articles.findIndex(a => a.id === article.value.id)
  prevArticle.value = idx > 0 ? articles[idx - 1] : null
  nextArticle.value = idx < articles.length - 1 ? articles[idx + 1] : null

  // Generate TOC
  const headings = article.value.content.match(/^#{1,3}\s.+$/gm) || []
  toc.value = headings.map(h => {
    const level = h.match(/^#+/)[0].length
    const text = h.replace(/^#+\s/, '')
    const slug = text.toLowerCase().replace(/[^\w\u4e00-\u9fa5]+/g, '-')
    return `<a href="#${slug}" class="toc-level-${level}">${text}</a>`
  }).join('')

  await nextTick()
  // Uncomment to enable Gitalk after configuring
  // initGitalk()
}

watch(() => route.params.id, fetchArticle, { immediate: true })
</script>

<style scoped>
.article-layout {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 32px;
}

.article-main {
  background: var(--card-bg);
  border-radius: 12px;
  box-shadow: var(--shadow);
  padding: 40px;
}

.article-header {
  margin-bottom: 32px;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  font-size: 14px;
  color: var(--text-secondary);
}

.category {
  background: var(--primary);
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.article-title {
  font-size: 36px;
  line-height: 1.3;
  margin-bottom: 16px;
}

.article-tags {
  display: flex;
  gap: 8px;
}

.tag {
  background: #F1F5F9;
  color: var(--text-secondary);
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.article-cover {
  margin: 0 -40px 32px -40px;
}

.article-cover img {
  width: 100%;
  height: auto;
  border-radius: 0;
}

.article-footer {
  margin-top: 48px;
  padding-top: 32px;
  border-top: 1px solid var(--border);
}

.nav-links {
  display: flex;
  justify-content: space-between;
  gap: 24px;
}

.nav-link {
  flex: 1;
  padding: 16px;
  background: #F8FAFC;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.nav-link .label {
  font-size: 12px;
  color: var(--text-secondary);
}

.nav-link .title {
  font-weight: 500;
  color: var(--text);
}

.nav-link:hover .title {
  color: var(--primary);
}

.sidebar {
  position: sticky;
  top: 100px;
  height: fit-content;
}

.toc-card h3 {
  font-size: 16px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--primary);
}

.toc {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.toc a {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.5;
}

.toc a:hover {
  color: var(--primary);
}

.toc-level-1 { padding-left: 0; font-weight: 600; }
.toc-level-2 { padding-left: 16px; }
.toc-level-3 { padding-left: 32px; font-size: 13px; }

@media (max-width: 1024px) {
  .article-layout {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    display: none;
  }
  
  .article-main {
    padding: 24px;
  }
  
  .article-cover {
    margin: 0 -24px 24px -24px;
  }
  
  .article-title {
    font-size: 28px;
  }
}
</style>
