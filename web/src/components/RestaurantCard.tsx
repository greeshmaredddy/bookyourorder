'use client';
import Link from 'next/link';
import { Star, Clock, Wifi, Car } from 'lucide-react';

interface Restaurant {
  id: number;
  name: string;
  description?: string;
  cuisineTypes: string[];
  dietType: string;
  rating?: number;
  reviewCount?: number;
  averageCostForTwo?: number;
  openingTime?: string;
  closingTime?: string;
  city?: string;
  serviceType?: string;
  priceRange?: string;
  hasWifi?: boolean;
  hasParking?: boolean;
  images?: { url: string; role: string }[];
}

export function RestaurantCard({ restaurant }: { restaurant: Restaurant }) {
  const img = restaurant.images?.[0]?.url;
  const diet = restaurant.dietType;

  return (
    <Link href={`/restaurant/${restaurant.id}`} style={{ textDecoration: 'none' }}>
      <div className="card" style={{ overflow: 'hidden', cursor: 'pointer' }}>
        {/* Image */}
        <div style={{ position: 'relative', height: 160 }}>
          <img
            src={img || 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400'}
            alt={restaurant.name}
            style={{ width: '100%', height: '100%', objectFit: 'cover' }}
            onError={(e) => {
              (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400';
            }}
          />
          {/* Diet Badge */}
          <div style={{ position: 'absolute', top: 10, right: 10 }}>
            <span className={`badge ${diet === 'Veg' ? 'badge-veg' : diet === 'Non-Veg' ? 'badge-nonveg' : 'badge-purple'}`}>
              {diet === 'Veg' ? '🟢 Veg' : diet === 'Non-Veg' ? '🔴 Non-Veg' : '🟡 Both'}
            </span>
          </div>
          {/* Service type */}
          {restaurant.serviceType && (
            <div style={{ position: 'absolute', bottom: 10, left: 10 }}>
              <span className="badge badge-purple" style={{ background: 'rgba(13,2,33,0.8)', backdropFilter: 'blur(4px)' }}>
                {restaurant.serviceType === 'SELF_SERVICE' ? '🙋 Self' : restaurant.serviceType === 'WAITER_SERVICE' ? '🧑‍🍳 Waiter' : '✨ Both'}
              </span>
            </div>
          )}
        </div>

        {/* Content */}
        <div style={{ padding: '14px 14px 12px' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 4 }}>
            <h3 style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-primary)' }}>{restaurant.name}</h3>
            {restaurant.rating && (
              <span className="badge badge-rating" style={{ gap: 2, flexShrink: 0 }}>
                <Star size={10} fill="currentColor" /> {restaurant.rating}
              </span>
            )}
          </div>

          {/* Cuisines */}
          <p style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginBottom: 8 }}>
            {Array.isArray(restaurant.cuisineTypes)
              ? restaurant.cuisineTypes.join(' • ')
              : restaurant.cuisineTypes}
          </p>

          {/* Footer row */}
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
            {restaurant.averageCostForTwo && (
              <span style={{ fontSize: '0.78rem', color: 'var(--text-secondary)', fontWeight: 500 }}>
                ₹{restaurant.averageCostForTwo} for two
              </span>
            )}
            {restaurant.openingTime && (
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: 3 }}>
                <Clock size={11} /> {restaurant.openingTime}–{restaurant.closingTime}
              </span>
            )}
            <div style={{ marginLeft: 'auto', display: 'flex', gap: 6 }}>
              {restaurant.hasWifi  && <Wifi  size={13} color="var(--text-muted)" />}
              {restaurant.hasParking && <Car  size={13} color="var(--text-muted)" />}
            </div>
          </div>
        </div>
      </div>
    </Link>
  );
}
