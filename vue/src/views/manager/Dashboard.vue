<template>
  <div class="dashboard">
    <h1 style="border-left: 5px solid #ff6700;padding-left: 7px;font-size: 22px;color:#303133;margin: 10px 0;">数据看板</h1>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-icon">👥</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.userCount || 0 }}</div>
            <div class="stat-label">总用户数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-icon">📦</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.typeCount || 0 }}</div>
            <div class="stat-label">商品分类</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-icon">🛒</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.orderCount || 0 }}</div>
            <div class="stat-label">订单总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card purple">
          <div class="stat-icon">❤️</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.collectCount || 0 }}</div>
            <div class="stat-label">收藏总数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card title="用户角色分布">
          <div ref="roleChart" style="height: 250px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="销售趋势">
          <div ref="salesChart" style="height: 250px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: "Dashboard",
  data() {
    return {
      stats: {},
      roleChart: null,
      salesChart: null
    }
  },
  mounted() {
    this.loadStatistics()
    this.initCharts()
  },
  beforeDestroy() {
    if (this.roleChart) this.roleChart.dispose()
    if (this.salesChart) this.salesChart.dispose()
  },
  methods: {
    loadStatistics() {
      this.$request.get('/statistics/overview').then(res => {
        this.stats = res.data
      })
      this.$request.get('/statistics/userRole').then(res => {
        this.updateRoleChart(res.data)
      })
      this.$request.get('/statistics/orderByMonth').then(res => {
        this.updateSalesChart(res.data)
      })
    },
    initCharts() {
      // 用户角色分布饼图
      this.roleChart = this.$echarts.init(this.$refs.roleChart)
      this.roleChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: 0, left: 'center' },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10 },
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 16, fontWeight: 'bold' }
          },
          data: []
        }]
      })

      // 销售趋势柱状图
      this.salesChart = this.$echarts.init(this.$refs.salesChart)
      this.salesChart.setOption({
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月'] },
        yAxis: { type: 'value' },
        series: [{
          type: 'bar',
          data: [120, 150, 180, 220, 190],
          itemStyle: { borderRadius: [4, 4, 0, 0] }
        }]
      })
    },
    updateRoleChart(data) {
      if (this.roleChart && data) {
        this.roleChart.setOption({
          series: [{
            data: [
              { value: data.admin || 0, name: '管理员', itemStyle: { color: '#5470c6' } },
              { value: data.doctor || 0, name: '药师', itemStyle: { color: '#91cc75' } },
              { value: data.user || 0, name: '普通用户', itemStyle: { color: '#fac858' } }
            ]
          }]
        })
      }
    },
    updateSalesChart(data) {
      if (this.salesChart && data) {
        // 获取当前月份，只显示到当前月
        const now = new Date()
        const currentMonth = now.getMonth() + 1
        const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
        const salesData = []
        
        for (let i = 0; i < currentMonth; i++) {
          salesData.push(data['month' + (i + 1)] || 0)
        }
        
        this.salesChart.setOption({
          xAxis: { data: months.slice(0, currentMonth) },
          series: [{ data: salesData }]
        })
      }
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 10px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  color: #fff;
}

.stat-card.blue { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-card.green { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
.stat-card.orange { background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%); }
.stat-card.purple { background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%); }

.stat-icon {
  font-size: 40px;
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}
</style>
