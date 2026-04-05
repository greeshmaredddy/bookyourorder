'use client';
import { TrendingUp, ShoppingBag, Store, Users } from 'lucide-react';

const HOURLY = [2,4,8,12,6,10,16,22,28,32,24,18,14,20,26,34,28,22,16,12,8,6,4,2];
const DAILY  = [120,145,98,180,210,195,230];
const TOP_RESTAURANTS = [
  { name: 'Spice Garden', orders: 68, revenue: 48200, pct: 90 },
  { name: 'Sushi House',  orders: 42, revenue: 62400, pct: 70 },
  { name: 'Pizza Republic',orders: 55, revenue: 39100, pct: 80 },
  { name: 'Dragon Wok',   orders: 38, revenue: 22800, pct: 58 },
  { name: 'Café Mocha',   orders: 35, revenue: 18500, pct: 52 },
];

export default function AdminAnalyticsPage() {
  const maxHourly = Math.max(...HOURLY);
  const maxDaily  = Math.max(...DAILY);
  const DAYS = ['Mon','Tue','Wed','Thu','Fri','Sat','Sun'];

  return (
    <div>
      {/* Summary */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: 16, marginBottom: 28 }}>
        {[
          { label: 'This Week Orders',  value: '238', change: '+12%', icon: ShoppingBag, color: '#7c3aed' },
          { label: 'This Week Revenue', value: '₹1.84L', change: '+8%', icon: TrendingUp, color: '#10b981' },
          { label: 'Active Restaurants',value: '6',   change: 'stable', icon: Store, color: '#0ea5e9' },
          { label: 'New Users',         value: '18',  change: '+3 today', icon: Users, color: '#f59e0b' },
        ].map(({ label, value, change, icon: Icon, color }) => (
          <div key={label} className="card" style={{ padding: '18px 20px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 12 }}>
              <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: 0.5, fontWeight: 600 }}>{label}</p>
              <Icon size={18} color={color} />
            </div>
            <p style={{ fontSize: '1.6rem', fontWeight: 800 }}>{value}</p>
            <p style={{ fontSize: '0.72rem', color: '#10b981', marginTop: 4 }}>↑ {change}</p>
          </div>
        ))}
      </div>

      {/* Charts row */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, marginBottom: 24 }}>
        {/* Hourly Orders Chart */}
        <div className="card" style={{ padding: '20px' }}>
          <p style={{ fontWeight: 700, marginBottom: 16 }}>Orders by Hour (Today)</p>
          <div style={{ display: 'flex', alignItems: 'flex-end', gap: 4, height: 120 }}>
            {HOURLY.map((val, i) => (
              <div key={i} style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 3 }}>
                <div style={{ width: '100%', background: `linear-gradient(to top, var(--color-primary), var(--color-primary-light))`, borderRadius: '3px 3px 0 0', height: `${(val / maxHourly) * 100}%`, transition: 'height 0.5s', minHeight: 3 }} title={`${val} orders`} />
                {i % 4 === 0 && <span style={{ fontSize: '0.55rem', color: 'var(--text-muted)', whiteSpace: 'nowrap' }}>{String(i).padStart(2,'0')}h</span>}
              </div>
            ))}
          </div>
        </div>

        {/* Daily Revenue Chart */}
        <div className="card" style={{ padding: '20px' }}>
          <p style={{ fontWeight: 700, marginBottom: 16 }}>Revenue This Week (₹00s)</p>
          <div style={{ display: 'flex', alignItems: 'flex-end', gap: 8, height: 120 }}>
            {DAILY.map((val, i) => (
              <div key={i} style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 4 }}>
                <div style={{ width: '100%', background: i === 6 ? 'linear-gradient(to top,#10b981,#34d399)' : 'linear-gradient(to top,#0ea5e9,#38bdf8)', borderRadius: '4px 4px 0 0', height: `${(val / maxDaily) * 100}%`, transition: 'height 0.5s' }} />
                <span style={{ fontSize: '0.6rem', color: 'var(--text-muted)' }}>{DAYS[i]}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Top Restaurants */}
      <div className="card" style={{ padding: '20px' }}>
        <p style={{ fontWeight: 700, marginBottom: 20 }}>Top Performing Restaurants</p>
        {TOP_RESTAURANTS.map((r) => (
          <div key={r.name} style={{ marginBottom: 18 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
              <p style={{ fontWeight: 600, fontSize: '0.88rem' }}>{r.name}</p>
              <div style={{ display: 'flex', gap: 16 }}>
                <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{r.orders} orders</span>
                <span style={{ fontSize: '0.8rem', fontWeight: 700, color: '#10b981' }}>₹{r.revenue.toLocaleString()}</span>
              </div>
            </div>
            <div style={{ height: 6, background: 'var(--border-color)', borderRadius: 3 }}>
              <div style={{ height: '100%', width: `${r.pct}%`, background: 'linear-gradient(to right, var(--color-primary), var(--color-primary-light))', borderRadius: 3, transition: 'width 0.8s' }} />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
