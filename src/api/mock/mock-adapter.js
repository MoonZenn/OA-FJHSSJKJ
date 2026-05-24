const Message = {
  success: (msg) => console.log('[Success]', msg),
  error: (msg) => console.error('[Error]', msg),
  warning: (msg) => console.warn('[Warning]', msg),
  info: (msg) => console.info('[Info]', msg)
}

const Mock = {
  success: (data = {}, msg = '操作成功') => ({ code: 0, message: msg, data }),
  error: (msg = '操作失败', data = null) => ({ code: 500, message: msg, data }),
  unauthorized: (msg = '未授权') => ({ code: 401, message: msg, data: null }),
  validateFailed: (msg) => ({ code: 400, message: msg, data: null })
}

export { Message, Mock }
