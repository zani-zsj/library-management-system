<template>
  <div class="layout">
    <CategorySidebar @select="handleCategorySelect" />
    <div class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </div>
</template>

<script setup>
import CategorySidebar from '../components/CategorySidebar.vue'

const handleCategorySelect = (categoryId) => {
  console.log('Selected category:', categoryId)
}
</script>

<style scoped>
.layout {
  width: 100%;
  height: 100%;
  display: flex;
}

.main-content {
  flex: 1;
  height: 100%;
  padding: 32px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
</style>