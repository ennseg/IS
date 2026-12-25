const INT_MAX = 2147483647

function isNum(s) {
  return String(s).trim() !== '' && Number.isFinite(Number(s))
}

function isInt(s) {
  return isNum(s) && Number.isInteger(Number(s)) && Math.abs(Number(s)) <= INT_MAX
}

export function emptyCoordinates() {
  return { x: '', y: '' }
}

export function emptyLocation() {
  return { x: '', y: '', name: '' }
}

export function emptyRoute() {
  return {
    name: '',
    coordMode: 'existing',
    coordinatesId: '',
    coordinates: emptyCoordinates(),
    fromMode: 'existing',
    fromId: '',
    from: emptyLocation(),
    toMode: 'existing',
    toId: '',
    to: emptyLocation(),
    distance: '',
    rating: ''
  }
}

export function routeToForm(r) {
  return {
    ...emptyRoute(),
    name: r.name,
    version: r.version,
    coordinatesId: String(r.coordinates.id),
    fromId: String(r.from.id),
    toId: String(r.to.id),
    distance: String(r.distance),
    rating: String(r.rating)
  }
}

export function validateCoordinates(c, prefix = '') {
  const e = {}
  if (!isNum(c.x)) e[prefix + 'x'] = 'Введите число'
  else if (Number(c.x) <= -512) e[prefix + 'x'] = 'X должен быть больше -512'
  if (!isNum(c.y)) e[prefix + 'y'] = 'Введите число'
  else if (Number(c.y) <= -911) e[prefix + 'y'] = 'Y должен быть больше -911'
  return e
}

export function validateLocation(l, prefix = '') {
  const e = {}
  if (!isNum(l.x)) e[prefix + 'x'] = 'Введите число'
  if (!isNum(l.y)) e[prefix + 'y'] = 'Введите число'
  if (l.name.trim() === '') e[prefix + 'name'] = 'Название не может быть пустым'
  return e
}

export function validateRoute(f) {
  let e = {}
  if (f.name.trim() === '') e.name = 'Название не может быть пустым'
  if (f.coordMode === 'existing') {
    if (f.coordinatesId === '') e.coordinates = 'Выберите координаты'
  } else {
    e = { ...e, ...validateCoordinates(f.coordinates, 'coordinates.') }
  }
  for (const k of ['from', 'to']) {
    if (f[k + 'Mode'] === 'existing') {
      if (f[k + 'Id'] === '') e[k] = 'Выберите локацию'
    } else {
      e = { ...e, ...validateLocation(f[k], k + '.') }
    }
  }
  if (!isInt(f.distance)) e.distance = 'Введите целое число'
  else if (Number(f.distance) <= 1) e.distance = 'Дистанция должна быть больше 1'
  if (!isInt(f.rating)) e.rating = 'Введите целое число'
  else if (Number(f.rating) <= 0) e.rating = 'Рейтинг должен быть больше 0'
  return e
}

export function coordinatesToRequest(c) {
  return { x: Number(c.x), y: Number(c.y) }
}

export function locationToRequest(l) {
  return { x: Number(l.x), y: Number(l.y), name: l.name }
}

export function routeToRequest(f) {
  const r = { name: f.name, distance: Number(f.distance), rating: Number(f.rating) }
  if (f.version != null) r.version = f.version
  if (f.coordMode === 'existing') r.coordinatesId = Number(f.coordinatesId)
  else r.coordinates = coordinatesToRequest(f.coordinates)
  for (const k of ['from', 'to']) {
    if (f[k + 'Mode'] === 'existing') r[k + 'Id'] = Number(f[k + 'Id'])
    else r[k] = locationToRequest(f[k])
  }
  return r
}

export function formatDate(s) {
  return s ? s.replace('T', ' ').slice(0, 19) : ''
}
