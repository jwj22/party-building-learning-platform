<template>
  <div class="club-management">
    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="板块名称">
          <el-input v-model="searchForm.clubName" placeholder="请输入板块名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="板块分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable>
            <el-option v-for="category in categories" :key="category.id" :label="category.categoryName" :value="category.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="searchForm.presidentName" placeholder="请输入负责人名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="板块状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="审核中" value="审核中"></el-option>
            <el-option label="正常" value="正常"></el-option>
            <el-option label="暂停" value="暂停"></el-option>
            <el-option label="注销" value="注销"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增板块</el-button>
      <el-button type="warning" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 板块列表 -->
    <el-table :data="clubList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column label="板块logo" min-width="100">
        <template slot-scope="scope">
          <div class="logo-preview" v-if="scope.row.logo">
            <img :src="scope.row.logo" :alt="scope.row.clubName" @click="handleViewImage(scope.row.logo)">
          </div>
          <div v-else class="logo-placeholder">暂无logo</div>
        </template>
      </el-table-column>
      <el-table-column prop="clubName" label="板块名称" min-width="150"></el-table-column>
      <el-table-column prop="categoryName" label="板块分类" min-width="120"></el-table-column>
      <el-table-column prop="presidentName" label="负责人" min-width="100"></el-table-column>
      <el-table-column prop="presidentPhone" label="联系电话" min-width="120"></el-table-column>
      <el-table-column prop="status" label="板块状态" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="300" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="small" type="info" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="warning" @click="handleAudit(scope.row)" v-if="scope.row.status === '审核中'">审核</el-button>
          <el-button size="small" type="warning" @click="handlePause(scope.row)" v-if="scope.row.status === '正常'">暂停</el-button>
          <el-button size="small" type="success" @click="handleResume(scope.row)" v-if="scope.row.status === '暂停'">恢复</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        @size-change="handlePageSizeChange"
        @current-change="handlePageChange"
        :current-page.sync="pageNumber"
        :page-sizes="[10, 20, 50, 100]"
        :page-size.sync="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
        <el-form-item label="板块logo" prop="logo">
          <div class="logo-upload-wrapper">
            <div class="logo-preview-large">
              <img v-if="form.logo" :src="form.logo" alt="logo预览">
              <div v-else class="logo-placeholder">暂无logo</div>
            </div>
            <el-upload
              action=""
              :auto-upload="false"
              :on-change="handleLogoChange"
              accept="image/*"
            >
              <el-button slot="trigger" size="small" type="primary">选择图片</el-button>
              <el-button size="small" type="info" @click="handleUploadLogo" :loading="logoUploading">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="板块名称" prop="clubName">
          <el-input v-model="form.clubName" placeholder="请输入板块名称"></el-input>
        </el-form-item>
        <el-form-item label="板块分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择板块分类">
            <el-option v-for="category in categories" :key="category.id" :label="category.categoryName" :value="category.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="板块简介" prop="description">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="请输入板块简介"></el-input>
        </el-form-item>
        <el-form-item label="成立时间" prop="foundingTime">
          <el-date-picker v-model="form.foundingTime" type="date" placeholder="请选择成立时间" format="yyyy-MM-dd" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
        <el-form-item label="负责人" prop="presidentId">
          <el-select v-model="form.presidentId" placeholder="请选择负责人">
            <el-option v-for="president in presidents" :key="president.id" :label="president.realName" :value="president.id"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="formLoading">保存</el-button>
      </span>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      title="板块详情"
      :visible.sync="viewDialogVisible"
      width="700px"
      :show-close="true"
    >
      <div class="view-detail">
        <div class="logo-section">
          <img v-if="viewData.logo" :src="viewData.logo" alt="logo" class="logo-image" @click="handleViewImage(viewData.logo)">
          <div v-else class="logo-placeholder">暂无logo</div>
        </div>
        <el-form label-width="120px">
          <el-form-item label="板块名称">
            <span>{{ viewData.clubName }}</span>
          </el-form-item>
          <el-form-item label="板块分类">
            <span>{{ viewData.categoryName || '-' }}</span>
          </el-form-item>
          <el-form-item label="成立时间">
            <span>{{ formatDate(viewData.foundingTime) }}</span>
          </el-form-item>
          <el-form-item label="负责人">
            <span>{{ viewData.presidentName || '-' }}</span>
          </el-form-item>
          <el-form-item label="联系电话">
            <span>{{ viewData.presidentPhone || '-' }}</span>
          </el-form-item>
          <el-form-item label="板块简介">
            <span>{{ viewData.description || '-' }}</span>
          </el-form-item>
          <el-form-item label="板块状态">
            <el-tag :type="getStatusTagType(viewData.status)">
              {{ viewData.status }}
            </el-tag>
          </el-form-item>
          <el-form-item label="创建时间">
            <span>{{ formatDateTime(viewData.createTime) }}</span>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>

    <!-- 图片查看对话框 -->
    <el-dialog
      title="查看图片"
      :visible.sync="imageDialogVisible"
      width="600px"
    >
      <div class="image-viewer">
        <img :src="currentImage" :alt="currentImage" style="max-width: 100%; max-height: 500px;">
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getClubList, addClub, updateClub, deleteClub, updateClubStatus, uploadClubLogo, exportClubList, getClubDetail } from '@/api/club'
import { getUserList } from '@/api/user'
import { getClubCategoryList } from '@/api/clubCategory'

export default {
  name: 'ClubManagement',
  data() {
    return {
      searchForm: {
        clubName: '',
        categoryId: '',
        presidentName: '',
        status: ''
      },
      clubList: [],
      categories: [],
      presidents: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      dialogVisible: false,
      viewDialogVisible: false,
      imageDialogVisible: false,
      isEditMode: false,
      form: {
        clubId: null,
        clubName: '',
        categoryId: null,
        logo: '',
        description: '',
        foundingTime: '',
        presidentId: null
      },
      rules: {
        clubName: [{ required: true, message: '请输入板块名称', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择板块分类', trigger: 'change' }],
        description: [{ required: true, message: '请输入板块简介', trigger: 'blur' }],
        foundingTime: [{ required: true, message: '请选择成立时间', trigger: 'change' }],
        presidentId: [{ required: true, message: '请选择负责人', trigger: 'change' }]
      },
      formLoading: false,
      logoFile: null,
      logoUploading: false,
      viewData: {},
      dialogTitle: '新增板块',
      currentImage: ''
    }
  },
  mounted() {
    this.loadClubList()
    this.loadCategories()
    this.loadPresidents()
  },
  methods: {
    loadClubList() {
      this.isLoading = true
      const params = {
        clubName: this.searchForm.clubName || null,
        categoryId: this.searchForm.categoryId || null,
        presidentId: null,
        status: this.searchForm.status || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getClubList(params)
        .then(response => {
          if (response.data.success) {
            this.clubList = response.data.data.clubs
            this.total = response.data.data.total
          } else {
            this.$message.error('加载板块列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载板块列表异常')
          console.error(error)
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    loadCategories() {
      getClubCategoryList({ keyword: '', pageNumber: 1, pageSize: 1000 })
        .then(response => {
          if (response.data.success) {
            this.categories = response.data.data.categories
          }
        })
        .catch(error => {
          console.error(error)
        })
    },
    loadPresidents() {
      const params = {
        studentId: null,
        realName: null,
        role: '负责人',
        className: null,
        major: null,
        pageNumber: 1,
        pageSize: 1000
      }

      getUserList(params)
        .then(response => {
          if (response.data.success) {
            this.presidents = response.data.data.users
          }
        })
        .catch(error => {
          console.error(error)
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadClubList()
    },
    handleReset() {
      this.searchForm = {
        clubName: '',
        categoryId: '',
        presidentName: '',
        status: ''
      }
      this.pageNumber = 1
      this.loadClubList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadClubList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadClubList()
    },
    handleAdd() {
      this.isEditMode = false
      this.dialogTitle = '新增板块'
      this.form = {
        clubId: null,
        clubName: '',
        categoryId: null,
        logo: '',
        description: '',
        foundingTime: '',
        presidentId: null
      }
      this.logoFile = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑板块'
      this.form = {
        clubId: row.id,
        clubName: row.clubName,
        categoryId: parseInt(row.categoryId),
        logo: row.logo,
        description: row.description,
        foundingTime: this.formatDate(row.foundingTime),
        presidentId: parseInt(row.presidentId)
      }
      this.logoFile = null
      this.dialogVisible = true
    },
    handleView(row) {
      getClubDetail(row.id)
        .then(response => {
          if (response.data.success) {
            this.viewData = response.data.data
            this.viewDialogVisible = true
          }
        })
        .catch(error => {
          this.$message.error('获取板块详情失败')
          console.error(error)
        })
    },
    handleAudit(row) {
      this.$confirm('确定要审核通过此板块吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          updateClubStatus(row.id, '正常')
            .then(response => {
              if (response.data.success) {
                this.$message.success('审核成功')
                this.loadClubList()
              } else {
                this.$message.error('审核失败')
              }
            })
            .catch(error => {
              this.$message.error('审核异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handlePause(row) {
      this.$confirm('确定要暂停此板块吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          updateClubStatus(row.id, '暂停')
            .then(response => {
              if (response.data.success) {
                this.$message.success('暂停成功')
                this.loadClubList()
              } else {
                this.$message.error('暂停失败')
              }
            })
            .catch(error => {
              this.$message.error('暂停异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleResume(row) {
      this.$confirm('确定要恢复此板块吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          updateClubStatus(row.id, '正常')
            .then(response => {
              if (response.data.success) {
                this.$message.success('恢复成功')
                this.loadClubList()
              } else {
                this.$message.error('恢复失败')
              }
            })
            .catch(error => {
              this.$message.error('恢复异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleDelete(row) {
      this.$confirm('删除后无法恢复，确定要删除此板块吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'danger'
      })
        .then(() => {
          deleteClub(row.id)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除成功')
                this.loadClubList()
              } else {
                this.$message.error('删除失败')
              }
            })
            .catch(error => {
              this.$message.error('删除异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleLogoChange(file) {
      this.logoFile = file
    },
    handleUploadLogo() {
      if (!this.logoFile) {
        this.$message.error('请先选择图片')
        return
      }

      this.logoUploading = true
      uploadClubLogo(this.logoFile.raw)
        .then(response => {
          if (response.data.success) {
            this.form.logo = response.data.data.logoUrl
            this.$message.success('logo上传成功')
            this.logoFile = null
          } else {
            this.$message.error('logo上传失败：' + response.data.message)
          }
        })
        .catch(error => {
          this.$message.error('logo上传异常')
          console.error(error)
        })
        .finally(() => {
          this.logoUploading = false
        })
    },
    handleSave() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }

        if (!this.form.logo) {
          this.$message.error('请上传板块logo')
          return
        }

        this.formLoading = true

        const clubData = {
          clubName: this.form.clubName,
          categoryId: this.form.categoryId,
          logo: this.form.logo,
          description: this.form.description,
          foundingTime: this.form.foundingTime,
          presidentId: this.form.presidentId
        }

        const promise = this.isEditMode
          ? updateClub({ clubId: this.form.clubId, ...clubData })
          : addClub(clubData)

        promise
          .then(response => {
            if (response.data.success) {
              this.$message.success(this.isEditMode ? '编辑成功' : '添加成功')
              this.dialogVisible = false
              this.loadClubList()
            } else {
              this.$message.error(response.data.message)
            }
          })
          .catch(error => {
            this.$message.error(this.isEditMode ? '编辑异常' : '添加异常')
            console.error(error)
          })
          .finally(() => {
            this.formLoading = false
          })
      })
    },
    handleDialogClose() {
      this.$refs.form.clearValidate()
      this.form = {
        clubId: null,
        clubName: '',
        categoryId: null,
        logo: '',
        description: '',
        foundingTime: '',
        presidentId: null
      }
      this.logoFile = null
    },
    handleExport() {
      const params = {
        clubName: this.searchForm.clubName || null,
        categoryId: this.searchForm.categoryId || null,
        presidentId: null,
        status: this.searchForm.status || null
      }

      this.$message.info('正在导出，请稍候...')

      exportClubList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'club_list.xlsx')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          this.$message.success('导出成功')
        })
        .catch(error => {
          this.$message.error('导出失败')
          console.error(error)
        })
    },
    handleViewImage(imageUrl) {
      this.currentImage = imageUrl
      this.imageDialogVisible = true
    },
    getStatusTagType(status) {
      const typeMap = {
        '审核中': 'info',
        '正常': 'success',
        '暂停': 'warning',
        '注销': 'danger'
      }
      return typeMap[status] || 'info'
    },
    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      return d.getFullYear() + '-' +
             String(d.getMonth() + 1).padStart(2, '0') + '-' +
             String(d.getDate()).padStart(2, '0')
    },
    formatDateTime(date) {
      if (!date) return '-'
      const d = new Date(date)
      return d.getFullYear() + '-' +
             String(d.getMonth() + 1).padStart(2, '0') + '-' +
             String(d.getDate()).padStart(2, '0') + ' ' +
             String(d.getHours()).padStart(2, '0') + ':' +
             String(d.getMinutes()).padStart(2, '0') + ':' +
             String(d.getSeconds()).padStart(2, '0')
    }
  }
}
</script>

<style scoped>
.club-management {
  padding: 20px;
  background: white;
  border-radius: 8px;
}

.search-form-wrapper {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 6px;
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.search-form >>> .el-form-item {
  margin-bottom: 0;
}

.action-buttons {
  margin-bottom: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.logo-preview {
  width: 80px;
  height: 80px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
}

.logo-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.logo-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
  background: #f5f7fa;
}

.logo-upload-wrapper {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.logo-preview-large {
  width: 120px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  background: #f5f7fa;
}

.logo-preview-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.view-detail {
  padding: 20px 0;
}

.logo-section {
  text-align: center;
  margin-bottom: 30px;
}

.logo-image {
  max-width: 200px;
  max-height: 200px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  cursor: pointer;
}

.view-detail >>> .el-form-item {
  margin-bottom: 20px;
}

.view-detail >>> .el-form-item__label {
  font-weight: 500;
}

.image-viewer {
  text-align: center;
}
</style>

