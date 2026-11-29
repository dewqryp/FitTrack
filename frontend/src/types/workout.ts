
export interface WorkoutPlan {
  id: string
  name: string
  description: string
  ownerId: string
  createdAt: string
}

export interface WorkoutPlanRequest {
  name: string
  description: string
}
