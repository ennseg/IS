import { useState } from 'react'
import { emptyRoute, routeToRequest, validateRoute } from '../forms'
import { useCoordinates, useLocations } from '../lists'
import Field from './Field'

function ModeSwitch({ value, onChange }) {
  return (
    <div className="mode">
      <label><input type="radio" checked={value === 'existing'} onChange={() => onChange('existing')} /> выбрать из существующих</label>
      <label><input type="radio" checked={value === 'new'} onChange={() => onChange('new')} /> задать новые</label>
    </div>
  )
}

export default function RouteForm({ initial, submitText, onSubmit, onlyExistingLocations }) {
  const [f, setF] = useState(initial || emptyRoute())
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [coords] = useCoordinates()
  const [locs] = useLocations()

  const set = (k, v) => setF(prev => ({ ...prev, [k]: v }))
  const setSub = (k, sub, v) => setF(prev => ({ ...prev, [k]: { ...prev[k], [sub]: v } }))

  async function submit(e) {
    e.preventDefault()
    const errs = validateRoute(f)
    setErrors(errs)
    setMessage('')
    if (Object.keys(errs).length > 0) {
      setMessage('Исправьте ошибки в форме')
      return
    }
    setBusy(true)
    try {
      await onSubmit(routeToRequest(f))
    } catch (err) {
      setErrors(err.errors)
      setMessage(err.message)
    }
    setBusy(false)
  }

  function locationBlock(k, title) {
    const mode = onlyExistingLocations ? 'existing' : f[k + 'Mode']
    return (
      <fieldset>
        <legend>{title}</legend>
        {!onlyExistingLocations && <ModeSwitch value={mode} onChange={v => set(k + 'Mode', v)} />}
        {mode === 'existing' ? (
          <Field label="Локация" error={errors[k]}>
            <select value={f[k + 'Id']} onChange={e => set(k + 'Id', e.target.value)}>
              <option value="">— не выбрано —</option>
              {locs.map(l => <option key={l.id} value={l.id}>#{l.id} {l.name} ({l.x}; {l.y})</option>)}
            </select>
          </Field>
        ) : (
          <div className="row">
            <Field label="X (Float)" error={errors[k + '.x']}>
              <input value={f[k].x} onChange={e => setSub(k, 'x', e.target.value)} />
            </Field>
            <Field label="Y (Double)" error={errors[k + '.y']}>
              <input value={f[k].y} onChange={e => setSub(k, 'y', e.target.value)} />
            </Field>
            <Field label="Название" error={errors[k + '.name']}>
              <input value={f[k].name} onChange={e => setSub(k, 'name', e.target.value)} />
            </Field>
          </div>
        )}
      </fieldset>
    )
  }

  return (
    <form onSubmit={submit} noValidate>
      <Field label="Название маршрута" error={errors.name}>
        <input value={f.name} onChange={e => set('name', e.target.value)} />
      </Field>
      <fieldset>
        <legend>Координаты</legend>
        <ModeSwitch value={f.coordMode} onChange={v => set('coordMode', v)} />
        {f.coordMode === 'existing' ? (
          <Field label="Координаты" error={errors.coordinates}>
            <select value={f.coordinatesId} onChange={e => set('coordinatesId', e.target.value)}>
              <option value="">— не выбрано —</option>
              {coords.map(c => <option key={c.id} value={c.id}>#{c.id} ({c.x}; {c.y})</option>)}
            </select>
          </Field>
        ) : (
          <div className="row">
            <Field label="X (> -512)" error={errors['coordinates.x']}>
              <input value={f.coordinates.x} onChange={e => setSub('coordinates', 'x', e.target.value)} />
            </Field>
            <Field label="Y (> -911)" error={errors['coordinates.y']}>
              <input value={f.coordinates.y} onChange={e => setSub('coordinates', 'y', e.target.value)} />
            </Field>
          </div>
        )}
      </fieldset>
      {locationBlock('from', 'Откуда (from)')}
      {locationBlock('to', 'Куда (to)')}
      <div className="row">
        <Field label="Дистанция (> 1)" error={errors.distance}>
          <input value={f.distance} onChange={e => set('distance', e.target.value)} />
        </Field>
        <Field label="Рейтинг (> 0)" error={errors.rating}>
          <input value={f.rating} onChange={e => set('rating', e.target.value)} />
        </Field>
      </div>
      {message && <p className="alert">{message}</p>}
      <div className="buttons">
        <button className="primary" type="submit" disabled={busy}>{submitText}</button>
      </div>
    </form>
  )
}
