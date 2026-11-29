import { useEffect, useState } from 'react'
import api from '../services/api'

interface WorkoutSession {
  id: string
  workoutPlanId: string | null
  startedAt: string
  finishedAt: string | null
  notes: string | null
}

interface WorkoutPlan {
  id: string
  name: string
}

interface SessionVolume {
  sessionId: string
  totalVolume: number
}

function formatDate(value: string) {
  return new Date(value).toLocaleDateString('ru-RU', {
    day: '2-digit',
    month: 'long',
    year: 'numeric',
  })
}

function StatisticsPage() {
  const [sessions, setSessions] = useState<WorkoutSession[]>([])
  const [plans, setPlans] = useState<WorkoutPlan[]>([])
  const [volumes, setVolumes] = useState<Record<string, number>>({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const loadStatistics = async () => {
      try {
        const [sessionsResponse, plansResponse] = await Promise.all([
          api.get<WorkoutSession[]>('/workout-sessions'),
          api.get<WorkoutPlan[]>('/workout-plans'),
        ])

        const loadedSessions = sessionsResponse.data
        setSessions(loadedSessions)
        setPlans(plansResponse.data)

        const completedSessions = loadedSessions.filter(
          (session) => session.finishedAt !== null,
        )

        const volumeResults = await Promise.all(
          completedSessions.map(async (session) => {
            try {
              const response = await api.get<SessionVolume>(
                `/statistics/workout-sessions/${session.id}/volume`,
              )

              return {
                sessionId: session.id,
                totalVolume: response.data.totalVolume,
              }
            } catch {
              return null
            }
          }),
        )

        const volumeMap: Record<string, number> = {}

        volumeResults.forEach((result) => {
          if (result) {
            volumeMap[result.sessionId] = result.totalVolume
          }
        })

        setVolumes(volumeMap)
      } catch {
        setError('Failed to load statistics. Please try again.')
      } finally {
        setLoading(false)
      }
    }

    loadStatistics()
  }, [])

  const completedSessions = sessions.filter(
    (session) => session.finishedAt !== null,
  )

  const totalVolume = Object.values(volumes).reduce(
    (sum, volume) => sum + volume,
    0,
  )

  const getPlanName = (planId: string | null) => {
    if (!planId) return 'Custom workout'

    return plans.find((plan) => plan.id === planId)?.name ?? 'Unknown plan'
  }

  if (loading) {
    return <div className="statistics-page"><p>Loading statistics...</p></div>
  }

  return (
    <div className="statistics-page">
      <div className="page-header">
        <h1>Statistics</h1>
        <p className="page-description">
          Track your training history and performance.
        </p>
      </div>

      {error && <div className="workout-message error">{error}</div>}

      <div className="statistics-summary">
        <div className="stat-card">
          <span className="stat-label">Total workouts</span>
          <strong>{sessions.length}</strong>
        </div>

        <div className="stat-card">
          <span className="stat-label">Completed workouts</span>
          <strong>{completedSessions.length}</strong>
        </div>

        <div className="stat-card">
          <span className="stat-label">Total volume</span>
          <strong>{totalVolume.toLocaleString('ru-RU')}</strong>
        </div>
      </div>

      <section className="statistics-history">
        <h2>Workout history</h2>

        {sessions.length === 0 ? (
          <div className="empty-state">
            <p>No workouts yet.</p>
            <span>Start your first workout to see statistics here.</span>
          </div>
        ) : (
          <div className="statistics-list">
            {[...sessions]
              .sort(
                (a, b) =>
                  new Date(b.startedAt).getTime() -
                  new Date(a.startedAt).getTime(),
              )
              .map((session) => (
                <article className="statistics-session" key={session.id}>
                  <div className="statistics-session-info">
                    <h3>{getPlanName(session.workoutPlanId)}</h3>
                    <span>{formatDate(session.startedAt)}</span>
                  </div>

                  <div className="statistics-session-result">
                    <strong>
                      {session.finishedAt
                        ? volumes[session.id] !== undefined
                          ? volumes[session.id].toLocaleString('ru-RU')
                          : '—'
                        : 'In progress'}
                    </strong>
                    <span>
                      {session.finishedAt ? 'Volume' : 'Status'}
                    </span>
                  </div>
                </article>
              ))}
          </div>
        )}
      </section>
    </div>
  )
}

export default StatisticsPage