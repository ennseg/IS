import { useEffect, useState } from 'react'
import { api, useLive } from './api'

function useList(url, type) {
  const [items, setItems] = useState([])
  const [error, setError] = useState('')
  const load = () => api.get(url).then(d => { setItems(d); setError('') }).catch(e => setError(e.message))
  useEffect(() => { load() }, [])
  useLive([type], load)
  return [items, error]
}

export function useCoordinates() {
  return useList('coordinates', 'coordinates')
}

export function useLocations() {
  return useList('locations', 'location')
}
