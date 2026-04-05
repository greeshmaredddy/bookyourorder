'use client';
import { useState, useEffect } from 'react';
import { restaurantApi, orderApi } from '@/lib/api';
import { mockRestaurants } from '@/lib/mockData';
import Link from 'next/link';
import { TrendingUp, Store, ShoppingBag, Users, ChevronRight, Clock, AlertCircle } from 'lucide-react';

const MOCK_STATS = {
  totalRestaurants: 6, activeRestaurants: 5, totalOrders: 238,
  todayOrders: 18, totalRevenue: 184500, todayRevenue: 12400, totalUsers: 142,
};

const MOCK_RECENT_ORDERS = [
  { id: 101, restaurantName: 'Spice Garden', customerName: 'Rahul S.', amount: 530, status: 'PREPARING', time: '2 min ago' },
  { id: 102, restaurantName: 'Dragon Wok',  customerName: 'Priya M.', amount: 280, status: 'READY_TO_PICK', time: '5 min ago' },
  { id: 103, restaurantName: 'Café Mocha',  customerName: 'Arjun K.', amount: 160, status: 'CONFIRMED', time: '8 min ago' },
  { id: 104, restaurantName: 'Sushi House', customerName: 'Sneha R.', amount: 920, status: 'DELIVERED', time: '12 min ago' },
  { id: 105, restaurantName: 'Pizza Republic', customerName: 'Mohit T.', amount: 650, status: 'ACCEPTED', time: '15 min ago' },
];

const STATUS_COLOR: Record<string, string> = {
  ACCEPTED: '#60a5fa', CONFIRMED: '#818cf8', PREPARING: '#f59e0b',
  READY_TO_PICK: '#10b981', DELIVERED: '#a855f7', CANCELLED: '#ef4444',
};

export default function AdminDashboard() {
  const [stats, setStats] = useState(MOCK_STATS);
  const [restaurants, setRestaurants] = useState<typeof mockRestaurants>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => { fetchData(); }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const res = await restaurantApi.listActive();
      const data = res.data?.data || res.data;
      if (Array.isArray(data)) {
        setRestaurants(data);
        setStats((s) => ({ ...s, activeRestaurants: data.length }));
      } else {
        setRestaurants(mockRestaurants);
      }
    } catch {
      setRestaurants(mockRestaurants);
    } finally {
      setLoading(false);
    }
  };

  const STAT_CARDS = [
    { label: 'Total Restaurants', value: stats.activeRestaurants, icon: Store, color: '#7c3aed', sub: '+1 this month' },
    { label: "Today's Orders",   value: stats.todayOrders,       icon: ShoppingBag, color: '#0ea5e9', sub: `${stats.totalOrders} total` },
    { label: "Today's Revenue",  value: `₹${stats.todayRevenue.toLocaleString()}`, icon: TrendingUp, color: '#10b981', sub: `₹${(stats.totalRevenue/1000).toFixed(0)}k total` },
    { label: 'Total Users',      value: stats.totalUsers,         icon: Users, color: '#f59e0b', sub: '+8 this week' },
  ];

  return (
    <div>
      {/* Greeting */}
      <div style={{ marginBottom: 24 }}>
        <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>Good morning! 👋</h2>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', marginTop: 4 }}>
          Here's an overview of BookYourOrder today — {new Date().toLocaleDateString('en-IN', { weekday: 'long', day: 'numeric', month: 'long' })}
        </p>
      </div>

      {/* Stat Cards */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: 16, marginBottom: 28 }}>
        {STAT_CARDS.map(({ label, value, icon: Icon, color, sub }) => (
          <div key={label} className="card" style={{ padding: '20px', transition: 'transform 0.2s' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
              <div>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.78rem', fontWeight: 600, textTransform: 'uppercase', letterSpacing: 0.5, marginBottom: 8 }}>{label}</p>
                <p style={{ fontSize: '1.8rem', fontWeight: 800, color: 'var(--text-primary)' }}>{value}</p>
                <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 4 }}>{sub}</p>
              </div>
              <div style={{ width: 44, height: 44, borderRadius: 'var(--radius-md)', background: `${color}20`, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Icon size={22} color={color} />
              </div>
            </div>
            {/* Progress bar */}
            <div style={{ marginTop: 16, height: 3, background: 'var(--border-color)', borderRadius: 2 }}>
              <div style={{ height: '100%', width: '65%', background: color, borderRadius: 2 }} />
            </div>
          </div>
        ))}
      </div>

      {/* Grid: Recent Orders + Top Restaurants */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 340px', gap: 20 }}>
        {/* Recent Orders */}
        <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
          <div style={{ padding: '18px 20px', borderBottom: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <Clock size={18} color="var(--color-primary-light)" />
              <p style={{ fontWeight: 700 }}>Recent Orders</p>
            </div>
            <Link href="/admin/orders" style={{ fontSize: '0.78rem', color: 'var(--color-primary-light)', textDecoration: 'none', display: 'flex', alignItems: 'center', gap: 4 }}>
              View all <ChevronRight size={14} />
            </Link>
          </div>
          <div>
            {MOCK_RECENT_ORDERS.map((order, i) => (
              <div key={order.id} style={{ display: 'flex', alignItems: 'center', gap: 14, padding: '14px 20px', borderBottom: i < MOCK_RECENT_ORDERS.length - 1 ? '1px solid var(--border-color)' : 'none' }}>
                <div style={{ width: 36, height: 36, borderRadius: 'var(--radius-md)', background: 'var(--bg-secondary)', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '1rem', flexShrink: 0 }}>
                  🧾
                </div>
                <div style={{ flex: 1 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <p style={{ fontWeight: 600, fontSize: '0.88rem' }}>#{order.id} · {order.customerName}</p>
                    <p style={{ fontWeight: 700, fontSize: '0.88rem' }}>₹{order.amount}</p>
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 3 }}>
                    <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{order.restaurantName}</p>
                    <span style={{ fontSize: '0.7rem', fontWeight: 700, color: STATUS_COLOR[order.status] }}>● {order.status.replace('_', ' ')}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Top Restaurants */}
        <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
          <div style={{ padding: '18px 20px', borderBottom: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <Store size={18} color="var(--color-primary-light)" />
              <p style={{ fontWeight: 700 }}>Restaurants</p>
            </div>
            <Link href="/admin/restaurants" style={{ fontSize: '0.78rem', color: 'var(--color-primary-light)', textDecoration: 'none', display: 'flex', alignItems: 'center', gap: 4 }}>
              Manage <ChevronRight size={14} />
            </Link>
          </div>
          {loading ? (
            <div style={{ padding: 20 }}>
              {[1,2,3,4].map((i) => <div key={i} className="skeleton" style={{ height: 48, marginBottom: 10, borderRadius: 'var(--radius-md)' }} />)}
            </div>
          ) : (
            <div>
              {(restaurants.slice(0, 6) as typeof mockRestaurants).map((r, i) => (
                <div key={r.id} style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '12px 20px', borderBottom: '1px solid var(--border-color)' }}>
                  <img src={r.images?.[0]?.url || ''} onError={(e) => { (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=100'; }} alt={r.name} style={{ width: 38, height: 38, borderRadius: 'var(--radius-md)', objectFit: 'cover', flexShrink: 0 }} />
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <p style={{ fontWeight: 600, fontSize: '0.84rem', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{r.name}</p>
                    <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>{r.city} · ⭐ {r.rating}</p>
                  </div>
                  <div style={{ width: 8, height: 8, borderRadius: '50%', background: r.isActive ? '#10b981' : '#ef4444', flexShrink: 0 }} title={r.isActive ? 'Active' : 'Inactive'} />
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Alert: Active orders needing attention */}
      <div style={{ marginTop: 20, padding: '16px 20px', background: 'rgba(245,158,11,0.08)', borderRadius: 'var(--radius-lg)', border: '1px solid rgba(245,158,11,0.25)', display: 'flex', alignItems: 'center', gap: 12 }}>
        <AlertCircle size={20} color="#f59e0b" />
        <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
          <strong style={{ color: '#f59e0b' }}>3 orders</strong> have been in PREPARING status for over 20 minutes.
          <Link href="/admin/orders" style={{ color: 'var(--color-primary-light)', marginLeft: 8, textDecoration: 'none', fontWeight: 600 }}>Review →</Link>
        </p>
      </div>
    </div>
  );
}
