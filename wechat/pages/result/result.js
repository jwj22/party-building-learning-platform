// pages/result/result.js
Page({
  data: {
    userScore: 0,
    totalScore: 0,
    gradeText: ''
  },
  onLoad(options) {
    const userScore = parseInt(options.userScore) || 0
    const totalScore = parseInt(options.totalScore) || 0
    let gradeText = ''
    if (userScore === totalScore) gradeText = '太棒了！满分！'
    else if (userScore >= totalScore * 0.8) gradeText = '优秀！'
    else if (userScore >= totalScore * 0.6) gradeText = '良好'
    else gradeText = '再接再厉'
    this.setData({ userScore, totalScore, gradeText })
  },
  viewDetail() {
    // 在答题页提交时，将 recordId 存入本地，结果页读取后跳转。
    const recordId = wx.getStorageSync('lastRecordId')
    if (recordId) {
      wx.navigateTo({
        url: `/pages/detail/detail?recordId=${recordId}`
      })
    } else {
      wx.showToast({ title: '无法获取答题记录', icon: 'none' })
    }
  },
  backToHome() {
    wx.switchTab({
      url: '/pages/index/index'
    })
  }
})