import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken } from '../utils/authStorage'

function ProductDetailsPage() {
  const { id } = useParams()
  const [product, setProduct] = useState(null)
  const [quantity, setQuantity] = useState(1)
  const [loading, setLoading] = useState(true)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [reviews, setReviews] = useState([])
  const [averageRating, setAverageRating] = useState(0)
  const [reviewCount, setReviewCount] = useState(0)
  const [rating, setRating] = useState(5)
  const [comment, setComment] = useState('')

  useEffect(() => {
    const loadProduct = async () => {
      setLoading(true)
      setError('')

      try {
        const [productResponse, reviewResponse] = await Promise.all([
          api.get(`/api/products/${id}`),
          api.get(`/api/products/${id}/reviews`),
        ])
        setProduct(productResponse.data)
        setAverageRating(reviewResponse.data.averageRating)
        setReviewCount(reviewResponse.data.reviewCount)
        setReviews(reviewResponse.data.reviews)
      } catch (requestError) {
        setError(requestError.response?.data?.error || 'Unable to load product')
      } finally {
        setLoading(false)
      }
    }

    loadProduct()
  }, [id])

  const requireLogin = () => {
    if (!getAccessToken()) {
      setMessage('Login to use cart and wishlist')
      return false
    }
    return true
  }

  const addToCart = async () => {
    if (!requireLogin()) return

    try {
      await api.post('/api/customer/cart/items', { productId: product.id, quantity })
      setMessage('Added to cart')
    } catch (requestError) {
      setMessage(requestError.response?.data?.error || 'Unable to add to cart')
    }
  }

  const submitReview = async (event) => {
    event.preventDefault()

    if (!getAccessToken()) {
      setMessage('Login to review this product')
      return
    }

    try {
      await api.post(`/api/customer/products/${id}/reviews`, { rating, comment })
      setComment('')
      setMessage('Review added')

      const response = await api.get(`/api/products/${id}/reviews`)
      setAverageRating(response.data.averageRating)
      setReviewCount(response.data.reviewCount)
      setReviews(response.data.reviews)
    } catch (requestError) {
      setMessage(requestError.response?.data?.error || 'Unable to add review')
    }
  }

  const addToWishlist = async () => {
    if (!requireLogin()) return

    try {
      await api.post('/api/customer/wishlist/items', { productId: product.id })
      setMessage('Added to wishlist')
    } catch (requestError) {
      setMessage(requestError.response?.data?.error || 'Unable to add to wishlist')
    }
  }

  if (loading) return <main className="mx-auto max-w-6xl px-4 py-10"><p>Loading product...</p></main>
  if (error) return <main className="mx-auto max-w-6xl px-4 py-10"><p className="rounded-lg bg-red-50 p-3 text-red-700">{error}</p></main>

  return (
    <main className="mx-auto min-h-screen max-w-6xl px-4 py-10">
      <div className="grid gap-8 md:grid-cols-2">
        <div className="flex h-96 items-center justify-center overflow-hidden rounded-xl bg-slate-100">
          {product.imageUrl ? (
            <img src={product.imageUrl} alt={product.name} className="h-full w-full object-cover" />
          ) : (
            <span className="text-6xl">📦</span>
          )}
        </div>

        <section>
          <p className="text-sm font-medium text-blue-700">{product.category?.name}</p>
          <h1 className="mt-2 text-3xl font-bold text-slate-900">{product.name}</h1>
          <p className="mt-4 text-3xl font-bold text-slate-900">₹{product.price}</p>
          <p className="mt-2 text-sm text-slate-600">{product.stockQuantity > 0 ? `${product.stockQuantity} items available` : 'Out of stock'}</p>
          <p className="mt-6 leading-7 text-slate-700">{product.description || 'No description available.'}</p>

          <div className="mt-6 flex items-center gap-3">
            <button type="button" disabled={quantity <= 1} onClick={() => setQuantity((value) => value - 1)} className="h-10 w-10 rounded-lg border border-slate-300 disabled:opacity-40">−</button>
            <span className="min-w-8 text-center font-semibold">{quantity}</span>
            <button type="button" disabled={quantity >= product.stockQuantity} onClick={() => setQuantity((value) => value + 1)} className="h-10 w-10 rounded-lg border border-slate-300 disabled:opacity-40">+</button>
          </div>

          <div className="mt-6 grid gap-3 sm:grid-cols-2">
            <button type="button" disabled={!product.active || product.stockQuantity <= 0} onClick={addToCart} className="rounded-lg bg-slate-900 px-5 py-3 font-medium text-white disabled:opacity-50">Add to cart</button>
            <button type="button" onClick={addToWishlist} className="rounded-lg border border-slate-300 px-5 py-3 font-medium">Add to wishlist</button>
          </div>

          {message && <p className="mt-4 rounded-lg bg-slate-100 p-3 text-sm text-slate-700">{message}</p>}
        </section>
      </div>

      <section className="mt-10 border-t border-slate-200 pt-8">
        <div className="flex items-center justify-between">
          <h2 className="text-2xl font-bold text-slate-900">Customer Reviews</h2>
          <p className="font-semibold text-slate-700">★ {averageRating} ({reviewCount})</p>
        </div>

        {getAccessToken() && (
          <form onSubmit={submitReview} className="mt-6 rounded-xl border border-slate-200 p-5">
            <label className="block text-sm font-medium text-slate-700">Rating</label>
            <select value={rating} onChange={(event) => setRating(Number(event.target.value))} className="mt-2 rounded-lg border border-slate-300 px-3 py-2">
              {[5, 4, 3, 2, 1].map((value) => <option key={value} value={value}>{value} star{value > 1 ? 's' : ''}</option>)}
            </select>

            <textarea value={comment} onChange={(event) => setComment(event.target.value)} maxLength="1000" rows="4" placeholder="Share your experience" className="mt-4 w-full rounded-lg border border-slate-300 px-3 py-2" />
            <button type="submit" className="mt-3 rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">Submit review</button>
          </form>
        )}

        <div className="mt-6 space-y-4">
          {reviews.length === 0 && <p className="text-slate-600">No reviews yet.</p>}
          {reviews.map((review) => (
            <article key={review.id} className="rounded-xl border border-slate-200 p-5">
              <div className="flex items-center justify-between">
                <h3 className="font-semibold">{review.customerName}</h3>
                <strong className="text-amber-600">★ {review.rating}</strong>
              </div>
              {review.comment && <p className="mt-3 text-slate-700">{review.comment}</p>}
              <p className="mt-2 text-xs text-slate-500">{new Date(review.createdAt).toLocaleDateString()}</p>
            </article>
          ))}
        </div>
      </section>
    </main>
  )
}

export default ProductDetailsPage
