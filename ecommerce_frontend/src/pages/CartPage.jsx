import { useEffect, useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

function CartPage() {
  const navigate = useNavigate()
  const [cart, setCart] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const loadCart = async () => {
    setLoading(true)
    setError('')

    try {
      const response = await api.get('/api/customer/cart')
      setCart(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to load your cart')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!getAccessToken()) {
      return
    }

    const loadInitialCart = async () => {
      await loadCart()
    }

    loadInitialCart()
  }, [])

  const updateQuantity = async (itemId, quantity) => {
    if (quantity < 1) return

    setError('')
    try {
      const response = await api.put(`/api/customer/cart/items/${itemId}`, { quantity })
      setCart(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to update quantity')
    }
  }

  const removeItem = async (itemId) => {
    setError('')
    try {
      await api.delete(`/api/customer/cart/items/${itemId}`)
      await loadCart()
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to remove item')
    }
  }

  if (!getAccessToken()) {
    return <Navigate to="/products" replace />
  }

  return (
    <main className="mx-auto min-h-screen max-w-5xl px-4 py-8">
      <h1 className="text-3xl font-bold text-slate-900">Shopping Cart</h1>

      {loading && <p className="mt-8 text-slate-600">Loading cart...</p>}
      {error && <p className="mt-6 rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}

      {!loading && cart?.items?.length === 0 && (
        <p className="mt-8 rounded-lg border border-slate-200 p-6 text-slate-600">Your cart is empty.</p>
      )}

      {!loading && cart?.items?.length > 0 && (
        <div className="mt-6 grid gap-6 lg:grid-cols-[1fr_280px]">
          <section className="space-y-4">
            {cart.items.map((item) => (
              <article key={item.id} className="flex flex-col gap-4 rounded-xl border border-slate-200 p-4 sm:flex-row sm:items-center sm:justify-between">
                <div>
                  <h2 className="font-semibold text-slate-900">{item.productName}</h2>
                  <p className="mt-1 text-sm text-slate-500">₹{item.unitPrice} each</p>
                </div>

                <div className="flex items-center gap-3">
                  <button onClick={() => updateQuantity(item.id, item.quantity - 1)} disabled={item.quantity <= 1} className="h-9 w-9 rounded border border-slate-300 disabled:opacity-40">−</button>
                  <span className="min-w-6 text-center">{item.quantity}</span>
                  <button onClick={() => updateQuantity(item.id, item.quantity + 1)} className="h-9 w-9 rounded border border-slate-300">+</button>
                </div>

                <div className="text-right">
                  <p className="font-semibold text-slate-900">₹{item.subtotal}</p>
                  <button onClick={() => removeItem(item.id)} className="mt-2 text-sm text-red-600">Remove</button>
                </div>
              </article>
            ))}
          </section>

          <aside className="h-fit rounded-xl border border-slate-200 p-5">
            <h2 className="text-lg font-semibold text-slate-900">Order Summary</h2>
            <div className="mt-4 flex justify-between border-t border-slate-200 pt-4">
              <span>Total</span>
              <strong>₹{cart.total}</strong>
            </div>
            <button type="button" onClick={() => navigate('/checkout')} className="mt-5 w-full rounded-lg bg-slate-900 px-4 py-3 font-medium text-white">
              Proceed to checkout
            </button>
          </aside>
        </div>
      )}
    </main>
  )
}

export default CartPage
