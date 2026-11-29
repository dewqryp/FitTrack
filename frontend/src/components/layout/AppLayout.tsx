
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../../contexts/AuthContext'

const navigation = [
  { path: '/dashboard', label: 'Dashboard', icon: '⌂' },
  { path: '/workouts', label: 'Workouts', icon: '▣' },
  { path: '/exercises', label: 'Exercises', icon: '✚' },
  { path: '/statistics', label: 'Statistics', icon: '▥' },
  { path: '/profile', label: 'Profile', icon: '◉' },
]

export default function AppLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="sidebar-logo">
          <span className="logo-icon">F</span>
          <span>FitTrack</span>
        </div>

        <nav className="sidebar-nav">
          <p className="nav-heading">MENU</p>

          {navigation.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                `nav-link ${isActive ? 'active' : ''}`
              }
            >
              <span className="nav-icon">{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="sidebar-user">
            <div className="user-avatar">
              {user?.firstName?.charAt(0).toUpperCase()}
            </div>
            <div className="user-info">
              <strong>{user?.firstName} {user?.lastName}</strong>
              <span>{user?.email}</span>
            </div>
          </div>

          <button className="logout-button" onClick={handleLogout}>
            Log out
          </button>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <span>Personal fitness dashboard</span>
          <span className="topbar-status">● Account active</span>
        </header>

        <div className="page-content">
          <Outlet />
        </div>
      </main>
    </div>
  )
}
