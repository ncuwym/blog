<template>
  <div class="article-list">
    <div class="page-header">
      <h1>文章管理</h1>
      <router-link to="/admin/article/new" class="btn btn-primary">
        + 新建文章
      </router-link>
    </div>

    <div class="filter-bar">
      <el-select v-model="filterStatus" placeholder="筛选状态" @change="fetchArticles">
        <el-option label="全部" value="" />
        <el-option label="已发布" value="1" />
        <el-option label="草稿" value="0" />
      </el-select>
    </div>

    <el-table :data="articles" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="标题" min-width="200">
        <template #default="{ row }">
          <router-link :to="`/article/${row.id}`" target="_blank">
            {{ row.title }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column prop="category_name" label="分类" width="120" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.published ? 'success' : 'info'">
            {{ row.published ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="views" label="阅读" width="80" />
      <el-table-column prop="created_at" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.created_at) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="editArticle(row.id)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteArticle(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getArticles, deleteArticle as apiDeleteArticle, getCategories } from '../../api'

const router = useRouter()

const articles = ref([])
const filterStatus = ref('')

const fetchArticles = async () => {
  const params = { limit: 100 }
  if (filterStatus.value) {
    params.published = filterStatus.value
  }
  const res = await getArticles(params)
  articles.value = res.data.articles
}

const editArticle = (id) => {
  router.push(`/admin/article/edit/${id}`)
}

const deleteArticle = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '提示', {
      type: 'warning'
    })
    await apiDeleteArticle(id)
    ElMessage.success('删除成功')
    fetchArticles()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

onMounted(fetchArticles)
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

.filter-bar {
  margin-bottom: 16px;
}

.filter-bar .el-select {
  width: 200px;
}
</style>