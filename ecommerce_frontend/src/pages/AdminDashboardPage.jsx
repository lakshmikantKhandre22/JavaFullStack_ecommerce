import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import api from '../services/api'
import { getAccessToken, getCurrentUser } from '../utils/authStorage'

function AdminDashboardPage() {
  const [dashboard, setDashboard] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [categories, setCategories] = useState([])
  const [products, setProducts] = useState([])
  const [editingId, setEditingId] = useState(null)
  const [saving, setSaving] = useState(false)
  const [form, setForm] = useState({
    name: '', slug: '', description: '', imageUrl: '', price: '',
    stockQuantity: '', categoryId: '', active: true,
  })

  useEffect(() => {
    if (!getAccessToken()) return

    const loadDashboard = async () => {
      setLoading(true)
      setError('')
      try {
        const [dashboardResponse, categoriesResponse, productsResponse] = await Promise.all([
          api.get('/api/admin/dashboard'),
          api.get('/api/categories'),
          api.get('/api/products', { params: { size: 100 } }),
        ])
        setDashboard(dashboardResponse.data)
        setCategories(categoriesResponse.data)
        setProducts(productsResponse.data.content)
      } catch (requestError) {
        setError(requestError.response?.data?.error || 'Unable to load dashboard')
      } finally {
        setLoading(false)
      }
    }

    loadDashboard()
  }, [])

  const resetForm = () => {
    setEditingId(null)
    setForm({ name: '', slug: '', description: '', imageUrl: '', price: '', stockQuantity: '', categoryId: '', active: true })
  }

  const loadProducts = async () => {
    const response = await api.get('/api/products', { params: { size: 100 } })
    setProducts(response.data.content)
  }

  const saveProduct = async (event) => {
    event.preventDefault()
    setSaving(true)
    setError('')
    const payload = {
      ...form,
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
      categoryId: Number(form.categoryId),
    }

    try {
      if (editingId) {
        await api.put(`/api/admin/products/${editingId}`, payload)
      } else {
        await api.post('/api/admin/products', payload)
      }
      await loadProducts()
      resetForm()
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to save product')
    } finally {
      setSaving(false)
    }
  }

  const editProduct = (product) => {
    setEditingId(product.id)
    setForm({
      name: product.name,
      slug: product.slug,
      description: product.description || '',
      imageUrl: product.imageUrl || '',
      price: String(product.price),
      stockQuantity: String(product.stockQuantity),
      categoryId: String(product.category.id),
      active: product.active,
    })
  }

  const deleteProduct = async (id) => {
    if (!window.confirm('Deactivate this product?')) return
    try {
      await api.delete(`/api/admin/products/${id}`)
      await loadProducts()
      if (editingId === id) resetForm()
    } catch (requestError) {
      setError(requestError.response?.data?.error || 'Unable to deactivate product')
    }
  }

  const user = getCurrentUser()
  if (!getAccessToken()) return <Navigate to="/login" replace />
  if (user?.role !== 'ROLE_ADMIN') return <Navigate to="/" replace />

  return (
    <main className="mx-auto min-h-screen max-w-7xl px-4 py-8">
      <h1 className="text-3xl font-bold text-slate-900">Admin Dashboard</h1>

      {loading && <p className="mt-6 text-slate-600">Loading analytics...</p>}
      {error && <p className="mt-6 rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}

      {dashboard && (
        <>
          <section className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <article className="rounded-xl border border-slate-200 p-5"><p className="text-sm text-slate-500">Customers</p><p className="mt-2 text-3xl font-bold">{dashboard.totalCustomers}</p></article>
            <article className="rounded-xl border border-slate-200 p-5"><p className="text-sm text-slate-500">Products</p><p className="mt-2 text-3xl font-bold">{dashboard.totalProducts}</p></article>
            <article className="rounded-xl border border-slate-200 p-5"><p className="text-sm text-slate-500">Orders</p><p className="mt-2 text-3xl font-bold">{dashboard.totalOrders}</p></article>
            <article className="rounded-xl border border-slate-200 p-5"><p className="text-sm text-slate-500">Revenue</p><p className="mt-2 text-3xl font-bold">₹{dashboard.totalRevenue}</p></article>
          </section>

          <div className="mt-8 grid gap-6 lg:grid-cols-2">
            <section className="rounded-xl border border-slate-200 p-5">
              <h2 className="text-lg font-semibold">Recent Orders</h2>
              <div className="mt-4 space-y-3">
                {dashboard.recentOrders.map((order) => (
                  <div key={order.id} className="flex justify-between border-b border-slate-100 pb-3">
                    <div><p className="font-medium">{order.orderNumber}</p><p className="text-xs text-slate-500">{order.status}</p></div>
                    <strong>₹{order.totalAmount}</strong>
                  </div>
                ))}
                {dashboard.recentOrders.length === 0 && <p className="text-sm text-slate-600">No recent orders.</p>}
              </div>
            </section>

            <section className="rounded-xl border border-slate-200 p-5">
              <h2 className="text-lg font-semibold">Best-Selling Products</h2>
              <div className="mt-4 space-y-3">
                {dashboard.bestSellingProducts.map((product) => (
                  <div key={product.productId} className="flex justify-between border-b border-slate-100 pb-3">
                    <div><p className="font-medium">{product.productName}</p><p className="text-xs text-slate-500">{product.quantitySold} sold</p></div>
                    <strong>₹{product.revenue}</strong>
                  </div>
                ))}
                {dashboard.bestSellingProducts.length === 0 && <p className="text-sm text-slate-600">No sales yet.</p>}
              </div>
            </section>
          </div>

          <section className="mt-6 rounded-xl border border-slate-200 p-5">
            <h2 class="text-lg font-semibold">Sales Analytics</h2>
            <div className="mt-4 space-y-2">
              {dashboard.salesAnalytics.map((sale) => (
                <div key={sale.date} className="flex justify-between text-sm"><span>{sale.date}</span><span>{sale.orderCount} orders • ₹{sale.revenue}</span></div>
              ))}
              {dashboard.salesAnalytics.length === 0 && <p className="text-sm text-slate-600">No sales data.</p>}
            </div>
          </section>

          <section className="mt-6 rounded-xl border border-slate-200 p-5">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-semibold">{editingId ? 'Edit Product' : 'Add Product'}</h2>
              {editingId && <button type="button" onClick={resetForm} className="text-sm font-medium text-blue-700">Cancel edit</button>}
            </div>
            <form onSubmit={saveProduct} className="mt-4 grid gap-3 md:grid-cols-2">
              <input required maxLength="180" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Product name" className="rounded-lg border border-slate-300 px-3 py-2" />
              <input required maxLength="200" value={form.slug} onChange={(e) => setForm({ ...form, slug: e.target.value })} placeholder="Slug (for example: wireless-headphones)" className="rounded-lg border border-slate-300 px-3 py-2" />
              <textarea maxLength="5000" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="Description" className="rounded-lg border border-slate-300 px-3 py-2 md:col-span-2" />
              <input maxLength="500" value={form.imageUrl} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} placeholder="Image URL" className="rounded-lg border border-slate-300 px-3 py-2 md:col-span-2" />
              <input required type="number" min="0.01" step="0.01" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} placeholder="Price" className="rounded-lg border border-slate-300 px-3 py-2" />
              <input required type="number" min="0" step="1" value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} placeholder="Stock quantity" className="rounded-lg border border-slate-300 px-3 py-2" />
              <select required value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2">
                <option value="">Select category</option>
                {categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}
              </select>
              <label className="flex items-center gap-2 text-sm font-medium"><input type="checkbox" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} /> Active</label>
              <button type="submit" disabled={saving} className="rounded-lg bg-slate-900 px-4 py-2 font-medium text-white disabled:opacity-50 md:col-span-2">{saving ? 'Saving...' : editingId ? 'Update Product' : 'Add Product'}</button>
            </form>
          </section>

          <section className="mt-6 rounded-xl border border-slate-200 p-5">
            <h2 className="text-lg font-semibold">Products</h2>
            <div className="mt-4 overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead><tr className="border-b"><th className="py-2">Name</th><th>Category</th><th>Price</th><th>Stock</th><th>Status</th><th>Actions</th></tr></thead>
                <tbody>{products.map((product) => (
                  <tr key={product.id} className="border-b border-slate-100">
                    <td className="py-3 font-medium">{product.name}</td>
                    <td>{product.category.name}</td>
                    <td>₹{product.price}</td>
                    <td>{product.stockQuantity}</td>
                    <td>{product.active ? 'Active' : 'Inactive'}</td>
                    <td><button type="button" onClick={() => editProduct(product)} className="mr-3 text-blue-700">Edit</button><button type="button" onClick={() => deleteProduct(product.id)} className="text-red-700">Deactivate</button></td>
                  </tr>
                ))}</tbody>
              </table>
              {products.length === 0 && <p className="mt-4 text-slate-600">No products available.</p>}
            </div>
          </section>
        </>
      )}
    </main>
  )
}

export default AdminDashboardPage
