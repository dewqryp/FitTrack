export interface WorkoutPlanExercise {
  id: string
  exerciseId: string
  sets: number
  reps: number
  restSeconds: number
  orderIndex: number
}

export interface WorkoutPlanExerciseCreateRequest {
  exerciseId: string
  sets: number
  reps: number
  restSeconds: number
  orderIndex: number
}

export interface WorkoutPlanExerciseUpdateRequest {
  sets: number
  reps: number
  restSeconds: number
  orderIndex: number
}