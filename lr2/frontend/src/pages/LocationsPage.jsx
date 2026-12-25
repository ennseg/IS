import { useState } from 'react'
import { api } from '../api'
import { emptyLocation, locationToRequest, validateLocation } from '../forms'
import { useLocations } from '../lists'
import ConfirmDialog from '../components/ConfirmDialog'
import Field from '../components/Field'

export default function LocationsPage() {
  const [items, error] = useLocations()
  const [f, setF] = useState(emptyLocation())
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState('')
  const [deleting, setDeleting] = useState(null)

  async function create(e) {
    e.preventDefault()
    const errs = validateLocation(f)
    setErrors(errs)
    setMessage('')
    if (Object.keys(errs).length > 0) return
    try {
      const loc = await api.post('locations', locationToRequest(f))
      setF(emptyLocation())
      setMessage('Создана локация #' + loc.id)
    } catch (err) {
      setErrors(err.errors)
      setMessage(err.message)
    }
  }

  return (
    <div>
      <h1>Локации</h1>
      <form className="row card" onSubmit={create} noValidate>
        <Field label="X (Float)" error={errors.x}>
          <input value={f.x} onChange={e => setF({ ...f, x: e.target.value })} />
        </Field>
        <Field label="Y (Double)" error={errors.y}>
          <input value={f.y} onChange={e => setF({ ...f, y: e.target.value })} />
        </Field>
        <Field label="Название" error={errors.name}>
          <input value={f.name} onChange={e => setF({ ...f, name: e.target.value })} />
        </Field>
        <button className="primary" type="submit">Добавить</button>
      </form>
      {message && <p className="info">{message}</p>}
      {error && <p className="alert">{error}</p>}
      <table>
        <thead><tr><th>ID</th><th>Название</th><th>X</th><th>Y</th><th></th></tr></thead>
        <tbody>
          {items.map(l => (
            <tr key={l.id}>
              <td>{l.id}</td><td>{l.name}</td><td>{l.x}</td><td>{l.y}</td>
              <td><button className="link danger-text" onClick={() => setDeleting(l)}>Удалить</button></td>
            </tr>
          ))}
        </tbody>
      </table>
      {deleting && (
        <ConfirmDialog
          title={'Удаление локации #' + deleting.id}
          text={'Удалить локацию "' + deleting.name + '"?'}
          onConfirm={() => api.del('locations/' + deleting.id)}
          onClose={() => setDeleting(null)}
        />
      )}
    </div>
  )
}
