
import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import api from '../services/api'
import type { Exercise } from '../types/exercise'
import type { WorkoutPlan } from '../types/workout'
import type { WorkoutPlanExercise } from '../types/workoutPlanExercise'
import type {
  ExerciseSet,
  ExerciseSetCreateRequest,
  ExerciseSetUpdateRequest,
} from '../types/exerciseSet'

interface WorkoutSession {
  id: string
  workoutPlanId: string | null
  startedAt: string
  finishedAt: string | null
  notes: string | null
}

const REST_OPTIONS = [
  { label: '30 seconds', value: 30 },
  { label: '1 minute', value: 60 },
  { label: '90 seconds', value: 90 },
  { label: '2 minutes', value: 120 },
  { label: '3 minutes', value: 180 },
]

export default function WorkoutSessionPage() {
  const { sessionId } = useParams<{ sessionId: string }>()
  const navigate = useNavigate()

  const [session, setSession] = useState<WorkoutSession | null>(null)
  const [plan, setPlan] = useState<WorkoutPlan | null>(null)
  const [exercises, setExercises] = useState<Exercise[]>([])
  const [planExercises, setPlanExercises] = useState<WorkoutPlanExercise[]>([])
  const [recordedSets, setRecordedSets] = useState<ExerciseSet[]>([])

  const [editingId, setEditingId] = useState<string | null>(null)
  const [editSetNumber, setEditSetNumber] = useState(1)
  const [editReps, setEditReps] = useState(10)
  const [editWeight, setEditWeight] = useState(0)

  const [newReps, setNewReps] = useState<Record<string, number>>({})
  const [newWeights, setNewWeights] = useState<Record<string, number>>({})

  const [restDuration, setRestDuration] = useState(90)
  const [timerRemaining, setTimerRemaining] = useState(90)
  const [isTimerRunning, setIsTimerRunning] = useState(false)

  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [isFinishing, setIsFinishing] = useState(false)

  const loadData = async () => {
    if (!sessionId) return

    try {
      const sessionResponse = await api.get<WorkoutSession>(
        `/workout-sessions/${sessionId}`
      )

      const currentSession = sessionResponse.data
      setSession(currentSession)

      const [setsResponse, exercisesResponse] = await Promise.all([
        api.get<ExerciseSet[]>(`/workout-sessions/${sessionId}/sets`),
        api.get<Exercise[]>('/exercises'),
      ])

      setRecordedSets(setsResponse.data)
      setExercises(exercisesResponse.data)

      if (currentSession.workoutPlanId) {
        const [planResponse, planExercisesResponse] = await Promise.all([
          api.get<WorkoutPlan>(
            `/workout-plans/${currentSession.workoutPlanId}`
          ),
          api.get<WorkoutPlanExercise[]>(
            `/workout-plans/${currentSession.workoutPlanId}/exercises`
          ),
        ])

        setPlan(planResponse.data)
        setPlanExercises(planExercisesResponse.data)
      }
    } catch {
      setError('Failed to load workout session.')
    } finally {
      setIsLoading(false)
    }
  }

  useEffect(() => {
    void loadData()
  }, [sessionId])

  useEffect(() => {
    if (!isTimerRunning) return

    const interval = window.setInterval(() => {
      setTimerRemaining((current) => Math.max(current - 1, 0))
    }, 1000)

    return () => window.clearInterval(interval)
  }, [isTimerRunning])

  useEffect(() => {
    if (isTimerRunning && timerRemaining === 0) {
      setIsTimerRunning(false)
    }
  }, [isTimerRunning, timerRemaining])

  const formatTime = (seconds: number) => {
    const minutes = Math.floor(seconds / 60)
    const remainingSeconds = seconds % 60

    return `${String(minutes).padStart(2, '0')}:${String(remainingSeconds).padStart(2, '0')}`
  }

  const startTimer = () => {
    if (timerRemaining === 0) {
      setTimerRemaining(restDuration)
    }

    setIsTimerRunning(true)
  }

  const pauseTimer = () => {
    setIsTimerRunning(false)
  }

  const resetTimer = () => {
    setIsTimerRunning(false)
    setTimerRemaining(restDuration)
  }

  const handleRestDurationChange = (value: number) => {
    setRestDuration(value)
    setTimerRemaining(value)
    setIsTimerRunning(false)
  }

  const getExercise = (exerciseId: string) =>
    exercises.find((exercise) => exercise.id === exerciseId)

  const getSetsForExercise = (exerciseId: string) =>
    recordedSets.filter((item) => item.exerciseId === exerciseId)

  const handleAddSet = async (
    event: FormEvent<HTMLFormElement>,
    exerciseId: string
  ) => {
    event.preventDefault()

    if (!sessionId) return

    const existingSets = getSetsForExercise(exerciseId)
    const request: ExerciseSetCreateRequest = {
      exerciseId,
      setNumber: existingSets.length + 1,
      reps: newReps[exerciseId] ?? 10,
      weight: newWeights[exerciseId] ?? 0,
    }

    try {
      setError('')
      setSuccess('')

      const response = await api.post<ExerciseSet>(
        `/workout-sessions/${sessionId}/sets`,
        request
      )

      setRecordedSets((current) =>
        [...current, response.data].sort((a, b) => {
          if (a.exerciseId === b.exerciseId) {
            return a.setNumber - b.setNumber
          }
          return a.exerciseId.localeCompare(b.exerciseId)
        })
      )

      setTimerRemaining(restDuration)
      setIsTimerRunning(true)
      setSuccess('Set recorded. Rest timer started.')
    } catch {
      setError('Failed to record set. Check the entered values.')
    }
  }

  const startEditing = (item: ExerciseSet) => {
    setEditingId(item.id)
    setEditSetNumber(item.setNumber)
    setEditReps(item.reps)
    setEditWeight(item.weight)
    setError('')
    setSuccess('')
  }

  const handleUpdate = async (
    event: FormEvent<HTMLFormElement>,
    item: ExerciseSet
  ) => {
    event.preventDefault()

    if (!sessionId) return

    const request: ExerciseSetUpdateRequest = {
      setNumber: editSetNumber,
      reps: editReps,
      weight: editWeight,
    }

    try {
      const response = await api.put<ExerciseSet>(
        `/workout-sessions/${sessionId}/sets/${item.id}`,
        request
      )

      setRecordedSets((current) =>
        current.map((set) =>
          set.id === item.id ? response.data : set
        )
      )

      setEditingId(null)
      setSuccess('Set updated.')
      setError('')
    } catch {
      setError('Failed to update set.')
    }
  }

  const handleDeleteSet = async (setId: string) => {
    if (!sessionId) return

    if (!window.confirm('Delete this set?')) return

    try {
      await api.delete(
        `/workout-sessions/${sessionId}/sets/${setId}`
      )

      setRecordedSets((current) =>
        current.filter((item) => item.id !== setId)
      )

      setSuccess('Set deleted.')
      setError('')
    } catch {
      setError('Failed to delete set.')
    }
  }

  const handleFinish = async () => {
    if (!sessionId) return

    if (!window.confirm('Finish this workout?')) return

    try {
      setIsFinishing(true)

      const response = await api.post<WorkoutSession>(
        `/workout-sessions/${sessionId}/finish`
      )

      setSession(response.data)
      setIsTimerRunning(false)
      setSuccess('Workout completed!')
      setError('')
    } catch {
      setError('Failed to finish workout.')
    } finally {
      setIsFinishing(false)
    }
  }

  if (isLoading) {
    return <div className="dashboard-loading">Loading workout...</div>
  }

  if (!session) {
    return (
      <p className="workout-message error">
        {error || 'Session not found.'}
      </p>
    )
  }

  const isFinished = session.finishedAt !== null

  return (
    <div className="exercises-page">
      <section className="workouts-header">
        <button
          className="plan-action cancel"
          onClick={() => navigate('/workouts')}
          type="button"
        >
          ← Back to plans
        </button>

        <p className="dashboard-eyebrow">WORKOUT SESSION</p>
        <h1>{plan?.name ?? 'Workout'}</h1>
        <p>
          Started: {new Date(session.startedAt).toLocaleString()}
        </p>

        {isFinished && (
          <span className="workout-status completed">
            Completed
          </span>
        )}
      </section>

      {error && <p className="workout-message error">{error}</p>}
      {success && <p className="workout-message success">{success}</p>}

      {!isFinished && (
        <section className="rest-timer-card">
          <div className="rest-timer-heading">
            <div>
              <p className="dashboard-eyebrow">RECOVERY</p>
              <h2>Rest timer</h2>
            </div>

            <span className="rest-timer-status">
              {isTimerRunning
                ? 'Running'
                : timerRemaining === 0
                  ? 'Completed'
                  : 'Paused'}
            </span>
          </div>

          <div className="rest-timer-display">
            {formatTime(timerRemaining)}
          </div>

          <div className="rest-timer-controls">
            <select
              className="exercise-select"
              value={restDuration}
              onChange={(event) =>
                handleRestDurationChange(Number(event.target.value))
              }
              disabled={isTimerRunning}
              aria-label="Rest duration"
            >
              {REST_OPTIONS.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>

            {isTimerRunning ? (
              <button
                className="plan-action cancel"
                type="button"
                onClick={pauseTimer}
              >
                Pause
              </button>
            ) : (
              <button
                className="dashboard-primary-button"
                type="button"
                onClick={startTimer}
              >
                {timerRemaining === 0 ? 'Start again' : 'Start'}
              </button>
            )}

            <button
              className="plan-action cancel"
              type="button"
              onClick={resetTimer}
            >
              Reset
            </button>
          </div>
        </section>
      )}

      {planExercises.map((planExercise) => {
        const exercise = getExercise(planExercise.exerciseId)
        if (!exercise) return null

        const exerciseSets = getSetsForExercise(exercise.id)

        return (
          <section className="workout-form-card" key={planExercise.id}>
            <div className="section-heading">
              <div>
                <h2>{exercise.name}</h2>
                <p>
                  Target: {planExercise.sets} × {planExercise.reps}
                </p>
              </div>
            </div>

            {exerciseSets.map((item) => (
              <div className="session-set-row" key={item.id}>
                {editingId === item.id ? (
                  <form
                    className="session-set-form"
                    onSubmit={(event) => handleUpdate(event, item)}
                  >
                    <label>Set</label>
                    <input
                      type="number"
                      min="1"
                      value={editSetNumber}
                      onChange={(event) =>
                        setEditSetNumber(Number(event.target.value))
                      }
                      required
                    />

                    <label>Reps</label>
                    <input
                      type="number"
                      min="1"
                      value={editReps}
                      onChange={(event) =>
                        setEditReps(Number(event.target.value))
                      }
                      required
                    />

                    <label>Weight (kg)</label>
                    <input
                      type="number"
                      min="0"
                      step="0.5"
                      value={editWeight}
                      onChange={(event) =>
                        setEditWeight(Number(event.target.value))
                      }
                      required
                    />

                    <button className="plan-action save" type="submit">
                      Save
                    </button>
                    <button
                      className="plan-action cancel"
                      type="button"
                      onClick={() => setEditingId(null)}
                    >
                      Cancel
                    </button>
                  </form>
                ) : (
                  <>
                    <span>Set {item.setNumber}</span>
                    <strong>{item.weight} kg</strong>
                    <span>{item.reps} reps</span>

                    {!isFinished && (
                      <div className="plan-actions">
                        <button
                          className="plan-action edit"
                          type="button"
                          onClick={() => startEditing(item)}
                        >
                          Edit
                        </button>
                        <button
                          className="plan-action delete"
                          type="button"
                          onClick={() => handleDeleteSet(item.id)}
                        >
                          Delete
                        </button>
                      </div>
                    )}
                  </>
                )}
              </div>
            ))}

            {!isFinished && (
              <form
                className="session-set-form"
                onSubmit={(event) => handleAddSet(event, exercise.id)}
              >
                <label>Reps</label>
                <input
                  type="number"
                  min="1"
                  value={newReps[exercise.id] ?? planExercise.reps}
                  onChange={(event) =>
                    setNewReps((current) => ({
                      ...current,
                      [exercise.id]: Number(event.target.value),
                    }))
                  }
                  required
                />

                <label>Weight (kg)</label>
                <input
                  type="number"
                  min="0"
                  step="0.5"
                  value={newWeights[exercise.id] ?? 0}
                  onChange={(event) =>
                    setNewWeights((current) => ({
                      ...current,
                      [exercise.id]: Number(event.target.value),
                    }))
                  }
                  required
                />

                <button className="dashboard-primary-button" type="submit">
                  + Record set
                </button>
              </form>
            )}
          </section>
        )
      })}

      {!isFinished && (
        <button
          className="dashboard-primary-button"
          type="button"
          onClick={handleFinish}
          disabled={isFinishing}
        >
          {isFinishing ? 'Finishing...' : 'Finish workout'}
        </button>
      )}
    </div>
  )
}
