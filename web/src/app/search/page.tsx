'use client';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { restaurantApi } from '@/lib/api';
import { mockRestaurants } from '@/lib/mockData';
import { RestaurantCard } from '@/components/RestaurantCard';
import { BottomNav } from '@/components/BottomNav';
import { Search, X } from 'lucide-react';

export default function SearchPage() {
  const router = useRouter();
  const [query, setQuery]       = useState('');
  const [results, setResults]   = useState<typeof mockRestaurants>([]);
  const [loading, setLoading]   = useState(false);
  const [searched, setSearched] = useState(false);

  const handleSearch = async (q: string) => {
    setQuery(q);
    if (q.trim().length < 2) { setResults([]); setSearched(false); return; }
    setLoading(true);
    setSearched(true);
    try {
      const res = await restaurantApi.searchByName(q);
      const data = res.data?.data || res.data;
      setResults(Array.isArray(data) ? data : mockRestaurants.filter((r) =>
        r.name.toLowerCase().includes(q.toLowerCase()) ||
        (Array.isArray(r.cuisineTypes) ? r.cuisineTypes : []).some((c) => String(c).toLowerCase().includes(q.toLowerCase()))
      ));
    } catch {
      setResults(mockRestaurants.filter((r) =>
        r.name.toLowerCase().includes(q.toLowerCase()) ||
        (Array.isArray(r.cuisineTypes) ? r.cuisineTypes : []).some((c) => String(c).toLowerCase().includes(q.toLowerCase()))
      ));
    } finally {
      setLoading(false);
    }
  };

  const POPULAR = ['Indian', 'Pizza', 'Chinese', 'Café', 'BBQ', 'Japanese', 'Biryani'];

  return (
    <div className="page-content" style={{ padding: '0 16px' }}>
      <h1 style={{ fontSize: '1.3rem', fontWeight: 800, paddingTop: 28, marginBottom: 16 }}>Search</h1>

      {/* Search Bar */}
      <div style={{ position: 'relative', marginBottom: 20 }}>
        <Search size={18} style={{ position: 'absolute', left: 14, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
        <input
          id="search-page-input"
          className="input-field"
          placeholder="Restaurants, cuisines, dishes..."
          value={query}
          onChange={(e) => handleSearch(e.target.value)}
          style={{ paddingLeft: 44, paddingRight: query ? 40 : 16 }}
          autoFocus
        />
        {query && (
          <button className="btn-ghost" style={{ position: 'absolute', right: 8, top: '50%', transform: 'translateY(-50%)', padding: 4 }}
            onClick={() => { setQuery(''); setResults([]); setSearched(false); }}>
            <X size={16} />
          </button>
        )}
      </div>

      {/* Popular searches */}
      {!searched && (
        <div style={{ marginBottom: 24 }}>
          <p className="section-title">🔥 Popular</p>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
            {POPULAR.map((tag) => (
              <button key={tag} onClick={() => handleSearch(tag)}
                className="badge badge-purple"
                style={{ cursor: 'pointer', padding: '6px 14px', fontSize: '0.82rem', background: 'var(--bg-card)', border: '1px solid var(--border-color)' }}>
                {tag}
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Results */}
      {loading ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {[1, 2].map((i) => <div key={i} className="skeleton" style={{ height: 200, borderRadius: 'var(--radius-lg)' }} />)}
        </div>
      ) : searched && results.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '48px 0' }}>
          <div style={{ fontSize: '2.5rem', marginBottom: 12 }}>🔍</div>
          <p style={{ color: 'var(--text-muted)' }}>No results for "{query}"</p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {results.map((r) => <RestaurantCard key={r.id} restaurant={r as never} />)}
        </div>
      )}

      <BottomNav />
    </div>
  );
}
