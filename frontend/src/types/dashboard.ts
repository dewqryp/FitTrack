
export interface WorkoutSession {
  id: string
  workoutPlanId: string | null
  startedAt: string
  finishedAt: string | null
  notes: string | null
}

export interface WorkoutPlan {
  id: string
  name: string
  description: string | null
  ownerId: string
  createdAt: string
}
