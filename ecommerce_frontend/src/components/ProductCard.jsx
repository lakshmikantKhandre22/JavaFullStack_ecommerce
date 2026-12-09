import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

function ProductCard({ product }) {
  const navigate = useNavigate()
  const [message, setMessage] = useState('')

  const addToWishlist = async () => {
    if (!getAccessToken()) {
      setMessage('Login to add this product to wishlist')
      return
    }

    try {
      await api.post('/api/customer/wishlist/items', { productId: product.id })
      setMessage('Added to wishlist')
    } catch (requestError) {
      setMessage(requestError.response?.data?.error || 'Unable to add to wishlist')
    }
  }

  const addToCart = async () => {
    if (!getAccessToken()) {
      setMessage('Login to add this product to cart')
      return
    }

    try {
      await api.post('/api/customer/cart/items', { productId: product.id, quantity: 1 })
      setMessage('Added to cart')
    } catch (requestError) {
      setMessage(requestError.response?.data?.error || 'Unable to add to cart')
    }
  }

  return (
    <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <button type="button" onClick={() => navigate(`/products/${product.id}`)} className="mb-4 flex h-44 w-full items-center justify-center overflow-hidden rounded-lg bg-slate-100">
        {product.imageUrl ? (
          <img
            src={product.imageUrl}
            alt={product.name}
            className="h-full w-full object-cover"
            onError={(event) => { event.currentTarget.style.display = 'none' }}
          />
        ) : (
          <span className="text-4xl">📦</span>
        )}
      </button>
      <p className="text-sm text-slate-500">{product.category?.name}</p>
      <button type="button" onClick={() => navigate(`/products/${product.id}`)} className="mt-1 text-left text-lg font-semibold text-slate-900">
        {product.name}
      </button>
      <p className="mt-2 line-clamp-2 text-sm text-slate-600">
        {product.description || 'No description available'}
      </p>
      <div className="mt-4 flex items-center justify-between">
        <strong className="text-lg text-slate-900">₹{product.price}</strong>
        <span className="text-sm text-slate-500">Stock: {product.stockQuantity}</span>
      </div>
      <div className="mt-4 grid grid-cols-2 gap-2">
        <button type="button" onClick={addToCart} className="rounded-lg bg-slate-900 px-3 py-2 text-sm font-medium text-white">
          Add to cart
        </button>
        <button type="button" onClick={addToWishlist} className="rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium text-slate-800">
          Wishlist
        </button>
      </div>
      {message && <p className="mt-2 text-sm text-slate-600">{message}</p>}
    </article>
  )
}

export default ProductCard
