<template>
  <div class="statistics-container">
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
          <div class="indicator-value">{{ ((overview.avgAccuracy || 0) * 100).toFixed(1) }}%</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="indicator-card">
          <div class="indicator-title">平均得分率</div>
          <div class="indicator-value">{{ ((overview.avgScoreRate || 0) * 100).toFixed(1) }}%</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :md="14">
        <el-card class="chart-card">
          <div slot="header"><span>近7天答题趋势</span></div>
          <div ref="trendChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card class="chart-card">
          <div slot="header"><span>题型正确率</span></div>
          <div ref="typePieChart" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="chart-card">
          <div slot="header"><span>各题库得分统计</span></div>
          <div ref="bankBarChart" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card" style="margin-top: 20px;">
      <div slot="header"><span>学生答题排行</span></div>
      <el-table :data="rankList" stripe border v-loading="loadingTable">
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="username" label="学生" min-width="120" />
        <el-table-column prop="submitCount" label="答题次数" width="100" />
        <el-table-column prop="accuracy" label="正确率" width="100">
          <template slot-scope="scope">{{ (scope.row.accuracy * 100).toFixed(1) }}%</template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总得分" width="100" />
        <el-table-column prop="avgScore" label="平均分" width="100" />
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
    this.init()
    window.addEventListener('resize', this.resizeCharts)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts)
    this.trendChart?.dispose()
    this.typePieChart?.dispose()
    this.bankBarChart?.dispose()
  },
  methods: {
    async init() {
      await this.loadBanks()
      await this.loadStudents()
      this.loadStatistics()
    },
    getDefaultDateRange() {
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 30)
      const fmt = d => `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,0)}-${String(d.getDate()).padStart(2,0)}`
      return [fmt(start), fmt(end)]
    },
    async loadBanks() {
      try {
        const res = await getBankList({ pageNum:1, pageSize:100 })
        this.bankList = res.data.data?.records || res.data.data || []
      } catch {}
    },
    async loadStudents() {
      try {
        const res = await getStudentList({ pageNumber:1, pageSize:500 })
        this.studentList = res.data.data?.records || []
      } catch {}
    },
    async loadStatistics() {
      this.loadingTable = true
      const params = {
        startDate: this.queryParams.dateRange?.[0],
        endDate: this.queryParams.dateRange?.[1],
        bankId: this.queryParams.bankId,
        userId: this.queryParams.userId,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      try {
        const res = await getLearningStatistics(params)
        const d = res.data.data || {}
        this.overview = d.overview || {}
        this.renderTrend(d.trend || [])
        this.renderTypePie(d.typeAccuracy || {})
        this.renderBankBar(d.bankStats || [])
        this.rankList = d.rankList || []
        this.rankTotal = d.rankTotal || 0
      } catch (e) {
        this.$message.error('加载统计失败')
      } finally {
        this.loadingTable = false
      }
    },
    renderTrend(data) {
      if (!this.trendChart) this.trendChart = echarts.init(this.$refs.trendChart)
      const x = data.map(i=>i.date)
      const cnt = data.map(i=>i.submitCount)
      const acc = data.map(i=>((i.accuracy||0)*100).toFixed(1))
      this.trendChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['答题次数','正确率(%)'] },
        xAxis: { type: 'category', data: x },
        yAxis: [{ type: 'value', name: '次数' },{ type: 'value', name: '%' }],
        series: [
          { name: '答题次数', type: 'line', data: cnt, smooth: true },
          { name: '正确率(%)', type: 'line', yAxisIndex:1, data: acc, smooth: true }
        ]
      })
    },
    renderTypePie(data) {
      if (!this.typePieChart) this.typePieChart = echarts.init(this.$refs.typePieChart)
      const pie = [
        { name: '单选题', value: +((data.singleAccuracy||0)*100).toFixed(1) },
        { name: '多选题', value: +((data.multiAccuracy||0)*100).toFixed(1) },
        { name: '判断题', value: +((data.judgeAccuracy||0)*100).toFixed(1) }
      ]
      this.typePieChart.setOption({
        tooltip: { trigger: 'item' },
        series: [{ type: 'pie', radius: '60%', data: pie, label: { formatter: '{b}: {c}%' } }]
      })
    },
    renderBankBar(data) {
      if (!this.bankBarChart) this.bankBarChart = echarts.init(this.$refs.bankBarChart)
      const x = data.map(i=>i.bankName)
      const avg = data.map(i=>i.avgScore||0)
      const max = data.map(i=>i.maxScore||0)
      this.bankBarChart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { data: ['平均得分','总分'] },
        xAxis: { type: 'category', data: x, axisLabel: { rotate: 30 } },
        yAxis: { type: 'value' },
        series: [
          { name: '平均得分', type: 'bar', data: avg, itemStyle: { color: '#409EFF' } },
          { name: '总分', type: 'bar', data: max, itemStyle: { color: '#67C23A' } }
        ]
      })
    },
    resizeCharts() {
      this.trendChart?.resize()
      this.typePieChart?.resize()
      this.bankBarChart?.resize()
    },
    resetQuery() {
      this.queryParams = { dateRange: this.getDefaultDateRange(), bankId: null, userId: null }
      this.pageNum = 1
      this.loadStatistics()
    },
    handlePageChange(p) {
      this.pageNum = p
      this.loadStatistics()
    },
    viewUserDetail(userId) {
      this.$router.push({ path: '/admin/studentAnswerDetail', query: { userId } })
    }
  }
}
</script>

<style scoped>
.statistics-container { padding: 20px; background: #f5f7fa; }
.filter-card { margin-bottom: 20px; }
.indicator-row { margin-bottom: 20px; }
.indicator-card { text-align: center; }
.indicator-title { font-size:14px; color:#909399; margin-bottom:8px; }
.indicator-value { font-size:26px; font-weight:bold; color:#1e3a8a; }
.chart-card { margin-bottom:20px; }
.table-card { background:#fff; }
</style>