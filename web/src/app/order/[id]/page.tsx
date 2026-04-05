'use client';
import { useState, useEffect } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { orderApi } from '@/lib/api';
import { OrderStatusTimeline } from '@/components/OrderStatusTimeline';
import { BottomNav } from '@/components/BottomNav';
import { ArrowLeft, RefreshCw, Home } from 'lucide-react';

const MOCK_STATUSES = ['PLACED', 'PREPARING', 'READY', 'SERVED'];

export default function OrderTrackingPage() {
  const { id }   = useParams<{ id: string }>();
  const router   = useRouter();
  const isMock   = isNaN(Number(id)) || id.startsWith('mock') || Number(id) > 1_000_000_000;

  const [order, setOrder]       = useState<{ id: string; status: string; restaurantName?: string; serviceType?: string; tableNumber?: string; items?: {name:string;quantity:number;price:number}[] } | null>(null);
  const [mockIdx, setMockIdx]   = useState(0);
  const [loading, setLoading]   = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [lastRefresh, setLastRefresh] = useState(new Date());

  const fetchOrder = async () => {
    if (isMock) {
      // Simulate progression for demo
      setOrder({
        id: String(id),
        status: MOCK_STATUSES[mockIdx],
        restaurantName: 'Spice Garden',
        serviceType: 'WAITER_SERVICE',
        tableNumber: '5',
        items: [
          { name: 'Butter Chicken', quantity: 1, price: 340 },
          { name: 'Butter Naan x2', quantity: 2, price: 45 },
          { name: 'Mango Lassi', quantity: 1, price: 100 },
        ],
      });
      setLoading(false);
      return;
    }
    try {
      const res = await orderApi.getById(Number(id));
      setOrder(res.data?.data || res.data);
    } catch {
      setOrder({ id: String(id), status: 'PLACED', restaurantName: 'Restaurant', serviceType: 'WAITER_SERVICE', tableNumber: '1' });
    } finally {
      setLoading(false);
      setLastRefresh(new Date());
    }
  };

  useEffect(() => {
    fetchOrder();
    // Poll every 8 seconds for live updates
    const interval = setInterval(() => {
      if (isMock) {
        setMockIdx((i) => Math.min(i + 1, MOCK_STATUSES.length - 1));
      } else {
        fetchOrder();
      }
      setLastRefresh(new Date());
    }, 8000);
    return () => clearInterval(interval);
  }, [id]);

  useEffect(() => {
    if (isMock) fetchOrder();
  }, [mockIdx]);

  const handleRefresh = async () => {
    setRefreshing(true);
    await fetchOrder();
    setRefreshing(false);
  };

  const status = order?.status || 'PLACED';
  const isServed = status === 'SERVED' || status === 'DELIVERED';

  if (loading) {
    return (
      <div style={{ padding: '24px 16px' }}>
        <div className="skeleton" style={{ height: 40, marginBottom: 24, borderRadius: 'var(--radius-md)' }} />
        <div className="skeleton" style={{ height: 200, marginBottom: 16, borderRadius: 'var(--radius-lg)' }} />
        <div className="skeleton" style={{ height: 240, borderRadius: 'var(--radius-lg)' }} />
      </div>
    );
  }

  return (
    <div className="page-content" style={{ padding: '0 16px' }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', paddingTop: 24, marginBottom: 24 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <button className="btn-ghost" onClick={() => router.push('/')}><ArrowLeft size={22} /></button>
          <div>
            <h1 style={{ fontSize: '1.1rem', fontWeight: 700 }}>Order #{String(id).slice(-6)}</h1>
            <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>
              Updated {lastRefresh.toLocaleTimeString()}
            </p>
          </div>
        </div>
        <button className="btn-ghost" onClick={handleRefresh} style={{ padding: 10, background: 'var(--bg-card)', borderRadius: 'var(--radius-md)' }}>
          <RefreshCw size={18} color={refreshing ? 'var(--color-primary-light)' : 'var(--text-muted)'} style={{ animation: refreshing ? 'spin 1s linear infinite' : 'none' }} />
        </button>
      </div>

      {/* Status Celebration */}
      {isServed && (
        <div style={{ textAlign: 'center', padding: '20px', marginBottom: 16, background: 'rgba(16,185,129,0.1)', borderRadius: 'var(--radius-xl)', border: '1px solid rgba(16,185,129,0.3)' }}>
          <div style={{ fontSize: '3rem', marginBottom: 8 }}>🎉</div>
          <p style={{ color: '#10b981', fontWeight: 700, fontSize: '1.1rem' }}>Enjoy your meal!</p>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginTop: 4 }}>Your order has been served</p>
        </div>
      )}

      {/* Order Info */}
      <div className="card" style={{ padding: '16px', marginBottom: 16 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 12 }}>
          <div>
            <p style={{ fontWeight: 700, fontSize: '0.95rem' }}>{order?.restaurantName || 'Restaurant'}</p>
            {order?.tableNumber && (
              <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: 2 }}>
                🪑 Table {order.tableNumber}
              </p>
            )}
          </div>
          <span className={`badge ${
            status === 'PLACED' ? 'badge-purple' :
            status === 'PREPARING' ? '' :
            status === 'READY' ? '' : ''
          }`} style={{
            background: status === 'PLACED' ? 'rgba(96,165,250,0.15)' : status === 'PREPARING' ? 'rgba(245,158,11,0.15)' : status === 'READY' ? 'rgba(16,185,129,0.15)' : 'rgba(124,58,237,0.15)',
            color: status === 'PLACED' ? '#60a5fa' : status === 'PREPARING' ? '#f59e0b' : status === 'READY' ? '#10b981' : 'var(--color-primary-light)',
            border: 'none',
          }}>
            {status}
          </span>
        </div>

        {/* Items */}
        {order?.items && (
          <div style={{ borderTop: '1px solid var(--border-color)', paddingTop: 12 }}>
            {order.items.map((item, i) => (
              <div key={i} style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
                <span style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>
                  {item.quantity}× {item.name}
                </span>
                <span style={{ fontSize: '0.82rem', fontWeight: 600 }}>
                  ₹{item.price * item.quantity}
                </span>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Timeline */}
      <div className="card" style={{ padding: '20px 16px', marginBottom: 20 }}>
        <p style={{ fontWeight: 700, marginBottom: 20, fontSize: '0.95rem' }}>📍 Live Order Status</p>
        <OrderStatusTimeline status={status} />
        <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)', textAlign: 'center', marginTop: 16 }}>
          Auto-refreshes every 8 seconds
        </p>
      </div>

      {/* Actions */}
      <div style={{ display: 'flex', gap: 12 }}>
        <button className="btn-secondary" style={{ flex: 1 }} onClick={() => router.push('/')}>
          <Home size={16} /> Home
        </button>
        <button className="btn-primary" style={{ flex: 1 }} onClick={() => router.push('/orders')}>
          📦 My Orders
        </button>
      </div>

      <BottomNav />
      <style>{`@keyframes spin { from{transform:rotate(0)} to{transform:rotate(360deg)} }`}</style>
    </div>
  );
}
