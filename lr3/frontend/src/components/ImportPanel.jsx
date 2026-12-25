import { useState } from 'react'
import { api } from '../api'

const statuses = { RUNNING: 'Выполняется', SUCCESS: 'Успешно', FAILED: 'Ошибка' }

export default function ImportPanel({ kind }) {
  const [file, setFile] = useState(null)
  const [rows, setRows] = useState(null)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [downloading, setDownloading] = useState(null)
  async function download(id) {
    setDownloading(id)
    setMessage('')
    try {
      const blob = await api.download('imports/' + id + '/file')
      const link = document.createElement('a')
      link.href = URL.createObjectURL(blob)
      link.download = 'import-' + id + '.json'
      document.body.appendChild(link)
      link.click()
      link.remove()
      setTimeout(() => URL.revokeObjectURL(link.href), 1000)
    } catch (e) {
      setMessage(e.status === 404 ? 'Исходный файл импорта №' + id + ' не найден' : e.message)
    } finally {
      setDownloading(null)
    }
  }
  const url = 'imports/' + kind
  async function history() {
    try { setRows(await api.get(url)) }
    catch (e) { setMessage(e.message) }
  }
  async function upload() {
    setBusy(true)
    try {
      const result = await api.post(url, file)
      setMessage('Добавлено объектов: ' + result.added)
    } catch (e) { setMessage(e.message) }
    finally {
      if (rows !== null) await history()
      setBusy(false)
    }
  }
  return <section className="card import-panel">
    <h2>Импорт из JSON</h2>
    <input aria-label="Файл JSON" type="file" accept=".json,application/json"
      onChange={e => { setFile(e.target.files[0]); setMessage('') }} />
    <button disabled={!file || busy} onClick={upload}>Импортировать</button>
    <button onClick={() => rows === null ? history() : setRows(null)}>
      {rows === null ? 'Показать историю' : 'Скрыть историю'}
    </button>
    {message && <p role="status">{message}</p>}
    {rows !== null && (rows.length ? <div className="table-wrap"><table><thead><tr>
      <th>ID</th><th>Статус</th><th>Пользователь</th><th>Добавлено</th><th>Исходный файл</th>
    </tr></thead><tbody>{rows.map(r => <tr key={r.id}>
      <td>{r.id}</td><td>{statuses[r.status]}</td><td>{r.login}</td><td>{r.added ?? '—'}</td>
      <td>{r.status === 'SUCCESS' ?
        <button type="button" disabled={downloading !== null} onClick={() => download(r.id)}
          aria-label={'Скачать JSON импорта №' + r.id}>
          {downloading === r.id ? 'Скачивание…' : 'Скачать JSON'}
        </button> : '—'}</td>
    </tr>)}</tbody></table></div> : <p>История пуста</p>)}
  </section>
}
