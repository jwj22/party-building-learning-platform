<template>
  <div class="statistics-container">
    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            :clearable="false"
          />
        </el-form-item>
        <el-form-item label="题库">
          <el-select v-model="queryParams.bankId" placeholder="全部题库" clearable>
            <el-option v-for="bank in bankList" :key="bank.id" :label="bank.name" :value="bank.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生">
          <el-select v-model="queryParams.userId" placeholder="全部学生" clearable filterable>
            <el-option v-for="user in studentList" :key="user.id" :label="user.username" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadStatistics">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 指标卡片 -->
    <el-row :gutter="20" class="indicator-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="indicator-card">
          <div class="indicator-title">答题人数</div>
          <div class="indicator-value">{{ overview.totalUsers || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="indicator-card">
          <div class="indicator-title">答题总次数</div>
          <div class="indicator-value">{{ overview.totalSubmits || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="indicator-card">
          <div class="indicator-title">平均正确率</div>
          <div class="indicator-value">{{ (overview.avgAccuracy * 100).toFixed(1) }}%</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="indicator-card">
          <div class="indicator-title">平均得分率</div>
          <div class="indicator-value">{{ (overview.avgScoreRate * 100).toFixed(1) }}%</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :xs="24" :md="14">
        <el-card class="chart-card">
          <div slot="header">
            <span>近{{ trendDays }}天答题趋势</span>
          </div>
          <div ref="trendChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card class="chart-card">
          <div slot="header">
            <span>题型正确率</span>
          </div>
          <div ref="typePieChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="chart-card">
          <div slot="header">
            <span>各题库平均得分（最高分 / 实际得分）</span>
          </div>
          <div ref="bankBarChart" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 学生排名表格 -->
    <el-card class="table-card" style="margin-top: 20px;">
      <div slot="header">
        <span>学生答题排行</span>
      </div>
      <el-table :data="rankList" stripe border v-loading="loadingTable">
        <el-table-column type="index" label="排名" width="60"></el-table-column>
        <el-table-column prop="username" label="学生" min-width="120"></el-table-column>
        <el-table-column prop="submitCount" label="答题次数" width="100"></el-table-column>
        <el-table-column prop="accuracy" label="正确率" width="100">
          <template slot-scope="scope">
            {{ (scope.row.accuracy * 100).toFixed(1) }}%
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总得分" width="100"></el-table-column>
        <el-table-column prop="avgScore" label="平均分" width="100"></el-table-column>
        <el-table-column label="操作" width="100">
          <template slot-scope="scope">
            <el-button type="text" @click="viewUserDetail(scope.row.userId)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="pageNum"
        :page-size="pageSize"
        :total="rankTotal"
        @current-change="handlePageChange"
        style="margin-top: 20px; text-align: right;"
      />
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getBankList, getStudentList } from '@/api/admin'
import { getLearningStatistics } from '@/api/statistics'

export default {
  name: 'StudentStatistics',
  data() {
    return {
      queryParams: {
        dateRange: this.getDefaultDateRange(),
        bankId: null,
        userId: null
      },
      bankList: [],
      studentList: [],
      overview: {},
      trendDays: 7,
      trendChart: null,
      typePieChart: null,
      bankBarChart: null,
      rankList: [],
      pageNum: 1,
      pageSize: 10,
      rankTotal: 0,
      loadingTable: false
    }
  },
  mounted() {
    this.loadBanks()
    this.loadStudents()
    this.loadStatistics()
  },
  beforeDestroy() {
    this.trendChart && this.trendChart.dispose()
    this.typePieChart && this.typePieChart.dispose()
    this.bankBarChart && this.bankBarChart.dispose()
  },
  methods: {
    getDefaultDateRange() {
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 30)
      const format = date => `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')}`
      return [format(start), format(end)]
    },
    async loadBanks() {
      const res = await getBankList({ status: 1 })
      this.bankList = res.data.data.records || res.data.data || []
    },
    async loadStudents() {
      // 假设已有获取学生列表的 API
      const res = await getStudentList({ pageNumber: 1, pageSize: 500 })
      this.studentList = res.data.data.records || []
    },
    async loadStatistics() {
      this.loadingTable = true
      const params = {
        startDate: this.queryParams.dateRange ? this.queryParams.dateRange[0] : null,
        endDate: this.queryParams.dateRange ? this.queryParams.dateRange[1] : null,
        bankId: this.queryParams.bankId,
        userId: this.queryParams.userId,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      try {
        const res = await getLearningStatistics(params)
        const data = res.data.data
        this.overview = data.overview || {}
        this.renderTrendChart(data.trend || [])
        this.renderTypePieChart(data.typeAccuracy || {})
        this.renderBankBarChart(data.bankStats || [])
        this.rankList = data.rankList || []
        this.rankTotal = data.rankTotal || 0
      } catch (err) {
        this.$message.error('加载统计数据失败')
      } finally {
        this.loadingTable = false
      }
    },
    renderTrendChart(data) {
      if (!this.trendChart) {
        this.trendChart = echarts.init(this.$refs.trendChart)
      }
      const dates = data.map(item => item.date)
      const submitCounts = data.map(item => item.submitCount)
      const accuracy = data.map(item => (item.accuracy * 100).toFixed(1))
      this.trendChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['答题次数', '正确率(%)'] },
        xAxis: { type: 'category', data: dates },
        yAxis: [{ type: 'value', name: '答题次数' }, { type: 'value', name: '正确率(%)' }],
        series: [
          { name: '答题次数', type: 'line', data: submitCounts, smooth: true },
          { name: '正确率(%)', type: 'line', data: accuracy, yAxisIndex: 1, smooth: true }
        ]
      })
    },
    renderTypePieChart(data) {
      if (!this.typePieChart) {
        this.typePieChart = echarts.init(this.$refs.typePieChart)
      }
      const pieData = [
        { name: '单选题', value: data.singleAccuracy || 0 },
        { name: '多选题', value: data.multiAccuracy || 0 },
        { name: '判断题', value: data.judgeAccuracy || 0 }
      ]
      this.typePieChart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {d}%' },
        series: [{ type: 'pie', radius: '55%', data: pieData, label: { show: true, formatter: '{b}: {d}%' } }]
      })
    },
    renderBankBarChart(data) {
      if (!this.bankBarChart) {
        this.bankBarChart = echarts.init(this.$refs.bankBarChart)
      }
      const banks = data.map(item => item.bankName)
      const avgScores = data.map(item => item.avgScore)
      const maxScores = data.map(item => item.maxScore)
      this.bankBarChart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { data: ['平均得分', '试卷总分'] },
        xAxis: { type: 'category', data: banks, axisLabel: { rotate: 30 } },
        yAxis: { type: 'value', name: '分数' },
        series: [
          { name: '平均得分', type: 'bar', data: avgScores, itemStyle: { color: '#409EFF' } },
          { name: '试卷总分', type: 'bar', data: maxScores, itemStyle: { color: '#67C23A' } }
        ]
      })
    },
    resetQuery() {
      this.queryParams.dateRange = this.getDefaultDateRange()
      this.queryParams.bankId = null
      this.queryParams.userId = null
      this.pageNum = 1
      this.loadStatistics()
    },
    handlePageChange(page) {
      this.pageNum = page
      this.loadStatistics()
    },
    viewUserDetail(userId) {
      // 可跳转到该学生的个人答题详情页面
      this.$router.push({ path: '/admin/studentAnswerDetail', query: { userId } })
    }
  }
}
</script>

<style scoped>
.statistics-container {
  padding: 20px;
  background: #f0f2f5;
}
.filter-card {
  margin-bottom: 20px;
}
.indicator-row {
  margin-bottom: 20px;
}
.indicator-card {
  text-align: center;
  background: #fff;
}
.indicator-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}
.indicator-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}
.chart-card {
  margin-bottom: 20px;
}
.table-card {
  background: #fff;
}
</style>