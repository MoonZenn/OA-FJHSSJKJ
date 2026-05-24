const Message = {
  install(Vue) {
    Vue.prototype.$message = {
      success(msg) {
        this.show(msg, 'success')
      },
      error(msg) {
        this.show(msg, 'error')
      },
      warning(msg) {
        this.show(msg, 'warning')
      },
      info(msg) {
        this.show(msg, 'info')
      },
      show(msg, type) {
        if (typeof window.layer !== 'undefined') {
          const iconMap = {
            success: 1,
            error: 2,
            warning: 6,
            info: 0
          }
          window.layer.msg(msg, { icon: iconMap[type] || 1 })
        } else {
          const colors = {
            success: '#5cb85c',
            error: '#d9534f',
            warning: '#f0ad4e',
            info: '#5bc0de'
          }
          this.showSimple(msg, colors[type] || '#5bc0de')
        }
      },
      showSimple(msg, color) {
        const existing = document.getElementById('simple-message-toast')
        if (existing) existing.remove()
        
        const toast = document.createElement('div')
        toast.id = 'simple-message-toast'
        toast.style.cssText = `
          position: fixed;
          top: 20px;
          left: 50%;
          transform: translateX(-50%);
          background: ${color};
          color: white;
          padding: 12px 24px;
          border-radius: 4px;
          z-index: 10000;
          font-size: 14px;
          box-shadow: 0 2px 8px rgba(0,0,0,0.15);
        `
        toast.textContent = msg
        document.body.appendChild(toast)
        
        setTimeout(() => toast.remove(), 3000)
      }
    }
    
    Vue.prototype.$confirm = function(message, title, options) {
      return new Promise((resolve, reject) => {
        if (typeof window.layer !== 'undefined') {
          window.layer.confirm(message, {
            title: title || '提示',
            icon: 3,
            btn: ['确定', '取消']
          }, (index) => {
            window.layer.close(index)
            resolve()
          }, () => {
            reject('cancel')
          })
        } else {
          const confirmed = window.confirm(message)
          if (confirmed) {
            resolve()
          } else {
            reject('cancel')
          }
        }
      })
    }

    Vue.prototype.$dialog = {
      open(options) {
        return new Promise((resolve, reject) => {
          if (typeof window.layer !== 'undefined') {
            const layerOptions = {
              type: 1,
              title: options.title || '提示',
              content: options.content || '',
              area: options.width ? [options.width, 'auto'] : ['500px', 'auto'],
              btn: options.buttons || ['确定', '取消'],
              yes: (index) => {
                if (options.onConfirm) {
                  options.onConfirm()
                }
                window.layer.close(index)
                resolve('confirm')
              },
              btn2: (index) => {
                window.layer.close(index)
                if (options.onCancel) {
                  options.onCancel()
                }
                reject('cancel')
              },
              success: () => {
                if (options.onLoad) {
                  options.onLoad()
                }
              }
            }
            window.layer.open(layerOptions)
          } else {
            reject('layer not available')
          }
        })
      },
      openUrl(options) {
        if (typeof window.layer !== 'undefined') {
          window.layer.open({
            type: 2,
            title: options.title || '提示',
            content: options.url || '',
            area: options.width ? [options.width, options.height || '500px'] : ['80%', '80%'],
            maxmin: true
          })
        }
      },
      close() {
        if (typeof window.layer !== 'undefined') {
          window.layer.closeAll()
        }
      }
    }
  }
}

export default Message
