<template>
  <div class="club-category-management">
    <!-- 搜索和操作区 -->
    <div class="search-bar">
      <el-form :model="searchForm" label-width="80px" size="small" style="display: flex; gap: 10px;">
        <el-form-item label="分类名称" style="margin-bottom: 0; flex: 1; max-width: 300px;">
          <el-input v-model="searchForm.keyword" placeholder="搜索分类名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-button type="primary" @click="handleSearch" size="small">查询</el-button>
        <el-button @click="handleAdd" size="small">新增分类</el-button>
        <el-button @click="handleExport" size="small">导出Excel</el-button>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <div class="table-wrapper">
      <el-table :data="tableData" stripe style="width: 100%;" v-loading="loading">
        <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
        <el-table-column prop="categoryName" label="分类名称" min-width="150"></el-table-column>
        <el-table-column prop="description" label="分类描述" min-width="250" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180" :formatter="formatTime"></el-table-column>
        <el-table-column label="操作" min-width="200" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNumber"
        :page-sizes="[10, 20, 30, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      >
      </el-pagination>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogForm.categoryId ? '编辑社团分类' : '新增社团分类'"
      :visible.sync="showDialog"
      width="500px"
      @close="resetForm"
    >
      <el-form :model="dialogForm" :rules="formRules" ref="dialogFormRef" label-width="100px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="dialogForm.categoryName" placeholder="请输入分类名称"></el-input>
        </el-form-item>
        <el-form-item label="分类描述" prop="description">
          <el-input v-model="dialogForm.description" placeholder="请输入分类描述" type="textarea" rows="3"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getClubCategoryList,
  addClubCategory,
  updateClubCategory,
  deleteClubCategory,
  exportClubCategoryList
} from '@/api/clubCategory'

export default {
  name: 'ClubCategoryManagement',
  data() {
    return {
      loading: false,
      saveLoading: false,
      showDialog: false,
      searchForm: {
        keyword: ''
      },
      dialogForm: {
        categoryId: null,
        categoryName: '',
        description: ''
      },
      formRules: {
        categoryName: [
          { required: true, message: '分类名称不能为空', trigger: 'blur' },
          { min: 2, max: 50, message: '分类名称长度在2-50之间', trigger: 'blur' }
        ],
        description: [
          { max: 500, message: '分类描述长度不能超过500', trigger: 'blur' }
        ]
      },
      tableData: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0
    }
  },
  methods: {
    loadData() {
      this.loading = true
      const params = {
        keyword: this.searchForm.keyword || '',
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }
      
      getClubCategoryList(params)
        .then(response => {
          if (response.data.success) {
            this.tableData = response.data.data.categories || []
            this.total = response.data.data.total || 0
            this.pageNumber = response.data.data.pageNumber || 1
            this.pageSize = response.data.data.pageSize || 10
          } else {
            this.$message.error(response.data.message || '获取分类列表失败')
          }
        })
        .catch(error => {
          console.error('获取分类列表错误:', error)
          this.$message.error('获取分类列表异常')
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadData()
    },
    handleAdd() {
      this.resetForm()
      this.showDialog = true
    },
    handleEdit(row) {
      this.dialogForm.categoryId = row.id
      this.dialogForm.categoryName = row.categoryName
      this.dialogForm.description = row.description
      this.showDialog = true
    },
    handleSave() {
      this.$refs.dialogFormRef.validate(valid => {
        if (valid) {
          this.saveLoading = true
          
          if (this.dialogForm.categoryId) {
            updateClubCategory({
              categoryId: this.dialogForm.categoryId,
              categoryName: this.dialogForm.categoryName,
              description: this.dialogForm.description
            })
              .then(response => {
                if (response.data.success) {
                  this.$message.success('编辑分类成功')
                  this.showDialog = false
                  this.loadData()
                } else {
                  this.$message.error(response.data.message || '编辑分类失败')
                }
              })
              .catch(error => {
                console.error('编辑分类错误:', error)
                this.$message.error('编辑分类异常')
              })
              .finally(() => {
                this.saveLoading = false
              })
          } else {
            addClubCategory({
              categoryName: this.dialogForm.categoryName,
              description: this.dialogForm.description
            })
              .then(response => {
                if (response.data.success) {
                  this.$message.success('新增分类成功')
                  this.showDialog = false
                  this.loadData()
                } else {
                  this.$message.error(response.data.message || '新增分类失败')
                }
              })
              .catch(error => {
                console.error('新增分类错误:', error)
                this.$message.error('新增分类异常')
              })
              .finally(() => {
                this.saveLoading = false
              })
          }
        }
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除此分类吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          deleteClubCategory(row.id)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除分类成功')
                this.loadData()
              } else {
                this.$message.error(response.data.message || '删除分类失败')
              }
            })
            .catch(error => {
              console.error('删除分类错误:', error)
              this.$message.error('删除分类异常')
            })
        })
        .catch(() => {})
    },
    handleExport() {
      const params = {
        keyword: this.searchForm.keyword || ''
      }
      
      exportClubCategoryList(params)
        .then(response => {
          const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
          const url = window.URL.createObjectURL(blob)
          const link = document.createElement('a')
          link.href = url
          link.download = 'club_category_list.xlsx'
          link.click()
          window.URL.revokeObjectURL(url)
          this.$message.success('导出成功')
        })
        .catch(error => {
          console.error('导出分类列表错误:', error)
          this.$message.error('导出分类列表异常')
        })
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.pageNumber = 1
      this.loadData()
    },
    handleCurrentChange(page) {
      this.pageNumber = page
      this.loadData()
    },
    resetForm() {
      this.dialogForm = {
        categoryId: null,
        categoryName: '',
        description: ''
      }
      if (this.$refs.dialogFormRef) {
        this.$refs.dialogFormRef.clearValidate()
      }
    },
    formatTime(row, column, cellValue) {
      if (!cellValue) return ''
      const date = new Date(cellValue)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      const second = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}:${second}`
    }
  },
  mounted() {
    this.loadData()
  }
}
</script>

<style scoped>
.club-category-management {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.search-bar {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 6px;
}

.search-bar >>> .el-form {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-bar >>> .el-form-item {
  margin-bottom: 0;
}

.table-wrapper {
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  padding: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>

