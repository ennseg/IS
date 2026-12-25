import ImportFailureControl from './ImportFailureControl'
import { useEffect, useState } from 'react'
import { api } from '../api'

function CacheReport() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)

  useEffect(() => {
    let stopped = false
    let timer
    async function refresh() {
      try {
        const result = await api.get('cache/statistics')
        if (!stopped) {
          setData(result)
          setError('')
        }
      } catch (e) {
        if (!stopped) {
          setData(null)
          setError(e.message)
        }
        return
      }
      if (!stopped) {
        timer = setTimeout(refresh, 5000)
      }
    }
    refresh()
    return () => {
      stopped = true
      clearTimeout(timer)
    }
  }, [revision])

  const rows = Object.entries(data || {})
  const total = { hits: 0, misses: 0, puts: 0, evictions: 0 }
  for (const [, stats] of rows) {
    for (const key of Object.keys(total)) {
      total[key] += stats[key]
    }
  }
  function row(name, stats) {
    const reads = stats.hits + stats.misses
    const rate = reads ? (100 * stats.hits / reads).toFixed(1) + '%' : '—'
    return <tr key={name}>
      <th scope="row">{name}</th><td>{stats.hits}</td><td>{stats.misses}</td>
      <td>{rate}</td><td>{stats.puts}</td><td>{stats.evictions}</td>
    </tr>
  }

  return <section id="cache-report" aria-label="Статистика Ehcache">
    <div className="cache-heading">
      <strong>Ehcache · с запуска приложения</strong>
      <button onClick={() => setRevision(r => r + 1)}>Обновить сейчас</button>
    </div>
    {error ? <p role="alert">{error}</p> : !data ? <p>Загрузка…</p> :
      <div className="table-wrap"><table>
        <thead><tr><th>Кеш</th><th>Hits</th><th>Misses</th>
          <th>Попадания</th><th>Записи</th><th>Вытеснения</th></tr></thead>
        <tbody>{rows.map(([name, stats]) => row(name, stats))}</tbody>
        <tfoot>{row('Всего', total)}</tfoot>
      </table></div>}
    <small>Обновление каждые 5 секунд. Счётчики работают и при выключенном логировании.</small>
  </section>
}

export default function CacheLogging() {
  const [open, setOpen] = useState(false)
  const [enabled, setEnabled] = useState(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function update(action, active = () => true) {
    setBusy(true)
    setError('')
    try {
      const data = action === 'status'
        ? await api.get('cache/status')
        : await api.post('cache/' + action)
      if (active()) {
        setEnabled(data.enabled)
      }
    } catch (e) {
      if (active()) {
        setEnabled(null)
        if (e.status !== 403 && e.status !== 401) {
          setError('Не удалось проверить состояние логирования L2')
        }
      }
    } finally {
      if (active()) {
        setBusy(false)
      }
    }
  }

  useEffect(() => {
    let mounted = true
    update('status', () => mounted)
    return () => { mounted = false }
  }, [])

  if (error) {
    return <div className="cache-control" role="alert">
      {error}
      <button onClick={() => update('status')}>Проверить снова</button>
    </div>
  }
  if (enabled === null) {
    return null
  }

  return <div className="cache-control">
    <span id="cache-label">Логирование L2</span>
    <button type="button" role="switch" aria-checked={enabled}
      aria-labelledby="cache-label" disabled={busy}
      onClick={() => update(enabled ? 'disable' : 'enable')}>
      {busy ? 'Сохранение…' : enabled ? 'Включено' : 'Выключено'}
    </button>
    <button disabled={busy} onClick={() => update('status')}>Обновить</button>
    <button aria-expanded={open} aria-controls="cache-report" onClick={() => setOpen(!open)}>
      {open ? 'Скрыть статистику' : 'Статистика L2'}
    </button>
    <ImportFailureControl />
    {open && <CacheReport />}
  </div>
}
