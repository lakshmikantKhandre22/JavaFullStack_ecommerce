import { Link, useNavigate } from 'react-router-dom'
import { clearAccessToken, getAccessToken, getCurrentUser } from '../utils/authStorage'

function Navbar() {
  const navigate = useNavigate()
  const loggedIn = Boolean(getAccessToken())
  const user = getCurrentUser()

  const logout = () => {
    clearAccessToken()
    navigate('/login')
  }

  return (
    <header className="border-b border-slate-200 bg-white">
      <nav className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4">
        <Link to="/" className="text-xl font-bold text-slate-900">E-Commerce</Link>
        <div className="flex items-center gap-4 text-sm font-medium">
          <Link to="/">Home</Link>
          <Link to="/products">Products</Link>
          {loggedIn && user?.role !== 'ROLE_ADMIN' && <><Link to="/wishlist">Wishlist</Link><Link to="/cart">Cart</Link><Link to="/orders">Orders</Link><Link to="/addresses">Addresses</Link></>}
          {loggedIn && user?.role === 'ROLE_ADMIN' && <Link to="/admin/dashboard">Dashboard</Link>}
          {loggedIn
            ? <>
                <Link to="/profile" title="Profile" className="flex h-9 w-9 items-center justify-center rounded-full bg-slate-900 text-sm font-bold text-white">
                  {user?.firstName?.charAt(0)?.toUpperCase() || 'U'}
                </Link>
                <button type="button" onClick={logout} className="rounded-lg border border-slate-300 px-3 py-2">Logout</button>
              </>
            : <><Link to="/login">Login</Link><Link to="/register" className="rounded-lg bg-slate-900 px-3 py-2 text-white">Register</Link></>}
        </div>
      </nav>
    </header>
  )
}

export default Navbar
