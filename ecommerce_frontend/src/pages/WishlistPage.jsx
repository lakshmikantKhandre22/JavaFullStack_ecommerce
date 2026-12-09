import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

function WishlistPage() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const loadWishlist = async () => {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/api/customer/wishlist')
      setItems(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to load wishlist')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!getAccessToken()) {
      return
    }

    const loadInitialWishlist = async () => {
      await loadWishlist()
    }

    loadInitialWishlist()
  }, [])

  const removeItem = async (productId) => {
    setError('')
    try {
      const response = await api.delete(`/api/customer/wishlist/items/${productId}`)
      setItems(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to remove wishlist item')
    }
  }

  if (!getAccessToken()) {
    return <Navigate to="/products" replace />
  }

  return (
    <main className="mx-auto min-h-screen max-w-5xl px-4 py-8">
      <h1 className="text-3xl font-bold text-slate-900">Wishlist</h1>

      {loading && <p className="mt-8 text-slate-600">Loading wishlist...</p>}
      {error && <p className="mt-6 rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}

      {!loading && items.length === 0 && (
        <p className="mt-8 rounded-lg border border-slate-200 p-6 text-slate-600">Your wishlist is empty.</p>
      )}

      <section className="mt-6 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        {items.map((item) => (
          <article key={item.id} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <h2 className="text-lg font-semibold text-slate-900">{item.productName}</h2>
            <p className="mt-2 text-slate-700">₹{item.price}</p>
            <button
              type="button"
              onClick={() => removeItem(item.productId)}
              className="mt-4 w-full rounded-lg border border-red-300 px-4 py-2 text-sm text-red-700"
            >
              Remove
            </button>
          </article>
        ))}
      </section>
    </main>
  )
}

export default WishlistPage
