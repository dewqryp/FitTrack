import { useNavigate } from 'react-router-dom'
import { useEffect, useState, type FormEvent } from 'react'
import api from '../services/api'
import type { WorkoutPlan, WorkoutPlanRequest } from '../types/workout'

export default function WorkoutsPage() {
  const [plans, setPlans] = useState<WorkoutPlan[]>([])
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [isLoading, setIsLoading] = useState(true)
  const [isCreating, setIsCreating] = useState(false)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [editName, setEditName] = useState('')
  const [editDescription, setEditDescription] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const navigate = useNavigate()

  const loadPlans = async () => {
    try {
      setError('')
      const response = await api.get<WorkoutPlan[]>('/workout-plans')
      setPlans(response.data)
    } catch {
      setError('Failed to load workout plans.')
    } finally {
      setIsLoading(false)
    }
  }

  useEffect(() => {
    void loadPlans()
  }, [])

  const handleCreate = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setError('')
    setSuccess('')

    const request: WorkoutPlanRequest = {
      name: name.trim(),
      description: description.trim(),
    }

    if (!request.name || !request.description) {
      setError('Please fill in both fields.')
      return
    }

    try {
      setIsCreating(true)
      const response = await api.post<WorkoutPlan>('/workout-plans', request)
      setPlans((current) => [response.data, ...current])
      setName('')
      setDescription('')
      setSuccess('Workout plan created successfully.')
    } catch {
      setError('Failed to create workout plan.')
    } finally {
      setIsCreating(false)
    }
  }

  const startEditing = (plan: WorkoutPlan) => {
    setEditingId(plan.id)
    setEditName(plan.name)
    setEditDescription(plan.description)
    setError('')
    setSuccess('')
  }

  const cancelEditing = () => {
    setEditingId(null)
    setEditName('')
    setEditDescription('')
  }

  const handleUpdate = async (
    event: FormEvent<HTMLFormElement>,
    planId: string
  ) => {
    event.preventDefault()
    setError('')
    setSuccess('')

    const request: WorkoutPlanRequest = {
      name: editName.trim(),
      description: editDescription.trim(),
    }

    if (!request.name || !request.description) {
      setError('Please fill in both fields.')
      return
    }

    try {
      const response = await api.put<WorkoutPlan>(
        `/workout-plans/${planId}`,
        request
      )

      setPlans((current) =>
        current.map((plan) =>
          plan.id === planId ? response.data : plan
        )
      )

      setEditingId(null)
      setSuccess('Workout plan updated successfully.')
    } catch {
      setError('Failed to update workout plan.')
    }
  }

  const handleDelete = async (planId: string) => {
    const confirmed = window.confirm(
      'Are you sure you want to delete this workout plan?'
    )

    if (!confirmed) return

    setError('')
    setSuccess('')

    try {
      await api.delete(`/workout-plans/${planId}`)
      setPlans((current) => current.filter((plan) => plan.id !== planId))
      setSuccess('Workout plan deleted successfully.')
    } catch {
      setError('Failed to delete workout plan.')
    }
  }

  return (
    <div className="workouts-page">
      <section className="workouts-header">
        <div>
          <p className="dashboard-eyebrow">TRAINING</p>
          <h1>Workout plans</h1>
          <p>Manage your training plans and organize your workouts.</p>
        </div>
      </section>

      <section className="workout-form-card">
        <div className="section-heading">
          <div>
            <h2>Create a workout plan</h2>
            <p>Add a name and description for your new plan.</p>
          </div>
        </div>

        <form className="workout-form" onSubmit={handleCreate}>
          <label htmlFor="plan-name">Plan name</label>
          <input
            id="plan-name"
            type="text"
            placeholder="e.g. Push Pull Legs"
            value={name}
            onChange={(event) => setName(event.target.value)}
            required
          />

          <label htmlFor="plan-description">Description</label>
          <textarea
            id="plan-description"
            placeholder="Describe your training plan..."
            value={description}
            onChange={(event) => setDescription(event.target.value)}
            rows={4}
            required
          />

          <button
            className="dashboard-primary-button"
            type="submit"
            disabled={isCreating}
          >
            {isCreating ? 'Creating...' : 'Create plan'}
          </button>
        </form>
      </section>

      {error && <p className="workout-message error">{error}</p>}
      {success && <p className="workout-message success">{success}</p>}

      <section className="dashboard-section">
        <div className="section-heading">
          <div>
            <h2>Your plans</h2>
            <p>{plans.length} training plans</p>
          </div>
        </div>

        {isLoading ? (
          <div className="dashboard-loading">Loading workout plans...</div>
        ) : plans.length === 0 ? (
          <div className="dashboard-empty">
            <h3>No workout plans yet</h3>
            <p>Create your first plan using the form above.</p>
          </div>
        ) : (
          <div className="plans-grid">
            {plans.map((plan) => (
              <article className="plan-card" key={plan.id}>
                {editingId === plan.id ? (
                  <form
                    className="workout-form edit-workout-form"
                    onSubmit={(event) => handleUpdate(event, plan.id)}
                  >
                    <h3>Edit plan</h3>

                    <label htmlFor={`edit-name-${plan.id}`}>Plan name</label>
                    <input
                      id={`edit-name-${plan.id}`}
                      value={editName}
                      onChange={(event) => setEditName(event.target.value)}
                      required
                    />

                    <label htmlFor={`edit-description-${plan.id}`}>
                      Description
                    </label>
                    <textarea
                      id={`edit-description-${plan.id}`}
                      value={editDescription}
                      onChange={(event) => setEditDescription(event.target.value)}
                      rows={4}
                      required
                    />

                    <div className="plan-actions">
                      <button className="plan-action save" type="submit">
                        Save
                      </button>
                      <button
                        className="plan-action cancel"
                        type="button"
                        onClick={cancelEditing}
                      >
                        Cancel
                      </button>
                    </div>
                  </form>
                ) : (
                  <>
                    <div className="plan-card-icon">✚</div>
                    <h3>{plan.name}</h3>
                    <p>{plan.description}</p>
                    <span className="plan-created">
                      Created {new Date(plan.createdAt).toLocaleDateString()}
                    </span>

                    <div className="plan-actions">
                      <button
                        className="plan-action edit"
                        type="button"
                        onClick={() => startEditing(plan)}
                      >
                        Edit
                      </button>
                      <button
                        className="plan-action edit"
                        type="button"
                        onClick={() => navigate(`/workouts/${plan.id}`)}
                      >
                        Manage exercises
                      </button>
                      <button
                        className="plan-action delete"
                        type="button"
                        onClick={() => handleDelete(plan.id)}
                      >
                        Delete
                      </button>
                    </div>
                  </>
                )}
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
