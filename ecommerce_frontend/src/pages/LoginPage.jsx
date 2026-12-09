import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../services/api'
import { setAccessToken, setCurrentUser } from '../utils/authStorage'

function LoginPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleChange = (event) => {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }))
  }

  const submit = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      const response = await api.post('/api/auth/login', form)
      setAccessToken(response.data.accessToken)
      setCurrentUser(response.data.user)
      navigate(response.data.user.role === 'ROLE_ADMIN' ? '/admin/dashboard' : '/products')
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Login failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="mx-auto max-w-md px-4 py-16">
      <div className="rounded-xl border border-slate-200 p-6 shadow-sm">
        <h1 className="text-2xl font-bold text-slate-900">Login</h1>
        {error && <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}
        <form onSubmit={submit} className="mt-5 space-y-4">
          <input name="email" type="email" required value={form.email} onChange={handleChange} placeholder="Email address" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
          <input name="password" type="password" required value={form.password} onChange={handleChange} placeholder="Password" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
          <button type="submit" disabled={loading} className="w-full rounded-lg bg-slate-900 px-4 py-2 font-medium text-white disabled:opacity-50">
            {loading ? 'Logging in...' : 'Login'}
          </button>
        </form>
        <p className="mt-5 text-sm text-slate-600">New customer? <Link to="/register" className="font-medium text-blue-700">Create an account</Link></p>
      </div>
    </main>
  )
}

export default LoginPage
