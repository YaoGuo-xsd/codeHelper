<script setup>

import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
 
const titles = ref([])   // 接收会话标题，用于展示会话菜单 
const conversations = ref([])   // 单个会话中的详细对话 1-用户，0-AI
const currentConversationId = ref(-1)    //变量存储当前会话id  如果值为-1，表示当前没有历史对话
const currentTitle = ref("")  //用来保存当前会话标题
const dialogFormVisible = ref(false)  // 修改标题的表单

onMounted( async () => {
  console.log('查询全部对话')
  await findAllTiltes()
  if(titles.value.length != 0){  //有历史会话
    currentConversationId.value = titles.value[0].id
    currentTitle.value = titles.value[0].title
    console.log("当前对话title："+currentTitle.value)
    findAllConvs(currentConversationId.value)
    console.log("有历史对话，当前对话id：" + currentConversationId.value)
  }else{ 
    currentConversationId.value = -1
  }
})

// 查询当前对话的标题
const handleCurrentTitle = async (currentId) => {
  const result = await axios.get('http://localhost:8080/getTitle',{
    params: {
      uid: 1,
      cid: currentId
    }
  })
  if(result.data.code == 1){
    currentTitle.value = result.data.data.title
    console.log("正在获取当前对话标题"+ currentTitle.value)
  }
}

// 菜单选中会话跳转（title）
const conversationSelect = (index) => {
  currentConversationId.value = parseInt(index)
  console.log(`加载会话 ${currentConversationId.value} 的消息`)
  findAllConvs(currentConversationId.value)  //更新该会话详细对话数据
  handleCurrentTitle(currentConversationId.value)  //更新该对话标题
}

// 用于创建新会话(新title)
const newConversation = async () => {
  const titleText = '会话' + Date.now().toString()
  const result = await axios.post('http://localhost:8080/title',{
    title: titleText,
    uid: 1
  });
  if(result.data.code == 1){
    ElMessage.success('会话创建成功')
    currentConversationId.value = result.data.data
    const newTitle = {
      id: result.data.data,
      title: titleText,
      uid: 1
    }
    titles.value.unshift(newTitle)  //更新会话菜单
    currentTitle.value = titleText;  //更新标题
    await findAllConvs(currentConversationId.value)
  }else{
    ElMessage.error('会话创建失败')
  }
}

// 查询所有会话(查询title 更新titles列表)
const findAllTiltes = async () => {
  const result = await axios.get('http://localhost:8080/title',{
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

// 根据uid,cid查询所有对话数据 （更新conversations列表）
const findAllConvs = async (titleId) => {
  const result = await axios.get('http://localhost:8080/allConvs',{
    params: {
      uid: 1,
      cid: titleId
    }
  });
  if(result.data.code == 1){
    conversations.value = result.data.data;
    console.log("（来自：查询所有对话数据）当前会话id:"+titleId)
    console.log(conversations.value)
  }else{
    ElMessage.error('会话查询失败')
  }
}

// 修改会话标题按钮处理
const handleUpdate = async () => {
  console.log("现在开始修改标题")
    const result = await axios.put('http://localhost:8080/title',{
    title: currentTitle.value,
    id: currentConversationId.value,
    uid: 1
  });
  if(result.data.code == 1){
    ElMessage.success('标题修改成功')
    const index = titles.value.findIndex(item => item.id === currentConversationId.value)
    titles.value[index].title = currentTitle.value
    dialogFormVisible.value = false
  }else{
    ElMessage.error('标题修改失败')
  }
}

// 根据cid和uid删除所有对话（qa表中详细对话）
const deleteConvs = async (deleteId) => {
  const result = await axios.delete('http://localhost:8080/delConvs', {
    params: {
      cid: deleteId,
      uid: 1
    }
  });
    if(result.data.code == 1){
    console.log("会话" + deleteId + "详细对话已经删除")
  }else{
    console.log("删除会话详细数据失败")
  }
}

// 根据cid和uid删除标题
const deleteTitle = async (deleteTitleId) => {
  const result = await axios.delete('http://localhost:8080/title', {
    params: {
      cid: deleteTitleId,
      uid: 1
    }
  });
    if(result.data.code == 1){
    console.log("会话" + deleteTitleId + "的标题已经删除")
  }else{
    console.log("删除会话标题失败")
  }
}

// 删除按钮处理
const handleDelete = () => {
  if(currentConversationId.value === -1){ return }
  ElMessageBox.confirm(
    '该会话将被删除，数据不可恢复。确认吗？',
    '提醒',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then( async () => {    //确认时操作
      await deleteConvs(currentConversationId.value)
      await deleteTitle(currentConversationId.value)
      await findAllTiltes()  //更新菜单
      if(titles.value.length != 0){  //仍然有历史会话
      currentConversationId.value = titles.value[0].id
      currentTitle.value = titles.value[0].title 
      console.log("（来自删除按钮处理）当前对话title："+currentTitle.value)
      await findAllConvs(currentConversationId.value)
      console.log("（来自删除按钮处理）有历史对话，当前对话id：" + currentConversationId.value)
      }else{ 
        currentConversationId.value = -1
        currentTitle.value = ""  // 旧标题设置为空
        conversations.value = [] 
      }
    })
    .catch(() => {   //取消时操作
      ElMessage({
        type: 'info',
        message: '删除已取消',
      })
    })  
}


// 流式响应控制变量
const input = ref('')   // 接收用户提问
const isStreaming = ref(false)  // 防止在流式响应中重复发送
const currentAIResponseId = ref(null)  // 当前正在流式响应的AI消息ID

// 发送提问数据
const send = async () => {
  if(currentConversationId.value === -1){ // 说明当前没有任何会话(title)，用户通过send直接创建
    await newConversation()}
  scrollToBottomSimple() 
  if (!input.value.trim() || isStreaming.value) { return }
  // 添加用户消息
  const userMessage = {
    id: Date.now(),
    mes: input.value,
    role: 1
    }
  conversations.value.push(userMessage)
  
  // 添加AI的初始空消息
  const aiMessageId = Date.now() + 1
  currentAIResponseId.value = aiMessageId
  conversations.value.push({
    id: aiMessageId,
    mes: '',  // 初始为空，流式填充
    role: 0
  })
  
  input.value = ''
  isStreaming.value = true
  try {
    // 调用后端流式API
    await fetchAIStreamResponse(userMessage.mes, aiMessageId)
  } catch (error) {
    console.error('流式请求失败:', error)
    // 如果出错，更新AI消息为错误提示
    updateAIMessage(aiMessageId, '请求失败，请重试')
    isStreaming.value = false
    currentAIResponseId.value = null
  }
   setTimeout(() => {
    scrollToBottomSimple()
  }, 100)
}

// 调用后端流式API的函数
const fetchAIStreamResponse = async (userMessage, aiMessageId) => {
  try {
    const response = await fetch('http://localhost:8080/chatTest', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'text/event-stream'
      }, 
      body: JSON.stringify({
        mes: userMessage,
        uid: 1,
        cid: currentConversationId.value
      })
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    // 获取可读流
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let flag = 0

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      
      // 解码数据
      const chunk = decoder.decode(value, { stream: true })
      buffer += chunk
      // 按行分割处理 SSE 格式
      const lines = buffer.split('\n')
      buffer = lines.pop() || '' // 保存最后一行不完整的数据
      for (const line of lines) {
        if (line.startsWith('data:')) {
          // 提取 data: 后面的内容，不trim
          const data = line.substring(5)
          if (data === '' && flag == 1 ) {
            // 空data行，添加换行
            updateAIMessage(aiMessageId, (msg) => msg + '\n')
          } else {
            updateAIMessage(aiMessageId, (msg) => msg + data)
            flag = 1
          }
        }
      }
    }
    
    // 处理最后剩余的数据
    if (buffer.startsWith('data:')) {
      const data = buffer.substring(5)
      if (data !== '') {
        updateAIMessage(aiMessageId, (msg) => msg + data + '\n')
      }
    }
    
  } finally {
    isStreaming.value = false
    currentAIResponseId.value = null
  }
}

// 更新AI消息内容的函数
const updateAIMessage = (messageId, updater) => {
  const messageIndex = conversations.value.findIndex(msg => msg.id === messageId)
  if (messageIndex !== -1) {
    if (typeof updater === 'function') {
      conversations.value[messageIndex].mes = updater(conversations.value[messageIndex].mes)
    } else {
      conversations.value[messageIndex].mes = updater
    }
    scrollToBottomSimple()
  }
}

// 处理输入问题时的回车键
const handleKeydown = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    send()
  }
}

// 处理修改标题时的回车
const handleKeydownTitle = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleUpdate()
  }
}

// 用于消息滚动
const scrollToBottomSimple = () => {
  setTimeout(() => {
    const container = document.querySelector('.messages')
    if (container) {
      container.scrollTop = container.scrollHeight
    }
  }, 50) // 稍微延迟确保 DOM 已更新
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

        <!-- 新建对话按钮 - 固定不滚动 -->
        <div class="new-chat-btn">
          <el-button type="primary" @click="newConversation" style="width:100%;" round size="large">
            新建对话
          </el-button>
        </div>
        
        <!-- 会话菜单 - 可滚动区域 -->
        <el-menu
          v-if="titles.length != 0"
          :default-active="currentConversationId.toString()"
          @select="conversationSelect"
          class="conversation-menu"
        >
          <el-menu-item
            v-for="item in titles"
            :key="item.id"
            :index="item.id.toString()"
          >
            <span class="title-text">{{ item.title }}</span>
          </el-menu-item>
        </el-menu>
        <div v-else class="empty-tips">
            <p class="empty-text">暂无对话</p>
            <p class="empty-text">点击上方按钮开始新的对话</p>
        </div>

      </div>
    </el-aside>
    
    <el-main class="main">
      <div class="chat-header">
        <div class="chat-title">
            {{currentTitle}}
        </div>
        <div class="chat-options">
          <el-button type="success" @click="dialogFormVisible = true">重命名</el-button>
          <el-button type="danger" @click="handleDelete">删除</el-button>
        </div>
      </div>

      <div class="chat">
    <!-- 消息展示 -->
    <div class="messages" v-if="conversations.length != 0">
      <div v-for="msg in conversations" :key="msg.id" :class="['message', msg.role === 1 ? 'user' : 'ai']">
        <div class="message-content">{{ msg.mes }}</div>
      </div>
    </div>
        <div v-else class="empty-tips">
            <p class="empty-text">暂对无话</p>
            <p class="empty-text">点击下方输入框开始新的对话吧！</p>
        </div>
    
    <!-- 输入框 -->
    <div class="input-area">
      <el-input
        v-model="input"
        type="textarea"
        :autosize="{ minRows: 2, maxRows: 15 }"
        placeholder="输入消息..."
        @keydown="handleKeydown"
      />
      <el-button type="primary" @click="send">发送</el-button>
    </div>
  </div>

    </el-main>
  </el-container>

  <!-- 修改标题的表单 -->
   <el-dialog v-model="dialogFormVisible" title="修改会话标题：" width="500">
    <el-form>
      <el-form-item label="新标题：" :label-width="formLabelWidth">
        <el-input v-model="currentTitle" @keydown="handleKeydownTitle" autocomplete="off" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate">确认</el-button>
      </div>
    </template>
  </el-dialog>

</template>

<style scoped>

/* 对话展示区域和输入框 */
.chat {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 95px);
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message {
  margin: 10px 0;
  max-width: 100%;
  word-break: break-word;
}

.message.user {
  display: flex;
  justify-content: flex-end;
}

.message-content {
  display: inline-block;
  padding: 10px 15px;
  border-radius: 10px;
  max-width: 70%;
  white-space: pre-wrap;
}

.message.user .message-content {
  background: #409eff;
  color: white;
  text-align: left;
}

.message.ai .message-content {
  background: #f4f4f5;
  color: #333;
}

.input-area {
  display: flex;
  gap: 10px;
  padding: 15px;
  padding-bottom: 0;
  padding-top: 0;
  align-items: center;
  border-top: 1px solid #eee;
  background: white;
}

.input-area :deep(.el-textarea) {
  flex: 1;
}

.input-area :deep(.el-textarea__inner) {
  min-height: 38px;
  max-height: 342px;
  line-height: 1.4;
}

/* chat-header部分 */
.chat-header {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e8e8e8;
  padding-bottom: 20px;
}
.chat-title {
  flex: 1;
  text-align: center;
}
.chat-options {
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
.new-chat-btn {
  flex-shrink: 0; /* 防止按钮被压缩 */
  padding: 16px;
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
}

/* 会话菜单 - 占据剩余空间并滚动 */
.conversation-menu {
  flex: 1; /* 占据剩余所有空间 */
  overflow-y: auto; /* 垂直滚动 */
  overflow-x: hidden; /* 隐藏水平滚动 */
  border: none; /* 移除默认边框 */
}

/* 菜单项样式 */
.conversation-menu .el-menu-item {
  height: 44px;
  line-height: 44px;
  padding: 0 16px;
  border-radius: 0;
  transition: all 0.2s;
}

.conversation-menu .el-menu-item:hover {
  background-color: #e6f7ff;
}

.conversation-menu .el-menu-item.is-active {
  background-color: #e6f7ff;
  color: #1890ff;
  font-weight: 500;
}

.title-text {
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

</style>