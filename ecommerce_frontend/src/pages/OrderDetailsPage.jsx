import { useEffect, useState } from 'react'
import { Navigate, useParams } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

function OrderDetailsPage() {
  const { id } = useParams()
  const [order, setOrder] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const loadOrder = async () => {
    setLoading(true)
    setError('')
    try {
      const response = await api.get(`/api/customer/orders/${id}`)
      setOrder(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to load order')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!getAccessToken()) return

    const loadInitialOrder = async () => {
      await loadOrder()
    }

    loadInitialOrder()
  }, [id])

  const cancelOrder = async () => {
    setError('')
    try {
      const response = await api.patch(`/api/customer/orders/${id}/cancel`)
      setOrder(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to cancel order')
    }
  }

  if (!getAccessToken()) {
    return <Navigate to="/login" replace />
  }

  const canCancel = order && ['PENDING', 'CONFIRMED', 'PACKED'].includes(order.status)

  return (
    <main className="mx-auto min-h-screen max-w-5xl px-4 py-8">
      {loading && <p className="text-slate-600">Loading order...</p>}
      {error && <p className="rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}

      {!loading && order && (
        <>
          <div className="flex items-start justify-between gap-4">
            <div>
              <h1 className="text-3xl font-bold text-slate-900">Order {order.orderNumber}</h1>
              <p className="mt-2 text-sm text-slate-600">Status: <strong>{order.status}</strong></p>
            </div>
            {canCancel && (
              <button type="button" onClick={cancelOrder} className="rounded-lg border border-red-300 px-4 py-2 text-sm text-red-700">
                Cancel order
              </button>
            )}
          </div>

          <div className="mt-6 grid gap-6 md:grid-cols-[1fr_320px]">
            <section className="space-y-3">
              {order.items.map((item) => (
                <article key={item.id} className="flex justify-between rounded-xl border border-slate-200 p-4">
                  <div>
                    <h2 className="font-semibold">{item.productName}</h2>
                    <p className="mt-1 text-sm text-slate-500">₹{item.unitPrice} × {item.quantity}</p>
                  </div>
                  <strong>₹{item.subtotal}</strong>
                </article>
              ))}
            </section>

            <aside className="h-fit rounded-xl border border-slate-200 p-5">
              <h2 className="font-semibold">Delivery address</h2>
              <p className="mt-3 text-sm text-slate-600">{order.deliveryAddress?.fullName}</p>
              <p className="text-sm text-slate-600">{order.deliveryAddress?.addressLine1}</p>
              <p className="text-sm text-slate-600">{order.deliveryAddress?.city}, {order.deliveryAddress?.state} {order.deliveryAddress?.postalCode}</p>

              <div className="mt-5 border-t border-slate-200 pt-4 text-sm">
                <div className="flex justify-between"><span>Subtotal</span><strong>₹{order.subtotal}</strong></div>
                <div className="mt-2 flex justify-between"><span>Delivery</span><strong>{order.deliveryCharge === 0 ? 'Free' : `₹${order.deliveryCharge}`}</strong></div>
                <div className="mt-3 flex justify-between border-t border-slate-100 pt-3 text-base"><span>Total</span><strong>₹{order.totalAmount}</strong></div>
              </div>
            </aside>
          </div>
        </>
      )}
    </main>
  )
}

export default OrderDetailsPage
