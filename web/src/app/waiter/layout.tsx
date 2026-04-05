'use client';
import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { useEffect, useState } from 'react';
import { ClipboardList, CheckCircle, Bell, LogOut, User } from 'lucide-react';

const NAV = [
  { href: '/waiter',         icon: ClipboardList, label: 'Live Orders' },
  { href: '/waiter/history', icon: CheckCircle,   label: 'Completed' },
];

export default function WaiterLayout({ children }: { children: React.ReactNode }) {
  const path   = usePathname();
  const router = useRouter();
  const { user, isLoggedIn, logout } = useAuthStore();
  const [hydrated, setHydrated] = useState(true);

  useEffect(() => {
    const t = setTimeout(() => {
      if (!isLoggedIn) router.replace('/login');
    }, 100);
    return () => clearTimeout(t);
  }, [isLoggedIn]);

  return (
    <div style={{ maxWidth: 640, margin: '0 auto', minHeight: '100vh', background: 'var(--bg-primary)', fontFamily: 'Poppins, sans-serif', position: 'relative' }}>
      {/* Top Header */}
      <div style={{ background: 'var(--bg-secondary)', borderBottom: '1px solid var(--border-color)', padding: '14px 20px', position: 'sticky', top: 0, zIndex: 50 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <div style={{ fontSize: '1.4rem' }}>🧑‍🍳</div>
            <div>
              <p style={{ fontWeight: 800, fontSize: '0.95rem' }}>Waiter Mode</p>
              <p style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>{user?.name || 'Waiter'}</p>
            </div>
          </div>
          <div style={{ display: 'flex', gap: 6 }}>
            <button className="btn-ghost" style={{ padding: 8, background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', position: 'relative' }}>
              <Bell size={18} color="var(--text-muted)" />
              <div style={{ position: 'absolute', top: 4, right: 4, width: 8, height: 8, borderRadius: '50%', background: '#ef4444' }} />
            </button>
            <button className="btn-ghost" style={{ padding: 8, background: 'var(--bg-card)', borderRadius: 'var(--radius-md)' }} onClick={() => { logout(); router.push('/login'); }}>
              <LogOut size={18} color="#ef4444" />
            </button>
          </div>
        </div>

        {/* Tab Nav */}
        <div style={{ display: 'flex', gap: 0, marginTop: 14, background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', padding: 4 }}>
          {NAV.map(({ href, icon: Icon, label }) => {
            const active = path === href;
            return (
              <Link key={href} href={href}
                style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8, padding: '8px 0', borderRadius: 8, textDecoration: 'none', background: active ? 'var(--color-primary)' : 'transparent', color: active ? '#fff' : 'var(--text-muted)', fontWeight: 700, fontSize: '0.85rem', transition: 'all 0.2s', fontFamily: 'Poppins, sans-serif' }}>
                <Icon size={16} /> {label}
              </Link>
            );
          })}
        </div>
      </div>

      <div style={{ padding: '16px', paddingBottom: 40 }}>
        {children}
      </div>
    </div>
  );
}
