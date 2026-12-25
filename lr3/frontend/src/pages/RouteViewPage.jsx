import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, useLive } from '../api'
import { formatDate } from '../forms'
import ConfirmDialog from '../components/ConfirmDialog'
import EditDialog from '../components/EditDialog'

export default function RouteViewPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [route, setRoute] = useState(null)
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(false)
  const [deleting, setDeleting] = useState(false)

  function load() {
    api.get('routes/' + id)
      .then(r => { setRoute(r); setError('') })
      .catch(e => { setRoute(null); setError(e.message) })
  }

  useEffect(load, [id])
  useLive(['route'], load)

  return (
    <div>
      <h1>Маршрут #{id}</h1>
      {error && <p className="alert">{error}</p>}
      {route && (
        <>
          <dl className="card">
            <dt>ID</dt><dd>{route.id}</dd>
            <dt>Название</dt><dd>{route.name}</dd>
            <dt>Дата создания</dt><dd>{formatDate(route.creationDate)}</dd>
            <dt>Дистанция</dt><dd>{route.distance}</dd>
            <dt>Рейтинг</dt><dd>{route.rating}</dd>
          </dl>
          <div className="cards">
            <dl className="card">
              <dt>Координаты</dt><dd>#{route.coordinates.id}</dd>
              <dt>X</dt><dd>{route.coordinates.x}</dd>
              <dt>Y</dt><dd>{route.coordinates.y}</dd>
            </dl>
            {[['from', 'Откуда'], ['to', 'Куда']].map(([k, t]) => (
              <dl className="card" key={k}>
                <dt>{t}</dt><dd>#{route[k].id}</dd>
                <dt>Название</dt><dd>{route[k].name}</dd>
                <dt>X</dt><dd>{route[k].x}</dd>
                <dt>Y</dt><dd>{route[k].y}</dd>
              </dl>
            ))}
          </div>
          <div className="buttons">
            <button className="primary" onClick={() => setEditing(true)}>Изменить</button>
            <button className="danger" onClick={() => setDeleting(true)}>Удалить</button>
          </div>
        </>
      )}
      <p><Link to="/routes">← К списку маршрутов</Link></p>
      {editing && <EditDialog route={route} onClose={() => setEditing(false)} />}
      {deleting && (
        <ConfirmDialog
          title={'Удаление маршрута #' + route.id}
          text={'Удалить маршрут "' + route.name + '"?'}
          onConfirm={async () => { await api.del('routes/' + route.id); navigate('/routes') }}
          onClose={() => setDeleting(false)}
        />
      )}
    </div>
  )
}
