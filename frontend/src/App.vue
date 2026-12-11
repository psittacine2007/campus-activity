<script setup>
import Navbar from './components/Navbar.vue'
</script>

<template>
  <div class="app-shell">
    <Navbar />
    <main id="main-content" class="main-content">
      <RouterView />
    </main>
    <footer class="site-footer">
      <div class="container footer-inner">
        <strong>校园活动发现与个人计划平台</strong>
        <span>Vue 3 · Spring Boot · MySQL｜JavaEE 课程项目</span>
      </div>
    </footer>
  </div>
</template>
