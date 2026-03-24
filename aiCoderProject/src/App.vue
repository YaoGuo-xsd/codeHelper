<script setup>
import ElementDemo from './views/login.vue'
import ConvAside from './views/convAside.vue'
import Index from './views/index.vue'
import Test from './views/test.vue'

import 'cherry-markdown/dist/cherry-markdown.css';
</script>

<template>
<router-view></router-view>
<!-- <Test></Test> -->
</template>

<style>
/* 全局重置 */
html, body {
    margin: 0;
    padding: 0;
    width: 100%;
    height: 100%;
    overflow: hidden; /* 全局隐藏滚动条 */
}
</style>
