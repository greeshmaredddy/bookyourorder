'use client';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { Home, Search, QrCode, ShoppingBag, User } from 'lucide-react';
import { useCartStore } from '@/store/cartStore';
import styles from './BottomNav.module.css';

const NAV_ITEMS = [
  { href: '/',        icon: Home,       label: 'Home'    },
  { href: '/search',  icon: Search,     label: 'Search'  },
  { href: '/scan',    icon: QrCode,     label: 'Scan QR' },
  { href: '/orders',  icon: ShoppingBag,label: 'Orders'  },
  { href: '/profile', icon: User,       label: 'Profile' },
];

export function BottomNav() {
  const path = usePathname();
  const totalItems = useCartStore((s) => s.totalItems());

  return (
    <nav className="bottom-nav">
      {NAV_ITEMS.map(({ href, icon: Icon, label }) => {
        const active = path === href || (href !== '/' && path.startsWith(href));
        const isQr   = href === '/scan';
        return (
          <Link key={href} href={href} className={styles.navItem + (active ? ' ' + styles.active : '')}>
            <div className={isQr ? styles.qrButton : styles.iconWrap}>
              <Icon size={isQr ? 22 : 20} />
              {href === '/orders' && totalItems > 0 && (
                <span className={styles.badge}>{totalItems}</span>
              )}
            </div>
            {!isQr && <span className={styles.label}>{label}</span>}
          </Link>
        );
      })}
    </nav>
  );
}
