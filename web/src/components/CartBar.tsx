'use client';
import { useCartStore } from '@/store/cartStore';
import { useRouter } from 'next/navigation';
import { ShoppingCart, ChevronRight } from 'lucide-react';

export function CartBar() {
  const router = useRouter();
  const totalItems = useCartStore((s) => s.totalItems());
  const total = useCartStore((s) => s.total());

  if (totalItems === 0) return null;

  return (
    <div className="cart-bar" onClick={() => router.push('/cart')} role="button" tabIndex={0}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
        <div style={{
          background: 'rgba(255,255,255,0.2)',
          borderRadius: 8,
          padding: '4px 10px',
          fontWeight: 700,
          fontSize: '0.9rem',
        }}>
          {totalItems} {totalItems === 1 ? 'item' : 'items'}
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
          <ShoppingCart size={18} />
          <span style={{ fontSize: '0.95rem', fontWeight: 600 }}>View Cart</span>
        </div>
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
        <span style={{ fontSize: '1rem', fontWeight: 700 }}>₹{total}</span>
        <ChevronRight size={18} />
      </div>
    </div>
  );
}
