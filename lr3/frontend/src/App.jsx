import { Navigate, NavLink, Route, Routes } from 'react-router-dom'
import RoutesPage from './pages/RoutesPage'
import RouteCreatePage from './pages/RouteCreatePage'
import RouteViewPage from './pages/RouteViewPage'
import CoordinatesPage from './pages/CoordinatesPage'
import LocationsPage from './pages/LocationsPage'
import ImportPanel from './components/ImportPanel'
import SpecialPage from './pages/SpecialPage'

export default function App() {
  return (
    <>
      <nav className="menu">
        <span className="brand">Route IS</span>
        <NavLink to="/routes" end>Маршруты</NavLink>
        <NavLink to="/routes/new">Создать маршрут</NavLink>
        <NavLink to="/coordinates">Координаты</NavLink>
        <NavLink to="/locations">Локации</NavLink>
        <NavLink to="/special">Спецоперации</NavLink>
      </nav>
      <main>
        <Routes>
          <Route path="/" element={<Navigate to="/routes" />} />
          <Route path="/routes" element={<RoutesPage />} />
          <Route path="/routes/new" element={<><RouteCreatePage /><ImportPanel key='routes' kind='routes' /></>} />
          <Route path="/routes/:id" element={<RouteViewPage />} />
          <Route path="/coordinates" element={<><CoordinatesPage /><ImportPanel key='coordinates' kind='coordinates' /></>} />
          <Route path="/locations" element={<><LocationsPage /><ImportPanel key='locations' kind='locations' /></>} />
          <Route path="/special" element={<SpecialPage />} />
          <Route path="*" element={<p>Страница не найдена</p>} />
        </Routes>
      </main>
    </>
  )
}
