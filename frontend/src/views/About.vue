<template>
  <div class="about-page">
    <div class="container">
      <div class="about-card card">
        <div class="about-header">
          <div class="avatar">
            <img src="https://api.dicebear.com/7.x/avataaars/svg?seed=devblog" alt="Avatar">
          </div>
          <h1>关于 DevBlog</h1>
        </div>
        
        <div class="about-content">
          <p>欢迎来到我的技术博客！</p>
          
          <h2>关于我</h2>
          <p>我是一名全栈开发者热爱技术，喜欢探索新技术。这个博客主要用于记录学习笔记和技术分享。</p>
          
          <h2>技术栈</h2>
          <ul>
            <li>前端：Vue 3, React, TypeScript</li>
            <li>后端：Node.js, Python, Go</li>
            <li>数据库：MySQL, PostgreSQL, MongoDB</li>
            <li>DevOps：Docker, Kubernetes, CI/CD</li>
          </ul>
          
          <h2>联系方式</h2>
          <div class="social-links">
            <a href="https://github.com" target="_blank" class="social-link">
              <span>GitHub</span>
            </a>
            <a href="https://twitter.com" target="_blank" class="social-link">
              <span>Twitter</span>
            </a>
            <a href="mailto:hello@example.com" class="social-link">
              <span>Email</span>
            </a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.about-card {
  max-width: 800px;
  margin: 0 auto;
  padding: 48px;
}

.about-header {
  text-align: center;
  margin-bottom: 40px;
}

.avatar {
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid var(--primary);
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.about-header h1 {
  font-size: 36px;
}

.about-content h2 {
  font-size: 24px;
  margin: 32px 0 16px;
  color: var(--text);
}

.about-content p {
  margin-bottom: 16px;
  line-height: 1.8;
}

.about-content ul {
  padding-left: 24px;
  margin-bottom: 16px;
}

.about-content li {
  margin-bottom: 8px;
  line-height: 1.6;
}

.social-links {
  display: flex;
  gap: 16px;
  margin-top: 24px;
}

.social-link {
  display: inline-flex;
  align-items: center;
  padding: 12px 24px;
  background: var(--primary);
  color: white;
  border-radius: 8px;
  font-weight: 500;
  transition: background 0.2s;
}

.social-link:hover {
  background: var(--primary-hover);
  color: white;
}

@media (max-width: 768px) {
  .about-card {
    padding: 24px;
  }
}
</style>
