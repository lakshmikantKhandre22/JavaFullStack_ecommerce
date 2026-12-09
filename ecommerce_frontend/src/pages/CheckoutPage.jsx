import { useEffect, useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

function loadRazorpayScript() {
  return new Promise((resolve) => {
    if (window.Razorpay) {
      resolve(true)
      return
    }

    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.onload = () => resolve(true)
    script.onerror = () => resolve(false)
    document.body.appendChild(script)
  })
}

function CheckoutPage() {
  const navigate = useNavigate()
  const [addresses, setAddresses] = useState([])
  const [selectedAddressId, setSelectedAddressId] = useState('')
  const [summary, setSummary] = useState(null)
  const [loading, setLoading] = useState(true)
  const [processing, setProcessing] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!getAccessToken()) return

    const load = async () => {
      setLoading(true)
      setError('')
      try {
        const response = await api.get('/api/customer/addresses')
        setAddresses(response.data)
        const defaultAddress = response.data.find((address) => address.defaultAddress)
        if (defaultAddress) {
          setSelectedAddressId(String(defaultAddress.id))
        }
      } catch (requestError) {
        setError(requestError.response?.data?.error || 'Unable to load addresses')
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [])

  const loadSummary = async (addressId = selectedAddressId) => {
    if (!addressId) {
      setError('Please select a delivery address')
      return
    }

    setError('')
    setLoading(true)
    try {
      const response = await api.post('/api/customer/checkout/summary', {
        addressId: Number(addressId),
      })
      setSummary(response.data)
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to calculate checkout')
    } finally {
      setLoading(false)
    }
  }

  const payAndPlaceOrder = async () => {
    if (!summary) {
      await loadSummary()
      return
    }

    setProcessing(true)
    setError('')

    try {
      const scriptLoaded = await loadRazorpayScript()
      if (!scriptLoaded) throw new Error('Unable to load Razorpay checkout')

      const paymentResponse = await api.post('/api/customer/payments/create', {
        addressId: Number(selectedAddressId),
      })
      const payment = paymentResponse.data

      const options = {
        key: payment.razorpayKeyId,
        amount: Math.round(payment.amount * 100),
        currency: payment.currency,
        name: 'E-Commerce Store',
        description: 'Order payment',
        order_id: payment.razorpayOrderId,
        handler: async (razorpayResponse) => {
          try {
            await api.post('/api/customer/payments/verify', {
              razorpayOrderId: razorpayResponse.razorpay_order_id,
              razorpayPaymentId: razorpayResponse.razorpay_payment_id,
              razorpaySignature: razorpayResponse.razorpay_signature,
            })

            const orderResponse = await api.post('/api/customer/orders', {
              razorpayOrderId: razorpayResponse.razorpay_order_id,
              razorpayPaymentId: razorpayResponse.razorpay_payment_id,
              razorpaySignature: razorpayResponse.razorpay_signature,
              addressId: Number(selectedAddressId),
            })

            navigate(`/orders/${orderResponse.data.id}`)
          } catch (requestError) {
            setError(requestError.response?.data?.error || 'Payment or order verification failed')
          } finally {
            setProcessing(false)
          }
        },
        modal: {
          ondismiss: () => setProcessing(false),
        },
        theme: { color: '#0f172a' },
      }

      const razorpay = new window.Razorpay(options)
      razorpay.open()
    } catch (requestError) {
      setError(requestError.response?.data?.error || requestError.message || 'Payment setup failed')
      setProcessing(false)
    }
  }

  if (!getAccessToken()) {
    return <Navigate to="/login" replace />
  }

  return (
    <main className="mx-auto min-h-screen max-w-6xl px-4 py-8">
      <h1 className="text-3xl font-bold text-slate-900">Checkout</h1>

      {error && <p className="mt-5 rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}

      <div className="mt-6 grid gap-6 lg:grid-cols-[1fr_320px]">
        <section className="rounded-xl border border-slate-200 p-5">
          <h2 className="text-lg font-semibold">Delivery address</h2>

          {loading && <p className="mt-4 text-slate-600">Loading addresses...</p>}

          {!loading && addresses.length === 0 && (
            <button type="button" onClick={() => navigate('/addresses')} className="mt-4 rounded-lg bg-slate-900 px-4 py-2 text-white">Add address</button>
          )}

          <div className="mt-4 space-y-3">
            {addresses.map((address) => (
              <label key={address.id} className="flex cursor-pointer gap-3 rounded-lg border border-slate-200 p-4">
                <input
                  type="radio"
                  name="address"
                  value={address.id}
                  checked={selectedAddressId === String(address.id)}
                  onChange={(event) => {
                    setSelectedAddressId(event.target.value)
                    setSummary(null)
                  }}
                />
                <div>
                  <p className="font-semibold">{address.fullName}{address.defaultAddress ? ' • Default' : ''}</p>
                  <p className="text-sm text-slate-600">{address.addressLine1}, {address.city}, {address.state} {address.postalCode}</p>
                  <p className="text-sm text-slate-600">{address.phone}</p>
                </div>
              </label>
            ))}
          </div>

          <button type="button" disabled={!selectedAddressId || loading} onClick={() => loadSummary()} className="mt-5 rounded-lg border border-slate-300 px-4 py-2 disabled:opacity-50">
            Calculate summary
          </button>

          {summary && (
            <div className="mt-6 space-y-3">
              {summary.items.map((item) => (
                <div key={item.id} className="flex justify-between border-b border-slate-100 pb-3 text-sm">
                  <span>{item.productName} × {item.quantity}</span>
                  <strong>₹{item.subtotal}</strong>
                </div>
              ))}
            </div>
          )}
        </section>

        <aside className="h-fit rounded-xl border border-slate-200 p-5">
          <h2 className="text-lg font-semibold">Order Summary</h2>
          {summary ? (
            <>
              <div className="mt-4 space-y-2 text-sm">
                <div className="flex justify-between"><span>Subtotal</span><strong>₹{summary.subtotal}</strong></div>
                <div className="flex justify-between"><span>Delivery</span><strong>{summary.deliveryCharge === 0 ? 'Free' : `₹${summary.deliveryCharge}`}</strong></div>
                <div className="mt-3 flex justify-between border-t border-slate-200 pt-3 text-base"><span>Total</span><strong>₹{summary.grandTotal}</strong></div>
              </div>
              <button type="button" disabled={processing} onClick={payAndPlaceOrder} className="mt-5 w-full rounded-lg bg-slate-900 px-4 py-3 font-medium text-white disabled:opacity-50">
                {processing ? 'Processing...' : 'Pay with Razorpay'}
              </button>
            </>
          ) : (
            <p className="mt-4 text-sm text-slate-600">Select an address and calculate the summary.</p>
          )}
        </aside>
      </div>
    </main>
  )
}

export default CheckoutPage
