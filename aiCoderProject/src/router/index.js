import { createRouter, createWebHistory } from 'vue-router'

import IndexView from '@/views/index.vue'
import ConvView from '@/views/convAside.vue'
import LoginView from '@/views/login.vue'
import CodeRepoView from '@/views/codeRepository.vue'
import NewArticleView from '@/views/newArticle.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'login',
      component: LoginView
    },
    {
      path: '/index',
      name: 'index',
      component: IndexView
    },
    {  // 配置对话页面
      path: '/coder',
      name: 'coder',
      component: ConvView
    },
    {   // 配置展示博客页面
      path: '/coderepo',
      name: 'coderepo',
      component: CodeRepoView
    },
    {   //  配置新建博客页面
      path: '/newarticle',
      name: 'newarticle',
      component: NewArticleView
    }
  ]
})

export default router
