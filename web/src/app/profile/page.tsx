'use client';
import { useAuthStore } from '@/store/authStore';
import { useRouter } from 'next/navigation';
import { BottomNav } from '@/components/BottomNav';
import { User, Phone, LogOut, ShoppingBag, ChevronRight, Shield } from 'lucide-react';

export default function ProfilePage() {
  const router  = useRouter();
  const { user, logout } = useAuthStore();

  const handleLogout = () => { logout(); router.push('/login'); };

  const MENU = [
    { icon: ShoppingBag, label: 'My Orders', sub: 'View order history', onClick: () => router.push('/orders') },
    { icon: Shield,      label: 'Privacy Policy', sub: 'How we use your data', onClick: () => {} },
  ];

  return (
    <div className="page-content" style={{ padding: '0 16px' }}>
      <h1 style={{ fontSize: '1.3rem', fontWeight: 800, paddingTop: 28, marginBottom: 24 }}>Profile</h1>

      {/* Avatar card */}
      <div className="card" style={{ padding: '24px 16px', marginBottom: 20, display: 'flex', alignItems: 'center', gap: 16 }}>
        <div style={{
          width: 64, height: 64, borderRadius: '50%',
          background: 'linear-gradient(135deg, var(--color-primary), var(--color-primary-light))',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          fontSize: '1.5rem', fontWeight: 800, flexShrink: 0,
        }}>
          {user?.name?.charAt(0)?.toUpperCase() || '👤'}
        </div>
        <div>
          <p style={{ fontWeight: 700, fontSize: '1.1rem' }}>{user?.name || 'Guest'}</p>
          <div style={{ display: 'flex', alignItems: 'center', gap: 6, color: 'var(--text-muted)', fontSize: '0.82rem', marginTop: 3 }}>
            <Phone size={13} /> {user?.phoneNumber || 'Not logged in'}
          </div>
          <span className="badge badge-purple" style={{ marginTop: 6 }}>{user?.role || 'CUSTOMER'}</span>
        </div>
      </div>

      {/* Menu items */}
      <div className="card" style={{ padding: '4px 0', marginBottom: 20 }}>
        {MENU.map(({ icon: Icon, label, sub, onClick }) => (
          <button key={label} onClick={onClick} style={{
            width: '100%', display: 'flex', alignItems: 'center', gap: 14, padding: '16px',
            background: 'none', border: 'none', cursor: 'pointer', borderBottom: '1px solid var(--border-color)',
            textAlign: 'left', fontFamily: 'Poppins, sans-serif',
          }}>
            <div style={{ width: 40, height: 40, borderRadius: 'var(--radius-md)', background: 'var(--bg-secondary)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <Icon size={20} color="var(--color-primary-light)" />
            </div>
            <div style={{ flex: 1 }}>
              <p style={{ color: 'var(--text-primary)', fontWeight: 600, fontSize: '0.9rem' }}>{label}</p>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.75rem', marginTop: 2 }}>{sub}</p>
            </div>
            <ChevronRight size={16} color="var(--text-muted)" />
          </button>
        ))}
      </div>

      {/* Logout */}
      <button onClick={handleLogout} className="btn-secondary" style={{ borderColor: '#ef4444', color: '#ef4444', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8 }}>
        <LogOut size={18} /> Logout
      </button>

      <p style={{ textAlign: 'center', color: 'var(--text-disabled)', fontSize: '0.75rem', marginTop: 28 }}>
        BookYourOrder v1.0 · Dine Without the Wait
      </p>

      <BottomNav />
    </div>
  );
}
