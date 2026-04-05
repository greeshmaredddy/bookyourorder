'use client';
import { useState } from 'react';
import { Search, Phone, Shield } from 'lucide-react';

const MOCK_USERS = Array.from({ length: 16 }, (_, i) => ({
  id: i + 1,
  name: ['Rahul Sharma', 'Priya Mehta', 'Arjun Kumar', 'Sneha Reddy', 'Mohit Tiwari', 'Kavya Lal', 'Rohan Gupta', 'Anjali Singh'][i % 8],
  phoneNumber: `+9198765${String(43000 + i).slice(-5)}`,
  role: i === 0 ? 'ADMIN' : i < 3 ? 'WAITER' : 'CUSTOMER',
  createdAt: new Date(Date.now() - i * 86400000 * 7).toISOString(),
  orderCount: Math.floor(Math.random() * 20),
}));

const ROLE_COLOR: Record<string, string> = { ADMIN: '#ef4444', WAITER: '#0ea5e9', CUSTOMER: '#10b981' };

export default function AdminUsersPage() {
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState('ALL');

  const filtered = MOCK_USERS.filter((u) => {
    const match = !search || u.name.toLowerCase().includes(search.toLowerCase()) || u.phoneNumber.includes(search);
    return match && (roleFilter === 'ALL' || u.role === roleFilter);
  });

  return (
    <div>
      <div style={{ display: 'flex', gap: 12, marginBottom: 20, flexWrap: 'wrap' }}>
        <div style={{ position: 'relative', flex: 1, minWidth: 200 }}>
          <Search size={16} style={{ position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
          <input className="input-field" placeholder="Search users..." value={search} onChange={(e) => setSearch(e.target.value)} style={{ paddingLeft: 38, height: 42 }} />
        </div>
        {['ALL', 'CUSTOMER', 'WAITER', 'ADMIN'].map((r) => (
          <button key={r} onClick={() => setRoleFilter(r)}
            style={{ padding: '8px 16px', borderRadius: 'var(--radius-full)', border: `1.5px solid ${roleFilter === r ? (ROLE_COLOR[r] || 'var(--color-primary)') : 'var(--border-color)'}`, background: roleFilter === r ? `${ROLE_COLOR[r] || 'var(--color-primary)'}20` : 'transparent', color: roleFilter === r ? (ROLE_COLOR[r] || 'var(--color-primary-light)') : 'var(--text-muted)', cursor: 'pointer', fontFamily: 'Poppins,sans-serif', fontWeight: 700, fontSize: '0.78rem' }}>
            {r} ({MOCK_USERS.filter((u) => r === 'ALL' || u.role === r).length})
          </button>
        ))}
      </div>

      <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr style={{ background: 'var(--bg-secondary)' }}>
              {['#', 'Name', 'Phone', 'Role', 'Orders', 'Joined', 'Actions'].map((h) => (
                <th key={h} style={{ padding: '12px 16px', textAlign: 'left', fontSize: '0.7rem', fontWeight: 700, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: 0.5, borderBottom: '1px solid var(--border-color)' }}>{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {filtered.map((user) => (
              <tr key={user.id} style={{ borderBottom: '1px solid var(--border-color)' }}
                onMouseEnter={(e) => { e.currentTarget.style.background = 'rgba(124,58,237,0.04)'; }}
                onMouseLeave={(e) => { e.currentTarget.style.background = 'transparent'; }}>
                <td style={{ padding: '12px 16px', fontSize: '0.82rem', color: 'var(--text-muted)' }}>{user.id}</td>
                <td style={{ padding: '12px 16px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                    <div style={{ width: 34, height: 34, borderRadius: '50%', background: 'linear-gradient(135deg,var(--color-primary),var(--color-primary-light))', display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 700, fontSize: '0.85rem', flexShrink: 0 }}>
                      {user.name.charAt(0)}
                    </div>
                    <span style={{ fontWeight: 600, fontSize: '0.88rem' }}>{user.name}</span>
                  </div>
                </td>
                <td style={{ padding: '12px 16px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                    <Phone size={13} /> {user.phoneNumber}
                  </div>
                </td>
                <td style={{ padding: '12px 16px' }}>
                  <span className="badge" style={{ background: `${ROLE_COLOR[user.role]}20`, color: ROLE_COLOR[user.role], border: `1px solid ${ROLE_COLOR[user.role]}40` }}>
                    <Shield size={10} /> {user.role}
                  </span>
                </td>
                <td style={{ padding: '12px 16px', fontSize: '0.85rem', fontWeight: 600 }}>{user.orderCount}</td>
                <td style={{ padding: '12px 16px', fontSize: '0.78rem', color: 'var(--text-muted)' }}>{new Date(user.createdAt).toLocaleDateString()}</td>
                <td style={{ padding: '12px 16px' }}>
                  <button style={{ fontSize: '0.72rem', padding: '4px 12px', borderRadius: 'var(--radius-full)', border: '1px solid var(--border-color)', background: 'none', color: 'var(--text-muted)', cursor: 'pointer', fontFamily: 'Poppins,sans-serif' }}>
                    View
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
