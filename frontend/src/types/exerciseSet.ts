export interface ExerciseSet {
  id: string
  workoutSessionId: string
  exerciseId: string
  setNumber: number
  reps: number
  weight: number
  createdAt: string
}

export interface ExerciseSetCreateRequest {
  exerciseId: string
  setNumber: number
  reps: number
  weight: number
}

export interface ExerciseSetUpdateRequest {
  setNumber: number
  reps: number
  weight: number
}