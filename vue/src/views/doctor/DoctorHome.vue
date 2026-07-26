<template>
  <div class="doctor-dashboard">
    <h1 style="border-left: 5px solid #52c41a;padding-left: 7px;font-size: 26px;color:#303133;margin: 20px 0;">药师工作台</h1>
    
    <!-- 统计卡片 -->
    <el-row :gutter="25" style="margin-bottom: 30px;">
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-icon">📋</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalConsult || 0 }}</div>
            <div class="stat-label">总咨询数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-icon">⏳</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pendingCount || 0 }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-icon">✅</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.repliedCount || 0 }}</div>
            <div class="stat-label">已回复</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card purple">
          <div class="stat-icon">⭐</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.rating || '5.0' }}</div>
            <div class="stat-label">用户评分</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="25" style="margin-bottom: 30px;">
      <el-col :span="12">
        <el-card title="快捷操作" style="height: 220px;">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="quick-btn" @click="goToConsult">
                <div class="btn-icon">💬</div>
                <div class="btn-text">处理咨询</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="quick-btn" @click="goToHistory">
                <div class="btn-icon">📝</div>
                <div class="btn-text">历史记录</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="温馨提示" style="height: 220px;">
          <div class="tip-list">
            <div class="tip-item">
              <i class="el-icon-info"></i>
              <span>请在24小时内回复用户咨询</span>
            </div>
            <div class="tip-item">
              <i class="el-icon-info"></i>
              <span>回复时请使用专业术语但保持易懂</span>
            </div>
            <div class="tip-item">
              <i class="el-icon-info"></i>
              <span>遇到疑难问题请及时咨询上级药师</span>
            </div>
            <div class="tip-item">
              <i class="el-icon-info"></i>
              <span>保护用户隐私，不泄露个人信息</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: "DoctorHome",
  data() {
    return {
      stats: {}
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.stats = {
        totalConsult: 156,
        pendingCount: 3,
        repliedCount: 153,
        rating: '4.9'
      }
    },
    goToConsult() {
      this.$router.push('/doctor/consultreply')
    },
    goToHistory() {
      this.$router.push('/doctor/consultreply')
    }
  }
}
</script>

<style scoped>
.doctor-dashboard {
  padding: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 30px;
  border-radius: 16px;
  color: #fff;
  height: 140px;
}

.stat-card.green { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
.stat-card.blue { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-card.orange { background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%); }
.stat-card.purple { background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%); }

.stat-icon {
  font-size: 56px;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 42px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 16px;
  opacity: 0.95;
}

.quick-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 20px;
  background: #f5f7fa;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
  height: 150px;
  justify-content: center;
}

.quick-btn:hover {
  background: #e8eaed;
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.1);
}

.btn-icon {
  font-size: 52px;
  margin-bottom: 12px;
}

.btn-text {
  font-size: 18px;
  color: #303133;
  font-weight: 500;
}

.tip-list {
  padding: 15px 0;
}

.tip-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  color: #606266;
  font-size: 15px;
}

.tip-item i {
  margin-right: 12px;
  color: #52c41a;
  font-size: 16px;
}
</style>
