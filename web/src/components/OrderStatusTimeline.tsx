'use client';
import { Check, Clock, ChefHat, BellRing, Utensils } from 'lucide-react';

const STEPS = [
  { key: 'PLACED',    label: 'Order Placed',  icon: Check,      desc: 'We received your order!' },
  { key: 'PREPARING', label: 'Preparing',     icon: ChefHat,    desc: 'Kitchen is working on it' },
  { key: 'READY',     label: 'Ready',         icon: BellRing,   desc: 'Your order is ready!' },
  { key: 'SERVED',    label: 'Served',        icon: Utensils,   desc: 'Enjoy your meal 😊' },
];

const ORDER_INDEX: Record<string, number> = {
  PLACED: 0, PREPARING: 1, READY: 2, SERVED: 3, DELIVERED: 3,
};

interface Props { status: string; }

export function OrderStatusTimeline({ status }: Props) {
  const currentIdx = ORDER_INDEX[status] ?? 0;
  const cancelled  = status === 'CANCELLED';

  if (cancelled) {
    return (
      <div style={{
        textAlign: 'center', padding: '32px 20px',
        background: 'rgba(239,68,68,0.08)', borderRadius: 'var(--radius-lg)',
        border: '1px solid rgba(239,68,68,0.2)',
      }}>
        <div style={{ fontSize: '3rem', marginBottom: 12 }}>❌</div>
        <p style={{ color: '#ef4444', fontWeight: 700, fontSize: '1.1rem' }}>Order Cancelled</p>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginTop: 6 }}>Contact the restaurant for more info</p>
      </div>
    );
  }

  return (
    <div style={{ padding: '8px 0' }}>
      {STEPS.map((step, idx) => {
        const done    = idx < currentIdx;
        const active  = idx === currentIdx;
        const pending = idx > currentIdx;
        const Icon    = step.icon;

        return (
          <div key={step.key} style={{ display: 'flex', alignItems: 'flex-start', gap: 16, marginBottom: 4 }}>
            {/* Dot + Line */}
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', width: 40 }}>
              <div style={{
                width: 40, height: 40, borderRadius: '50%',
                background: done ? 'var(--color-green)' : active ? 'var(--color-primary)' : 'var(--bg-card)',
                border: `2px solid ${done ? 'var(--color-green)' : active ? 'var(--color-primary)' : 'var(--border-color)'}`,
                display: 'flex', alignItems: 'center', justifyContent: 'center',
                boxShadow: active ? '0 0 16px rgba(124,58,237,0.5)' : 'none',
                transition: 'all 0.3s',
                flexShrink: 0,
              }}>
                {done ? (
                  <Check size={18} color="#fff" />
                ) : active ? (
                  <Icon size={18} color="#fff" />
                ) : (
                  <Clock size={16} color="var(--text-muted)" />
                )}
              </div>
              {idx < STEPS.length - 1 && (
                <div style={{
                  width: 2, height: 36,
                  background: done ? 'var(--color-green)' : 'var(--border-color)',
                  transition: 'background 0.5s',
                  margin: '4px 0',
                }} />
              )}
            </div>

            {/* Content */}
            <div style={{ paddingTop: 8, paddingBottom: idx < STEPS.length - 1 ? 0 : 0 }}>
              <p style={{
                fontWeight: 700, fontSize: '0.95rem',
                color: done ? 'var(--color-green)' : active ? 'var(--text-primary)' : 'var(--text-disabled)',
              }}>
                {step.label}
              </p>
              {active && (
                <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginTop: 2 }}>
                  {step.desc}
                </p>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
}
