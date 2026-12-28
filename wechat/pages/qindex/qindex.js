// pages/qindex.js
const { request } = require('../../utils/request.js')

Page({
  data: {
    bankList: []
  },
  onLoad() {
    this.loadBankList()
  },
  onShow() {
    // 每次显示刷新
    this.loadBankList()
  },
  loadBankList() {
    request({
      url: '/bank/list',
      method: 'GET'
    }).then(data => {
      this.setData({ bankList: data })
    }).catch(err => {
      console.error(err)
    })
  },
  goToExam(e) {
    const bankId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/exam/exam?bankId=${bankId}`
    })
  }
})