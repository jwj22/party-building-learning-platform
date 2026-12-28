<template>
    <div>
        <router-view/>
        <div v-if="showWatermark" class="watermark">
            <div class="watermark-content">
                <div class="watermark-title">本源码免费分享 ⚠ 禁止商用</div>
                <div class="watermark-line">作者：jwj</div>
                <div class="watermark-line">源码分享平台：<span class="watermark-link" @click="openLink('https://example.com')">点我跳转</span></div>
                <div class="watermark-line">无水印版本（web）：<span class="watermark-link" @click="openLink('https://example.com')">点我跳转</span></div>
                <div class="watermark-line">无水印版本（web + 微信小程序）：<span class="watermark-link" @click="openLink('https://example.com')">点我跳转</span></div>
                <div class="watermark-warning">⚠ 删除水印将导致源码损坏，请尊重版权</div>
                <div class="watermark-tip">💡 按住 Ctrl + 滚动鼠标滚轮，可将页面调整到合适的尺寸</div>
            </div>
        </div>
    </div>
</template>

<script>
import disableDevtool from 'disable-devtool';
export default {
    name: 'App',
    data() {
        return {
            // 水印开关，设置为 false 可关闭水印
            watermarkEnabled: false
        }
    },
    computed: {
        showWatermark() {
            if (!this.watermarkEnabled) {
                return false;
            }
            const path = this.$route.path;
            return path !== '/' && path !== '/register';
        }
    },
    methods: {
        openLink(url) {
            window.open(url, '_blank');
        }
    },
    mounted() {
        // disableDevtool();
    }
}
</script>

<style>
/* 全局样式重置 */
html, body {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
}

* {
  box-sizing: border-box;
}

#app {
  margin: 0;
  padding: 0;
}

/* 水印样式 */
.watermark {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 9999;
  pointer-events: none;
}

.watermark-content {
  background: rgba(30, 30, 30, 0.95);
  border: 1px solid rgba(100, 100, 100, 0.3);
  border-radius: 8px;
  padding: 15px 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
  font-size: 12px;
  line-height: 1.6;
  color: #e0e0e0;
  max-width: 320px;
  pointer-events: auto;
}

.watermark-title {
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 8px;
  font-size: 13px;
}

.watermark-line {
  margin-bottom: 4px;
  color: #d0d0d0;
}

.watermark-link {
  color: #60a5fa;
  cursor: pointer;
  text-decoration: underline;
  pointer-events: auto;
}

.watermark-link:hover {
  color: #93c5fd;
}

.watermark-warning {
  margin-top: 8px;
  margin-bottom: 4px;
  color: #f87171;
  font-weight: 500;
  font-size: 11px;
}

.watermark-tip {
  margin-top: 6px;
  color: #34d399;
  font-size: 11px;
  font-style: italic;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .watermark {
    bottom: 10px;
    right: 10px;
  }
  
  .watermark-content {
    max-width: 280px;
    padding: 12px 15px;
    font-size: 11px;
  }
  
  .watermark-title {
    font-size: 12px;
  }
  
  .watermark-warning,
  .watermark-tip {
    font-size: 10px;
  }
}
</style>
