'use client';
import { useState, useEffect } from 'react';
import { restaurantApi, menuApi } from '@/lib/api';
import { mockRestaurants, mockMenuGrouped } from '@/lib/mockData';
import { Search, ToggleLeft, ToggleRight, Trash2, Plus } from 'lucide-react';
import toast from 'react-hot-toast';

type MenuItem = { id: number; name: string; description?: string; price: number; dietType?: string; isAvailable?: boolean; category?: string; images?: { url: string }[] };

export default function AdminMenuPage() {
  const [restaurants, setRestaurants] = useState<typeof mockRestaurants>([]);
  const [selectedRestaurantId, setSelectedRestaurantId] = useState<number>(1);
  const [menuGroups, setMenuGroups] = useState<{ category: string; items: MenuItem[] }[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    restaurantApi.listActive()
      .then((res) => setRestaurants(res.data?.data || res.data || mockRestaurants))
      .catch(() => setRestaurants(mockRestaurants));
  }, []);

  useEffect(() => { if (selectedRestaurantId) fetchMenu(); }, [selectedRestaurantId]);

  const fetchMenu = async () => {
    setLoading(true);
    try {
      const res = await menuApi.getGrouped(selectedRestaurantId);
      const data = res.data?.data || res.data;
      setMenuGroups(Array.isArray(data) ? data : mockMenuGrouped as { category: string; items: MenuItem[] }[]);
    } catch {
      setMenuGroups(mockMenuGrouped as { category: string; items: MenuItem[] }[]);
    } finally {
      setLoading(false);
    }
  };

  const toggleAvailability = (catIdx: number, itemIdx: number) => {
    setMenuGroups((prev) => prev.map((g, gi) => gi !== catIdx ? g : {
      ...g,
      items: g.items.map((item, ii) => ii !== itemIdx ? item : { ...item, isAvailable: !item.isAvailable }),
    }));
    toast.success('Availability updated');
  };

  const allItems = menuGroups.flatMap((g) => g.items.map((i) => ({ ...i, category: g.category })));
  const filteredItems = !search ? allItems : allItems.filter((i) => i.name.toLowerCase().includes(search.toLowerCase()) || i.category?.toLowerCase().includes(search.toLowerCase()));

  const DIET_COLOR: Record<string, string> = { Veg: '#10b981', 'Non-Veg': '#ef4444', 'NON_VEG': '#ef4444', VEG: '#10b981' };

  return (
    <div>
      {/* Controls */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 20, flexWrap: 'wrap', alignItems: 'center' }}>
        <select value={selectedRestaurantId} onChange={(e) => setSelectedRestaurantId(Number(e.target.value))}
          className="input-field" style={{ width: 220, height: 42, cursor: 'pointer' }}>
          {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
        </select>
        <div style={{ position: 'relative', flex: 1, minWidth: 200 }}>
          <Search size={16} style={{ position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
          <input className="input-field" placeholder="Search menu items..." value={search} onChange={(e) => setSearch(e.target.value)} style={{ paddingLeft: 38, height: 42 }} />
        </div>
        <button className="btn-primary" style={{ width: 'auto', padding: '10px 20px', flexShrink: 0, gap: 6 }}>
          <Plus size={16} /> Add Item
        </button>
      </div>

      {/* Stats row */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 20, flexWrap: 'wrap' }}>
        {[
          { label: 'Total Items', value: allItems.length, color: 'var(--color-primary)' },
          { label: 'Available', value: allItems.filter((i) => i.isAvailable !== false).length, color: '#10b981' },
          { label: 'Unavailable', value: allItems.filter((i) => i.isAvailable === false).length, color: '#ef4444' },
          { label: 'Categories', value: menuGroups.length, color: '#f59e0b' },
        ].map(({ label, value, color }) => (
          <div key={label} className="card" style={{ padding: '14px 20px', flex: 1, minWidth: 120 }}>
            <p style={{ fontSize: '1.4rem', fontWeight: 800, color }}>{value}</p>
            <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)', marginTop: 2 }}>{label}</p>
          </div>
        ))}
      </div>

      {/* Menu Items Grid */}
      {loading ? (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(260px, 1fr))', gap: 14 }}>
          {Array.from({ length: 8 }).map((_, i) => <div key={i} className="skeleton" style={{ height: 130, borderRadius: 'var(--radius-md)' }} />)}
        </div>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: 14 }}>
          {filteredItems.map((item, idx) => {
            const catIdx = menuGroups.findIndex((g) => g.category === item.category);
            const itemIdx = catIdx >= 0 ? menuGroups[catIdx].items.findIndex((i) => i.id === item.id) : -1;
            return (
              <div key={item.id} className="card" style={{ padding: 0, overflow: 'hidden', opacity: item.isAvailable === false ? 0.55 : 1 }}>
                <div style={{ display: 'flex', gap: 0 }}>
                  <img
                    src={item.images?.[0]?.url || `https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=120`}
                    onError={(e) => { (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=120'; }}
                    alt={item.name}
                    style={{ width: 90, height: 100, objectFit: 'cover', flexShrink: 0 }}
                  />
                  <div style={{ padding: '12px', flex: 1, minWidth: 0 }}>
                    <div style={{ display: 'flex', alignItems: 'flex-start', gap: 6, marginBottom: 4 }}>
                      <div style={{ width: 10, height: 10, borderRadius: 2, border: `1.5px solid ${DIET_COLOR[item.dietType || ''] ?? '#f59e0b'}`, display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0, marginTop: 2 }}>
                        <div style={{ width: 5, height: 5, borderRadius: '50%', background: DIET_COLOR[item.dietType || ''] ?? '#f59e0b' }} />
                      </div>
                      <p style={{ fontWeight: 700, fontSize: '0.85rem', lineHeight: 1.3 }}>{item.name}</p>
                    </div>
                    <span className="badge badge-purple" style={{ fontSize: '0.65rem', marginBottom: 6, display: 'inline-block' }}>{item.category}</span>
                    <p style={{ fontWeight: 700, color: 'var(--color-primary-light)', fontSize: '0.9rem' }}>₹{item.price}</p>
                  </div>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '8px 12px', borderTop: '1px solid var(--border-color)', background: 'rgba(0,0,0,0.2)' }}>
                  <button onClick={() => catIdx >= 0 && itemIdx >= 0 && toggleAvailability(catIdx, itemIdx)} style={{ background: 'none', border: 'none', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 5, color: 'var(--text-muted)', fontFamily: 'Poppins, sans-serif', fontSize: '0.72rem', fontWeight: 600 }}>
                    {item.isAvailable !== false
                      ? <><ToggleRight size={20} color="#10b981" /> Available</>
                      : <><ToggleLeft size={20} color="#ef4444" /> Unavailable</>}
                  </button>
                  <button style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#ef4444' }}
                    onClick={() => { setMenuGroups((prev) => prev.map((g) => ({ ...g, items: g.items.filter((i) => i.id !== item.id) }))); toast.success(`${item.name} removed`); }}>
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
