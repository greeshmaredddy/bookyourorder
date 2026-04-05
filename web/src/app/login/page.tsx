'use client';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { authApi } from '@/lib/api';
import toast from 'react-hot-toast';
import { Phone, ChevronRight } from 'lucide-react';

export default function LoginPage() {
  const router = useRouter();
  const setPendingPhone = useAuthStore((s) => s.setPendingPhone);
  const [phone, setPhone] = useState('');  // 10-digit Indian number
  const [loading, setLoading] = useState(false);

  const handleSend = async () => {
    if (phone.length !== 10) { toast.error('Enter a valid 10-digit number'); return; }
    setLoading(true);
    try {
      const res = await authApi.sendOtp(phone);
      const data = res.data;
      if (data?.success === false && data?.message?.toLowerCase().includes('sign up')) {
        // User not registered — redirect to register page
        setPendingPhone(phone);
        toast('New here? Create an account first 👋', { icon: '📝' });
        router.push('/register');
        return;
      }
      setPendingPhone(phone);
      toast.success('OTP sent!');
      router.push('/verify');
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      if (msg?.toLowerCase().includes('sign up') || msg?.toLowerCase().includes('not found')) {
        setPendingPhone(phone);
        toast('New here? Create an account first 👋', { icon: '📝' });
        router.push('/register');
      } else {
        toast.error(msg || 'Failed to send OTP. Try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column', padding: '0 24px' }}>
      {/* Hero */}
      <div style={{ paddingTop: 80, paddingBottom: 48, textAlign: 'center' }}>
        <div style={{ fontSize: '4rem', marginBottom: 16 }}>🍽️</div>
        <h1 style={{ fontSize: '2rem', fontWeight: 800, lineHeight: 1.2, marginBottom: 12 }}>
          <span className="gradient-text">Dine Without</span><br />the Wait
        </h1>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.95rem', lineHeight: 1.6 }}>
          Scan, Browse, Order — your food comes to you.
        </p>
      </div>

      {/* Floating card */}
      <div className="card" style={{ padding: '28px 20px' }}>
        <h2 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: 6 }}>Enter your phone number</h2>
        <p style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginBottom: 20 }}>
          We'll send you a 4-digit OTP to verify
        </p>

        {/* Phone input */}
        <div style={{ display: 'flex', gap: 10, marginBottom: 20 }}>
          <div className="input-field" style={{ width: 70, textAlign: 'center', flexShrink: 0, padding: '14px 10px' }}>
            🇮🇳 +91
          </div>
          <input
            id="phone-input"
            className="input-field"
            type="tel"
            placeholder="98765 43210"
            value={phone}
            onChange={(e) => setPhone(e.target.value.replace(/\D/g, '').slice(0, 10))}
            onKeyDown={(e) => e.key === 'Enter' && handleSend()}
            inputMode="numeric"
            autoFocus
          />
        </div>

        <button
          id="send-otp-btn"
          className="btn-primary"
          onClick={handleSend}
          disabled={loading || phone.length !== 10}
          style={{ gap: 8 }}
        >
          {loading ? (
            <span style={{ display: 'inline-block', animation: 'spin 1s linear infinite' }}>⏳</span>
          ) : (
            <>Get OTP <ChevronRight size={18} /></>
          )}
        </button>

        <p style={{ textAlign: 'center', fontSize: '0.76rem', color: 'var(--text-muted)', marginTop: 16 }}>
          By continuing, you agree to our Terms & Privacy Policy
        </p>
      </div>

      {/* Features */}
      <div style={{ marginTop: 40, display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 12, paddingBottom: 40 }}>
        {[
          { emoji: '📱', text: 'Scan QR at table' },
          { emoji: '🍔', text: 'Browse & Order' },
          { emoji: '⚡', text: 'Live tracking' },
        ].map((f) => (
          <div key={f.text} className="card" style={{ padding: '16px 10px', textAlign: 'center' }}>
            <div style={{ fontSize: '1.8rem', marginBottom: 6 }}>{f.emoji}</div>
            <p style={{ fontSize: '0.72rem', color: 'var(--text-secondary)', fontWeight: 500 }}>{f.text}</p>
          </div>
        ))}
      </div>

      <style>{`@keyframes spin { from{transform:rotate(0)} to{transform:rotate(360deg)} }`}</style>
    </div>
  );
}
