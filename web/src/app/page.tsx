'use client';
import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { restaurantApi } from '@/lib/api';
import { mockRestaurants } from '@/lib/mockData';
import { RestaurantCard } from '@/components/RestaurantCard';
import { BottomNav } from '@/components/BottomNav';
import { CartBar } from '@/components/CartBar';
import { Search, MapPin, Bell, QrCode, ChevronRight } from 'lucide-react';

const CATEGORIES = [
  { emoji: '🍛', label: 'Indian' },
  { emoji: '🍕', label: 'Pizza' },
  { emoji: '🍣', label: 'Japanese' },
  { emoji: '☕', label: 'Café' },
  { emoji: '🍔', label: 'American' },
  { emoji: '🥗', label: 'Healthy' },
  { emoji: '🌮', label: 'Mexican' },
  { emoji: '🍜', label: 'Chinese' },
];

const BANNERS = [
  { bg: 'linear-gradient(135deg, #7c3aed, #a855f7)', emoji: '🍔', title: 'Up to 40% OFF', sub: 'On first order' },
  { bg: 'linear-gradient(135deg, #0ea5e9, #7c3aed)', emoji: '🎁', title: 'Free Delivery', sub: 'on orders above ₹299' },
  { bg: 'linear-gradient(135deg, #f59e0b, #ef4444)', emoji: '⚡', title: 'Quick Order', sub: 'Ready in 15 mins' },
];

export default function HomePage() {
  const router    = useRouter();
  const isLoggedIn = useAuthStore((s) => s.isLoggedIn);
  const user       = useAuthStore((s) => s.user);
  const [restaurants, setRestaurants] = useState<typeof mockRestaurants>([]);
  const [loading, setLoading] = useState(true);
  const [searchText, setSearchText] = useState('');
  const [activeCat, setActiveCat] = useState('');
  const [bannerIdx, setBannerIdx] = useState(0);

  useEffect(() => {
    if (!isLoggedIn) { router.replace('/login'); return; }
    fetchRestaurants();
    const t = setInterval(() => setBannerIdx((i) => (i + 1) % BANNERS.length), 3500);
    return () => clearInterval(t);
  }, [isLoggedIn]);

  const fetchRestaurants = async () => {
    setLoading(true);
    try {
      const res = await restaurantApi.listActive();
      const data = res.data?.data || res.data;
      setRestaurants(Array.isArray(data) ? data : mockRestaurants);
    } catch {
      setRestaurants(mockRestaurants);
    } finally {
      setLoading(false);
    }
  };

  const filtered = restaurants.filter((r) => {
    const matchSearch = !searchText || r.name.toLowerCase().includes(searchText.toLowerCase()) ||
      (Array.isArray(r.cuisineTypes) ? r.cuisineTypes : [r.cuisineTypes]).some((c) =>
        String(c).toLowerCase().includes(searchText.toLowerCase()));
    const matchCat = !activeCat || (Array.isArray(r.cuisineTypes) ? r.cuisineTypes : [r.cuisineTypes])
      .some((c) => String(c).toLowerCase().includes(activeCat.toLowerCase()));
    return matchSearch && matchCat;
  });

  return (
    <div className="page-content">
      {/* Top Bar */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '20px 16px 12px' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 6, color: 'var(--text-muted)', fontSize: '0.78rem' }}>
            <MapPin size={13} /> <span>Bengaluru, KA</span>
          </div>
          <h2 style={{ fontSize: '1rem', fontWeight: 700, marginTop: 2 }}>
            Hey {user?.name?.split(' ')[0] || 'there'} 👋
          </h2>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          <button className="btn-ghost" onClick={() => router.push('/scan')} style={{ background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', padding: 10 }}>
            <QrCode size={20} color="var(--color-primary-light)" />
          </button>
          <button className="btn-ghost" style={{ background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', padding: 10, position: 'relative' }}>
            <Bell size={20} color="var(--text-secondary)" />
          </button>
        </div>
      </div>

      {/* Search */}
      <div style={{ padding: '0 16px 16px', position: 'relative' }}>
        <Search size={18} style={{ position: 'absolute', left: 30, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
        <input
          id="search-input"
          className="input-field"
          placeholder="Search restaurants, cuisines..."
          value={searchText}
          onChange={(e) => setSearchText(e.target.value)}
          style={{ paddingLeft: 44 }}
        />
      </div>

      {/* Banner Carousel */}
      <div style={{ padding: '0 16px 20px' }}>
        <div style={{
          background: BANNERS[bannerIdx].bg,
          borderRadius: 'var(--radius-xl)',
          padding: '24px 20px',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          transition: 'background 0.5s ease',
        }}>
          <div>
            <p style={{ fontSize: '1.3rem', fontWeight: 800, color: '#fff' }}>{BANNERS[bannerIdx].title}</p>
            <p style={{ fontSize: '0.85rem', color: 'rgba(255,255,255,0.85)', marginTop: 4 }}>{BANNERS[bannerIdx].sub}</p>
            <button style={{ marginTop: 12, background: 'rgba(255,255,255,0.2)', border: 'none', color: '#fff', borderRadius: 'var(--radius-full)', padding: '6px 16px', fontSize: '0.8rem', fontWeight: 600, cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 4, fontFamily: 'Poppins,sans-serif' }}>
              Order Now <ChevronRight size={14} />
            </button>
          </div>
          <div style={{ fontSize: '4rem' }}>{BANNERS[bannerIdx].emoji}</div>
        </div>
        {/* Dots */}
        <div style={{ display: 'flex', justifyContent: 'center', gap: 6, marginTop: 12 }}>
          {BANNERS.map((_, i) => (
            <div key={i} onClick={() => setBannerIdx(i)} style={{ width: i === bannerIdx ? 20 : 6, height: 6, borderRadius: 3, background: i === bannerIdx ? 'var(--color-primary)' : 'var(--border-color)', transition: 'all 0.3s', cursor: 'pointer' }} />
          ))}
        </div>
      </div>

      {/* Category Chips */}
      <div style={{ paddingLeft: 16, marginBottom: 20 }}>
        <p className="section-title">What's on your mind?</p>
        <div style={{ display: 'flex', gap: 10, overflowX: 'auto', paddingBottom: 8, scrollbarWidth: 'none' }}>
          {CATEGORIES.map(({ emoji, label }) => (
            <button
              key={label}
              onClick={() => setActiveCat(activeCat === label ? '' : label)}
              style={{
                flexShrink: 0, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 4,
                background: activeCat === label ? 'rgba(124,58,237,0.2)' : 'var(--bg-card)',
                border: `1.5px solid ${activeCat === label ? 'var(--color-primary)' : 'var(--border-color)'}`,
                borderRadius: 'var(--radius-md)', padding: '10px 14px', cursor: 'pointer',
                transition: 'all 0.2s', minWidth: 68,
                fontFamily: 'Poppins, sans-serif',
              }}
            >
              <span style={{ fontSize: '1.6rem' }}>{emoji}</span>
              <span style={{ fontSize: '0.7rem', color: activeCat === label ? 'var(--color-primary-light)' : 'var(--text-muted)', fontWeight: 600 }}>{label}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Restaurant List */}
      <div style={{ padding: '0 16px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
          <p className="section-title" style={{ marginBottom: 0 }}>
            {activeCat ? `${activeCat} Restaurants` : 'All Restaurants'}
            {!loading && <span style={{ color: 'var(--text-muted)', fontWeight: 400, fontSize: '0.85rem' }}> ({filtered.length})</span>}
          </p>
          {activeCat && (
            <button onClick={() => setActiveCat('')} style={{ background: 'none', border: 'none', color: 'var(--text-muted)', fontSize: '0.8rem', cursor: 'pointer', fontFamily: 'Poppins,sans-serif' }}>
              Clear
            </button>
          )}
        </div>

        {loading ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            {[1, 2, 3].map((i) => (
              <div key={i} className="skeleton" style={{ height: 220, borderRadius: 'var(--radius-lg)' }} />
            ))}
          </div>
        ) : filtered.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '60px 20px' }}>
            <div style={{ fontSize: '3rem', marginBottom: 12 }}>🍽️</div>
            <p style={{ color: 'var(--text-muted)' }}>No restaurants found</p>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            {filtered.map((r) => <RestaurantCard key={r.id} restaurant={r as never} />)}
          </div>
        )}
      </div>

      <CartBar />
      <BottomNav />
    </div>
  );
}
