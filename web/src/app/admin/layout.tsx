'use client';
import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { useEffect, useState } from 'react';
import {
  LayoutDashboard, Store, UtensilsCrossed, ShoppingBag,
  Users, BarChart2, LogOut, ChevronRight, Menu, X
} from 'lucide-react';

const NAV = [
  { href: '/admin',              icon: LayoutDashboard, label: 'Dashboard' },
  { href: '/admin/restaurants',  icon: Store,           label: 'Restaurants' },
  { href: '/admin/menu',         icon: UtensilsCrossed, label: 'Menu Items' },
  { href: '/admin/orders',       icon: ShoppingBag,     label: 'Orders' },
  { href: '/admin/users',        icon: Users,           label: 'Users' },
  { href: '/admin/analytics',    icon: BarChart2,       label: 'Analytics' },
];

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  const path     = usePathname();
  const router   = useRouter();
  const { user, isLoggedIn, logout } = useAuthStore();
  const [sideOpen, setSideOpen] = useState(false);
  const [hydrated, setHydrated] = useState(false);

  // Wait for Zustand to hydrate from localStorage before checking auth
  useEffect(() => {
    const t = setTimeout(() => setHydrated(true), 100);
    return () => clearTimeout(t);
  }, []);

  useEffect(() => {
    if (hydrated && !isLoggedIn) router.replace('/login');
  }, [hydrated, isLoggedIn]);

  // Show loading spinner while hydration is pending
  if (!hydrated) {
    return (
      <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'var(--bg-primary)' }}>
        <div style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '2.5rem', marginBottom: 12, animation: 'pulse 1s infinite' }}>🍽️</div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Loading Admin Panel…</p>
        </div>
        <style>{`@keyframes pulse { 0%,100%{opacity:1} 50%{opacity:0.4} }`}</style>
      </div>
    );
  }

  const handleLogout = () => { logout(); router.push('/login'); };

  const Sidebar = ({ mobile = false }: { mobile?: boolean }) => (
    <div style={{
      width: mobile ? '100%' : 240,
      background: 'var(--bg-secondary)',
      borderRight: '1px solid var(--border-color)',
      display: 'flex', flexDirection: 'column',
      height: '100%', padding: '20px 0',
      ...(mobile ? {} : { position: 'fixed', top: 0, left: 0, bottom: 0, zIndex: 50 }),
    }}>
      {/* Logo */}
      <div style={{ padding: '10px 20px 24px', borderBottom: '1px solid var(--border-color)' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 20 }}>
          <div style={{ fontSize: '1.4rem' }}>🍽️</div>
          <div>
            <p style={{ fontWeight: 800, fontSize: '0.95rem', background: 'linear-gradient(135deg,#a855f7,#7c3aed)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>BookYourOrder</p>
            <p style={{ fontSize: '0.65rem', color: 'var(--text-muted)', letterSpacing: 1, textTransform: 'uppercase' }}>Admin Panel</p>
          </div>
        </div>
        {/* Admin badge */}
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, padding: '10px 12px', background: 'rgba(124,58,237,0.1)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-color)' }}>
          <div style={{ width: 34, height: 34, borderRadius: '50%', background: 'linear-gradient(135deg,#7c3aed,#a855f7)', display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 800, fontSize: '0.9rem' }}>
            {user?.name?.charAt(0) || 'A'}
          </div>
          <div>
            <p style={{ fontSize: '0.82rem', fontWeight: 700 }}>{user?.name || 'Admin'}</p>
            <p style={{ fontSize: '0.68rem', color: 'var(--color-primary-light)' }}>ADMIN</p>
          </div>
        </div>
      </div>

      {/* Nav Links */}
      <div style={{ flex: 1, padding: '16px 10px', overflowY: 'auto' }}>
        {NAV.map(({ href, icon: Icon, label }) => {
          const active = path === href || (href !== '/admin' && path.startsWith(href));
          return (
            <Link key={href} href={href} onClick={() => setSideOpen(false)}
              style={{
                display: 'flex', alignItems: 'center', gap: 12, padding: '10px 12px',
                borderRadius: 'var(--radius-md)', marginBottom: 4, textDecoration: 'none',
                background: active ? 'rgba(124,58,237,0.2)' : 'transparent',
                color: active ? 'var(--color-primary-light)' : 'var(--text-muted)',
                borderLeft: active ? '3px solid var(--color-primary)' : '3px solid transparent',
                transition: 'all 0.2s',
                fontFamily: 'Poppins, sans-serif', fontWeight: active ? 700 : 500, fontSize: '0.88rem',
              }}>
              <Icon size={18} />
              <span style={{ flex: 1 }}>{label}</span>
              {active && <ChevronRight size={14} />}
            </Link>
          );
        })}
      </div>

      {/* Logout */}
      <div style={{ padding: '0 10px', borderTop: '1px solid var(--border-color)', paddingTop: 16 }}>
        <button onClick={handleLogout}
          style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '10px 12px', width: '100%', background: 'none', border: 'none', color: '#ef4444', cursor: 'pointer', borderRadius: 'var(--radius-md)', fontFamily: 'Poppins, sans-serif', fontWeight: 600, fontSize: '0.88rem', transition: 'background 0.2s' }}
          onMouseEnter={(e) => (e.currentTarget.style.background = 'rgba(239,68,68,0.1)')}
          onMouseLeave={(e) => (e.currentTarget.style.background = 'none')}
        >
          <LogOut size={18} /> Logout
        </button>
      </div>
    </div>
  );

  return (
    <div style={{ display: 'flex', minHeight: '100vh', background: 'var(--bg-primary)', fontFamily: 'Poppins, sans-serif' }}>
      {/* Desktop sidebar */}
      <div style={{ display: 'none' }} className="admin-sidebar-desktop">
        <Sidebar />
      </div>
      <div className="admin-sidebar-wrapper">
        <Sidebar />
      </div>

      {/* Mobile overlay sidebar */}
      {sideOpen && (
        <div style={{ position: 'fixed', inset: 0, zIndex: 200, display: 'flex' }}>
          <div style={{ position: 'absolute', inset: 0, background: 'rgba(0,0,0,0.6)', backdropFilter: 'blur(4px)' }} onClick={() => setSideOpen(false)} />
          <div style={{ position: 'relative', width: 260, zIndex: 1, background: 'var(--bg-secondary)', display: 'flex', flexDirection: 'column' }}>
            <button className="btn-ghost" onClick={() => setSideOpen(false)} style={{ position: 'absolute', top: 16, right: 16, zIndex: 2 }}>
              <X size={20} />
            </button>
            <Sidebar mobile />
          </div>
        </div>
      )}

      {/* Main content */}
      <div style={{ flex: 1, marginLeft: 240, minHeight: '100vh', display: 'flex', flexDirection: 'column' }} className="admin-main">
        {/* Top bar */}
        <div style={{ background: 'var(--bg-secondary)', borderBottom: '1px solid var(--border-color)', padding: '14px 24px', display: 'flex', alignItems: 'center', gap: 12, position: 'sticky', top: 0, zIndex: 40 }}>
          <button className="btn-ghost admin-hamburger" onClick={() => setSideOpen(true)}>
            <Menu size={22} />
          </button>
          <h1 style={{ fontSize: '1rem', fontWeight: 700, flex: 1, color: 'var(--text-primary)' }}>
            {NAV.find((n) => path === n.href || (n.href !== '/admin' && path.startsWith(n.href)))?.label || 'Admin'}
          </h1>
          <Link href="/" style={{ fontSize: '0.78rem', color: 'var(--text-muted)', textDecoration: 'none' }}>
            👁 View Customer App
          </Link>
        </div>
        <div style={{ flex: 1, padding: '24px' }}>
          {children}
        </div>
      </div>

      <style>{`
        .admin-sidebar-wrapper { display: block; }
        .admin-hamburger { display: none; }
        @media (max-width: 768px) {
          .admin-sidebar-wrapper { display: none; }
          .admin-hamburger { display: flex !important; }
          .admin-main { margin-left: 0 !important; }
        }
      `}</style>
    </div>
  );
}
