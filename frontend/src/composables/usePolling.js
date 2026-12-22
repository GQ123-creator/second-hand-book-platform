// 通用轮询：传入拉取函数，返回 startPolling / stopPolling。
// 定时器保存在闭包内，供同一业务的所有调用共享（与原实现一致）。
export function createPolling(fetchFn, interval = 30000) {
  let timer = null

  function startPolling() {
    fetchFn()
    timer = setInterval(fetchFn, interval)
  }

  function stopPolling() {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }

  return { startPolling, stopPolling }
}
