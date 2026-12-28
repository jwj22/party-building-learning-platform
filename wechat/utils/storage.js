// utils/storage.js
// 微信小程序本地存储工具函数

/**
 * 获取本地存储数据
 * @param {string} key - 存储键
 * @returns {any} 存储的数据，如果不存在则返回 null
 */
function getStorage(key) {
  try {
    const data = wx.getStorageSync(key);
    // 如果存储为空字符串或未定义，返回 null
    if (data === '' || data === undefined) {
      return null;
    }
    // 如果已经是对象，直接返回
    if (typeof data === 'object') {
      return data;
    }
    // 如果是字符串，尝试解析为 JSON
    if (typeof data === 'string') {
      try {
        return JSON.parse(data);
      } catch (e) {
        // 如果解析失败，直接返回字符串
        return data;
      }
    }
    return data;
  } catch (e) {
    console.error(`获取本地存储 ${key} 失败:`, e);
    return null;
  }
}

/**
 * 设置本地存储数据
 * @param {string} key - 存储键
 * @param {any} value - 存储值
 * @returns {boolean} 是否设置成功
 */
function setStorage(key, value) {
  try {
    wx.setStorageSync(key, value);
    return true;
  } catch (e) {
    console.error(`设置本地存储 ${key} 失败:`, e);
    return false;
  }
}

/**
 * 移除本地存储数据
 * @param {string} key - 存储键
 * @returns {boolean} 是否移除成功
 */
function removeStorage(key) {
  try {
    wx.removeStorageSync(key);
    return true;
  } catch (e) {
    console.error(`移除本地存储 ${key} 失败:`, e);
    return false;
  }
}

/**
 * 清空所有本地存储
 * @returns {boolean} 是否清空成功
 */
function clearStorage() {
  try {
    wx.clearStorageSync();
    return true;
  } catch (e) {
    console.error('清空本地存储失败:', e);
    return false;
  }
}

module.exports = {
  getStorage,
  setStorage,
  removeStorage,
  clearStorage
};

