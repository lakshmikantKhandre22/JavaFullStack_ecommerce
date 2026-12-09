import { Navigate } from 'react-router-dom'
import { getAccessToken, getCurrentUser } from '../utils/authStorage'

function ProfilePage() {
  if (!getAccessToken()) {
    return <Navigate to="/login" replace />
  }

  const user = getCurrentUser()

  return (
    <main className="mx-auto min-h-screen max-w-3xl px-4 py-10">
      <h1 className="text-3xl font-bold text-slate-900">My Profile</h1>

      <section className="mt-6 rounded-xl border border-slate-200 p-6">
        <div className="flex items-center gap-4">
          <div className="flex h-16 w-16 items-center justify-center rounded-full bg-slate-900 text-2xl text-white">
            {user?.firstName?.charAt(0)?.toUpperCase() || 'U'}
          </div>
          <div>
            <h2 className="text-xl font-semibold text-slate-900">
              {user ? `${user.firstName} ${user.lastName}` : 'Customer'}
            </h2>
            <p className="text-sm text-slate-600">{user?.email || 'No email available'}</p>
          </div>
        </div>

        <dl className="mt-6 grid gap-4 sm:grid-cols-2">
          <div className="rounded-lg bg-slate-50 p-4">
            <dt className="text-sm text-slate-500">Customer ID</dt>
            <dd className="mt-1 font-semibold">{user?.id || '-'}</dd>
          </div>
          <div className="rounded-lg bg-slate-50 p-4">
            <dt className="text-sm text-slate-500">Role</dt>
            <dd className="mt-1 font-semibold">{user?.role || '-'}</dd>
          </div>
        </dl>
      </section>
    </main>
  )
}

export default ProfilePage
