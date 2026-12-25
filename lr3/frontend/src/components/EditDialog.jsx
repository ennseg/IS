import { api } from '../api'
import { routeToForm } from '../forms'
import Modal from './Modal'
import RouteForm from './RouteForm'

export default function EditDialog({ route, onClose }) {
  async function save(body) {
    await api.put('routes/' + route.id, body)
    onClose()
  }

  return (
    <Modal title={'Изменение маршрута #' + route.id} onClose={onClose}>
      <RouteForm initial={routeToForm(route)} submitText="Сохранить" onSubmit={save} />
    </Modal>
  )
}
