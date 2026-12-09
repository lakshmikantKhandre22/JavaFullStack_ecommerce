import { Link } from 'react-router-dom'
// To navigate between pages without refreshing the browser, we use React Router DOM. The Link component is used to create links to different routes in the application.


// this is the home page of the ecommerce website.
//It contains a hero section with a call to action and a section that highlights some features of the website.
//The hero section has a heading, a paragraph, and a button that links to the products page.
//The features section has three cards that describe the features of the website.

// Javascript functional component because it returns JSX (UI).

function HomePage() {

  return (
    <main>
      <section className="mx-auto grid max-w-7xl items-center gap-8 px-4 py-16 md:grid-cols-2">
        <div>
          <p className="font-semibold text-blue-700">Simple online shopping</p>
          <h1 className="mt-3 text-5xl font-bold leading-tight text-slate-900">Find products you love</h1>
          <p className="mt-5 max-w-xl text-lg text-slate-600">
            Browse electronics, fashion, home essentials, sports gear and books.
          </p>
          <Link to="/products" className="mt-7 inline-block rounded-lg bg-slate-900 px-6 py-3 font-medium text-white">
            Shop now
          </Link>
        </div>
        <div className="flex h-72 items-center justify-center rounded-2xl bg-slate-100 text-8xl">
          🛒
        </div>
      </section>

      <section className="border-t border-slate-200 bg-slate-50">
        <div className="mx-auto grid max-w-7xl gap-4 px-4 py-10 sm:grid-cols-3">
          <div className="rounded-xl bg-white p-5"><h2 className="font-semibold">Secure login</h2><p className="mt-2 text-sm text-slate-600">JWT-based customer authentication.</p></div>
          <div className="rounded-xl bg-white p-5"><h2 className="font-semibold">Easy shopping</h2><p className="mt-2 text-sm text-slate-600">Search, filter, wishlist and manage your cart.</p></div>
          <div className="rounded-xl bg-white p-5"><h2 className="font-semibold">Saved addresses</h2><p className="mt-2 text-sm text-slate-600">Manage shipping and billing details.</p></div>
        </div>
      </section>
    </main>
  )
}

export default HomePage
