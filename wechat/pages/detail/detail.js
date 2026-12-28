// pages/detail/detail.js
const { request } = require('../../utils/request.js')

Page({
  data: {
    recordId: null,
    detailList: []
  },
  onLoad(options) {
    const recordId = options.recordId
    this.setData({ recordId })
    this.loadDetail()
  },
  loadDetail() {
    wx.showLoading({ title: '加载中' })
    request({
      url: `/answer/detail/${this.data.recordId}`,
      method: 'GET'
    }).then(data => {
      wx.hideLoading()
      this.setData({ detailList: data })
    }).catch(err => {
      wx.hideLoading()
      console.error(err)
    })
  }
})