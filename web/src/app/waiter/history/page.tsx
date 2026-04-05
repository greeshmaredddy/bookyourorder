'use client';
import { useState } from 'react';
import { CheckCircle, Clock } from 'lucide-react';

const MOCK_DONE = Array.from({ length: 12 }, (_, i) => ({
  id: 200 + i,
  tableNumber: `T${(i % 10) + 1}`,
  customerName: ['Rahul S.', 'Priya M.', 'Arjun K.', 'Sneha R.'][i % 4],
  finalAmount: [530, 280, 920, 440, 160, 650, 380, 720, 200, 840, 310, 590][i],
  itemCount: (i % 5) + 1,
  deliveredAt: new Date(Date.now() - (i + 1) * 25 * 60000).toISOString(),
  serviceType: i % 3 === 0 ? 'SELF_SERVICE' : 'WAITER_SERVICE',
}));

export default function WaiterHistoryPage() {
  const [orders] = useState(MOCK_DONE);
  const totalRevenue = orders.reduce((sum, o) => sum + o.finalAmount, 0);
  const avgTime = 18;

  return (
    <div>
      {/* Summary */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 10, marginBottom: 20 }}>
        <div className="card" style={{ padding: '14px', textAlign: 'center' }}>
          <p style={{ fontSize: '1.4rem', fontWeight: 800, color: '#10b981' }}>{orders.length}</p>
          <p style={{ fontSize: '0.65rem', color: 'var(--text-muted)', marginTop: 2 }}>Served Today</p>
        </div>
        <div className="card" style={{ padding: '14px', textAlign: 'center' }}>
          <p style={{ fontSize: '1.1rem', fontWeight: 800, color: 'var(--color-primary-light)' }}>₹{totalRevenue.toLocaleString()}</p>
          <p style={{ fontSize: '0.65rem', color: 'var(--text-muted)', marginTop: 2 }}>Revenue</p>
        </div>
        <div className="card" style={{ padding: '14px', textAlign: 'center' }}>
          <p style={{ fontSize: '1.4rem', fontWeight: 800, color: '#f59e0b' }}>{avgTime}m</p>
          <p style={{ fontSize: '0.65rem', color: 'var(--text-muted)', marginTop: 2 }}>Avg Time</p>
        </div>
      </div>

      {/* Completed Order Cards */}
      <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
        {orders.map((order) => (
          <div key={order.id} className="card" style={{ padding: '14px 16px', display: 'flex', alignItems: 'center', gap: 14 }}>
            <div style={{ width: 40, height: 40, borderRadius: '50%', background: 'rgba(16,185,129,0.15)', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
              <CheckCircle size={20} color="#10b981" />
            </div>
            <div style={{ flex: 1 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <p style={{ fontWeight: 700, fontSize: '0.9rem' }}>
                  #{order.id}
                  {order.serviceType === 'WAITER_SERVICE' ? ` · Table ${order.tableNumber}` : ' · Self Service'}
                </p>
                <p style={{ fontWeight: 700, color: '#10b981' }}>₹{order.finalAmount}</p>
              </div>
              <div style={{ display: 'flex', gap: 12, marginTop: 4 }}>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>👤 {order.customerName}</span>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: 3 }}>
                  <Clock size={11} />
                  {new Date(order.deliveredAt).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' })}
                </span>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{order.itemCount} items</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
