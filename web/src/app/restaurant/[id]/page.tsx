'use client';
import { useState, useEffect, useRef } from 'react';
import { useParams, useRouter, useSearchParams } from 'next/navigation';
import { restaurantApi, menuApi } from '@/lib/api';
import { mockRestaurants, mockMenuGrouped } from '@/lib/mockData';
import { MenuItemCard } from '@/components/MenuItemCard';
import { CartBar } from '@/components/CartBar';
import { BottomNav } from '@/components/BottomNav';
import { ArrowLeft, Star, Clock, MapPin, Wifi, Car, ChevronRight } from 'lucide-react';

interface CategoryGroup { category: string; items: unknown[]; }

export default function RestaurantPage() {
  const { id }         = useParams<{ id: string }>();
  const router         = useRouter();
  const searchParams   = useSearchParams();
  const tableNum       = searchParams.get('table');

  const [restaurant, setRestaurant] = useState<typeof mockRestaurants[0] | null>(null);
  const [menuGroups, setMenuGroups]  = useState<CategoryGroup[]>([]);
  const [activeCategory, setActiveCategory] = useState('');
  const [loading, setLoading] = useState(true);
  const categoryRefs = useRef<Record<string, HTMLElement | null>>({});

  useEffect(() => { if (id) fetchData(); }, [id]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [rRes, mRes] = await Promise.all([
        restaurantApi.getById(Number(id)),
        menuApi.getGrouped(Number(id)),
      ]);
      setRestaurant(rRes.data?.data || rRes.data);
      const groups = mRes.data?.data || mRes.data;
      setMenuGroups(Array.isArray(groups) ? groups : mockMenuGrouped);
    } catch {
      const r = mockRestaurants.find((r) => r.id === Number(id)) || mockRestaurants[0];
      setRestaurant(r);
      setMenuGroups(mockMenuGrouped);
    } finally {
      setLoading(false);
    }
  };

  const scrollToCategory = (cat: string) => {
    setActiveCategory(cat);
    categoryRefs.current[cat]?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  };

  useEffect(() => {
    if (menuGroups.length > 0) setActiveCategory(menuGroups[0].category);
  }, [menuGroups]);

  if (loading) return (
    <div style={{ padding: '0 16px' }}>
      <div className="skeleton" style={{ height: 250, marginBottom: 16, borderRadius: 0 }} />
      <div className="skeleton" style={{ height: 100, marginBottom: 12, borderRadius: 'var(--radius-lg)' }} />
      {[1, 2, 3, 4].map((i) => <div key={i} className="skeleton" style={{ height: 100, marginBottom: 10, borderRadius: 'var(--radius-md)' }} />)}
      <BottomNav />
    </div>
  );

  const img = restaurant?.images?.[0]?.url;

  return (
    <div className="page-content">
      {/* Hero Image */}
      <div style={{ position: 'relative', height: 240 }}>
        <img
          src={img || 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=600'}
          alt={restaurant?.name}
          style={{ width: '100%', height: '100%', objectFit: 'cover' }}
          onError={(e) => { (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=600'; }}
        />
        {/* Dark overlay on top */}
        <div style={{ position: 'absolute', inset: 0, background: 'linear-gradient(to bottom, rgba(13,2,33,0.5) 0%, transparent 40%, rgba(13,2,33,0.9) 100%)' }} />
        {/* Back button */}
        <button className="btn-ghost" onClick={() => router.back()}
          style={{ position: 'absolute', top: 20, left: 16, background: 'rgba(13,2,33,0.7)', borderRadius: 'var(--radius-md)', padding: 10 }}>
          <ArrowLeft size={20} color="#fff" />
        </button>
        {/* QR table badge */}
        {tableNum && (
          <div style={{ position: 'absolute', top: 20, right: 16, background: 'rgba(124,58,237,0.9)', borderRadius: 'var(--radius-full)', padding: '6px 14px', fontSize: '0.8rem', fontWeight: 700, color: '#fff' }}>
            🪑 Table {tableNum}
          </div>
        )}
        {/* Restaurant name over hero */}
        <div style={{ position: 'absolute', bottom: 16, left: 16, right: 16 }}>
          <h1 style={{ fontSize: '1.4rem', fontWeight: 800, color: '#fff', textShadow: '0 2px 8px rgba(0,0,0,0.5)' }}>{restaurant?.name}</h1>
          <div style={{ display: 'flex', gap: 8, alignItems: 'center', marginTop: 4, flexWrap: 'wrap' }}>
            {restaurant?.rating && (
              <span className="badge badge-rating" style={{ background: 'rgba(0,0,0,0.5)' }}>
                <Star size={10} fill="currentColor" /> {restaurant.rating} ({restaurant.reviewCount})
              </span>
            )}
            <span style={{ fontSize: '0.75rem', color: 'rgba(255,255,255,0.8)', display: 'flex', alignItems: 'center', gap: 3 }}>
              <Clock size={11} /> {restaurant?.openingTime}–{restaurant?.closingTime}
            </span>
          </div>
        </div>
      </div>

      {/* Info bar */}
      <div className="card" style={{ margin: '0 16px', marginTop: -20, borderRadius: 'var(--radius-lg)', position: 'relative', zIndex: 2, padding: '14px 16px' }}>
        <div style={{ display: 'flex', gap: 16, overflowX: 'auto', scrollbarWidth: 'none' }}>
          <div style={{ textAlign: 'center', minWidth: 60 }}>
            <p style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--color-primary-light)' }}>₹{restaurant?.averageCostForTwo}</p>
            <p style={{ fontSize: '0.68rem', color: 'var(--text-muted)' }}>For Two</p>
          </div>
          <div style={{ width: 1, background: 'var(--border-color)' }} />
          <div style={{ textAlign: 'center', minWidth: 60 }}>
            <p style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-primary)' }}>
              {restaurant?.dietType === 'Veg' ? '🟢' : restaurant?.dietType === 'Non-Veg' ? '🔴' : '🟡'}
            </p>
            <p style={{ fontSize: '0.68rem', color: 'var(--text-muted)' }}>{restaurant?.dietType}</p>
          </div>
          <div style={{ width: 1, background: 'var(--border-color)' }} />
          <div style={{ textAlign: 'center', minWidth: 80 }}>
            <p style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--text-primary)' }}>
              {restaurant?.serviceType === 'SELF_SERVICE' ? '🙋 Self' : restaurant?.serviceType === 'WAITER_SERVICE' ? '🧑‍🍳 Waiter' : '✨ Both'}
            </p>
            <p style={{ fontSize: '0.68rem', color: 'var(--text-muted)' }}>Service</p>
          </div>
          {(restaurant?.hasWifi || restaurant?.hasParking) && (
            <>
              <div style={{ width: 1, background: 'var(--border-color)' }} />
              <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                {restaurant.hasWifi && <div style={{ textAlign: 'center' }}><Wifi size={16} color="var(--text-muted)" /><p style={{ fontSize: '0.6rem', color: 'var(--text-muted)' }}>WiFi</p></div>}
                {restaurant.hasParking && <div style={{ textAlign: 'center' }}><Car size={16} color="var(--text-muted)" /><p style={{ fontSize: '0.6rem', color: 'var(--text-muted)' }}>Parking</p></div>}
              </div>
            </>
          )}
          <div style={{ display: 'flex', alignItems: 'center', gap: 4, minWidth: 80 }}>
            <MapPin size={13} color="var(--text-muted)" />
            <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>{restaurant?.city}</p>
          </div>
        </div>
      </div>

      {/* Cuisine tags */}
      <div style={{ padding: '14px 16px 0', display: 'flex', gap: 6, flexWrap: 'wrap' }}>
        {(Array.isArray(restaurant?.cuisineTypes) ? restaurant!.cuisineTypes : []).map((c: string) => (
          <span key={c} className="badge badge-purple">{c}</span>
        ))}
      </div>

      {/* Category Tabs */}
      <div style={{
        position: 'sticky', top: 0, zIndex: 10,
        background: 'rgba(13,2,33,0.95)', backdropFilter: 'blur(10px)',
        padding: '12px 16px',
        marginTop: 16,
        borderBottom: '1px solid var(--border-color)',
      }}>
        <div style={{ display: 'flex', gap: 8, overflowX: 'auto', scrollbarWidth: 'none' }}>
          {menuGroups.map(({ category }) => (
            <button key={category} onClick={() => scrollToCategory(category)}
              style={{
                flexShrink: 0, padding: '6px 16px', borderRadius: 'var(--radius-full)',
                border: `1px solid ${activeCategory === category ? 'var(--color-primary)' : 'var(--border-color)'}`,
                background: activeCategory === category ? 'rgba(124,58,237,0.2)' : 'transparent',
                color: activeCategory === category ? 'var(--color-primary-light)' : 'var(--text-muted)',
                fontSize: '0.8rem', fontWeight: 600, cursor: 'pointer', transition: 'all 0.2s',
                fontFamily: 'Poppins, sans-serif',
              }}>
              {category}
            </button>
          ))}
        </div>
      </div>

      {/* Menu Items */}
      <div style={{ padding: '0 16px' }}>
        {menuGroups.map(({ category, items }) => (
          <div key={category} ref={(el) => { categoryRefs.current[category] = el; }} style={{ paddingTop: 20 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 4 }}>
              <h2 style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-primary)' }}>{category}</h2>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>({(items as never[]).length})</span>
            </div>
            {(items as never[]).map((item: never) => (
              <MenuItemCard key={(item as { id: number }).id} item={item} restaurantId={Number(id)} restaurantName={restaurant?.name || ''} />
            ))}
          </div>
        ))}
      </div>

      <CartBar />
      <BottomNav />
    </div>
  );
}
