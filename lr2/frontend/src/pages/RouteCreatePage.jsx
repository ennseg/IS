import { useNavigate } from 'react-router-dom'
import { api } from '../api'
import RouteForm from '../components/RouteForm'

export default function RouteCreatePage() {
  const navigate = useNavigate()

  async function create(body) {
    const r = await api.post('routes', body)
    navigate('/routes/' + r.id)
  }

  return (
    <div className="narrow">
      <h1>Новый маршрут</h1>
      <RouteForm submitText="Создать" onSubmit={create} />
    </div>
  )
}
