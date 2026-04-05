'use client';
import { useEffect, useRef, useState } from 'react';
import { useRouter } from 'next/navigation';
import { BottomNav } from '@/components/BottomNav';
import { ArrowLeft, QrCode, AlertCircle } from 'lucide-react';
import toast from 'react-hot-toast';

export default function ScanPage() {
  const router = useRouter();
  const [scanning, setScanning] = useState(false);
  const [error, setError]       = useState('');
  const scannerRef = useRef<unknown>(null);
  const scannerDivId = 'qr-reader-element';

  const parseQrData = (text: string): { restaurantId: number; table?: string } | null => {
    try {
      // Try JSON format: { "restaurantId": 1, "table": "5" }
      const parsed = JSON.parse(text);
      if (parsed.restaurantId) return parsed;
    } catch { /* ignore */ }
    // Try URL format: /restaurant/1?table=5
    const urlMatch = text.match(/restaurant[\/=](\d+)/i);
    if (urlMatch) {
      const tableMatch = text.match(/table[=_](\w+)/i);
      return { restaurantId: Number(urlMatch[1]), table: tableMatch?.[1] };
    }
    // Try plain number
    if (/^\d+$/.test(text.trim())) {
      return { restaurantId: Number(text.trim()) };
    }
    return null;
  };

  const startScanner = async () => {
    setScanning(true);
    setError('');
    try {
      const { Html5QrcodeScanner } = await import('html5-qrcode');
      const scanner = new Html5QrcodeScanner(
        scannerDivId,
        { fps: 10, qrbox: { width: 250, height: 250 }, aspectRatio: 1 },
        false
      );
      scannerRef.current = scanner;
      scanner.render(
        (text: string) => {
          const qrData = parseQrData(text);
          if (qrData) {
            toast.success('QR scanned! Loading menu... 🎉');
            scanner.clear();
            setScanning(false);
            const url = `/restaurant/${qrData.restaurantId}${qrData.table ? `?table=${qrData.table}` : ''}`;
            router.push(url);
          } else {
            toast.error('Invalid QR code. Try again.');
          }
        },
        () => { /* scan errors are normal */ }
      );
    } catch (err) {
      console.error(err);
      setError('Camera not available or permission denied.');
      setScanning(false);
    }
  };

  const stopScanner = () => {
    if (scannerRef.current) {
      const s = scannerRef.current as { clear: () => void };
      s.clear().catch(console.error);
      scannerRef.current = null;
    }
    setScanning(false);
  };

  useEffect(() => {
    return () => { if (scannerRef.current) stopScanner(); };
  }, []);

  return (
    <div className="page-content" style={{ padding: '0 16px' }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, paddingTop: 24, marginBottom: 32 }}>
        <button className="btn-ghost" onClick={() => { stopScanner(); router.back(); }}>
          <ArrowLeft size={22} />
        </button>
        <h1 style={{ fontSize: '1.2rem', fontWeight: 700 }}>Scan QR Code</h1>
      </div>

      {/* Instruction */}
      <div style={{ textAlign: 'center', marginBottom: 28 }}>
        <div style={{ fontSize: '3rem', marginBottom: 12 }}>📷</div>
        <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', lineHeight: 1.6 }}>
          Point your camera at the QR code on your table. We'll instantly show you the menu!
        </p>
      </div>

      {/* Scanner area */}
      {!scanning ? (
        <div>
          <div style={{
            width: '100%', aspectRatio: '1', maxWidth: 300, margin: '0 auto 24px',
            borderRadius: 'var(--radius-xl)',
            background: 'var(--bg-card)',
            border: '2px dashed var(--border-color)',
            display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 16,
          }}>
            <QrCode size={80} color="var(--color-primary)" strokeWidth={1} />
            <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Camera will open here</p>
          </div>
          <button className="btn-primary" id="start-scanner-btn" onClick={startScanner}>
            📷 Start Camera & Scan
          </button>
        </div>
      ) : (
        <div>
          {/* Scanner container */}
          <div style={{
            borderRadius: 'var(--radius-xl)', overflow: 'hidden',
            border: '2px solid var(--color-primary)',
            boxShadow: 'var(--shadow-glow)',
            marginBottom: 20,
            maxWidth: 340, margin: '0 auto 20px',
          }}>
            <div id={scannerDivId} />
          </div>
          <button className="btn-secondary" onClick={stopScanner}>
            ✕ Cancel Scan
          </button>
        </div>
      )}

      {error && (
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginTop: 20, padding: '12px 16px', background: 'rgba(239,68,68,0.1)', borderRadius: 'var(--radius-md)', border: '1px solid rgba(239,68,68,0.3)' }}>
          <AlertCircle size={18} color="#ef4444" />
          <p style={{ color: '#ef4444', fontSize: '0.85rem' }}>{error}</p>
        </div>
      )}

      {/* Manual entry option */}
      <div style={{ marginTop: 32 }}>
        <div className="divider" />
        <p style={{ textAlign: 'center', color: 'var(--text-muted)', fontSize: '0.82rem', marginBottom: 14 }}>
          Or browse without scanning
        </p>
        <button className="btn-secondary" onClick={() => router.push('/')}>
          🍽️ Browse All Restaurants
        </button>
      </div>

      {/* How it works */}
      <div className="card" style={{ marginTop: 28, padding: '16px' }}>
        <p style={{ fontWeight: 700, fontSize: '0.9rem', marginBottom: 12 }}>How QR Ordering Works</p>
        {[
          { icon: '📱', text: 'Scan the QR at your table' },
          { icon: '🍔', text: "Browse the restaurant's menu" },
          { icon: '🛒', text: 'Add items and place your order' },
          { icon: '🧑‍🍳', text: 'Kitchen prepares, waiter serves you' },
        ].map((step, i) => (
          <div key={i} style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: i < 3 ? 10 : 0 }}>
            <span style={{ fontSize: '1.2rem' }}>{step.icon}</span>
            <p style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>{step.text}</p>
          </div>
        ))}
      </div>

      <BottomNav />
    </div>
  );
}
