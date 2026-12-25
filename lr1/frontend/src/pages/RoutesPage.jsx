import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, useLive } from '../api'
import { formatDate } from '../forms'
import ConfirmDialog from '../components/ConfirmDialog'
import EditDialog from '../components/EditDialog'

const COLUMNS = [
  ['id', 'ID', r => r.id],
  ['name', 'Название', r => r.name],
  ['coordinates.x', 'Coord X', r => r.coordinates.x],
  ['coordinates.y', 'Coord Y', r => r.coordinates.y],
  ['creationDate', 'Создан', r => formatDate(r.creationDate)],
  ['from.x', 'From X', r => r.from.x],
  ['from.y', 'From Y', r => r.from.y],
  ['from.name', 'From', r => r.from.name],
  ['to.x', 'To X', r => r.to.x],
  ['to.y', 'To Y', r => r.to.y],
  ['to.name', 'To', r => r.to.name],
  ['distance', 'Дистанция', r => r.distance],
  ['rating', 'Рейтинг', r => r.rating]
]

const FILTERS = [
  ['name', 'Название'],
  ['from.name', 'From'],
  ['to.name', 'To']
]

export default function RoutesPage() {
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(10)
  const [sort, setSort] = useState('id')
  const [dir, setDir] = useState('asc')
  const [filterField, setFilterField] = useState('name')
  const [filter, setFilter] = useState('')
  const [data, setData] = useState({ items: [], total: 0 })
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(null)
  const [deleting, setDeleting] = useState(null)
  const last = useRef(0)

  function load() {
    const n = ++last.current
    const q = new URLSearchParams({ page, size, sort, dir, filterField, filter })
    api.get('routes?' + q)
      .then(d => {
        if (n !== last.current) {
          return
        }
        if (d.items.length === 0 && page > 0) {
          setPage(page - 1)
        }
        setData(d)
        setError('')
      })
      .catch(e => setError(e.message))
  }

  useEffect(load, [page, size, sort, dir, filterField, filter])
  useLive(['route'], load)

  function sortBy(key) {
    if (sort === key) {
      setDir(dir === 'asc' ? 'desc' : 'asc')
    } else {
      setSort(key)
      setDir('asc')
    }
  }

  const pages = Math.max(1, Math.ceil(data.total / size))

  return (
    <div>
      <h1>Маршруты</h1>
      <div className="toolbar">
        <label>Фильтр по
          <select value={filterField} onChange={e => { setFilterField(e.target.value); setPage(0) }}>
            {FILTERS.map(([k, t]) => <option key={k} value={k}>{t}</option>)}
          </select>
        </label>
        <input placeholder="часть строки..." value={filter} onChange={e => { setFilter(e.target.value); setPage(0) }} />
        <label>На странице
          <select value={size} onChange={e => { setSize(Number(e.target.value)); setPage(0) }}>
            {[5, 10, 20, 50].map(n => <option key={n} value={n}>{n}</option>)}
          </select>
        </label>
        <Link className="button primary" to="/routes/new">Создать маршрут</Link>
      </div>
      {error && <p className="alert">{error}</p>}
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              {COLUMNS.map(([k, t]) => (
                <th key={k} className="sortable" onClick={() => sortBy(k)}>
                  {t} {sort === k ? (dir === 'asc' ? '▲' : '▼') : ''}
                </th>
              ))}
              <th>Действия</th>
            </tr>
          </thead>
          <tbody>
            {data.items.map(r => (
              <tr key={r.id}>
                {COLUMNS.map(([k, , get]) => <td key={k}>{get(r)}</td>)}
                <td className="actions">
                  <Link to={'/routes/' + r.id}>Открыть</Link>
                  <button className="link" onClick={() => setEditing(r)}>Изменить</button>
                  <button className="link danger-text" onClick={() => setDeleting(r)}>Удалить</button>
                </td>
              </tr>
            ))}
            {data.items.length === 0 && (
              <tr><td colSpan={COLUMNS.length + 1} className="empty">Нет данных</td></tr>
            )}
          </tbody>
        </table>
      </div>
      <div className="pager">
        <button disabled={page === 0} onClick={() => setPage(page - 1)}>← Назад</button>
        <span>Страница {page + 1} из {pages} (всего {data.total})</span>
        <button disabled={page + 1 >= pages} onClick={() => setPage(page + 1)}>Вперед →</button>
      </div>
      {editing && <EditDialog route={editing} onClose={() => setEditing(null)} />}
      {deleting && (
        <ConfirmDialog
          title={'Удаление маршрута #' + deleting.id}
          text={'Удалить маршрут "' + deleting.name + '"?'}
          onConfirm={() => api.del('routes/' + deleting.id)}
          onClose={() => setDeleting(null)}
        />
      )}
    </div>
  )
}
