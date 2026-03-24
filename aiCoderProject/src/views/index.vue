<script setup>

</script>

<template>
  <div class="simple-container">
    <div class="header">
      <h1>欢迎使用代码助手</h1>
      <p>请选择以下功能</p>
    </div>
    
    <div class="buttons-container">
      <router-link to="/coder">
        <el-button type="primary" size="large" class="action-btn">
          码上修缮
        </el-button>
      </router-link>
      
      <router-link to="/coderepo">
        <el-button type="primary" size="large" class="action-btn">
          博客仓库
        </el-button>
      </router-link>
    </div>
    
    <div class="description">
      <p>简单直接的开发工具集合，点击按钮即可开始使用</p>
    </div>
  </div>
</template>

<style scoped>
.simple-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #5cb012 100%);
  /* background: (135deg, #4f6adf 0%, #ffffff 100%); */
}

.header {
  text-align: center;
  margin-bottom: 60px;
  color: white;
}

.header h1 {
  font-size: 2.5rem;
  margin-bottom: 16px;
  font-weight: 600;
}

.header p {
  font-size: 1.2rem;
  opacity: 0.9;
}

.buttons-container {
  display: flex;
  gap: 30px;
  margin-bottom: 40px;
  flex-wrap: wrap;
  justify-content: center;
}

.action-btn {
  min-width: 180px;
  height: 60px;
  font-size: 1.1rem;
  font-weight: 500;
  border-radius: 12px;
  border: none;
  transition: all 0.3s ease;
  background: white;
  color: #667eea;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.action-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.25);
}

.description {
  color: rgba(255, 255, 255, 0.8);
  text-align: center;
  font-size: 1rem;
  max-width: 400px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .buttons-container {
    gap: 20px;
  }
  
  .action-btn {
    min-width: 160px;
    height: 55px;
  }
  
  .header h1 {
    font-size: 2rem;
  }
  
  .header p {
    font-size: 1rem;
  }
}

@media (max-width: 480px) {
  .buttons-container {
    flex-direction: column;
  }
  
  .action-btn {
    width: 100%;
    max-width: 280px;
  }
}
</style>