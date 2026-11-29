
import { useAuth } from '../contexts/AuthContext'

function DashboardPage() {
  const { user, logout } = useAuth()

  return (
    <main className="dashboard">
      <header className="dashboard-header">
        <h1>FitTrack</h1>

        <div className="dashboard-user">
          <span>{user?.firstName} {user?.lastName}</span>
          <button type="button" className="logout-button" onClick={logout}>
            Log out
          </button>
        </div>
      </header>

      <section className="welcome-section">
        <p className="eyebrow">YOUR FITNESS JOURNEY</p>
        <h2>Welcome, {user?.firstName}!</h2>
        <p>Build consistency. Track progress. Get stronger.</p>
      </section>

      <section className="dashboard-grid">
        <article className="dashboard-card">
          <h3>Workout Plans</h3>
          <p>Create and manage your workout plans.</p>
        </article>

        <article className="dashboard-card">
          <h3>Workout Sessions</h3>
          <p>Track your training sessions.</p>
        </article>

        <article className="dashboard-card">
          <h3>Statistics</h3>
          <p>Analyze your strength and progress.</p>
        </article>
      </section>
    </main>
  )
}

export default DashboardPage
