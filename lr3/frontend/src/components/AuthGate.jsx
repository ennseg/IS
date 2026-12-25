import CacheLogging from './CacheLogging'
import { useEffect, useState } from 'react'
import { api } from '../api'

export default function AuthGate({ children }) {
  const [user, setUser] = useState(null)
  const [ready, setReady] = useState(false)
  const [register, setRegister] = useState(false)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    api.get('auth/me').then(setUser).catch(e => {
      if (e.status !== 401) setMessage(e.message)
    }).finally(() => setReady(true))
    const expired = () => setUser(null)
    window.addEventListener('route-expired', expired)
    return () => window.removeEventListener('route-expired', expired)
  }, [])

  async function submit(event) {
    event.preventDefault()
    const body = Object.fromEntries(new FormData(event.currentTarget))
    setBusy(true)
    setMessage('')
    try {
      if (register) await api.post('auth/register', body)
      setUser(await api.post('auth/login', body))
    } catch (e) { setMessage(e.message) }
    finally { setBusy(false) }
  }

  async function logout() {
    try {
      await api.post('auth/logout')
      setUser(null)
      setRegister(false)
      setMessage('')
    } catch (e) { setMessage(e.message) }
  }

  if (!ready) return <main>Загрузка…</main>
  if (user) return <><header className="account"><CacheLogging key={user.login} />{user.login} <button onClick={logout}>Выйти</button>{message}</header>{children}</>
  return <main className="narrow"><h1>{register ? 'Регистрация' : 'Вход в Route IS'}</h1>
    <form className="card" onSubmit={submit}>
      <label>Логин<input name="login" required pattern="[a-zA-Z0-9_.\-]{3,64}" title="3–64 символа: латиница, цифры, точка, дефис или подчёркивание" autoComplete="username" /></label>
      <label>Пароль<input name="password" required type="password" minLength={8} maxLength={128}
        autoComplete={register ? 'new-password' : 'current-password'} /></label>
      {message && <p role="alert">{message}</p>}
      <button disabled={busy}>{register ? 'Создать аккаунт' : 'Войти'}</button>
      <button type="button" onClick={() => { setRegister(!register); setMessage('') }}>
        {register ? 'Вернуться ко входу' : 'Зарегистрироваться'}
      </button>
    </form></main>
}
