
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../services/api'
import type { WorkoutPlan, WorkoutSession } from '../types/dashboard'

export default function DashboardPage() {
  const [sessions, setSessions] = useState<WorkoutSession[]>([])
  const [plans, setPlans] = useState<WorkoutPlan[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const loadDashboard = async () => {
      try {
        const [sessionsResponse, plansResponse] = await Promise.all([
          api.get<WorkoutSession[]>('/workout-sessions'),
          api.get<WorkoutPlan[]>('/workout-plans'),
        ])

        setSessions(sessionsResponse.data)
        setPlans(plansResponse.data)
      } catch {
        setError('Failed to load dashboard data. Please try again.')
      } finally {
        setIsLoading(false)
      }
    }

    void loadDashboard()
  }, [])

  const completedSessions = sessions.filter(
    (session) => session.finishedAt !== null
  ).length

  const recentSessions = [...sessions]
    .sort(
      (a, b) =>
        new Date(b.startedAt).getTime() -
        new Date(a.startedAt).getTime()
    )
    .slice(0, 5)

  const getPlanName = (planId: string | null) => {
    if (!planId) return 'Free workout'

    return plans.find((plan) => plan.id === planId)?.name ?? 'Workout'
  }

  const formatDate = (date: string) => {
    return new Date(date).toLocaleString(undefined, {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    })
  }

  if (isLoading) {
    return <div className="dashboard-loading">Loading dashboard...</div>
  }

  if (error) {
    return <div className="dashboard-error">{error}</div>
  }

  return (
    <div className="dashboard-page">
      <section className="dashboard-welcome">
        <div>
          <p className="dashboard-eyebrow">OVERVIEW</p>
          <h1>Dashboard</h1>
          <p>Track your progress and stay consistent.</p>
        </div>

        <Link to="/workouts" className="dashboard-primary-button">
          View workouts
        </Link>
      </section>

      <section className="stats-grid">
        <article className="stat-card">
          <div className="stat-card-icon">▣</div>
          <p>Total workouts</p>
          <strong>{sessions.length}</strong>
          <span>All recorded sessions</span>
        </article>

        <article className="stat-card">
          <div className="stat-card-icon">◈</div>
          <p>Completed workouts</p>
          <strong>{completedSessions}</strong>
          <span>Finished sessions</span>
        </article>

        <article className="stat-card">
          <div className="stat-card-icon">✚</div>
          <p>Workout plans</p>
          <strong>{plans.length}</strong>
          <span>Your training plans</span>
        </article>
      </section>

      <section className="dashboard-section">
        <div className="section-heading">
          <div>
            <h2>Recent workouts</h2>
            <p>Your latest training activity</p>
          </div>

          <Link to="/workouts">View all</Link>
        </div>

        {recentSessions.length === 0 ? (
          <div className="dashboard-empty">
            <h3>No workouts yet</h3>
            <p>Your training history will appear here.</p>
            <Link to="/workouts" className="dashboard-primary-button">
              Explore workouts
            </Link>
          </div>
        ) : (
          <div className="workout-list">
            {recentSessions.map((session) => (
              <article className="workout-item" key={session.id}>
                <div className="workout-item-icon">▣</div>

                <div className="workout-item-info">
                  <strong>{getPlanName(session.workoutPlanId)}</strong>
                  <span>{formatDate(session.startedAt)}</span>
                  {session.notes && <p>{session.notes}</p>}
                </div>

                <span
                  className={`workout-status ${
                    session.finishedAt ? 'completed' : 'in-progress'
                  }`}
                >
                  {session.finishedAt ? 'Completed' : 'In progress'}
                </span>
              </article>
            ))}
          </div>
        )}
      </section>

      <section className="dashboard-section">
        <div className="section-heading">
          <div>
            <h2>Your workout plans</h2>
            <p>Plans available for your training</p>
          </div>

          <Link to="/workouts">View all</Link>
        </div>

        {plans.length === 0 ? (
          <div className="dashboard-empty">
            <h3>No workout plans</h3>
            <p>Create your first training plan to get started.</p>
            <Link to="/workouts" className="dashboard-primary-button">
              Go to workouts
            </Link>
          </div>
        ) : (
          <div className="plans-grid">
            {plans.slice(0, 3).map((plan) => (
              <article className="plan-card" key={plan.id}>
                <div className="plan-card-icon">✚</div>
                <h3>{plan.name}</h3>
                <p>{plan.description || 'No description provided.'}</p>
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
