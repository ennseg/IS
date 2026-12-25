import { useState } from 'react'
import Modal from './Modal'

export default function ConfirmDialog({ title, text, onConfirm, onClose }) {
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function confirm() {
    setBusy(true)
    try {
      await onConfirm()
      onClose()
    } catch (e) {
      setError(e.message)
      setBusy(false)
    }
  }

  return (
    <Modal title={title} onClose={onClose}>
      <p>{text}</p>
      {error && <p className="alert">{error}</p>}
      <div className="buttons">
        <button className="danger" disabled={busy} onClick={confirm}>Удалить</button>
        <button onClick={onClose}>Отмена</button>
      </div>
    </Modal>
  )
}
