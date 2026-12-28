// pages/exam/exam.js
const { request } = require('../../utils/request.js')

Page({
  data: {
    bankId: null,
    recordId: null,
    questions: [],
    currentIndex: 0,
    userAnswers: {},      // 存储答案：单选/判断存字符串，多选存字母数组
    checkedMap: {},       // 多选视图绑定：{ questionId: [true, false, ...] }
    isSubmitting: false,
    isStarting: false
  },

  onLoad(options) {
    const bankId = options.bankId
    if (!bankId) {
      wx.showToast({ title: '参数错误', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1500)
      return
    }
    this.setData({ bankId })
    this.startExam()
  },

  startExam() {
    if (this.data.isStarting) return
    this.setData({ isStarting: true })
    wx.showLoading({ title: '准备中...' })

    request({
      url: '/answer/start',
      method: 'POST',
      data: { bankId: this.data.bankId }
    }).then(recordId => {
      if (!recordId) throw new Error('获取记录失败')
      this.setData({ recordId })
      wx.setStorageSync('lastRecordId', recordId)
      console.log('已存储 lastRecordId:', wx.getStorageSync('lastRecordId'))
      return request({
        url: `/question/list/${this.data.bankId}`,
        method: 'GET'
      })
    }).then(questions => {
      const parsedQuestions = (questions || []).map(q => {
        try {
          q.options = q.options ? JSON.parse(q.options) : []
        } catch (e) {
          q.options = []
        }
        return q
      })
      this.setData({ questions: parsedQuestions })
      // 初始化多选视图状态
      this.initCheckedMap()
    }).catch(err => {
      console.error('startExam error:', err)
      wx.showToast({ title: '加载失败', icon: 'none' })
    }).finally(() => {
      wx.hideLoading()
      this.setData({ isStarting: false })
    })
  },

  // 根据已存储的 userAnswers 重建 checkedMap（用于多选回显）
  initCheckedMap() {
    const { questions, userAnswers } = this.data
    const newCheckedMap = {}
    questions.forEach(q => {
      if (q.type === 2) {
        const selectedLetters = userAnswers[q.id] || []
        // 假设选项文本格式为 "A. 内容"，取第一个字符作为字母
        const checkedArr = q.options.map(opt => {
          const letter = opt.charAt(0)
          return selectedLetters.includes(letter)
        })
        newCheckedMap[q.id] = checkedArr
      }
    })
    this.setData({ checkedMap: newCheckedMap })
  },

  // 统一的答案变更处理
  onAnswerChange(e) {
    const qid = e.currentTarget.dataset.qid
    const question = this.data.questions[this.data.currentIndex]
    if (!question) return

    let value = e.detail.value

    if (question.type === 2) {
      // 多选题：value 是选中项的完整文本数组，例如 ["A. 北京", "C. 广州"]
      // 转换为字母数组，例如 ["A", "C"]
      const letterArr = value.map(v => {
        // 假设每个选项以 "X. " 开头，取第一个字符
        return v.charAt(0)
      })
      this.setData({
        [`userAnswers.${qid}`]: letterArr
      })
      // 更新 checkedMap 用于视图回显
      const checkedArr = question.options.map(opt => letterArr.includes(opt.charAt(0)))
      this.setData({
        [`checkedMap.${qid}`]: checkedArr
      })
    } else {
      // 单选或判断题：value 是字符串（选项字母 或 "T"/"F"）
      this.setData({
        [`userAnswers.${qid}`]: value
      })
    }
  },

  prev() {
    if (this.data.currentIndex > 0) {
      this.setData({ currentIndex: this.data.currentIndex - 1 })
    }
  },

  next() {
    const { currentIndex, questions } = this.data
    if (currentIndex < questions.length - 1) {
      this.setData({ currentIndex: currentIndex + 1 })
    }
  },

  submitExam() {
    const { userAnswers, questions, recordId } = this.data
    if (!recordId) {
      wx.showToast({ title: '考试未开始', icon: 'none' })
      return
    }

    const answered = Object.keys(userAnswers).length
    const total = questions.length

    if (answered < total) {
      wx.showModal({
        title: '提示',
        content: `还有 ${total - answered} 题未答，确定提交吗？`,
        success: res => {
          if (res.confirm) this.doSubmit()
        }
      })
    } else {
      this.doSubmit()
    }
  },

  doSubmit() {
    if (this.data.isSubmitting) return
    this.setData({ isSubmitting: true })
  
    const answerMap = {}
    for (let qid in this.data.userAnswers) {
      let val = this.data.userAnswers[qid]
      // 找到对应的题目，判断题型
      const question = this.data.questions.find(q => q.id == qid)
      if (question && question.type === 1) {
        // 单选：val 是完整文本（如 "A. 北京"），提取第一个字符作为字母
        val = val ? val.charAt(0) : ''
      }
      // 多选（type===2）已经在 onAnswerChange 中存储为字母数组，直接 join
      if (Array.isArray(val)) {
        answerMap[qid] = val.join(',')
      } else {
        answerMap[qid] = val
      }
    }
    console.log('提交答案:', answerMap)
  
    wx.showLoading({ title: '提交中...', mask: true })
    request({
      url: '/answer/submit',
      method: 'POST',
      data: {
        recordId: this.data.recordId,
        answerMap
      }
    }).then(res => {
      wx.hideLoading()
      wx.redirectTo({
        url: `/pages/result/result?userScore=${res.userScore}&totalScore=${res.totalScore}`
      })
    }).catch(err => {
      wx.hideLoading()
      wx.showToast({ title: '提交失败', icon: 'none' })
      console.error('submit error:', err)
    }).finally(() => {
      this.setData({ isSubmitting: false })
    })
  }
})