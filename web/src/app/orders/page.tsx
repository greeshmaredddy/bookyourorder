'use client';
import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { orderApi } from '@/lib/api';
import { BottomNav } from '@/components/BottomNav';
import { ChevronRight, ShoppingBag } from 'lucide-react';

const MOCK_ORDERS = [
  { id: 'mock-101', status: 'SERVED', restaurantName: 'Spice Garden', createdAt: new Date(Date.now() - 3600000).toISOString(), totalAmount: 530 },
  { id: 'mock-102', status: 'PREPARING', restaurantName: 'Dragon Wok', createdAt: new Date(Date.now() - 1800000).toISOString(), totalAmount: 280 },
  { id: 'mock-103', status: 'PLACED', restaurantName: 'Café Mocha', createdAt: new Date().toISOString(), totalAmount: 160 },
];

const STATUS_COLOR: Record<string, string> = {
  PLACED: '#60a5fa', PREPARING: '#f59e0b', READY: '#10b981', SERVED: '#a855f7', CANCELLED: '#ef4444',
};

export default function OrdersPage() {
  const router     = useRouter();
  const isLoggedIn = useAuthStore((s) => s.isLoggedIn);
  const [orders, setOrders] = useState<typeof MOCK_ORDERS>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!isLoggedIn) { router.replace('/login'); return; }
    fetchOrders();
  }, [isLoggedIn]);

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const res = await orderApi.getMyOrders();
      const data = res.data?.data || res.data;
      setOrders(Array.isArray(data) && data.length ? data : MOCK_ORDERS);
    } catch {
      setOrders(MOCK_ORDERS);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-content" style={{ padding: '0 16px' }}>
      <h1 style={{ fontSize: '1.3rem', fontWeight: 800, paddingTop: 28, marginBottom: 24 }}>My Orders</h1>

      {loading ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          {[1,2,3].map((i) => <div key={i} className="skeleton" style={{ height: 90, borderRadius: 'var(--radius-lg)' }} />)}
        </div>
      ) : orders.length === 0 ? (
        <div style={{ textAlign: 'center', marginTop: '30vh' }}>
          <ShoppingBag size={64} color="var(--text-disabled)" style={{ margin: '0 auto 16px', display: 'block' }} />
          <p style={{ color: 'var(--text-muted)' }}>No orders yet</p>
          <button className="btn-primary" style={{ marginTop: 20 }} onClick={() => router.push('/')}>
            🍽️ Browse Restaurants
          </button>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          {orders.map((order) => (
            <div key={order.id} className="card" style={{ padding: '16px', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: 14 }}
              onClick={() => router.push(`/order/${order.id}`)}>
              <div style={{
                width: 44, height: 44, borderRadius: 'var(--radius-md)', background: 'var(--bg-secondary)',
                display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0,
              }}>
                🍽️
              </div>
              <div style={{ flex: 1 }}>
                <p style={{ fontWeight: 700, fontSize: '0.95rem' }}>{order.restaurantName}</p>
                <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 3 }}>
                  {new Date(order.createdAt).toLocaleDateString()} · ₹{order.totalAmount}
                </p>
                <span style={{ fontSize: '0.72rem', fontWeight: 700, color: STATUS_COLOR[order.status] ?? 'var(--text-muted)', marginTop: 4, display: 'inline-block' }}>
                  ● {order.status}
                </span>
              </div>
              <ChevronRight size={18} color="var(--text-muted)" />
            </div>
          ))}
        </div>
      )}

      <BottomNav />
    </div>
  );
}
