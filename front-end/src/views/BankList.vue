<template>
  <div class="bank-management">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchName" placeholder="题库名称" clearable style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="loadBanks">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button type="success" @click="openCreateDialog" style="float: right;">新建题库</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="bankList" border v-loading="loading" style="margin-top: 20px;">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="题库名称"></el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="warning" @click="toQuestions(scope.row)">题目管理</el-button>
          <el-button size="small" type="danger" @click="deleteBank(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.pageNum"
      :page-sizes="[10, 20, 50]"
      :page-size="pagination.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pagination.total"
      style="margin-top: 20px; text-align: right;">
    </el-pagination>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="bankForm" label-width="80px">
        <el-form-item label="题库名称" prop="name">
          <el-input v-model="form.name" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="form.description" rows="3"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getBankList, createBank, updateBank, deleteBank } from '@/api/admin'

export default {
  name: 'BankManagement',
  data() {
    return {
      searchName: '',
      bankList: [],
      loading: false,
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '',
      form: { id: null, name: '', description: '', status: 1 },
      rules: {
        name: [{ required: true, message: '请输入题库名称', trigger: 'blur' }]
      },
      submitLoading: false
    }
  },
  mounted() {
    this.loadBanks()
  },
  methods: {
    async loadBanks() {
      this.loading = true
      try {
        const params = {
          name: this.searchName || undefined,
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize
        }
        const res = await getBankList(params)
        console.log('获取题库列表响应:', res)

        // 兼容不同的返回结构
        let data = null
        if (res.data && (res.data.code === 200 || res.data.success)) {
          data = res.data.data
        } else if (res.data && Array.isArray(res.data)) {
          data = res.data
        } else if (res.data && res.data.records) {
          data = res.data
        } else {
          data = res.data || []
        }

        if (data && data.records) {
          this.bankList = data.records
          this.pagination.total = data.total || this.bankList.length
        } else if (Array.isArray(data)) {
          this.bankList = data
          this.pagination.total = data.length
        } else {
          this.bankList = []
          this.pagination.total = 0
        }
      } catch (error) {
        console.error('加载题库列表失败:', error)
        this.$message.error('加载题库列表失败，请检查网络或后端服务')
      } finally {
        this.loading = false
      }
    },
    resetSearch() {
      this.searchName = ''
      this.pagination.pageNum = 1
      this.loadBanks()
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.loadBanks()
    },
    handleCurrentChange(val) {
      this.pagination.pageNum = val
      this.loadBanks()
    },
    openCreateDialog() {
      this.dialogTitle = '新建题库'
      this.form = { id: null, name: '', description: '', status: 1 }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑题库'
      this.form = { ...row }
      this.dialogVisible = true
    },
    toQuestions(row) {
      this.$router.push({ name: 'QuestionManagement', params: { bankId: row.id, bankName: row.name } })
    },
    deleteBank(row) {
      this.$confirm(`确定删除题库“${row.name}”吗？删除后其下所有题目也会被删除。`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        await deleteBank(row.id)
        this.$message.success('删除成功')
        this.loadBanks()
      }).catch(() => {})
    },
    submitForm() {
      this.$refs.bankForm.validate(async (valid) => {
        if (!valid) return
        this.submitLoading = true
        try {
          if (this.form.id) {
            await updateBank(this.form)
            this.$message.success('更新成功')
          } else {
            await createBank(this.form)
            this.$message.success('创建成功')
          }
          this.dialogVisible = false
          this.loadBanks()
        } catch (error) {
          console.error('提交失败:', error)
          this.$message.error(this.form.id ? '更新失败' : '创建失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    resetForm() {
      this.$refs.bankForm && this.$refs.bankForm.resetFields()
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')} ${String(date.getHours()).padStart(2,'0')}:${String(date.getMinutes()).padStart(2,'0')}`
    }
  }
}
</script>

<style scoped>
.bank-management {
  padding: 20px;
  background: #fff;
}
.search-bar {
  margin-bottom: 20px;
}
</style>