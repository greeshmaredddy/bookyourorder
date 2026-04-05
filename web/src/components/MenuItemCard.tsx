'use client';
import { useState } from 'react';
import { Plus, Minus } from 'lucide-react';
import { useCartStore } from '@/store/cartStore';

interface MenuItem {
  id: number;
  name: string;
  description?: string;
  price: number;
  dietType?: string;
  isAvailable?: boolean;
  images?: { url: string }[];
}

interface Props {
  item: MenuItem;
  restaurantId: number;
  restaurantName: string;
}

export function MenuItemCard({ item, restaurantId, restaurantName }: Props) {
  const [adding, setAdding] = useState(false);
  const addItem      = useCartStore((s) => s.addItem);
  const updateQty    = useCartStore((s) => s.updateQuantity);
  const removeItem   = useCartStore((s) => s.removeItem);
  const cartItems    = useCartStore((s) => s.items);
  const inCart       = cartItems.find((i) => i.menuItemId === item.id);
  const qty          = inCart?.quantity ?? 0;
  const imgUrl       = item.images?.[0]?.url;
  const isVeg        = item.dietType === 'Veg';

  const handleAdd = () => {
    setAdding(true);
    addItem(
      { menuItemId: item.id, name: item.name, price: item.price, dietType: item.dietType, image: imgUrl, quantity: 1 },
      restaurantId,
      restaurantName
    );
    setTimeout(() => setAdding(false), 300);
  };

  if (!item.isAvailable) return null;

  return (
    <div style={{
      display: 'flex',
      gap: 12,
      padding: '14px 0',
      borderBottom: '1px solid var(--border-color)',
      alignItems: 'flex-start',
    }}>
      {/* Text */}
      <div style={{ flex: 1, minWidth: 0 }}>
        {/* Veg/Non-Veg dot */}
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 4 }}>
          <div style={{
            width: 14, height: 14, borderRadius: 2,
            border: `1.5px solid ${isVeg ? '#10b981' : '#ef4444'}`,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}>
            <div style={{
              width: 7, height: 7, borderRadius: '50%',
              background: isVeg ? '#10b981' : '#ef4444',
            }} />
          </div>
          <span style={{ fontSize: '0.82rem', fontWeight: 700, color: 'var(--text-primary)' }}>
            {item.name}
          </span>
        </div>
        {item.description && (
          <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginBottom: 8, lineHeight: 1.4 }}>
            {item.description}
          </p>
        )}
        <span style={{ fontSize: '0.95rem', fontWeight: 700, color: 'var(--text-primary)' }}>
          ₹{item.price}
        </span>
      </div>

      {/* Image + Cart Control */}
      <div style={{ flexShrink: 0, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 8 }}>
        <div style={{ position: 'relative', width: 90, height: 90 }}>
          <img
            src={imgUrl || 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=200'}
            alt={item.name}
            style={{ width: '100%', height: '100%', objectFit: 'cover', borderRadius: 12 }}
            onError={(e) => {
              (e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=200';
            }}
          />
        </div>

        {qty === 0 ? (
          <button
            onClick={handleAdd}
            className="btn-primary"
            style={{ padding: '6px 22px', fontSize: '0.85rem', width: 90, transform: adding ? 'scale(0.95)' : 'scale(1)' }}
          >
            + ADD
          </button>
        ) : (
          <div style={{
            display: 'flex', alignItems: 'center', gap: 10,
            background: 'var(--color-primary)', borderRadius: 'var(--radius-full)',
            padding: '5px 8px', width: 90, justifyContent: 'space-between',
          }}>
            <button className="btn-ghost" style={{ padding: 2, color: '#fff' }}
              onClick={() => qty === 1 ? removeItem(item.id) : updateQty(item.id, qty - 1)}>
              <Minus size={14} />
            </button>
            <span style={{ fontWeight: 700, fontSize: '0.9rem' }}>{qty}</span>
            <button className="btn-ghost" style={{ padding: 2, color: '#fff' }}
              onClick={() => updateQty(item.id, qty + 1)}>
              <Plus size={14} />
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
