import { useEffect, useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

function OrdersPage() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!getAccessToken()) return

    const loadOrders = async () => {
      setLoading(true)
      setError('')
      try {
        const response = await api.get('/api/customer/orders')
        setOrders(response.data)
      } catch (requestError) {
        setError(requestError.response?.data?.error || 'Unable to load orders')
      } finally {
        setLoading(false)
      }
    }

    loadOrders()
  }, [])

  if (!getAccessToken()) {
    return <Navigate to="/login" replace />
  }

  return (
    <main className="mx-auto min-h-screen max-w-5xl px-4 py-8">
      <h1 className="text-3xl font-bold text-slate-900">My Orders</h1>
      {loading && <p className="mt-6 text-slate-600">Loading orders...</p>}
      {error && <p className="mt-6 rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}
      {!loading && orders.length === 0 && <p className="mt-6 rounded-lg border border-slate-200 p-5 text-slate-600">No orders placed yet.</p>}

      <section className="mt-6 space-y-4">
        {orders.map((order) => (
          <Link key={order.id} to={`/orders/${order.id}`} className="block rounded-xl border border-slate-200 p-5">
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="font-semibold text-slate-900">{order.orderNumber}</p>
                <p className="mt-1 text-sm text-slate-500">{order.items?.length || 0} item(s)</p>
              </div>
              <div className="text-right">
                <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium">{order.status}</span>
                <p className="mt-2 font-semibold">₹{order.totalAmount}</p>
              </div>
            </div>
          </Link>
        ))}
      </section>
    </main>
  )
}

export default OrdersPage
