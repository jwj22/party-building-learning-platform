<template>
  <div class="question-management">
    <div class="nav-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/admin/bankManagement' }">题库管理</el-breadcrumb-item>
        <el-breadcrumb-item>{{ bankName }} - 题目列表</el-breadcrumb-item>
      </el-breadcrumb>
      <el-button type="success" size="small" @click="openAddDialog" style="float: right;">添加题目</el-button>
    </div>

    <el-table :data="questionList" border v-loading="loading" style="margin-top: 20px;">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column label="题型" width="100">
        <template slot-scope="scope">
          <el-tag :type="typeTag(scope.row.type)">{{ typeText(scope.row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="题目内容" show-overflow-tooltip></el-table-column>
      <el-table-column prop="score" label="分值" width="80"></el-table-column>
      <el-table-column prop="answer" label="答案" width="120"></el-table-column>
      <el-table-column label="操作" width="180">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteQuestion(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑题目对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="questionForm" label-width="100px">
        <el-form-item label="题型" prop="type">
          <el-select v-model="form.type" placeholder="请选择题型" @change="onTypeChange">
            <el-option label="单选题" :value="1"></el-option>
            <el-option label="多选题" :value="2"></el-option>
            <el-option label="判断题" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" prop="content">
          <el-input type="textarea" v-model="form.content" rows="3"></el-input>
        </el-form-item>
        <el-form-item label="选项" v-if="form.type !== 3">
          <div v-for="(opt, idx) in optionsList" :key="idx" style="margin-bottom: 10px;">
            <el-input v-model="opt.value" :placeholder="`请输入选项${String.fromCharCode(65+idx)}内容`" style="width: 80%; margin-right: 10px;">
              <template slot="prepend">{{ String.fromCharCode(65+idx) }}.</template>
            </el-input>
            <el-button type="danger" icon="el-icon-delete" circle size="mini" @click="removeOption(idx)" v-if="optionsList.length > 2"></el-button>
          </div>
          <el-button type="text" @click="addOption">+ 添加选项</el-button>
        </el-form-item>
        <el-form-item label="正确答案" prop="answer">
          <!-- 单选题 -->
          <div v-if="form.type === 1">
            <el-radio-group v-model="form.answer">
              <el-radio :label="String.fromCharCode(65+idx)" v-for="(opt, idx) in optionsList" :key="idx">{{ String.fromCharCode(65+idx) }}.</el-radio>
            </el-radio-group>
          </div>
          <!-- 多选题 -->
          <div v-else-if="form.type === 2">
            <el-checkbox-group v-model="multiAnswer">
              <el-checkbox :label="String.fromCharCode(65+idx)" v-for="(opt, idx) in optionsList" :key="idx">{{ String.fromCharCode(65+idx) }}.</el-checkbox>
            </el-checkbox-group>
          </div>
          <!-- 判断题 -->
          <div v-else>
            <el-radio-group v-model="form.answer">
              <el-radio label="T">正确</el-radio>
              <el-radio label="F">错误</el-radio>
            </el-radio-group>
          </div>
        </el-form-item>
        <el-form-item label="分值" prop="score">
          <el-input-number v-model="form.score" :min="1" :max="10"></el-input-number>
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
import { getQuestionList, addQuestion, updateQuestion, deleteQuestion } from '@/api/admin'

export default {
  name: 'QuestionManagement',
  data() {
    return {
      bankId: null,
      bankName: '',
      questionList: [],
      loading: false,
      dialogVisible: false,
      dialogTitle: '',
      form: {
        id: null,
        bankId: null,
        type: 1,
        content: '',
        options: '[]',
        answer: '',
        score: 2
      },
      optionsList: [{ value: '' }, { value: '' }],   // 存储用户输入的纯文本（不含字母前缀）
      multiAnswer: [],                               // 多选题答案字母数组
      submitLoading: false,
      rules: {
        content: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
        score: [{ required: true, message: '请输入分值', trigger: 'blur' }],
        answer: [{ validator: this.validateAnswer, trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.bankId = this.$route.params.bankId
    this.bankName = this.$route.params.bankName || '题库'
    if (!this.bankId) {
      this.$message.error('参数错误，请从题库列表进入')
      this.$router.back()
      return
    }
    this.form.bankId = this.bankId
    this.loadQuestions()
  },
  methods: {
    async loadQuestions() {
      this.loading = true
      try {
        const res = await getQuestionList(this.bankId)
        // 兼容不同返回结构
        let data = res.data && res.data.data ? res.data.data : (Array.isArray(res.data) ? res.data : [])
        this.questionList = data
      } catch (err) {
        console.error('加载题目失败:', err)
        this.$message.error('加载题目列表失败')
      } finally {
        this.loading = false
      }
    },
    openAddDialog() {
      this.dialogTitle = '添加题目'
      this.form = {
        id: null,
        bankId: this.bankId,
        type: 1,
        content: '',
        options: '[]',
        answer: '',
        score: 2
      }
      this.optionsList = [{ value: '' }, { value: '' }]
      this.multiAnswer = []
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.questionForm && this.$refs.questionForm.clearValidate()
      })
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑题目'
      this.form = { ...row }
      try {
        let opts = row.options ? JSON.parse(row.options) : []
        // 从带前缀的选项中提取纯文本（去掉 "A. " 等前缀）
        this.optionsList = opts.map(opt => {
          const match = opt.match(/^[A-Z]\.\s*(.*)$/)
          return { value: match ? match[1] : opt }
        })
        if (this.optionsList.length < 2) {
          this.optionsList = [{ value: '' }, { value: '' }]
        }

        if (row.type === 2) {
          this.multiAnswer = row.answer ? row.answer.split(',') : []
          this.form.answer = ''   // 多选题不使用 form.answer
        } else {
          this.multiAnswer = []
          this.form.answer = row.answer || ''
        }
      } catch (e) {
        this.optionsList = [{ value: '' }, { value: '' }]
        this.multiAnswer = []
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.questionForm && this.$refs.questionForm.clearValidate()
      })
    },
    deleteQuestion(row) {
      this.$confirm(`确定删除题目“${row.content.substring(0, 30)}...”吗？`, '提示', {
        type: 'warning'
      }).then(async () => {
        await deleteQuestion(row.id)
        this.$message.success('删除成功')
        this.loadQuestions()
      }).catch(() => {})
    },
    typeText(type) {
      return { 1: '单选', 2: '多选', 3: '判断' }[type]
    },
    typeTag(type) {
      return { 1: '', 2: 'warning', 3: 'info' }[type]
    },
    onTypeChange() {
      this.form.answer = ''
      this.multiAnswer = []
      if (this.form.type !== 3 && this.optionsList.length < 2) {
        this.optionsList = [{ value: '' }, { value: '' }]
      }
      this.$nextTick(() => {
        this.$refs.questionForm && this.$refs.questionForm.validateField('answer')
      })
    },
    addOption() {
      this.optionsList.push({ value: '' })
    },
    removeOption(idx) {
      this.optionsList.splice(idx, 1)
      if (this.form.type !== 3 && this.optionsList.length < 2) {
        this.optionsList.push({ value: '' })
      }
    },
    validateAnswer(rule, value, callback) {
      if (this.form.type === 2) {
        if (this.multiAnswer.length === 0) {
          callback(new Error('请选择正确答案'))
        } else {
          callback()
        }
      } else {
        if (!this.form.answer) {
          callback(new Error('请选择正确答案'))
        } else {
          callback()
        }
      }
    },
    submitForm() {
      this.$refs.questionForm.validate(async (valid) => {
        if (!valid) return

        // 组装带字母前缀的选项数组
        const optValues = []
        for (let idx = 0; idx < this.optionsList.length; idx++) {
          const text = this.optionsList[idx].value.trim()
          if (text === '') continue  // 跳过空选项
          const letter = String.fromCharCode(65 + idx)  // A, B, C...
          optValues.push(`${letter}. ${text}`)
        }
        if (this.form.type !== 3 && optValues.length < 2) {
          this.$message.warning('请至少填写两个有效选项')
          return
        }
        this.form.options = JSON.stringify(optValues)

        // 处理答案
        if (this.form.type === 2) {
          if (this.multiAnswer.length === 0) {
            this.$message.warning('请选择正确答案')
            return
          }
          // 多选题答案保持字母数组，提交时转为逗号分隔字符串（后端会排序存储）
          this.form.answer = this.multiAnswer.join(',')
        } else if (this.form.type === 1 || this.form.type === 3) {
          if (!this.form.answer) {
            this.$message.warning('请选择正确答案')
            return
          }
        }

        this.submitLoading = true
        try {
          if (this.form.id) {
            await updateQuestion(this.form)
            this.$message.success('更新成功')
          } else {
            await addQuestion(this.form)
            this.$message.success('添加成功')
          }
          this.dialogVisible = false
          this.loadQuestions()
        } catch (err) {
          console.error('提交失败:', err)
          this.$message.error(this.form.id ? '更新失败' : '添加失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    resetForm() {
      this.$refs.questionForm && this.$refs.questionForm.resetFields()
      this.multiAnswer = []
      this.form.answer = ''
    }
  }
}
</script>

<style scoped>
.question-management {
  padding: 20px;
  background: #fff;
}
.nav-header {
  margin-bottom: 20px;
}
</style>