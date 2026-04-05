'use client';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { useCartStore } from '@/store/cartStore';
import { orderApi } from '@/lib/api';
import { BottomNav } from '@/components/BottomNav';
import { ArrowLeft, Plus, Minus, Trash2, ShoppingCart, Users, User } from 'lucide-react';
import toast from 'react-hot-toast';

export default function CartPage() {
  const router = useRouter();
  const { items, restaurantId, restaurantName, tableNumber, serviceType,
    updateQuantity, removeItem, setTableNumber, setServiceType, total, totalItems, clear } = useCartStore();
  const [loading, setLoading] = useState(false);

  const gst  = Math.round(total() * 0.05);
  const grand = total() + gst;

  const handlePlaceOrder = async () => {
    if (items.length === 0) { toast.error('Cart is empty!'); return; }
    if (serviceType === 'WAITER_SERVICE' && !tableNumber.trim()) {
      toast.error('Enter your table number for waiter service');
      return;
    }
    setLoading(true);
    try {
      const res = await orderApi.create({
        restaurantId: restaurantId!,
        tableNumber: tableNumber || undefined,
        serviceType,
        items: items.map((i) => ({ menuItemId: i.menuItemId, quantity: i.quantity })),
      });
      const orderId = res.data?.data?.id || res.data?.id || 'mock-1';
      clear();
      toast.success('Order placed! 🎉');
      router.push(`/order/${orderId}`);
    } catch {
      // Demo: create mock order
      const mockId = Date.now();
      clear();
      toast.success('Order placed! (Demo mode) 🎉');
      router.push(`/order/${mockId}`);
    } finally {
      setLoading(false);
    }
  };

  if (items.length === 0) {
    return (
      <div className="page-content" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '0 24px' }}>
        <div style={{ textAlign: 'center', marginTop: '30vh' }}>
          <ShoppingCart size={72} color="var(--text-disabled)" style={{ margin: '0 auto 20px', display: 'block' }} />
          <h2 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: 8 }}>Your cart is empty</h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: 28 }}>Browse restaurants and add some food!</p>
          <button className="btn-primary" onClick={() => router.push('/')}>🍽️ Browse Restaurants</button>
        </div>
        <BottomNav />
      </div>
    );
  }

  return (
    <div className="page-content" style={{ padding: '0 16px' }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, paddingTop: 24, marginBottom: 8 }}>
        <button className="btn-ghost" onClick={() => router.back()}><ArrowLeft size={22} /></button>
        <div>
          <h1 style={{ fontSize: '1.2rem', fontWeight: 700 }}>Your Cart</h1>
          <p style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>{restaurantName}</p>
        </div>
      </div>

      {/* Items */}
      <div className="card" style={{ padding: '4px 16px', marginBottom: 14 }}>
        {items.map((item) => (
          <div key={item.menuItemId} style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '14px 0', borderBottom: '1px solid var(--border-color)' }}>
            <div style={{
              width: 8, height: 8, borderRadius: '50%', flexShrink: 0,
              background: item.dietType === 'Veg' ? '#10b981' : '#ef4444',
            }} />
            <div style={{ flex: 1 }}>
              <p style={{ fontWeight: 600, fontSize: '0.9rem' }}>{item.name}</p>
              <p style={{ fontSize: '0.82rem', color: 'var(--color-primary-light)', fontWeight: 600 }}>₹{item.price}</p>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <button className="btn-ghost" style={{ padding: 4 }} onClick={() => item.quantity === 1 ? removeItem(item.menuItemId) : updateQuantity(item.menuItemId, item.quantity - 1)}>
                {item.quantity === 1 ? <Trash2 size={16} color="#ef4444" /> : <Minus size={16} />}
              </button>
              <span style={{ fontWeight: 700, minWidth: 20, textAlign: 'center' }}>{item.quantity}</span>
              <button className="btn-ghost" style={{ padding: 4 }} onClick={() => updateQuantity(item.menuItemId, item.quantity + 1)}>
                <Plus size={16} />
              </button>
            </div>
            <p style={{ fontWeight: 700, minWidth: 52, textAlign: 'right', color: 'var(--text-primary)' }}>
              ₹{item.price * item.quantity}
            </p>
          </div>
        ))}
      </div>

      {/* Service Type */}
      <div className="card" style={{ padding: '16px', marginBottom: 14 }}>
        <p style={{ fontWeight: 700, marginBottom: 12, fontSize: '0.95rem' }}>🧑‍🍳 How do you want to be served?</p>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
          {[
            { type: 'SELF_SERVICE' as const, icon: <User size={20} />, label: 'Self Service', sub: "Pick up at counter" },
            { type: 'WAITER_SERVICE' as const, icon: <Users size={20} />, label: 'Waiter Service', sub: "Food comes to table" },
          ].map(({ type, icon, label, sub }) => (
            <button key={type} onClick={() => setServiceType(type)}
              style={{
                display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 6,
                padding: '14px 10px', borderRadius: 'var(--radius-md)', cursor: 'pointer', transition: 'all 0.2s',
                border: `2px solid ${serviceType === type ? 'var(--color-primary)' : 'var(--border-color)'}`,
                background: serviceType === type ? 'rgba(124,58,237,0.15)' : 'var(--bg-card)',
                color: serviceType === type ? 'var(--color-primary-light)' : 'var(--text-muted)',
                fontFamily: 'Poppins, sans-serif',
              }}>
              {icon}
              <p style={{ fontWeight: 700, fontSize: '0.85rem' }}>{label}</p>
              <p style={{ fontSize: '0.7rem', opacity: 0.8 }}>{sub}</p>
            </button>
          ))}
        </div>

        {/* Table number (for waiter service) */}
        {serviceType === 'WAITER_SERVICE' && (
          <div style={{ marginTop: 14 }}>
            <label style={{ fontSize: '0.82rem', color: 'var(--text-secondary)', fontWeight: 600, display: 'block', marginBottom: 6 }}>
              🪑 Table Number
            </label>
            <input
              className="input-field"
              placeholder="e.g. 5 or A3"
              value={tableNumber}
              onChange={(e) => setTableNumber(e.target.value)}
            />
          </div>
        )}
      </div>

      {/* Bill Summary */}
      <div className="card" style={{ padding: '16px', marginBottom: 20 }}>
        <p style={{ fontWeight: 700, marginBottom: 14, fontSize: '0.95rem' }}>🧾 Bill Summary</p>
        {[
          { label: `Subtotal (${totalItems()} items)`, value: `₹${total()}` },
          { label: 'GST (5%)',                        value: `₹${gst}` },
        ].map(({ label, value }) => (
          <div key={label} style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 10 }}>
            <span style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>{label}</span>
            <span style={{ fontWeight: 600, fontSize: '0.88rem' }}>{value}</span>
          </div>
        ))}
        <div className="divider" style={{ margin: '12px 0' }} />
        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
          <span style={{ fontWeight: 700 }}>Grand Total</span>
          <span style={{ fontWeight: 800, fontSize: '1.1rem', color: 'var(--color-primary-light)' }}>₹{grand}</span>
        </div>
      </div>

      {/* Place Order */}
      <button id="place-order-btn" className="btn-primary" onClick={handlePlaceOrder} disabled={loading} style={{ marginBottom: 24 }}>
        {loading ? '⏳ Placing Order...' : `🚀 Place Order — ₹${grand}`}
      </button>

      <BottomNav />
    </div>
  );
}
