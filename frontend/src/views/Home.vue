<template>
  <div class="home-page">
    <div class="container">
      <div class="page-layout">
        <aside class="sidebar">
          <div class="card categories-card">
            <h3>分类</h3>
            <ul class="category-list">
              <li>
                <router-link to="/" :class="{ active: !currentCategory }">
                  全部文章
                </router-link>
              </li>
              <li v-for="cat in categories" :key="cat.id">
                <router-link 
                  :to="`/category/${cat.slug}`" 
                  :class="{ active: currentCategory === cat.slug }"
                >
                  {{ cat.name }}
                </router-link>
              </li>
            </ul>
          </div>
        </aside>

        <div class="main-area">
          <div class="articles-list">
            <article v-for="article in articles" :key="article.id" class="card article-card">
              <router-link :to="`/article/${article.id}`" class="article-link">
                <div class="article-cover" v-if="article.cover_image">
                  <img :src="article.cover_image" :alt="article.title">
                </div>
                <div class="article-content">
                  <div class="article-meta">
                    <span class="category" v-if="article.category_name">
                      {{ article.category_name }}
                    </span>
                    <span class="date">{{ formatDate(article.created_at) }}</span>
                    <span class="views">👁 {{ article.views }}</span>
                  </div>
                  <h2 class="article-title">{{ article.title }}</h2>
                  <p class="article-summary">{{ article.summary }}</p>
                  <div class="article-tags" v-if="article.tags && article.tags.length">
                    <span v-for="tag in article.tags" :key="tag" class="tag">{{ tag }}</span>
                  </div>
                </div>
              </router-link>
            </article>
          </div>

          <div class="pagination" v-if="totalPages > 1">
            <button 
              :disabled="page <= 1" 
              @click="changePage(page - 1)"
            >
              上一页
            </button>
            <span class="page-info">{{ page }} / {{ totalPages }}</span>
            <button 
              :disabled="page >= totalPages" 
              @click="changePage(page + 1)"
            >
              下一页
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArticles, getCategories } from '../api'

const route = useRoute()
const router = useRouter()

const articles = ref([])
const categories = ref([])
const page = ref(1)
const limit = 10
const total = ref(0)

const currentCategory = ref(null)

const totalPages = computed(() => Math.ceil(total.value / limit))

import { computed } from 'vue'

const fetchArticles = async () => {
  const params = { page: page.value, limit }
  if (currentCategory.value) {
    params.category = currentCategory.value
  }
  const res = await getArticles(params)
  articles.value = res.data.articles
  total.value = res.data.total
}

const fetchCategories = async () => {
  const res = await getCategories()
  categories.value = res.data
}

const changePage = (newPage) => {
  page.value = newPage
  fetchArticles()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

watch(() => route.params.name, (newName) => {
  currentCategory.value = newName || null
  page.value = 1
  fetchArticles()
}, { immediate: true })

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.page-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 32px;
}

.sidebar {
  position: sticky;
  top: 100px;
  height: fit-content;
}

.categories-card h3 {
  font-size: 18px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--primary);
}

.category-list {
  list-style: none;
}

.category-list li {
  margin-bottom: 8px;
}

.category-list a {
  display: block;
  padding: 10px 16px;
  border-radius: 8px;
  color: var(--text-secondary);
  transition: all 0.2s;
}

.category-list a:hover {
  background: #F1F5F9;
  color: var(--primary);
}

.category-list a.active {
  background: var(--primary);
  color: white;
}

.articles-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.article-card {
  transition: transform 0.2s, box-shadow 0.2s;
}

.article-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.article-link {
  display: block;
  color: inherit;
}

.article-cover {
  margin: -24px -24px 24px -24px;
  border-radius: 12px 12px 0 0;
  overflow: hidden;
}

.article-cover img {
  width: 100%;
  height: 240px;
  object-fit: cover;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.category {
  background: var(--primary);
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.article-title {
  font-size: 24px;
  margin-bottom: 12px;
  color: var(--text);
  line-height: 1.4;
}

.article-summary {
  color: var(--text-secondary);
  margin-bottom: 16px;
  line-height: 1.6;
}

.article-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  background: #F1F5F9;
  color: var(--text-secondary);
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.page-info {
  padding: 0 16px;
  color: var(--text-secondary);
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .page-layout {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    position: static;
  }
}
</style>
