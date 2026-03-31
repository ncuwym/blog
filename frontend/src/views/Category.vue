<template>
  <div class="category-page">
    <div class="container">
      <div class="page-header">
        <h1>{{ categoryName }}</h1>
        <p class="description" v-if="categoryDesc">{{ categoryDesc }}</p>
      </div>

      <div class="articles-grid">
        <article v-for="article in articles" :key="article.id" class="card article-card">
          <router-link :to="`/article/${article.id}`" class="article-link">
            <div class="article-cover" v-if="article.cover_image">
              <img :src="article.cover_image" :alt="article.title">
            </div>
            <div class="article-content">
              <div class="article-meta">
                <span class="date">{{ formatDate(article.created_at) }}</span>
                <span class="views">👁 {{ article.views }}</span>
              </div>
              <h2 class="article-title">{{ article.title }}</h2>
              <p class="article-summary">{{ article.summary }}</p>
            </div>
          </router-link>
        </article>
      </div>

      <div class="empty-state" v-if="articles.length === 0">
        <p>暂无文章</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getArticles, getCategories } from '../api'

const route = useRoute()

const articles = ref([])
const categoryName = ref('')
const categoryDesc = ref('')

const fetchArticles = async () => {
  const res = await getArticles({ category: route.params.name, limit: 100 })
  articles.value = res.data.articles
  
  // Get category info
  const catRes = await getCategories()
  const cat = catRes.data.find(c => c.slug === route.params.name)
  if (cat) {
    categoryName.value = cat.name
    categoryDesc.value = cat.description
  }
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

watch(() => route.params.name, fetchArticles, { immediate: true })
</script>

<style scoped>
.page-header {
  margin-bottom: 40px;
}

.page-header h1 {
  font-size: 36px;
  margin-bottom: 12px;
}

.description {
  color: var(--text-secondary);
  font-size: 18px;
}

.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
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
  height: 200px;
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

.article-title {
  font-size: 20px;
  margin-bottom: 12px;
  line-height: 1.4;
}

.article-summary {
  color: var(--text-secondary);
  line-height: 1.6;
}

.empty-state {
  text-align: center;
  padding: 80px 0;
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .articles-grid {
    grid-template-columns: 1fr;
  }
}
</style>
