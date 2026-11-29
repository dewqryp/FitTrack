
import { useEffect, useState } from 'react'
import api from '../services/api'
import type { Exercise } from '../types/exercise'

export default function ExercisesPage() {
  const [exercises, setExercises] = useState<Exercise[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const loadExercises = async () => {
      try {
        const response = await api.get<Exercise[]>('/exercises')
        setExercises(response.data)
      } catch {
        setError('Failed to load exercises. Please try again.')
      } finally {
        setIsLoading(false)
      }
    }

    void loadExercises()
  }, [])

  return (
    <div className="exercises-page">
      <section className="workouts-header">
        <div>
          <p className="dashboard-eyebrow">TRAINING</p>
          <h1>Exercises</h1>
          <p>Browse exercises and explore available training movements.</p>
        </div>
      </section>

      <section className="dashboard-section">
        <div className="section-heading">
          <div>
            <h2>Exercise library</h2>
            <p>{exercises.length} exercises available</p>
          </div>
        </div>

        {isLoading ? (
          <div className="dashboard-loading">Loading exercises...</div>
        ) : error ? (
          <div className="dashboard-error">{error}</div>
        ) : exercises.length === 0 ? (
          <div className="dashboard-empty">
            <h3>No exercises available</h3>
            <p>The exercise library is currently empty.</p>
          </div>
        ) : (
          <div className="exercises-grid">
            {exercises.map((exercise) => (
              <article className="exercise-card" key={exercise.id}>
                <div className="exercise-card-top">
                  <span className="exercise-muscle">
                    {exercise.muscleGroup}
                  </span>
                  <span className="exercise-icon">✚</span>
                </div>

                <h3>{exercise.name}</h3>
                <p>{exercise.description}</p>

                <div className="exercise-equipment">
                  <span>Equipment</span>
                  <strong>{exercise.equipment || 'No equipment specified'}</strong>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
