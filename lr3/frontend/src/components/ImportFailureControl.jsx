import { useEffect, useState } from 'react'
import { api } from '../api'

export default function ImportFailureControl() {
  const [enabled, setEnabled] = useState(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)

  useEffect(() => {
    if (busy) {
      return
    }
    let stopped = false
    let timer
    async function check() {
      try {
        const state = await api.get('import-failure/status')
        if (!stopped) {
          setEnabled(state.enabled)
          setError('')
          timer = setTimeout(check, state.enabled ? 2000 : 15000)
        }
      } catch (e) {
        if (!stopped) {
          setEnabled(null)
          setError([401, 403, 404].includes(e.status) ? '' : 'Не удалось проверить режим сбоя')
        }
      }
    }
    check()
    return () => {
      stopped = true
      clearTimeout(timer)
    }
  }, [busy, revision])

  async function toggle() {
    if (!enabled && !window.confirm('После загрузки в S3 ближайший импорт любого пользователя завершится ошибкой. Включить один раз?')) {
      return
    }
    setBusy(true)
    try {
      const state = await api.post('import-failure/' + (enabled ? 'disable' : 'enable'))
      setEnabled(state.enabled)
    } catch (e) {
      window.alert('Не удалось подтвердить изменение режима. ' + e.message)
    } finally {
      setBusy(false)
    }
  }

  if (error) {
    return <button onClick={() => setRevision(r => r + 1)}>{error}. Повторить</button>
  }
  if (enabled === null) {
    return null
  }
  return <div className="failure-demo" data-active={enabled}>
    {enabled && <span role="status">Следующий импорт любого пользователя прервётся после записи в S3</span>}
    <button type="button" disabled={busy} onClick={toggle}>
      {busy ? 'Обновление…' : enabled ? 'Отменить сбой' : 'Имитировать сбой импорта'}
    </button>
  </div>
}
