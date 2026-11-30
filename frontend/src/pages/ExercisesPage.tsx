
import { useEffect, useMemo, useState } from 'react'
import api from '../services/api'
import type { Exercise } from '../types/exercise'

export default function ExercisesPage() {
  const [exercises, setExercises] = useState<Exercise[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [selectedMuscle, setSelectedMuscle] = useState('')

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

  const muscleGroups = useMemo(
    () => [...new Set(exercises.map((exercise) => exercise.muscleGroup))]
      .sort((a, b) => a.localeCompare(b)),
    [exercises],
  )

  const filteredExercises = useMemo(() => {
    const normalizedSearch = search.trim().toLowerCase()

    return exercises.filter((exercise) => {
      const matchesSearch =
        exercise.name.toLowerCase().includes(normalizedSearch) ||
        exercise.description.toLowerCase().includes(normalizedSearch) ||
        (exercise.equipment ?? '').toLowerCase().includes(normalizedSearch)

      const matchesMuscle =
        !selectedMuscle || exercise.muscleGroup === selectedMuscle

      return matchesSearch && matchesMuscle
    })
  }, [exercises, search, selectedMuscle])

  const resetFilters = () => {
    setSearch('')
    setSelectedMuscle('')
  }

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
            <p>
              {isLoading
                ? 'Loading exercises...'
                : `${filteredExercises.length} of ${exercises.length} exercises`}
            </p>
          </div>
        </div>

        {!isLoading && !error && exercises.length > 0 && (
          <div className="exercise-filters">
            <input
              type="text"
              placeholder="Search exercises..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              className="exercise-search"
            />

            <select
              value={selectedMuscle}
              onChange={(event) => setSelectedMuscle(event.target.value)}
              className="exercise-select"
            >
              <option value="">All muscle groups</option>
              {muscleGroups.map((muscle) => (
                <option key={muscle} value={muscle}>
                  {muscle}
                </option>
              ))}
            </select>

            {(search || selectedMuscle) && (
              <button
                type="button"
                className="filter-reset"
                onClick={resetFilters}
              >
                Reset filters
              </button>
            )}
          </div>
        )}

        {isLoading ? (
          <div className="dashboard-loading">Loading exercises...</div>
        ) : error ? (
          <div className="dashboard-error">{error}</div>
        ) : exercises.length === 0 ? (
          <div className="dashboard-empty">
            <h3>No exercises available</h3>
            <p>The exercise library is currently empty.</p>
          </div>
        ) : filteredExercises.length === 0 ? (
          <div className="dashboard-empty">
            <h3>No exercises found</h3>
            <p>Try changing your search or muscle group filter.</p>
            <button
              type="button"
              className="filter-reset"
              onClick={resetFilters}
            >
              Reset filters
            </button>
          </div>
        ) : (
          <div className="exercises-grid">
            {filteredExercises.map((exercise) => (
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
                  <strong>
                    {exercise.equipment || 'No equipment specified'}
                  </strong>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
