import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { formatDate } from '../forms'
import { useLocations } from '../lists'
import Field from '../components/Field'
import RouteForm from '../components/RouteForm'

function checkRating(s) {
  const n = Number(s)
  if (String(s).trim() === '' || !Number.isInteger(n)) return 'Введите целое число'
  if (n <= 0) return 'Рейтинг должен быть больше 0'
  return ''
}

function RatingAction({ title, button, run }) {
  const [rating, setRating] = useState('')
  const [error, setError] = useState('')
  const [result, setResult] = useState('')

  async function submit(e) {
    e.preventDefault()
    setResult('')
    const err = checkRating(rating)
    setError(err)
    if (err) return
    try {
      setResult(await run(Number(rating)))
    } catch (ex) {
      setError(ex.message)
    }
  }

  return (
    <section className="card">
      <h2>{title}</h2>
      <form className="row" onSubmit={submit} noValidate>
        <Field label="Рейтинг" error={error}>
          <input value={rating} onChange={e => setRating(e.target.value)} />
        </Field>
        <button className="danger" type="submit">{button}</button>
      </form>
      {result && <p className="info">{result}</p>}
    </section>
  )
}

function UniqueRatings() {
  const [ratings, setRatings] = useState(null)
  const [error, setError] = useState('')

  function load() {
    api.get('special/ratings').then(r => { setRatings(r); setError('') }).catch(e => setError(e.message))
  }

  return (
    <section className="card">
      <h2>3. Уникальные значения rating</h2>
      <button className="primary" onClick={load}>Получить</button>
      {error && <p className="alert">{error}</p>}
      {ratings && <p className="info">{ratings.length ? '[' + ratings.join(', ') + ']' : 'Маршрутов нет'}</p>}
    </section>
  )
}

function Between() {
  const [locs] = useLocations()
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [sort, setSort] = useState('id')
  const [dir, setDir] = useState('asc')
  const [errors, setErrors] = useState({})
  const [list, setList] = useState(null)
  const [message, setMessage] = useState('')

  async function find(e) {
    e.preventDefault()
    const errs = {}
    if (from === '') errs.from = 'Выберите локацию'
    if (to === '') errs.to = 'Выберите локацию'
    setErrors(errs)
    setMessage('')
    if (Object.keys(errs).length > 0) return
    try {
      setList(await api.get('special/between?' + new URLSearchParams({ from, to, sort, dir })))
    } catch (ex) {
      setList(null)
      setMessage(ex.message)
    }
  }

  const options = locs.map(l => <option key={l.id} value={l.id}>#{l.id} {l.name} ({l.x}; {l.y})</option>)

  return (
    <section className="card">
      <h2>4. Маршруты между локациями</h2>
      <form className="row" onSubmit={find} noValidate>
        <Field label="Откуда" error={errors.from}>
          <select value={from} onChange={e => setFrom(e.target.value)}>
            <option value="">— не выбрано —</option>
            {options}
          </select>
        </Field>
        <Field label="Куда" error={errors.to}>
          <select value={to} onChange={e => setTo(e.target.value)}>
            <option value="">— не выбрано —</option>
            {options}
          </select>
        </Field>
        <Field label="Сортировать по">
          <select value={sort} onChange={e => setSort(e.target.value)}>
            <option value="id">ID</option>
            <option value="name">Название</option>
            <option value="creationDate">Дата создания</option>
            <option value="distance">Дистанция</option>
            <option value="rating">Рейтинг</option>
          </select>
        </Field>
        <Field label="Порядок">
          <select value={dir} onChange={e => setDir(e.target.value)}>
            <option value="asc">по возрастанию</option>
            <option value="desc">по убыванию</option>
          </select>
        </Field>
        <button className="primary" type="submit">Найти</button>
      </form>
      {message && <p className="alert">{message}</p>}
      {list && (list.length === 0 ? <p className="info">Маршрутов не найдено</p> : (
        <table>
          <thead><tr><th>ID</th><th>Название</th><th>Создан</th><th>Дистанция</th><th>Рейтинг</th></tr></thead>
          <tbody>
            {list.map(r => (
              <tr key={r.id}>
                <td><Link to={'/routes/' + r.id}>{r.id}</Link></td>
                <td>{r.name}</td><td>{formatDate(r.creationDate)}</td><td>{r.distance}</td><td>{r.rating}</td>
              </tr>
            ))}
          </tbody>
        </table>
      ))}
    </section>
  )
}

function AddBetween() {
  const [result, setResult] = useState(null)
  const [key, setKey] = useState(0)

  async function add(body) {
    const r = await api.post('special/between', body)
    setResult(r)
    setKey(key + 1)
  }

  return (
    <section className="card">
      <h2>5. Добавить маршрут между локациями</h2>
      <RouteForm key={key} submitText="Добавить маршрут" onSubmit={add} onlyExistingLocations />
      {result && <p className="info">Создан маршрут <Link to={'/routes/' + result.id}>#{result.id} {result.name}</Link></p>}
    </section>
  )
}

export default function SpecialPage() {
  return (
    <div className="narrow">
      <h1>Специальные операции</h1>
      <RatingAction
        title="1. Удалить все маршруты с заданным rating"
        button="Удалить все"
        run={async r => 'Удалено маршрутов: ' + (await api.del('special/rating/' + r)).count}
      />
      <RatingAction
        title="2. Удалить один маршрут с заданным rating"
        button="Удалить один"
        run={async r => {
          const d = await api.del('special/rating/' + r + '/one')
          return 'Удален маршрут #' + d.id + ' "' + d.name + '"'
        }}
      />
      <UniqueRatings />
      <Between />
      <AddBetween />
    </div>
  )
}
