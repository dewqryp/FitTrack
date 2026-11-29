import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import api from '../services/api'
import type { WorkoutPlan } from '../types/workout'
import type { Exercise } from '../types/exercise'
import type {
  WorkoutPlanExercise,
  WorkoutPlanExerciseCreateRequest,
  WorkoutPlanExerciseUpdateRequest,
} from '../types/workoutPlanExercise'

export default function WorkoutPlanExercisesPage() {
  const { planId } = useParams<{ planId: string }>()
  const navigate = useNavigate()

  const [plan, setPlan] = useState<WorkoutPlan | null>(null)
  const [exercises, setExercises] = useState<Exercise[]>([])
  const [planExercises, setPlanExercises] = useState<WorkoutPlanExercise[]>([])

  const [selectedExerciseId, setSelectedExerciseId] = useState('')
  const [sets, setSets] = useState(3)
  const [reps, setReps] = useState(10)
  const [restSeconds, setRestSeconds] = useState(90)

  const [editingId, setEditingId] = useState<string | null>(null)
  const [editSets, setEditSets] = useState(3)
  const [editReps, setEditReps] = useState(10)
  const [editRestSeconds, setEditRestSeconds] = useState(90)
  const [editOrderIndex, setEditOrderIndex] = useState(0)

  const [isLoading, setIsLoading] = useState(true)
  const [isAdding, setIsAdding] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const loadData = async () => {
    if (!planId) return

    try {
      setError('')

      const [planResponse, exercisesResponse, planExercisesResponse] =
        await Promise.all([
          api.get<WorkoutPlan>(`/workout-plans/${planId}`),
          api.get<Exercise[]>('/exercises'),
          api.get<WorkoutPlanExercise[]>(
            `/workout-plans/${planId}/exercises`
          ),
        ])

      setPlan(planResponse.data)
      setExercises(exercisesResponse.data)
      setPlanExercises(planExercisesResponse.data)
    } catch {
      setError('Failed to load workout plan data.')
    } finally {
      setIsLoading(false)
    }
  }

  useEffect(() => {
    void loadData()
  }, [planId])

  const getExercise = (exerciseId: string) =>
    exercises.find((exercise) => exercise.id === exerciseId)

  const handleAdd = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()

    if (!planId || !selectedExerciseId) {
      setError('Please select an exercise.')
      return
    }

    setError('')
    setSuccess('')

    const request: WorkoutPlanExerciseCreateRequest = {
      exerciseId: selectedExerciseId,
      sets,
      reps,
      restSeconds,
      orderIndex:
        planExercises.length === 0
          ? 0
          : Math.max(...planExercises.map((item) => item.orderIndex)) + 1,
    }

    try {
      setIsAdding(true)

      const response = await api.post<WorkoutPlanExercise>(
        `/workout-plans/${planId}/exercises`,
        request
      )

      setPlanExercises((current) =>
        [...current, response.data].sort(
          (a, b) => a.orderIndex - b.orderIndex
        )
      )

      setSelectedExerciseId('')
      setSets(3)
      setReps(10)
      setRestSeconds(90)
      setSuccess('Exercise added to workout plan.')
    } catch {
      setError('Failed to add exercise.')
    } finally {
      setIsAdding(false)
    }
  }

  const startEditing = (item: WorkoutPlanExercise) => {
    setEditingId(item.id)
    setEditSets(item.sets)
    setEditReps(item.reps)
    setEditRestSeconds(item.restSeconds)
    setEditOrderIndex(item.orderIndex)
    setError('')
    setSuccess('')
  }

  const handleUpdate = async (
    event: FormEvent<HTMLFormElement>,
    itemId: string
  ) => {
    event.preventDefault()

    if (!planId) return

    const request: WorkoutPlanExerciseUpdateRequest = {
      sets: editSets,
      reps: editReps,
      restSeconds: editRestSeconds,
      orderIndex: editOrderIndex,
    }

    try {
      setError('')
      setSuccess('')

      const response = await api.put<WorkoutPlanExercise>(
        `/workout-plans/${planId}/exercises/${itemId}`,
        request
      )

      setPlanExercises((current) =>
        current
          .map((item) => (item.id === itemId ? response.data : item))
          .sort((a, b) => a.orderIndex - b.orderIndex)
      )

      setEditingId(null)
      setSuccess('Exercise updated successfully.')
    } catch {
      setError('Failed to update exercise.')
    }
  }

  const handleDelete = async (itemId: string) => {
    if (!planId) return

    if (!window.confirm('Remove this exercise from the workout plan?')) {
      return
    }

    try {
      setError('')
      setSuccess('')

      await api.delete(`/workout-plans/${planId}/exercises/${itemId}`)

      setPlanExercises((current) =>
        current.filter((item) => item.id !== itemId)
      )

      setSuccess('Exercise removed from workout plan.')
    } catch {
      setError('Failed to remove exercise.')
    }
  }

  if (isLoading) {
    return <div className="dashboard-loading">Loading workout plan...</div>
  }

  if (!plan) {
    return (
      <div className="exercises-page">
        <p className="workout-message error">
          {error || 'Workout plan not found.'}
        </p>
        <Link to="/workouts">Back to workout plans</Link>
      </div>
    )
  }

  const availableExercises = exercises.filter(
    (exercise) =>
      !planExercises.some((item) => item.exerciseId === exercise.id)
  )

  return (
    <div className="exercises-page">
      <section className="workouts-header">
        <button
          className="plan-action cancel"
          type="button"
          onClick={() => navigate('/workouts')}
        >
          ← Back to plans
        </button>

        <p className="dashboard-eyebrow">WORKOUT PLAN</p>
        <h1>{plan.name}</h1>
        <p>{plan.description}</p>
      </section>

      <button
        className="dashboard-primary-button"
        type="button"
        disabled={planExercises.length === 0}
        onClick={async () => {
          try {
            const response = await api.post('/workout-sessions', {
              workoutPlanId: plan.id,
              notes: '',
            })

            navigate(`/workout-sessions/${response.data.id}`)
          } catch {
            setError('Could not start workout. You may already have an active session.')
          }
        }}
  >
  Start workout
</button>

      <section className="workout-form-card">
        <div className="section-heading">
          <div>
            <h2>Add an exercise</h2>
            <p>Choose an exercise and configure its training parameters.</p>
          </div>
        </div>

        {availableExercises.length === 0 ? (
          <p>
            All available exercises have already been added to this plan.
          </p>
        ) : (
          <form className="workout-form" onSubmit={handleAdd}>
            <label htmlFor="exercise-select">Exercise</label>
            <select
              className="exercise-select"
              id="exercise-select"
              value={selectedExerciseId}
              onChange={(event) => setSelectedExerciseId(event.target.value)}
              required>
              <option value="">Select an exercise</option>
              {availableExercises.map((exercise) => (
                <option key={exercise.id} value={exercise.id}>
                  {exercise.name}
                </option>
              ))}
            </select>

            <label htmlFor="exercise-sets">Sets</label>
            <input
              id="exercise-sets"
              type="number"
              min="1"
              value={sets}
              onChange={(event) => setSets(Number(event.target.value))}
              required
            />

            <label htmlFor="exercise-reps">Reps</label>
            <input
              id="exercise-reps"
              type="number"
              min="1"
              value={reps}
              onChange={(event) => setReps(Number(event.target.value))}
              required
            />

            <label htmlFor="exercise-rest">Rest (seconds)</label>
            <input
              id="exercise-rest"
              type="number"
              min="0"
              value={restSeconds}
              onChange={(event) => setRestSeconds(Number(event.target.value))}
              required
            />

            <button
              className="dashboard-primary-button"
              type="submit"
              disabled={isAdding || !selectedExerciseId}
            >
              {isAdding ? 'Adding...' : 'Add exercise'}
            </button>
          </form>
        )}
      </section>

      {error && <p className="workout-message error">{error}</p>}
      {success && <p className="workout-message success">{success}</p>}

      <section className="dashboard-section">
        <div className="section-heading">
          <div>
            <h2>Exercises in this plan</h2>
            <p>{planExercises.length} exercises</p>
          </div>
        </div>

        {planExercises.length === 0 ? (
          <div className="dashboard-empty">
            <h3>No exercises yet</h3>
            <p>Add your first exercise using the form above.</p>
          </div>
        ) : (
          <div className="exercises-grid">
            {planExercises.map((item) => {
              const exercise = getExercise(item.exerciseId)

              return (
                <article className="exercise-card" key={item.id}>
                  {editingId === item.id ? (
                    <form
                      className="workout-form"
                      onSubmit={(event) => handleUpdate(event, item.id)}
                    >
                      <h3>{exercise?.name ?? 'Exercise'}</h3>

                      <label>Sets</label>
                      <input
                        type="number"
                        min="1"
                        value={editSets}
                        onChange={(event) =>
                          setEditSets(Number(event.target.value))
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

                      <label>Rest (seconds)</label>
                      <input
                        type="number"
                        min="0"
                        value={editRestSeconds}
                        onChange={(event) =>
                          setEditRestSeconds(Number(event.target.value))
                        }
                        required
                      />

                      <label>Order</label>
                      <input
                        type="number"
                        min="0"
                        value={editOrderIndex}
                        onChange={(event) =>
                          setEditOrderIndex(Number(event.target.value))
                        }
                        required
                      />

                      <div className="plan-actions">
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
                      </div>
                    </form>
                  ) : (
                    <>
                      <div className="exercise-card-top">
                        <span className="exercise-muscle">
                          {exercise?.muscleGroup ?? 'Exercise'}
                        </span>
                        <span className="exercise-icon">✚</span>
                      </div>

                      <h3>{exercise?.name ?? 'Unknown exercise'}</h3>
                      <p>{exercise?.description ?? ''}</p>

                      <div className="exercise-equipment">
                        <strong>
                          {item.sets} sets × {item.reps} reps
                        </strong>
                        <span>Rest: {item.restSeconds} seconds</span>
                        <span>Order: {item.orderIndex + 1}</span>
                      </div>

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
                          onClick={() => handleDelete(item.id)}
                        >
                          Remove
                        </button>
                      </div>
                    </>
                  )}
                </article>
              )
            })}
          </div>
        )}
      </section>
    </div>
  )
}