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
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
  })
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [editing, setEditing] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    const loadProfile = async () => {
      try {
        const response = await api.get<UserProfile>('/users/me')
        setProfile(response.data)
        setForm({
          firstName: response.data.firstName,
          lastName: response.data.lastName,
          email: response.data.email,
        })
      } catch {
        setError('Failed to load profile.')
      } finally {
        setLoading(false)
      }
    }

    loadProfile()
  }, [])

  const handleSave = async (event: React.FormEvent) => {
    event.preventDefault()
    if (!profile) return

    setSaving(true)
    setError('')
    setSuccess('')

    try {
      const response = await api.put<UserProfile>(
        `/users/${profile.id}`,
        form,
      )

      setProfile(response.data)
      setForm({
        firstName: response.data.firstName,
        lastName: response.data.lastName,
        email: response.data.email,
      })
      setEditing(false)
      setSuccess('Profile updated successfully.')
    } catch (err: any) {
      setError(
        err.response?.data?.message || 'Failed to update profile.',
      )
    } finally {
      setSaving(false)
    }
  }

  const handleCancel = () => {
    if (!profile) return

    setForm({
      firstName: profile.firstName,
      lastName: profile.lastName,
      email: profile.email,
    })
    setEditing(false)
    setError('')
  }

  if (loading) {
    return <div className="profile-page"><p>Loading profile...</p></div>
  }

  if (!profile) {
    return (
      <div className="profile-page">
        <h1>Profile</h1>
        <p className="workout-message error">{error || 'Profile not found.'}</p>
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

      {error && <div className="workout-message error">{error}</div>}
      {success && <div className="workout-message success">{success}</div>}

      <section className="profile-card">
        <div className="profile-avatar">
          {profile.firstName.charAt(0).toUpperCase()}
          {profile.lastName.charAt(0).toUpperCase()}
        </div>

        <div className="profile-main-info">
          <h2>{profile.firstName} {profile.lastName}</h2>
          <p>{profile.email}</p>
        </div>

        {!editing ? (
          <>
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

            <button
              className="profile-edit-button"
              onClick={() => {
                setEditing(true)
                setSuccess('')
              }}
            >
              Edit profile
            </button>
          </>
        ) : (
          <form className="profile-edit-form" onSubmit={handleSave}>
            <label>
              First name
              <input
                value={form.firstName}
                onChange={(e) =>
                  setForm({ ...form, firstName: e.target.value })
                }
                required
              />
            </label>

            <label>
              Last name
              <input
                value={form.lastName}
                onChange={(e) =>
                  setForm({ ...form, lastName: e.target.value })
                }
                required
              />
            </label>

            <label>
              Email address
              <input
                type="email"
                value={form.email}
                onChange={(e) =>
                  setForm({ ...form, email: e.target.value })
                }
                required
              />
            </label>

            <div className="profile-edit-actions">
              <button type="submit" disabled={saving}>
                {saving ? 'Saving...' : 'Save changes'}
              </button>

              <button type="button" className="profile-cancel-button" onClick={handleCancel}>
                Cancel
              </button>
            </div>
          </form>
        )}
      </section>
    </div>
  )
}

export default ProfilePage