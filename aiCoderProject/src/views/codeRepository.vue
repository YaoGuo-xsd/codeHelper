<script setup>

import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus'
import axios from 'axios'
import Cherry from 'cherry-markdown'
import 'cherry-markdown/dist/cherry-markdown.css'
import { useRouter } from 'vue-router'
 
const router = useRouter();
const titles = ref([])   // 接收文章标题
const currentArticleId = ref(-1)    //变量存储当前会话id  如果值为-1，表示当前没有历史对话
const currentTitle = ref("")  //用来保存当前文章标题
const currentArticle = ref()  // 用来接收当前文章
let cherryInstance = null
const dialogFormVisible = ref(false)  // 修改标题的表单

onMounted( async () => {
  console.log('查询全部对话')
  await findAllTiltes()
  if(titles.value.length != 0){  //有历史博客
    currentArticleId.value = titles.value[0].id
    currentTitle.value = titles.value[0].title
    console.log("当前博客title："+currentTitle.value)
    await findArticle()
    console.log("有历史博客，当前博客id：" + currentArticleId.value)
  }else{ 
    currentArticleId.value = -1
  } 
})

// 查询所有文章标题, 更新titles侧边栏
const findAllTiltes = async () => {
  const result = await axios.get('http://localhost:8080/articleTitle',{
    params: {
      uid: 1,
    }
  });
  if(result.data.code == 1){
    titles.value = result.data.data;
  }else{
    ElMessage.error('会话查询失败')
  }
}

// 根据currentArticleId查询文章页面,更新currentArticle,创造cherry实例
const findArticle = async () => {
  const result = await axios.get('http://localhost:8080/article',{
    params: {
      id: currentArticleId.value,
    }
  });
  if(result.data.code == 1){
    currentArticle.value = result.data.data;
    console.log(currentArticle.value)

    // 销毁之前的实例（如果存在）
    if (cherryInstance) {
      // Cherry 没有直接的销毁方法，我们需要清空容器
      const container = document.getElementById('article-content');
      if (container) {
        // 清空容器内容
        container.innerHTML = '';
      }
    }
    cherryInstance = new Cherry({
    id: 'article-content',
    value: currentArticle.value.contentMd,
    editor: {
      defaultModel: 'previewOnly',
    },
     previewer: {
      // 预览配置
      dom: false,
    },
    toolbars: {
      toolbar: false,
    },
    engine: {
      global: {
        htmlWhiteList: 'style|class|width|height',
        enableHtml: true,
      },   
      syntax: {
        codeBlock: {
          theme: 'vs',
          lineNumber: true,
          copyCode: true,
          customRenderer: null
        }}
    }
  })
  }else{
    ElMessage.error('会话查询失败')
  }
}

// 侧边栏选择文章
const articleSelect = (index) => {
  currentArticleId.value = parseInt(index)
  console.log(`加载博客 ${currentArticleId.value} 的消息`)
  const title_item = titles.value.find(item => item.id === parseInt(index));
  currentTitle.value = title_item?.title || '未找到';
  // 显示该文章
  findArticle()
}

// 编辑文章
const handleUpdate = () => {
  // 跳转到编辑页面，传递当前文章id
  console.log("当前文章id:"+currentArticleId.value)
  router.push({
    path: '/newarticle',
    query: {
      id: currentArticleId.value,
      title: currentTitle.value
    }
  })
  console.log("跳转.....")
}

// 删除文章
const handleDelete = async () => {
    console.log("删除按钮")
    const result = await axios.delete('http://localhost:8080/article',{
    params: {
      id: currentArticleId.value,
      uid: 1
    }
    });
    if(result.data.code == 1){
      ElMessage.success('文章删除成功')
      await findAllTiltes()
      if(titles.value.length != 0){  // 还有剩余的博客
        currentArticleId.value = titles.value[0].id
        currentTitle.value = titles.value[0].title
        console.log("当前博客title："+currentTitle.value)
        await findArticle()
        console.log("有历史博客，当前博客id：" + currentArticleId.value)
      }else{ 
        currentArticleId.value = -1
      } 
    }else{
      ElMessage.error('文章删除失败')
    }
}

</script>


<template>
  <el-container class="container" style="height:100vh;">
    <el-aside class="aside" width="300px">
      <!-- 使用 flex 布局容器 -->
      <div class="aside-content">

        <!-- 返回首页按钮 -->
        <div class="back-to-home">
          <router-link to="/index">
            <el-button type="primary" style="width:100%;" round size="large">
              返回首页
            </el-button>
          </router-link>
        </div>

        <!-- 新建文章按钮 - 固定不滚动 -->
        <div class="new-artical-btn">
            <router-link to="/newarticle">
                <el-button type="primary" @click="newConversation" style="width:100%;" round size="large">
                  新建文章
                </el-button>
            </router-link>
        </div>
        
        <!-- 会话菜单 - 可滚动区域 -->
        <el-menu
          v-if="titles.length != 0"
          :default-active="currentArticleId.toString()"
          @select="articleSelect"
          class="artical-title-menu"
        >
          <el-menu-item
            v-for="item in titles"
            :key="item.id"
            :index="item.id.toString()"
          >
            <span class="atitle-title-text">{{ item.title }}</span>
          </el-menu-item>
        </el-menu>
        <div v-else class="empty-tips">
            <p class="empty-text">暂无文章</p>
            <p class="empty-text">点击上方按钮开始记录吧</p>
        </div>
      </div>
    </el-aside>
    
    <el-main class="main">
        <div v-if="titles.length != 0">
            <div class="header">
                <div class="atitle-title">
                    {{currentTitle}}
                </div>
                <div class="atitle-options">
                    <el-button type="success" @click="handleUpdate">编辑</el-button>
                    <el-button type="danger" @click="handleDelete">删除</el-button>
                </div>
            </div>
            <!-- 用来展示文章 -->
         
            <div class="cherry-container">
                <div id="article-content" class="cherry-content-wrapper"></div>
            </div>
           
        </div>
        <div v-else>
            暂无文章
        </div>


    </el-main>
  </el-container>

</template>

<style scoped>


/* header部分 */
.header {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e8e8e8;
  padding-bottom: 20px;
}
.atitle-title {
  flex: 1;
  text-align: center;
  font-weight: bold;
  font-size: 20px;
}
.atitle-options {
  margin-left: auto;
}

.aside {
  /* 侧边栏本身设置为 flex 布局 */
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #ffffff;
  border-right: 1px solid #e8e8e8;
}

/* 侧边栏内部容器 */
.aside-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden; /* 隐藏外部滚动条 */
}

/* 返回首页按钮 */
.back-to-home {
  flex-shrink: 0; /* 防止按钮被压缩 */
  padding: 16px;
  background-color: #ffffff;
  border-bottom: 1px solid #e8e8e8;
}

/* 新建对话按钮 - 固定高度，不滚动 */
.new-artical-btn {
  flex-shrink: 0; /* 防止按钮被压缩 */
  padding: 16px;
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
}

/* 会话菜单 - 占据剩余空间并滚动 */
.artical-title-menu {
  flex: 1; /* 占据剩余所有空间 */
  overflow-y: auto; /* 垂直滚动 */
  overflow-x: hidden; /* 隐藏水平滚动 */
  border: none; /* 移除默认边框 */
}

/* 菜单项样式 */
.artical-title-menu .el-menu-item {
  height: 44px;
  line-height: 44px;
  padding: 0 16px;
  border-radius: 0;
  transition: all 0.2s;
}

.artical-title-menu .el-menu-item:hover {
  background-color: #e6f7ff;
}

.artical-title-menu .el-menu-item.is-active {
  background-color: #e6f7ff;
  color: #1890ff;
  font-weight: 500;
}

.atitle-title-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

/* 空状态提示 */
.empty-tips {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 20px;
  text-align: center;
  color: #8c8c8c;
}

.empty-text {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
  color: #595959;
}
.cherry-container {
  width: 100%;
  height: calc(100vh - 95px); /* 根据实际情况调整这个值 */
  overflow: hidden;
  border: 1px solid #e8e8e8; /* 可选，增加边框 */
  border-radius: 4px; /* 可选，圆角 */
}

/* 防止 Cherry Markdown 内部元素溢出 */
.cherry-container :deep(*) {
  box-sizing: border-box;
}

/* Cherry 内容包装器 */
.cherry-content-wrapper {
  width: 100%;
  height: 100%;
  overflow-y: auto;
  padding: 0; /* 添加内边距 */
}

/* 确保 Cherry 生成的编辑器/预览器不会影响布局 */
.cherry-container :deep(.cherry-editor),
.cherry-container :deep(.cherry-previewer) {
  width: 100% !important;
  height: 100% !important;
  max-height: 100% !important;
  overflow: auto !important;
}

</style>