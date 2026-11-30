
import { useEffect, useMemo, useState } from 'react'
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

interface Exercise {
  id: string
  name: string
  muscleGroup: string
}

interface SessionVolume {
  sessionId: string
  totalVolume: number
}

interface WeightProgression {
  sessionId: string
  startedAt: string
  maxWeight: number
}

function formatDate(value: string) {
  return new Date(value).toLocaleDateString('ru-RU', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  })
}

function StatisticsPage() {
  const [sessions, setSessions] = useState<WorkoutSession[]>([])
  const [plans, setPlans] = useState<WorkoutPlan[]>([])
  const [volumes, setVolumes] = useState<Record<string, number>>({})
  const [exercises, setExercises] = useState<Exercise[]>([])
  const [selectedExerciseId, setSelectedExerciseId] = useState('')
  const [progression, setProgression] = useState<WeightProgression[]>([])
  const [progressLoading, setProgressLoading] = useState(false)
  const [progressError, setProgressError] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const loadStatistics = async () => {
      try {
        const [sessionsResponse, plansResponse, exercisesResponse] =
          await Promise.all([
            api.get<WorkoutSession[]>('/workout-sessions'),
            api.get<WorkoutPlan[]>('/workout-plans'),
            api.get<Exercise[]>('/exercises'),
          ])

        const loadedSessions = sessionsResponse.data
        setSessions(loadedSessions)
        setPlans(plansResponse.data)
        setExercises(exercisesResponse.data)

        if (exercisesResponse.data.length > 0) {
          setSelectedExerciseId(exercisesResponse.data[0].id)
        }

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

  useEffect(() => {
    if (!selectedExerciseId) {
      setProgression([])
      return
    }

    let cancelled = false

    const loadProgression = async () => {
      setProgressLoading(true)
      setProgressError('')

      try {
        const response = await api.get<WeightProgression[]>(
          `/statistics/exercises/${selectedExerciseId}/weight-progression`,
        )

        if (!cancelled) {
          setProgression(
            [...response.data].sort(
              (a, b) =>
                new Date(a.startedAt).getTime() -
                new Date(b.startedAt).getTime(),
            ),
          )
        }
      } catch {
        if (!cancelled) {
          setProgressError('Failed to load exercise progress.')
          setProgression([])
        }
      } finally {
        if (!cancelled) {
          setProgressLoading(false)
        }
      }
    }

    loadProgression()

    return () => {
      cancelled = true
    }
  }, [selectedExerciseId])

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

  const chart = useMemo(() => {
    if (progression.length === 0) return null

    const width = 700
    const height = 260
    const padding = { top: 25, right: 25, bottom: 45, left: 55 }

    const values = progression.map((item) => item.maxWeight)
    const minValue = Math.min(...values)
    const maxValue = Math.max(...values)
    const range = maxValue - minValue || Math.max(maxValue * 0.2, 1)

    const points = progression.map((item, index) => {
      const x =
        progression.length === 1
          ? width / 2
          : padding.left +
            (index / (progression.length - 1)) *
              (width - padding.left - padding.right)

      const y =
        padding.top +
        (1 - (item.maxWeight - (minValue - range * 0.1)) / (range * 1.2)) *
          (height - padding.top - padding.bottom)

      return { x, y, ...item }
    })

    return {
      width,
      height,
      points,
      line: points.map((point) => `${point.x},${point.y}`).join(' '),
    }
  }, [progression])

  const latestWeight =
    progression.length > 0
      ? progression[progression.length - 1].maxWeight
      : null

  const bestWeight =
    progression.length > 0
      ? Math.max(...progression.map((item) => item.maxWeight))
      : null

  if (loading) {
    return (
      <div className="statistics-page">
        <p>Loading statistics...</p>
      </div>
    )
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

      <section className="progress-section">
        <div className="progress-heading">
          <div>
            <h2>Exercise progress</h2>
            <p>Track your maximum working weight over time.</p>
          </div>

          <select
            className="exercise-select progress-select"
            value={selectedExerciseId}
            onChange={(event) => setSelectedExerciseId(event.target.value)}
          >
            {exercises.map((exercise) => (
              <option key={exercise.id} value={exercise.id}>
                {exercise.name}
              </option>
            ))}
          </select>
        </div>

        {exercises.length === 0 ? (
          <div className="empty-state">
            <p>No exercises available.</p>
          </div>
        ) : progressLoading ? (
          <p className="progress-message">Loading exercise progress...</p>
        ) : progressError ? (
          <p className="progress-message error">{progressError}</p>
        ) : progression.length === 0 ? (
          <div className="empty-state">
            <p>No progress data yet.</p>
            <span>Record completed workout sets to see your progress.</span>
          </div>
        ) : (
          <>
            <div className="progress-summary">
              <div className="progress-stat">
                <span>Latest weight</span>
                <strong>{latestWeight} kg</strong>
              </div>
              <div className="progress-stat">
                <span>Personal best</span>
                <strong>{bestWeight} kg</strong>
              </div>
            </div>

            <div className="progress-chart">
              <svg
                viewBox={`0 0 ${chart?.width} ${chart?.height}`}
                role="img"
                aria-label="Exercise maximum weight progression chart"
              >
                {[0, 1, 2, 3].map((line) => {
                  const y = 25 + (line / 3) * 190
                  return (
                    <line
                      key={line}
                      x1="55"
                      y1={y}
                      x2="675"
                      y2={y}
                      className="chart-grid-line"
                    />
                  )
                })}

                {chart && (
                  <>
                    <polyline
                      points={chart.line}
                      className="chart-line"
                    />

                    {chart.points.map((point) => (
                      <g key={point.sessionId}>
                        <circle
                          cx={point.x}
                          cy={point.y}
                          r="6"
                          className="chart-point"
                        />
                        <title>
                          {formatDate(point.startedAt)}: {point.maxWeight} kg
                        </title>
                      </g>
                    ))}
                  </>
                )}
              </svg>

              <div className="chart-dates">
                <span>{formatDate(progression[0].startedAt)}</span>
                <span>
                  {formatDate(progression[progression.length - 1].startedAt)}
                </span>
              </div>
            </div>

            <div className="progress-history">
              <h3>Recorded results</h3>
              {[...progression].reverse().map((item) => (
                <div className="progress-history-item" key={item.sessionId}>
                  <span>{formatDate(item.startedAt)}</span>
                  <strong>{item.maxWeight} kg</strong>
                </div>
              ))}
            </div>
          </>
        )}
      </section>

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
