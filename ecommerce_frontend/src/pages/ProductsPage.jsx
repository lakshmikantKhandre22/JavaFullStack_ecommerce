import { useEffect, useState } from 'react'
import api from '../services/api'
import ProductCard from '../components/ProductCard'


// JavaScript logic (data management, API calls, functions, state).

//React component because it returns JSX (UI).

function ProductsPage() {
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [search, setSearch] = useState('')
  const [categoryId, setCategoryId] = useState('')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [sort, setSort] = useState('newest')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')


  useEffect(() => {
    api.get('/api/categories')
      .then((response) => setCategories(response.data))
      .catch(() => setCategories([]))
  }, [])

  useEffect(() => {
    const loadProducts = async () => {
      setLoading(true)
      setError('')

      try {
        const response = await api.get('/api/products', {
          params: {
            search: search || undefined,
            categoryId: categoryId || undefined,
            minPrice: minPrice || undefined,
            maxPrice: maxPrice || undefined,
            sort,
            page,
            size: 8,
          },
        })

        setProducts(response.data.content)
        setTotalPages(response.data.totalPages)
      } catch (requestError) {
        setError(requestError.response?.data?.error || 'Unable to load products')
      } finally {
        setLoading(false)
      }
    }

    loadProducts()
  }, [search, categoryId, minPrice, maxPrice, sort, page])


// Function to reset all filters to their default values. It sets the search, categoryId, minPrice, maxPrice, sort, and page state variables back to their initial values. This function is called when the user clicks the "Clear filters" button.

  const resetFilters = () => {
    setSearch('')
    setCategoryId('')
    setMinPrice('')
    setMaxPrice('')
    setSort('newest')
    setPage(0)
  }


// JSX (UI that users see on the webpage).

  return (
    <main className="mx-auto min-h-screen max-w-7xl px-4 py-8">
      <h1 className="text-3xl font-bold text-slate-900">Products</h1>

      <section className="mt-6 grid gap-3 rounded-xl border border-slate-200 bg-slate-50 p-4 md:grid-cols-5">
        <input value={search} onChange={(event) => { setSearch(event.target.value); setPage(0) }} placeholder="Search products" className="rounded-lg border border-slate-300 px-3 py-2" />
        <select value={categoryId} onChange={(event) => { setCategoryId(event.target.value); setPage(0) }} className="rounded-lg border border-slate-300 px-3 py-2">
          <option value="">All categories</option>
          {categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}
        </select>
        <input type="number" min="0" value={minPrice} onChange={(event) => { setMinPrice(event.target.value); setPage(0) }} placeholder="Minimum price" className="rounded-lg border border-slate-300 px-3 py-2" />
        <input type="number" min="0" value={maxPrice} onChange={(event) => { setMaxPrice(event.target.value); setPage(0) }} placeholder="Maximum price" className="rounded-lg border border-slate-300 px-3 py-2" />
        <select value={sort} onChange={(event) => { setSort(event.target.value); setPage(0) }} className="rounded-lg border border-slate-300 px-3 py-2">
          <option value="newest">Newest</option>
          <option value="priceAsc">Price: Low to High</option>
          <option value="priceDesc">Price: High to Low</option>
        </select>
      </section>

      <div className="mt-4 flex justify-end">
        <button onClick={resetFilters} className="text-sm font-medium text-blue-700">Clear filters</button>
      </div>

      {loading && <p className="mt-8 text-slate-600">Loading products...</p>}
      {error && <p className="mt-8 rounded-lg bg-red-50 p-3 text-red-700">{error}</p>}
      {!loading && !error && products.length === 0 && <p className="mt-8 text-slate-600">No products found.</p>}

      <section className="mt-6 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
        {products.map((product) => <ProductCard key={product.id} product={product} />)}
      </section>

      {totalPages > 1 && (
        <nav className="mt-8 flex items-center justify-center gap-3" aria-label="Pagination">
          <button disabled={page === 0} onClick={() => setPage((current) => current - 1)} className="rounded-lg border border-slate-300 px-4 py-2 disabled:opacity-40">Previous</button>
          <span className="text-sm text-slate-600">Page {page + 1} of {totalPages}</span>
          <button disabled={page + 1 >= totalPages} onClick={() => setPage((current) => current + 1)} className="rounded-lg border border-slate-300 px-4 py-2 disabled:opacity-40">Next</button>
        </nav>
      )}
    </main>
  )
}

export default ProductsPage
