// pages/history/history.js
const { request } = require('../../utils/request.js')

Page({
  data: {
    historyList: []
  },
  onShow() {
    this.loadHistory()
  },
  loadHistory() {
    wx.showLoading({ title: '加载中' })
    request({
      url: '/answer/history',
      method: 'GET'
    }).then(data => {
      wx.hideLoading()
      // 格式化时间（假设后端返回 Date 格式）
      data.forEach(item => {
        if (item.startTime) {
          const date = new Date(item.startTime)
          item.startTime = `${date.getFullYear()}-${date.getMonth()+1}-${date.getDate()} ${date.getHours()}:${date.getMinutes()}`
        }
      })
      this.setData({ historyList: data })
    }).catch(err => {
      wx.hideLoading()
      console.error(err)
    })
  },
  viewDetail(e) {
    const recordId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/detail/detail?recordId=${recordId}`
    })
  }
})