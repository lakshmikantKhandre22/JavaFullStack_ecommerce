import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../services/api'

function RegisterPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '' })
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
      await api.post('/api/auth/register', form)
      navigate('/login')
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Registration failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="mx-auto max-w-md px-4 py-16">
      <div className="rounded-xl border border-slate-200 p-6 shadow-sm">
        <h1 className="text-2xl font-bold text-slate-900">Create Account</h1>
        {error && <p className="mt-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}
        <form onSubmit={submit} className="mt-5 space-y-4">
          <input name="firstName" required minLength="2" value={form.firstName} onChange={handleChange} placeholder="First name" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
          <input name="lastName" required minLength="2" value={form.lastName} onChange={handleChange} placeholder="Last name" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
          <input name="email" type="email" required value={form.email} onChange={handleChange} placeholder="Email address" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
          <input name="password" type="password" required minLength="8" value={form.password} onChange={handleChange} placeholder="Password (minimum 8 characters)" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
          <button type="submit" disabled={loading} className="w-full rounded-lg bg-slate-900 px-4 py-2 font-medium text-white disabled:opacity-50">
            {loading ? 'Creating account...' : 'Register'}
          </button>
        </form>
        <p className="mt-5 text-sm text-slate-600">Already have an account? <Link to="/login" className="font-medium text-blue-700">Login</Link></p>
      </div>
    </main>
  )
}

export default RegisterPage
