import { useEffect, useState } from 'react'
import api from '../services/api'

interface UserProfile {
  id: string
  firstName: string
  lastName: string
  email: string
}

function ProfilePage() {
  const [profile, setProfile] = useState<UserProfile | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const loadProfile = async () => {
      try {
        const response = await api.get<UserProfile>('/users/me')
        setProfile(response.data)
      } catch {
        setError('Failed to load profile. Please try again.')
      } finally {
        setLoading(false)
      }
    }

    loadProfile()
  }, [])

  if (loading) {
    return <div className="profile-page"><p>Loading profile...</p></div>
  }

  if (error || !profile) {
    return (
      <div className="profile-page">
        <h1>Profile</h1>
        <p className="workout-message error">
          {error || 'Profile not found.'}
        </p>
      </div>
    )
  }

  return (
    <div className="profile-page">
      <div className="page-header">
        <h1>My profile</h1>
        <p className="page-description">
          Your personal account information.
        </p>
      </div>

      <section className="profile-card">
        <div className="profile-avatar">
          {profile.firstName.charAt(0).toUpperCase()}
          {profile.lastName.charAt(0).toUpperCase()}
        </div>

        <div className="profile-main-info">
          <h2>{profile.firstName} {profile.lastName}</h2>
          <p>{profile.email}</p>
        </div>

        <div className="profile-details">
          <div className="profile-detail">
            <span>First name</span>
            <strong>{profile.firstName}</strong>
          </div>

          <div className="profile-detail">
            <span>Last name</span>
            <strong>{profile.lastName}</strong>
          </div>

          <div className="profile-detail">
            <span>Email address</span>
            <strong>{profile.email}</strong>
          </div>

          <div className="profile-detail">
            <span>Account ID</span>
            <strong className="profile-id">{profile.id}</strong>
          </div>
        </div>
      </section>
    </div>
  )
}

export default ProfilePage