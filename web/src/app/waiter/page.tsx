'use client';
import { useState, useEffect, useCallback } from 'react';
import { orderApi } from '@/lib/api';
import { Clock, RefreshCw, MessageSquare, ChevronDown, ChevronUp, CheckCircle, AlertTriangle } from 'lucide-react';
import toast from 'react-hot-toast';

const STATUS_FLOW = ['ACCEPTED', 'CONFIRMED', 'PREPARING', 'READY_TO_PICK', 'DELIVERED'];
const STATUS_LABELS: Record<string, string> = {
  ACCEPTED: 'Accepted', CONFIRMED: 'Confirmed', PREPARING: 'Preparing',
  READY_TO_PICK: 'Ready to Pick', DELIVERED: 'Delivered', CANCELLED: 'Cancelled',
};
const STATUS_COLOR: Record<string, string> = {
  ACCEPTED: '#60a5fa', CONFIRMED: '#818cf8', PREPARING: '#f59e0b',
  READY_TO_PICK: '#10b981', DELIVERED: '#a855f7', CANCELLED: '#ef4444',
};
const STATUS_BG: Record<string, string> = {
  ACCEPTED: 'rgba(96,165,250,0.1)', CONFIRMED: 'rgba(129,140,248,0.1)', PREPARING: 'rgba(245,158,11,0.1)',
  READY_TO_PICK: 'rgba(16,185,129,0.1)', DELIVERED: 'rgba(168,85,247,0.1)', CANCELLED: 'rgba(239,68,68,0.1)',
};

const MOCK_ACTIVE_ORDERS = [
  {
    id: 301, status: 'PREPARING', tableNumber: '5', serviceType: 'WAITER_SERVICE',
    customerName: 'Rahul S.', createdAt: new Date(Date.now() - 8 * 60000).toISOString(), waiterNotes: '',
    items: [
      { menuItemName: 'Butter Chicken', quantity: 1, totalPrice: 340, specialInstructions: 'Less spicy' },
      { menuItemName: 'Butter Naan', quantity: 2, totalPrice: 90, specialInstructions: '' },
      { menuItemName: 'Mango Lassi', quantity: 1, totalPrice: 100, specialInstructions: '' },
    ], finalAmount: 530
  },
  {
    id: 302, status: 'READY_TO_PICK', tableNumber: '3', serviceType: 'WAITER_SERVICE',
    customerName: 'Priya M.', createdAt: new Date(Date.now() - 20 * 60000).toISOString(), waiterNotes: 'Customer is in a hurry',
    items: [
      { menuItemName: 'Paneer Tikka', quantity: 1, totalPrice: 220, specialInstructions: '' },
      { menuItemName: 'Garlic Cheese Naan', quantity: 2, totalPrice: 150, specialInstructions: '' },
    ], finalAmount: 370
  },
  {
    id: 303, status: 'CONFIRMED', tableNumber: '', serviceType: 'SELF_SERVICE',
    customerName: 'Arjun K.', createdAt: new Date(Date.now() - 3 * 60000).toISOString(), waiterNotes: '',
    items: [
      { menuItemName: 'Veg Spring Rolls', quantity: 2, totalPrice: 320, specialInstructions: '' },
      { menuItemName: 'Masala Chai', quantity: 2, totalPrice: 120, specialInstructions: '' },
    ], finalAmount: 440
  },
  {
    id: 304, status: 'ACCEPTED', tableNumber: '8', serviceType: 'WAITER_SERVICE',
    customerName: 'Sneha R.', createdAt: new Date(Date.now() - 1 * 60000).toISOString(), waiterNotes: '',
    items: [
      { menuItemName: 'Dal Makhani', quantity: 1, totalPrice: 220, specialInstructions: 'Extra creamy' },
      { menuItemName: 'Jeera Rice', quantity: 1, totalPrice: 120, specialInstructions: '' },
      { menuItemName: 'Gulab Jamun', quantity: 2, totalPrice: 180, specialInstructions: 'Warm please' },
    ], finalAmount: 520
  },
];

type Order = typeof MOCK_ACTIVE_ORDERS[0];

function getMinutesAgo(dateStr: string) {
  return Math.floor((Date.now() - new Date(dateStr).getTime()) / 60000);
}

function OrderCard({ order, onStatusChange }: { order: Order; onStatusChange: (id: number, status: string) => void }) {
  const [expanded, setExpanded]   = useState(false);
  const [noteInput, setNoteInput] = useState(order.waiterNotes);
  const [savingNote, setSavingNote] = useState(false);
  const [updatingStatus, setUpdatingStatus] = useState(false);
  const minsAgo = getMinutesAgo(order.createdAt);
  const isUrgent = minsAgo >= 15 && order.status !== 'READY_TO_PICK' && order.status !== 'DELIVERED';
  const nextStatus = STATUS_FLOW[STATUS_FLOW.indexOf(order.status) + 1];
  const currentStep = STATUS_FLOW.indexOf(order.status);

  const handleStatusUpdate = async () => {
    if (!nextStatus) return;
    setUpdatingStatus(true);
    try {
      await orderApi.updateStatus(order.id, nextStatus);
      onStatusChange(order.id, nextStatus);
      toast.success(`Order #${order.id} → ${STATUS_LABELS[nextStatus]}`);
    } catch {
      onStatusChange(order.id, nextStatus);
      toast.success(`Order #${order.id} → ${STATUS_LABELS[nextStatus]} (demo)`);
    } finally {
      setUpdatingStatus(false);
    }
  };

  const handleSaveNote = async () => {
    setSavingNote(true);
    try {
      await orderApi.addWaiterNotes(order.id, noteInput);
      toast.success('Note saved');
    } catch {
      toast.success('Note saved (demo)');
    } finally {
      setSavingNote(false);
    }
  };

  return (
    <div style={{
      background: 'var(--bg-card)',
      border: `1px solid ${isUrgent ? 'rgba(239,68,68,0.4)' : 'var(--border-color)'}`,
      borderLeft: `4px solid ${STATUS_COLOR[order.status]}`,
      borderRadius: 'var(--radius-lg)',
      marginBottom: 14,
      overflow: 'hidden',
      boxShadow: isUrgent ? '0 0 20px rgba(239,68,68,0.15)' : 'var(--shadow-card)',
      animation: order.status === 'READY_TO_PICK' ? 'pulse 2s infinite' : 'none',
    }}>
      {/* Header */}
      <div style={{ padding: '14px 16px', display: 'flex', gap: 12, alignItems: 'flex-start' }}>
        {/* Status dot + info */}
        <div style={{ flex: 1 }}>
          <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap', marginBottom: 8 }}>
            <span style={{ fontWeight: 800, fontSize: '1rem', color: 'var(--text-primary)' }}>
              #{order.id}
              {order.serviceType === 'WAITER_SERVICE' && order.tableNumber && (
                <span style={{ color: 'var(--color-primary-light)', fontWeight: 600, fontSize: '0.88rem' }}> · Table {order.tableNumber}</span>
              )}
              {order.serviceType === 'SELF_SERVICE' && (
                <span style={{ color: 'var(--text-muted)', fontWeight: 500, fontSize: '0.78rem' }}> · Self Service</span>
              )}
            </span>
            <span style={{ padding: '3px 10px', borderRadius: 'var(--radius-full)', fontSize: '0.72rem', fontWeight: 700, background: STATUS_BG[order.status], color: STATUS_COLOR[order.status], border: `1px solid ${STATUS_COLOR[order.status]}40` }}>
              {STATUS_LABELS[order.status]}
            </span>
            {isUrgent && (
              <span style={{ padding: '3px 10px', borderRadius: 'var(--radius-full)', fontSize: '0.72rem', fontWeight: 700, background: 'rgba(239,68,68,0.15)', color: '#ef4444', display: 'flex', alignItems: 'center', gap: 4 }}>
                <AlertTriangle size={11} /> Waiting {minsAgo}m
              </span>
            )}
          </div>

          <div style={{ display: 'flex', gap: 12, color: 'var(--text-muted)', fontSize: '0.78rem', flexWrap: 'wrap' }}>
            <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
              <Clock size={12} /> {minsAgo}m ago
            </span>
            <span>👤 {order.customerName}</span>
            <span style={{ fontWeight: 700, color: 'var(--text-primary)' }}>₹{order.finalAmount}</span>
          </div>
        </div>

        {/* Expand toggle */}
        <button className="btn-ghost" onClick={() => setExpanded((e) => !e)} style={{ flexShrink: 0 }}>
          {expanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
        </button>
      </div>

      {/* Progress bar */}
      <div style={{ padding: '0 16px 12px' }}>
        <div style={{ display: 'flex', gap: 4 }}>
          {STATUS_FLOW.slice(0, -1).map((_, i) => (
            <div key={i} style={{ flex: 1, height: 4, borderRadius: 2, background: i <= currentStep ? STATUS_COLOR[order.status] : 'var(--border-color)', transition: 'background 0.4s' }} />
          ))}
        </div>
      </div>

      {/* Summary items (collapsed view) */}
      {!expanded && (
        <div style={{ padding: '0 16px 14px', display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          {order.items.map((item, i) => (
            <span key={i} className="badge badge-purple" style={{ fontSize: '0.72rem' }}>
              {item.quantity}× {item.menuItemName}
            </span>
          ))}
        </div>
      )}

      {/* Expanded detail */}
      {expanded && (
        <div style={{ borderTop: '1px solid var(--border-color)', padding: '14px 16px' }}>
          {/* Items list */}
          <p style={{ fontWeight: 700, fontSize: '0.82rem', color: 'var(--text-muted)', marginBottom: 10, textTransform: 'uppercase', letterSpacing: 0.5 }}>Items</p>
          {order.items.map((item, i) => (
            <div key={i} style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8, padding: '8px 12px', background: 'var(--bg-secondary)', borderRadius: 'var(--radius-md)' }}>
              <div>
                <p style={{ fontWeight: 600, fontSize: '0.88rem' }}>{item.quantity}× {item.menuItemName}</p>
                {item.specialInstructions && (
                  <p style={{ fontSize: '0.72rem', color: '#f59e0b', marginTop: 2 }}>⚠️ {item.specialInstructions}</p>
                )}
              </div>
              <p style={{ fontWeight: 700, fontSize: '0.88rem' }}>₹{item.totalPrice}</p>
            </div>
          ))}

          {/* Waiter note */}
          <div style={{ marginTop: 14 }}>
            <label style={{ fontSize: '0.78rem', fontWeight: 700, color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: 6, marginBottom: 6 }}>
              <MessageSquare size={14} /> Waiter Note
            </label>
            <div style={{ display: 'flex', gap: 8 }}>
              <input
                className="input-field"
                placeholder="Add a note for this order..."
                value={noteInput}
                onChange={(e) => setNoteInput(e.target.value)}
                style={{ flex: 1, padding: '8px 12px', fontSize: '0.82rem' }}
              />
              <button className="btn-secondary" style={{ width: 'auto', padding: '8px 14px', fontSize: '0.78rem' }} onClick={handleSaveNote} disabled={savingNote}>
                {savingNote ? '...' : 'Save'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Action Footer */}
      {nextStatus && (
        <div style={{ padding: '10px 16px 14px' }}>
          <button
            className="btn-primary"
            onClick={handleStatusUpdate}
            disabled={updatingStatus}
            style={{
              background: `linear-gradient(135deg, ${STATUS_COLOR[nextStatus]}, ${STATUS_COLOR[nextStatus]}cc)`,
              boxShadow: `0 4px 16px ${STATUS_COLOR[nextStatus]}40`,
              gap: 8, fontSize: '0.88rem',
            }}>
            {updatingStatus ? '⏳ Updating...' : (
              <>
                <CheckCircle size={16} />
                Mark as {STATUS_LABELS[nextStatus]}
              </>
            )}
          </button>
        </div>
      )}
      {order.status === 'DELIVERED' && (
        <div style={{ padding: '10px 16px 14px' }}>
          <div style={{ textAlign: 'center', padding: '8px', background: 'rgba(168,85,247,0.1)', borderRadius: 'var(--radius-md)', color: '#a855f7', fontWeight: 700, fontSize: '0.85rem' }}>
            ✅ Delivered!
          </div>
        </div>
      )}
    </div>
  );
}

export default function WaiterDashboard() {
  const [orders, setOrders]       = useState<Order[]>(MOCK_ACTIVE_ORDERS);
  const [loading, setLoading]     = useState(false);
  const [lastRefresh, setLastRefresh] = useState(new Date());
  const [filterStatus, setFilterStatus] = useState('ALL');

  const fetchOrders = useCallback(async () => {
    setLoading(true);
    try {
      const res = await orderApi.getActiveByRestaurant(1);
      const data = res.data?.data || res.data;
      if (Array.isArray(data) && data.length) setOrders(data);
    } catch {
      // keep mock
    } finally {
      setLoading(false);
      setLastRefresh(new Date());
    }
  }, []);

  useEffect(() => {
    const interval = setInterval(fetchOrders, 12000);
    return () => clearInterval(interval);
  }, [fetchOrders]);

  const handleStatusChange = (id: number, newStatus: string) => {
    setOrders((prev) => prev.map((o) => o.id === id ? { ...o, status: newStatus } : o));
  };

  const activeOrders   = orders.filter((o) => o.status !== 'DELIVERED' && o.status !== 'CANCELLED');
  const displayOrders  = filterStatus === 'ALL' ? activeOrders : activeOrders.filter((o) => o.status === filterStatus);
  const urgentCount    = activeOrders.filter((o) => getMinutesAgo(o.createdAt) >= 15).length;
  const readyCount     = activeOrders.filter((o) => o.status === 'READY_TO_PICK').length;

  return (
    <div>
      {/* Alerts */}
      {readyCount > 0 && (
        <div style={{ marginBottom: 12, padding: '12px 16px', background: 'rgba(16,185,129,0.12)', border: '1px solid rgba(16,185,129,0.4)', borderRadius: 'var(--radius-lg)', display: 'flex', alignItems: 'center', gap: 10, animation: 'pulse 1.5s infinite' }}>
          <CheckCircle size={18} color="#10b981" />
          <p style={{ color: '#10b981', fontWeight: 700, fontSize: '0.9rem' }}>
            {readyCount} {readyCount === 1 ? 'order is' : 'orders are'} READY TO SERVE! 🔔
          </p>
        </div>
      )}
      {urgentCount > 0 && (
        <div style={{ marginBottom: 12, padding: '12px 16px', background: 'rgba(239,68,68,0.08)', border: '1px solid rgba(239,68,68,0.3)', borderRadius: 'var(--radius-lg)', display: 'flex', alignItems: 'center', gap: 10 }}>
          <AlertTriangle size={18} color="#ef4444" />
          <p style={{ color: '#ef4444', fontWeight: 600, fontSize: '0.85rem' }}>
            {urgentCount} {urgentCount === 1 ? 'order needs' : 'orders need'} attention (waiting 15+ min)
          </p>
        </div>
      )}

      {/* Stats + Refresh */}
      <div style={{ display: 'flex', gap: 10, marginBottom: 16, alignItems: 'center' }}>
        {[
          { label: 'Active', value: activeOrders.length, color: 'var(--color-primary)' },
          { label: 'Preparing', value: activeOrders.filter((o) => o.status === 'PREPARING').length, color: '#f59e0b' },
          { label: 'Ready', value: readyCount, color: '#10b981' },
        ].map(({ label, value, color }) => (
          <div key={label} className="card" style={{ flex: 1, padding: '12px 14px', textAlign: 'center' }}>
            <p style={{ fontSize: '1.4rem', fontWeight: 800, color }}>{value}</p>
            <p style={{ fontSize: '0.65rem', color: 'var(--text-muted)', marginTop: 2 }}>{label}</p>
          </div>
        ))}
        <button className="btn-ghost" style={{ padding: 12, background: 'var(--bg-card)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-color)', flexShrink: 0 }} onClick={fetchOrders}>
          <RefreshCw size={16} color={loading ? 'var(--color-primary-light)' : 'var(--text-muted)'} style={{ animation: loading ? 'spin 1s linear infinite' : 'none' }} />
        </button>
      </div>

      {/* Status filter */}
      <div style={{ display: 'flex', gap: 6, marginBottom: 16, overflowX: 'auto', scrollbarWidth: 'none', paddingBottom: 4 }}>
        {['ALL', ...STATUS_FLOW.slice(0, -1)].map((s) => (
          <button key={s} onClick={() => setFilterStatus(s)}
            style={{ flexShrink: 0, padding: '5px 14px', borderRadius: 'var(--radius-full)', fontSize: '0.72rem', fontWeight: 700, cursor: 'pointer', fontFamily: 'Poppins,sans-serif', border: `1.5px solid ${filterStatus === s ? (STATUS_COLOR[s] || 'var(--color-primary)') : 'var(--border-color)'}`, background: filterStatus === s ? STATUS_BG[s] || 'rgba(124,58,237,0.15)' : 'transparent', color: filterStatus === s ? STATUS_COLOR[s] || 'var(--color-primary-light)' : 'var(--text-muted)' }}>
            {s === 'ALL' ? 'All' : STATUS_LABELS[s]}
          </button>
        ))}
      </div>

      {/* Order Cards */}
      {displayOrders.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '60px 20px' }}>
          <div style={{ fontSize: '3rem', marginBottom: 12 }}>🎉</div>
          <p style={{ fontWeight: 700, fontSize: '1rem' }}>All caught up!</p>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginTop: 6 }}>No active orders right now</p>
        </div>
      ) : (
        displayOrders.map((order) => (
          <OrderCard key={order.id} order={order} onStatusChange={handleStatusChange} />
        ))
      )}

      <p style={{ fontSize: '0.72rem', color: 'var(--text-muted)', textAlign: 'center', marginTop: 12 }}>
        Last refreshed {lastRefresh.toLocaleTimeString()} · Auto-refreshes every 12s
      </p>

      <style>{`
        @keyframes spin { from{transform:rotate(0)} to{transform:rotate(360deg)} }
        @keyframes pulse { 0%,100%{opacity:1} 50%{opacity:0.75} }
      `}</style>
    </div>
  );
}
