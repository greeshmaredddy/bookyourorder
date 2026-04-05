'use client';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { authApi } from '@/lib/api';
import toast from 'react-hot-toast';
import { User, ArrowLeft } from 'lucide-react';

export default function RegisterPage() {
  const router = useRouter();
  const { pendingPhone, setToken, setUser } = useAuthStore();
  const [name, setName] = useState('');
  const [loading, setLoading] = useState(false);

  const handleRegister = async () => {
    if (!name.trim() || name.trim().length < 2) { toast.error('Enter your full name'); return; }
    if (!pendingPhone) { router.push('/login'); return; }
    setLoading(true);
    try {
      const res = await authApi.register(name.trim(), pendingPhone);
      const data = res.data;
      if (data?.success) {
        // Backend signup creates user AND sends OTP
        toast.success('Account created! OTP sent to your phone 📲');
        router.push('/verify');
      } else {
        toast.error(data?.message || 'Registration failed');
      }
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      if (msg?.toLowerCase().includes('already exists')) {
        toast.success('Account already exists! Sending OTP...');
        // Try sending OTP directly since user exists
        try {
          await authApi.sendOtp(pendingPhone);
          router.push('/verify');
        } catch {
          router.push('/login');
        }
      } else {
        toast.error(msg || 'Registration failed. Try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', padding: '0 24px' }}>
      <div style={{ display: 'flex', alignItems: 'center', paddingTop: 24, marginBottom: 48 }}>
        <button className="btn-ghost" onClick={() => router.push('/verify')}>
          <ArrowLeft size={22} />
        </button>
      </div>

      <div style={{ fontSize: '3rem', textAlign: 'center', marginBottom: 20 }}>👋</div>
      <h1 style={{ fontSize: '1.6rem', fontWeight: 800, textAlign: 'center', marginBottom: 8 }}>Create Account</h1>
      <p style={{ textAlign: 'center', color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: 40 }}>
        Tell us your name to get started
      </p>

      <div className="card" style={{ padding: '28px 20px' }}>
        <label style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', fontWeight: 600, display: 'block', marginBottom: 8 }}>
          Full Name
        </label>
        <div style={{ position: 'relative', marginBottom: 24 }}>
          <User size={18} style={{ position: 'absolute', left: 14, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
          <input
            id="name-input"
            className="input-field"
            type="text"
            placeholder="e.g. Rahul Sharma"
            value={name}
            onChange={(e) => setName(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && handleRegister()}
            style={{ paddingLeft: 44 }}
            autoFocus
          />
        </div>

        <div style={{ background: 'rgba(124,58,237,0.08)', borderRadius: 'var(--radius-md)', padding: '12px 14px', marginBottom: 20 }}>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
            📱 Signing up with <span style={{ color: 'var(--color-primary-light)', fontWeight: 600 }}>+91 {pendingPhone}</span>
          </p>
        </div>

        <button
          id="register-btn"
          className="btn-primary"
          onClick={handleRegister}
          disabled={loading || name.trim().length < 2}
        >
          {loading ? '⏳ Creating account...' : '🚀 Create Account'}
        </button>
      </div>
    </div>
  );
}
