
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './contexts/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import AppLayout from './components/layout/AppLayout'
import './App.css'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import DashboardPage from './pages/DashboardPage'
import WorkoutsPage from './pages/WorkoutsPage'
import ExercisesPage from './pages/ExercisesPage'
import WorkoutPlanExercisesPage from './pages/WorkoutPlanExercisesPage'
import WorkoutSessionPage from './pages/WorkoutSessionPage'
function PlaceholderPage({ title }: { title: string }) {
  return (
    <div>
      <h1>{title}</h1>
      <p className="page-description">
        This section is under development.
      </p>
    </div>
  )
}

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route element={<ProtectedRoute />}>
            <Route element={<AppLayout />}>
              <Route path="/dashboard" element={<DashboardPage />} />
              <Route path="/workouts" element={<WorkoutsPage />} />
              <Route path="/workout-sessions/:sessionId" element={<WorkoutSessionPage />}/>
              <Route path="/workouts/:planId"element={<WorkoutPlanExercisesPage />}/>
              <Route path="/exercises" element={<ExercisesPage />} />
              <Route
                path="/statistics"
                element={<PlaceholderPage title="Statistics" />}
              />
              <Route
                path="/profile"
                element={<PlaceholderPage title="Profile" />}
              />
            </Route>
          </Route>

          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App
