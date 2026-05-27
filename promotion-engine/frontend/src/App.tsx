import { Link, Route, Routes } from 'react-router-dom';
import OrderPage from './pages/OrderPage';
import PromotionsPage from './pages/PromotionsPage';
import AdminPromotionsPage from './pages/AdminPromotionsPage';

function App() {
  return (
    <div className="min-h-screen bg-cream text-slate-900">
      <div className="absolute inset-0 -z-10 bg-gradient-to-br from-amber-50 via-white to-sky-100" />
      <header className="border-b border-slate-200/80 backdrop-blur">
        <nav className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-6 py-5">
          <div className="flex flex-col">
            <span className="text-xs font-semibold uppercase tracking-[0.3em] text-slate-400">
              Promotion Engine
            </span>
            <span className="font-display text-2xl text-slate-900">Order Pricing Lab</span>
          </div>
          <div className="flex items-center gap-6 text-sm font-semibold">
            <Link to="/" className="text-slate-900 hover:text-slate-700">
              Order Builder
            </Link>
            <Link to="/promotions" className="text-slate-600 hover:text-slate-900">
              Promotions
            </Link>
            <Link to="/admin/promotions" className="text-slate-600 hover:text-slate-900">
              Admin
            </Link>
          </div>
        </nav>
      </header>
      <main className="mx-auto max-w-6xl px-6 py-8">
        <Routes>
          <Route path="/" element={<OrderPage />} />
          <Route path="/promotions" element={<PromotionsPage />} />
          <Route path="/admin/promotions" element={<AdminPromotionsPage />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
