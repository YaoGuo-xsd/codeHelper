<script setup>
import { ref, onMounted } from 'vue'
import Cherry from 'cherry-markdown'
import 'cherry-markdown/dist/cherry-markdown.css'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter();   //用于路由跳转
const route = useRoute();   // 用于接受路由传递的参数
const articleId = ref(null)  // 用于存储编辑文章的id,如果是新建则为null, 否则为编辑
const articleTitle = ref('')  //文章标题
const artical = ref()  //用于接收文章
let cherryInstance = null

onMounted(async () => {
  // 接收route传递的参数
  articleId.value = route.query.id || null
  articleTitle.value = route.query.title || ''
  console.log("接收到参数id:"+ articleId.value + "接收到参数title:" + articleTitle.value)

  // 创建cherry实例
  cherryInstance = new Cherry({
    id: 'cherry-editor-container',
    editor: {
      defaultModel: 'edit&preview',
      adjust: {
        proportion: 0.5,
        minEditor: 0.3,
        minPreview: 0.3
      }
    },
    toolbars: {
      showToolbar: true,
      toolbar: [
        'bold', 'italic','strikethrough','|',
        'color','header','|',
        'list','image','link','hr','code','table','togglePreview',
      ]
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
  console.log("当前状态:"+ articleId.value)

  //如果是编辑模式,将文章内容回显
  if(articleId.value){
    console.log("进入编辑模式")
    const result = await axios.get('http://localhost:8080/article',{
      params: {
        id: articleId.value,
      }
    });
    if(result.data.code == 1){
      artical.value = result.data.data
      console.log(artical.value)
      cherryInstance.setValue(artical.value.contentMd, true)
    }
  }else{
    console.log("进入新建模式")
  }

})

// 保存文章
const save = async () => {
  const markdownContent = cherryInstance?.getValue() || ''
  const htmlContent = cherryInstance?.getHtml() || ''
  
  //状态判断
  if(articleId.value){
    console.log("进入编辑模式")
    const result = await axios.put('http://localhost:8080/article',{
      id: articleId.value,
      title: articleTitle.value,
      contentMd: markdownContent,
      contentHtml: htmlContent,
      uid: 1
    });
    if(result.data.code == 1){
      ElMessage.success('文章保存成功')
      router.push('/coderepo')
      console.log('跳转到:展示页面')
    }else{
      ElMessage.error('文章保存失败')
    }
  }else{
    console.log("进入新建模式")
    const result = await axios.post('http://localhost:8080/article',{
      title: articleTitle.value,
      contentMd: markdownContent,
      contentHtml: htmlContent,
      uid: 1
    });
    if(result.data.code == 1){
      ElMessage.success('文章保存成功')
      router.push('/coderepo')
      console.log('跳转到:展示页面')
    }else{
      ElMessage.error('文章保存失败')
    }
  }
}

// 修改3: 添加取消编辑方法
const cancel = () => {
  articleTitle.value = ''
  if (cherryInstance) {
    cherryInstance.setValue('')
  }
  console.log('已取消编辑，内容已清空')
  router.push('/coderepo')
}

</script>

<template>
  <div class="container">

    <div class="header">
      <span>输入文章标题：</span>
      <el-input
        v-model="articleTitle"
        type="text"
        size="large"
        maxlength="50"
        show-word-limit
        placeholder="输入标题（最多50字）..."
        class="title-input"
      />
      <el-button type="primary" size="large" @click="save">保存文章</el-button>
      <el-button type="primary" size="large" @click="cancel">取消编辑</el-button>
    </div>

    <div id="cherry-editor-container" class="cherry-editor-container"></div>
  </div>
</template>

<style scoped>
.container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  position: sticky;
  top: 0;
  background: white;
  z-index: 100;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  padding: 10px;
  gap: 10px;
}

.header span {
  font-size: 24px;
  font-weight: bold; 
}

.header .el-input {
  flex: 1;
}

.header :deep(.title-input .el-input__inner) {
  font-weight: bold;
  font-size: 24px;
}

.cherry-editor-container {
  flex: 1;
  overflow: auto;
}
</style>