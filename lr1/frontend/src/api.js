import { useEffect, useRef } from 'react'

export class ApiError extends Error {
  constructor(status, message, errors) {
    super(message)
    this.status = status
    this.errors = errors || {}
  }
}

async function request(method, url, body) {
  const opts = { method, headers: {} }
  if (body !== undefined) {
    opts.headers['Content-Type'] = 'application/json'
    opts.body = JSON.stringify(body)
  }
  let res
  try {
    res = await fetch('api/' + url, opts)
  } catch {
    throw new ApiError(0, 'Сервер недоступен')
  }
  const text = await res.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = { message: text }
  }
  if (!res.ok) {
    throw new ApiError(res.status, (data && data.message) || 'Ошибка ' + res.status, data && data.errors)
  }
  return data
}

export const api = {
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
  socket.onclose = () => setTimeout(connect, 2000)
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
    return () => listeners.delete(listener)
  }, [])
}
