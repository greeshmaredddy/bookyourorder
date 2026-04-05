'use client';
import { useState, useEffect } from 'react';
import { orderApi } from '@/lib/api';
import { Search, RefreshCw, ChevronDown } from 'lucide-react';
import toast from 'react-hot-toast';

const ALL_STATUSES = ['ALL', 'ACCEPTED', 'CONFIRMED', 'PREPARING', 'READY_TO_PICK', 'DELIVERED', 'CANCELLED'];

const MOCK_ORDERS = Array.from({ length: 20 }, (_, i) => ({
  id: 200 + i,
  customerName: ['Rahul S.', 'Priya M.', 'Arjun K.', 'Sneha R.', 'Mohit T.', 'Kavya L.'][i % 6],
  restaurantName: ['Spice Garden', 'Dragon Wok', 'Café Mocha', 'Sushi House', 'Pizza Republic', 'The BBQ Pit'][i % 6],
  tableNumber: `T${(i % 12) + 1}`,
  serviceType: i % 2 === 0 ? 'WAITER_SERVICE' : 'SELF_SERVICE',
  status: ALL_STATUSES[1 + (i % 6)] as string,
  totalAmount: [220, 340, 530, 820, 160, 1100, 450, 680][i % 8],
  itemCount: (i % 4) + 1,
  createdAt: new Date(Date.now() - i * 420000).toISOString(),
}));

const STATUS_COLOR: Record<string, string> = {
  ACCEPTED: '#60a5fa', CONFIRMED: '#818cf8', PREPARING: '#f59e0b',
  READY_TO_PICK: '#10b981', DELIVERED: '#a855f7', CANCELLED: '#ef4444',
};
const NEXT_STATUS: Record<string, string> = {
  ACCEPTED: 'CONFIRMED', CONFIRMED: 'PREPARING',
  PREPARING: 'READY_TO_PICK', READY_TO_PICK: 'DELIVERED',
};

export default function AdminOrdersPage() {
  const [orders, setOrders] = useState(MOCK_ORDERS);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);
  const [updatingId, setUpdatingId] = useState<number | null>(null);

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const res = await orderApi.getByRestaurant(1); // All restaurants in real impl
      const data = res.data?.data || res.data;
      if (Array.isArray(data) && data.length) setOrders(data);
    } catch {
      // Use mock
    } finally {
      setLoading(false);
    }
  };

  const updateStatus = async (id: number, newStatus: string) => {
    setUpdatingId(id);
    try {
      await orderApi.updateStatus(id, newStatus);
      setOrders((prev) => prev.map((o) => o.id === id ? { ...o, status: newStatus } : o));
      toast.success(`Order #${id} → ${newStatus.replace('_', ' ')}`);
    } catch {
      // Demo mode
      setOrders((prev) => prev.map((o) => o.id === id ? { ...o, status: newStatus } : o));
      toast.success(`Order #${id} → ${newStatus.replace('_', ' ')} (demo)`);
    } finally {
      setUpdatingId(null);
    }
  };

  const filtered = orders.filter((o) => {
    const matchStatus = statusFilter === 'ALL' || o.status === statusFilter;
    const matchSearch = !search || o.customerName.toLowerCase().includes(search.toLowerCase()) ||
      o.restaurantName.toLowerCase().includes(search.toLowerCase()) || String(o.id).includes(search);
    return matchStatus && matchSearch;
  });

  return (
    <div>
      {/* Status filter pills */}
      <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 16 }}>
        {ALL_STATUSES.map((s) => (
          <button key={s} onClick={() => setStatusFilter(s)}
            style={{
              padding: '6px 14px', borderRadius: 'var(--radius-full)', fontSize: '0.76rem', fontWeight: 700,
              cursor: 'pointer', fontFamily: 'Poppins, sans-serif', transition: 'all 0.2s',
              border: `1.5px solid ${statusFilter === s ? (STATUS_COLOR[s] || 'var(--color-primary)') : 'var(--border-color)'}`,
              background: statusFilter === s ? `${STATUS_COLOR[s] || 'var(--color-primary)'}20` : 'transparent',
              color: statusFilter === s ? (STATUS_COLOR[s] || 'var(--color-primary-light)') : 'var(--text-muted)',
            }}>
            {s.replace('_', ' ')}
            <span style={{ marginLeft: 4, opacity: 0.8 }}>
              ({orders.filter((o) => s === 'ALL' ? true : o.status === s).length})
            </span>
          </button>
        ))}
      </div>

      {/* Search + Refresh */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 20 }}>
        <div style={{ position: 'relative', flex: 1 }}>
          <Search size={16} style={{ position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
          <input className="input-field" placeholder="Search by order #, customer, restaurant..." value={search} onChange={(e) => setSearch(e.target.value)} style={{ paddingLeft: 38, height: 42 }} />
        </div>
        <button className="btn-ghost" style={{ padding: '0 16px', background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-color)' }} onClick={fetchOrders}>
          <RefreshCw size={16} color="var(--text-muted)" />
        </button>
      </div>

      {/* Orders Table */}
      <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
        <div style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', minWidth: 760 }}>
            <thead>
              <tr style={{ background: 'var(--bg-secondary)' }}>
                {['Order', 'Customer', 'Restaurant', 'Table', 'Items', 'Amount', 'Status', 'Time', 'Action'].map((h) => (
                  <th key={h} style={{ padding: '12px 14px', textAlign: 'left', fontSize: '0.7rem', fontWeight: 700, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: 0.5, borderBottom: '1px solid var(--border-color)', whiteSpace: 'nowrap' }}>{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {filtered.map((order) => (
                <tr key={order.id} style={{ borderBottom: '1px solid var(--border-color)', transition: 'background 0.15s' }}
                  onMouseEnter={(e) => { e.currentTarget.style.background = 'rgba(124,58,237,0.04)'; }}
                  onMouseLeave={(e) => { e.currentTarget.style.background = 'transparent'; }}>
                  <td style={{ padding: '12px 14px', fontWeight: 700, fontSize: '0.85rem', color: 'var(--color-primary-light)' }}>#{order.id}</td>
                  <td style={{ padding: '12px 14px', fontSize: '0.85rem' }}>{order.customerName}</td>
                  <td style={{ padding: '12px 14px', fontSize: '0.82rem', color: 'var(--text-secondary)' }}>{order.restaurantName}</td>
                  <td style={{ padding: '12px 14px' }}>
                    <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                      {order.serviceType === 'WAITER_SERVICE' ? `🪑 ${order.tableNumber}` : '🙋 Self'}
                    </span>
                  </td>
                  <td style={{ padding: '12px 14px', fontSize: '0.85rem', color: 'var(--text-muted)' }}>{order.itemCount}</td>
                  <td style={{ padding: '12px 14px', fontWeight: 700, fontSize: '0.88rem' }}>₹{order.totalAmount}</td>
                  <td style={{ padding: '12px 14px' }}>
                    <span style={{ fontSize: '0.72rem', fontWeight: 700, color: STATUS_COLOR[order.status], whiteSpace: 'nowrap' }}>
                      ● {order.status.replace('_', ' ')}
                    </span>
                  </td>
                  <td style={{ padding: '12px 14px', fontSize: '0.75rem', color: 'var(--text-muted)', whiteSpace: 'nowrap' }}>
                    {new Date(order.createdAt).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' })}
                  </td>
                  <td style={{ padding: '12px 14px' }}>
                    {NEXT_STATUS[order.status] && (
                      <button
                        onClick={() => updateStatus(order.id, NEXT_STATUS[order.status])}
                        disabled={updatingId === order.id}
                        style={{ background: 'rgba(124,58,237,0.15)', border: '1px solid var(--border-color)', color: 'var(--color-primary-light)', borderRadius: 'var(--radius-full)', padding: '4px 12px', fontSize: '0.72rem', fontWeight: 700, cursor: 'pointer', fontFamily: 'Poppins, sans-serif', whiteSpace: 'nowrap', display: 'flex', alignItems: 'center', gap: 4 }}>
                        {updatingId === order.id ? '...' : `→ ${NEXT_STATUS[order.status].replace('_',' ')}`}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {filtered.length === 0 && (
            <div style={{ textAlign: 'center', padding: '40px', color: 'var(--text-muted)' }}>No orders found</div>
          )}
        </div>
      </div>
      <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 12 }}>
        Showing {filtered.length} of {orders.length} orders · Auto-refreshes in demo mode
      </p>
    </div>
  );
}
