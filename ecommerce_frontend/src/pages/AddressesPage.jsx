import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

const emptyForm = {
  fullName: '', phone: '', addressLine1: '', addressLine2: '',
  city: '', state: '', postalCode: '', country: '',
  addressType: 'SHIPPING', defaultAddress: false,
}

function AddressesPage() {
  const [addresses, setAddresses] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const loadAddresses = async () => {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/api/customer/addresses')
      setAddresses(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to load addresses')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!getAccessToken()) return

    const loadInitialAddresses = async () => {
      await loadAddresses()
    }

    loadInitialAddresses()
  }, [])

  const handleChange = (event) => {
    const { name, value, type, checked } = event.target
    setForm((current) => ({
      ...current,
      [name]: type === 'checkbox' ? checked : value,
    }))
  }

  const resetForm = () => {
    setEditingId(null)
    setForm(emptyForm)
  }

  const submitAddress = async (event) => {
    event.preventDefault()
    setError('')

    try {
      if (editingId) {
        await api.put(`/api/customer/addresses/${editingId}`, form)
      } else {
        await api.post('/api/customer/addresses', form)
      }
      resetForm()
      await loadAddresses()
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to save address')
    }
  }

  const editAddress = (address) => {
    setEditingId(address.id)
    setForm({
      fullName: address.fullName,
      phone: address.phone,
      addressLine1: address.addressLine1,
      addressLine2: address.addressLine2 || '',
      city: address.city,
      state: address.state,
      postalCode: address.postalCode,
      country: address.country,
      addressType: address.addressType,
      defaultAddress: address.defaultAddress,
    })
  }

  const deleteAddress = async (addressId) => {
    setError('')
    try {
      await api.delete(`/api/customer/addresses/${addressId}`)
      await loadAddresses()
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to delete address')
    }
  }

  const setDefault = async (addressId) => {
    setError('')
    try {
      await api.patch(`/api/customer/addresses/${addressId}/default`)
      await loadAddresses()
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to set default address')
    }
  }

  if (!getAccessToken()) {
    return <Navigate to="/products" replace />
  }

  return (
    <main className="mx-auto min-h-screen max-w-6xl px-4 py-8">
      <h1 className="text-3xl font-bold text-slate-900">My Addresses</h1>

      {error && <p className="mt-6 rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}

      <div className="mt-6 grid gap-6 lg:grid-cols-[380px_1fr]">
        <form onSubmit={submitAddress} className="h-fit rounded-xl border border-slate-200 p-5">
          <h2 className="text-lg font-semibold">{editingId ? 'Update Address' : 'Add Address'}</h2>

          <div className="mt-4 space-y-3">
            <input name="fullName" value={form.fullName} onChange={handleChange} required placeholder="Full name" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
            <input name="phone" value={form.phone} onChange={handleChange} required placeholder="Phone number" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
            <input name="addressLine1" value={form.addressLine1} onChange={handleChange} required placeholder="Address line 1" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
            <input name="addressLine2" value={form.addressLine2} onChange={handleChange} placeholder="Address line 2" className="w-full rounded-lg border border-slate-300 px-3 py-2" />
            <div className="grid grid-cols-2 gap-3">
              <input name="city" value={form.city} onChange={handleChange} required placeholder="City" className="rounded-lg border border-slate-300 px-3 py-2" />
              <input name="state" value={form.state} onChange={handleChange} required placeholder="State" className="rounded-lg border border-slate-300 px-3 py-2" />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <input name="postalCode" value={form.postalCode} onChange={handleChange} required placeholder="Postal code" className="rounded-lg border border-slate-300 px-3 py-2" />
              <input name="country" value={form.country} onChange={handleChange} required placeholder="Country" className="rounded-lg border border-slate-300 px-3 py-2" />
            </div>

            <select name="addressType" value={form.addressType} onChange={handleChange} className="w-full rounded-lg border border-slate-300 px-3 py-2">
              <option value="SHIPPING">Shipping</option>
              <option value="BILLING">Billing</option>
            </select>

            <label className="flex items-center gap-2 text-sm text-slate-700">
              <input type="checkbox" name="defaultAddress" checked={form.defaultAddress} onChange={handleChange} />
              Set as default
            </label>

            <button type="submit" className="w-full rounded-lg bg-slate-900 px-4 py-2 font-medium text-white">
              {editingId ? 'Update address' : 'Add address'}
            </button>
            {editingId && <button type="button" onClick={resetForm} className="w-full text-sm text-slate-600">Cancel editing</button>}
          </div>
        </form>

        <section>
          {loading && <p className="text-slate-600">Loading addresses...</p>}
          {!loading && addresses.length === 0 && <p className="rounded-lg border border-slate-200 p-6 text-slate-600">No addresses added yet.</p>}

          <div className="space-y-4">
            {addresses.map((address) => (
              <article key={address.id} className="rounded-xl border border-slate-200 p-5">
                <div className="flex items-start justify-between gap-4">
                  <div>
                    <div className="flex items-center gap-2">
                      <h2 className="font-semibold text-slate-900">{address.fullName}</h2>
                      {address.defaultAddress && <span className="rounded-full bg-green-100 px-2 py-1 text-xs text-green-700">Default</span>}
                    </div>
                    <p className="mt-2 text-sm text-slate-600">{address.addressLine1}{address.addressLine2 ? `, ${address.addressLine2}` : ''}</p>
                    <p className="text-sm text-slate-600">{address.city}, {address.state} {address.postalCode}</p>
                    <p className="text-sm text-slate-600">{address.country} • {address.addressType}</p>
                    <p className="mt-1 text-sm text-slate-600">Phone: {address.phone}</p>
                  </div>

                  <div className="flex flex-col gap-2 text-sm">
                    <button type="button" onClick={() => editAddress(address)} className="text-blue-700">Edit</button>
                    {!address.defaultAddress && <button type="button" onClick={() => setDefault(address.id)} className="text-green-700">Set default</button>}
                    <button type="button" onClick={() => deleteAddress(address.id)} className="text-red-700">Delete</button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </section>
      </div>
    </main>
  )
}

export default AddressesPage
