'use client';
import { useState, useEffect } from 'react';
import { restaurantApi } from '@/lib/api';
import { mockRestaurants } from '@/lib/mockData';
import { Search, Plus, Star, Wifi, Car, Edit2, Trash2, ToggleLeft, ToggleRight, Eye } from 'lucide-react';
import Link from 'next/link';
import toast from 'react-hot-toast';

type Restaurant = typeof mockRestaurants[0] & { isActive?: boolean };

export default function AdminRestaurantsPage() {
  const [restaurants, setRestaurants] = useState<Restaurant[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState<'all' | 'active' | 'inactive'>('all');

  useEffect(() => { fetchData(); }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const res = await restaurantApi.listActive();
      const data = res.data?.data || res.data;
      setRestaurants(Array.isArray(data) ? data : mockRestaurants);
    } catch {
      setRestaurants(mockRestaurants as Restaurant[]);
    } finally {
      setLoading(false);
    }
  };

  const toggleActive = async (r: Restaurant) => {
    try {
      setRestaurants((prev) => prev.map((x) => x.id === r.id ? { ...x, isActive: !x.isActive } : x));
      toast.success(`${r.name} ${r.isActive ? 'deactivated' : 'activated'}`);
    } catch {
      toast.error('Failed to update status');
    }
  };

  const filtered = restaurants.filter((r) => {
    const match = !search || r.name.toLowerCase().includes(search.toLowerCase()) || r.city?.toLowerCase().includes(search.toLowerCase());
    const status = filter === 'all' || (filter === 'active' ? r.isActive !== false : r.isActive === false);
    return match && status;
  });

  const DIET_COLOR = { Veg: '#10b981', 'Non-Veg': '#ef4444', Both: '#f59e0b' };

  return (
    <div>
      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20, flexWrap: 'wrap', gap: 12 }}>
        <div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{filtered.length} restaurants found</p>
        </div>
        <button className="btn-primary" style={{ width: 'auto', padding: '10px 20px', gap: 6 }}>
          <Plus size={16} /> Add Restaurant
        </button>
      </div>

      {/* Filters row */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 20, flexWrap: 'wrap' }}>
        <div style={{ position: 'relative', flex: 1, minWidth: 200 }}>
          <Search size={16} style={{ position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
          <input className="input-field" placeholder="Search restaurants..." value={search} onChange={(e) => setSearch(e.target.value)} style={{ paddingLeft: 38, height: 42 }} />
        </div>
        {(['all', 'active', 'inactive'] as const).map((f) => (
          <button key={f} onClick={() => setFilter(f)}
            style={{ padding: '8px 18px', borderRadius: 'var(--radius-full)', border: `1.5px solid ${filter === f ? 'var(--color-primary)' : 'var(--border-color)'}`, background: filter === f ? 'rgba(124,58,237,0.15)' : 'transparent', color: filter === f ? 'var(--color-primary-light)' : 'var(--text-muted)', cursor: 'pointer', fontFamily: 'Poppins, sans-serif', fontWeight: 600, fontSize: '0.82rem', textTransform: 'capitalize' }}>
            {f}
          </button>
        ))}
      </div>

      {/* Table */}
      <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
        <div style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', minWidth: 700 }}>
            <thead>
              <tr style={{ background: 'var(--bg-secondary)' }}>
                {['Restaurant', 'City', 'Cuisine', 'Diet', 'Rating', 'Service', 'Status', 'Actions'].map((h) => (
                  <th key={h} style={{ padding: '12px 16px', textAlign: 'left', fontSize: '0.72rem', fontWeight: 700, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: 0.5, borderBottom: '1px solid var(--border-color)', whiteSpace: 'nowrap' }}>{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {loading ? (
                Array.from({ length: 5 }).map((_, i) => (
                  <tr key={i}>
                    <td colSpan={8} style={{ padding: '12px 16px' }}>
                      <div className="skeleton" style={{ height: 36, borderRadius: 'var(--radius-md)' }} />
                    </td>
                  </tr>
                ))
              ) : filtered.map((r) => (
                <tr key={r.id} style={{ borderBottom: '1px solid var(--border-color)', transition: 'background 0.15s' }}
                  onMouseEnter={(e) => { e.currentTarget.style.background = 'rgba(124,58,237,0.05)'; }}
                  onMouseLeave={(e) => { e.currentTarget.style.background = 'transparent'; }}>
                  {/* Restaurant */}
                  <td style={{ padding: '12px 16px' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                      <img src={r.images?.[0]?.url} onError={(e) => { (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=60'; }} alt="" style={{ width: 36, height: 36, borderRadius: 8, objectFit: 'cover', flexShrink: 0 }} />
                      <div>
                        <p style={{ fontWeight: 700, fontSize: '0.88rem' }}>{r.name}</p>
                        <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>{r.address?.slice(0, 25)}...</p>
                      </div>
                    </div>
                  </td>
                  <td style={{ padding: '12px 16px', fontSize: '0.85rem', color: 'var(--text-secondary)' }}>{r.city}</td>
                  <td style={{ padding: '12px 16px', fontSize: '0.8rem', color: 'var(--text-muted)', maxWidth: 140 }}>
                    {(Array.isArray(r.cuisineTypes) ? r.cuisineTypes : []).slice(0,2).join(', ')}
                  </td>
                  <td style={{ padding: '12px 16px' }}>
                    <span style={{ fontSize: '0.75rem', fontWeight: 700, color: DIET_COLOR[r.dietType as keyof typeof DIET_COLOR] ?? 'var(--text-muted)' }}>● {r.dietType}</span>
                  </td>
                  <td style={{ padding: '12px 16px' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
                      <Star size={13} fill="#f59e0b" color="#f59e0b" />
                      <span style={{ fontWeight: 700, fontSize: '0.85rem' }}>{r.rating}</span>
                    </div>
                  </td>
                  <td style={{ padding: '12px 16px', fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                    {r.serviceType?.replace('_', ' ')}
                  </td>
                  <td style={{ padding: '12px 16px' }}>
                    <button onClick={() => toggleActive(r)} style={{ background: 'none', border: 'none', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 6 }}>
                      {r.isActive !== false
                        ? <ToggleRight size={24} color="#10b981" />
                        : <ToggleLeft size={24} color="#ef4444" />}
                      <span style={{ fontSize: '0.75rem', color: r.isActive !== false ? '#10b981' : '#ef4444', fontWeight: 600, fontFamily: 'Poppins,sans-serif' }}>
                        {r.isActive !== false ? 'Active' : 'Inactive'}
                      </span>
                    </button>
                  </td>
                  <td style={{ padding: '12px 16px' }}>
                    <div style={{ display: 'flex', gap: 6 }}>
                      <Link href={`/restaurant/${r.id}`} title="View" style={{ color: 'var(--text-muted)', display: 'flex', alignItems: 'center' }}>
                        <Eye size={16} />
                      </Link>
                      <button title="Edit" style={{ background: 'none', border: 'none', cursor: 'pointer', color: 'var(--color-primary-light)' }}>
                        <Edit2 size={16} />
                      </button>
                      <button title="Delete" style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#ef4444' }}
                        onClick={() => {
                          if (window.confirm(`Delete ${r.name}?`)) {
                            setRestaurants((prev) => prev.filter((x) => x.id !== r.id));
                            toast.success(`${r.name} deleted`);
                          }
                        }}>
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {!loading && filtered.length === 0 && (
            <div style={{ textAlign: 'center', padding: '40px 20px', color: 'var(--text-muted)' }}>
              No restaurants match your search
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
