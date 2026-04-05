'use client';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { authApi } from '@/lib/api';
import { OtpInput } from '@/components/OtpInput';
import toast from 'react-hot-toast';
import { ArrowLeft } from 'lucide-react';

export default function VerifyPage() {
  const router        = useRouter();
  const { pendingPhone, setPendingPhone, setToken, setUser } = useAuthStore();
  const [otp,     setOtp    ] = useState('');
  const [loading, setLoading] = useState(false);
  const [resendCd, setResendCd] = useState(30);

  const startCountdown = () => {
    setResendCd(30);
    const t = setInterval(() => setResendCd((c) => { if (c <= 1) { clearInterval(t); return 0; } return c - 1; }), 1000);
  };

  const handleVerify = async () => {
    if (otp.length !== 4) { toast.error('Enter all 4 digits'); return; }
    if (!pendingPhone) { router.push('/login'); return; }
    setLoading(true);
    try {
      const res = await authApi.verifyOtp(pendingPhone, otp);
      // Backend returns { success, message, token, user } directly
      const data = res.data;
      if (data?.success && data?.token) {
        setToken(data.token);
        setUser(data.user);
        toast.success(`Welcome, ${data.user?.name || 'there'}! 🎉`);
        router.push('/');
      } else {
        toast.error(data?.message || 'Verification failed');
      }
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      toast.error(msg || 'Invalid OTP. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleResend = async () => {
    if (!pendingPhone || resendCd > 0) return;
    try {
      await authApi.sendOtp(pendingPhone);
      toast.success('OTP resent!');
      setOtp('');
      startCountdown();
    } catch {
      toast.error('Failed to resend OTP');
    }
  };

  return (
    <div style={{ minHeight: '100vh', padding: '0 24px' }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', paddingTop: 24, marginBottom: 48 }}>
        <button className="btn-ghost" onClick={() => router.push('/login')}>
          <ArrowLeft size={22} />
        </button>
      </div>

      <div style={{ fontSize: '3rem', textAlign: 'center', marginBottom: 20 }}>🔐</div>
      <h1 style={{ fontSize: '1.6rem', fontWeight: 800, textAlign: 'center', marginBottom: 8 }}>Verify OTP</h1>
      <p style={{ textAlign: 'center', color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: 8 }}>
        Sent to <span style={{ color: 'var(--color-primary-light)', fontWeight: 600 }}>+91 {pendingPhone}</span>
      </p>
      <button
        onClick={() => { setPendingPhone(''); router.push('/login'); }}
        style={{ display: 'block', margin: '0 auto 36px', background: 'none', border: 'none', color: 'var(--text-muted)', fontSize: '0.8rem', cursor: 'pointer', textDecoration: 'underline' }}
      >
        Change number
      </button>

      <OtpInput value={otp} onChange={setOtp} length={4} />

      <div style={{ marginTop: 32 }}>
        <button
          id="verify-otp-btn"
          className="btn-primary"
          onClick={handleVerify}
          disabled={loading || otp.length !== 4}
        >
          {loading ? '⏳ Verifying...' : 'Verify & Continue'}
        </button>
      </div>

      <div style={{ textAlign: 'center', marginTop: 24 }}>
        {resendCd > 0 ? (
          <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>
            Resend OTP in <span style={{ color: 'var(--color-primary-light)', fontWeight: 600 }}>{resendCd}s</span>
          </p>
        ) : (
          <button onClick={handleResend} style={{ background: 'none', border: 'none', color: 'var(--color-primary-light)', fontSize: '0.9rem', fontWeight: 600, cursor: 'pointer' }}>
            Resend OTP
          </button>
        )}
      </div>

      <div style={{ textAlign: 'center', marginTop: 48, padding: '0 16px' }}>
        <p style={{ fontSize: '0.78rem', color: 'var(--text-muted)', lineHeight: 1.6 }}>
          🔒 We never share your number. OTP expires in 10 minutes. Max 5 attempts.
        </p>
      </div>
    </div>
  );
}
