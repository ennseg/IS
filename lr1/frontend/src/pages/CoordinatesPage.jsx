import { useState } from 'react'
import { api } from '../api'
import { coordinatesToRequest, emptyCoordinates, validateCoordinates } from '../forms'
import { useCoordinates } from '../lists'
import ConfirmDialog from '../components/ConfirmDialog'
import Field from '../components/Field'

export default function CoordinatesPage() {
  const [items, error] = useCoordinates()
  const [f, setF] = useState(emptyCoordinates())
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState('')
  const [deleting, setDeleting] = useState(null)

  async function create(e) {
    e.preventDefault()
    const errs = validateCoordinates(f)
    setErrors(errs)
    setMessage('')
    if (Object.keys(errs).length > 0) return
    try {
      const c = await api.post('coordinates', coordinatesToRequest(f))
      setF(emptyCoordinates())
      setMessage('Созданы координаты #' + c.id)
    } catch (err) {
      setErrors(err.errors)
      setMessage(err.message)
    }
  }

  return (
    <div>
      <h1>Координаты</h1>
      <form className="row card" onSubmit={create} noValidate>
        <Field label="X (> -512)" error={errors.x}>
          <input value={f.x} onChange={e => setF({ ...f, x: e.target.value })} />
        </Field>
        <Field label="Y (> -911)" error={errors.y}>
          <input value={f.y} onChange={e => setF({ ...f, y: e.target.value })} />
        </Field>
        <button className="primary" type="submit">Добавить</button>
      </form>
      {message && <p className="info">{message}</p>}
      {error && <p className="alert">{error}</p>}
      <table>
        <thead><tr><th>ID</th><th>X</th><th>Y</th><th></th></tr></thead>
        <tbody>
          {items.map(c => (
            <tr key={c.id}>
              <td>{c.id}</td><td>{c.x}</td><td>{c.y}</td>
              <td><button className="link danger-text" onClick={() => setDeleting(c)}>Удалить</button></td>
            </tr>
          ))}
        </tbody>
      </table>
      {deleting && (
        <ConfirmDialog
          title={'Удаление координат #' + deleting.id}
          text={'Удалить координаты (' + deleting.x + '; ' + deleting.y + ')?'}
          onConfirm={() => api.del('coordinates/' + deleting.id)}
          onClose={() => setDeleting(null)}
        />
      )}
    </div>
  )
}
