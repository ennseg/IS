import { useEffect, useRef } from 'react'

export class ApiError extends Error {
  constructor(status, message, errors) {
    super(message)
    this.status = status
    this.errors = errors || {}
  }
}

async function request(method, url, body, binary = false) {
  const opts = { method, headers: { 'X-Route-Client': '1' } }
  if (body !== undefined) {
    opts.headers['Content-Type'] = 'application/json'
    opts.body = body instanceof File ? body : JSON.stringify(body)
  }
  let res
  try {
    res = await fetch('api/' + url, opts)
  } catch {
    throw new ApiError(0, 'Сервер недоступен')
  }
  if (res.ok && binary) {
    return res.blob()
  }
  const text = await res.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = { message: text }
  }
  if (!res.ok) {
    if (res.status === 401 && !url.startsWith('auth/')) window.dispatchEvent(new Event('route-expired'))
    throw new ApiError(res.status, (data && data.message) || 'Ошибка ' + res.status, data && data.errors)
  }
  return data
}

export const api = {
  download: url => request('GET', url, undefined, true),
  get: url => request('GET', url),
  post: (url, body) => request('POST', url, body),
  put: (url, body) => request('PUT', url, body),
  del: url => request('DELETE', url)
}

const listeners = new Set()
let socket = null

function connect() {
  const base = location.href.split('#')[0]
  socket = new WebSocket(new URL('ws', base).href.replace(/^http/, 'ws'))
  socket.onmessage = e => listeners.forEach(fn => fn(e.data))
  socket.onclose = () => {
    socket = null
    setTimeout(() => { if (listeners.size && !socket) connect() }, 2000)
  }
}

export function useLive(types, fn) {
  const ref = useRef(fn)
  ref.current = fn
  useEffect(() => {
    if (!socket) {
      connect()
    }
    const listener = msg => {
      if (types.includes(msg)) {
        ref.current()
      }
    }
    listeners.add(listener)
    return () => {
      listeners.delete(listener)
      if (!listeners.size && socket) socket.close()
    }
  }, [])
}
