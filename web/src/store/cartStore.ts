'use client';
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

export interface CartItem {
  menuItemId: number;
  name: string;
  price: number;
  quantity: number;
  image?: string;
  dietType?: string;
}

interface CartState {
  items: CartItem[];
  restaurantId: number | null;
  restaurantName: string;
  tableNumber: string;
  serviceType: 'SELF_SERVICE' | 'WAITER_SERVICE';
  addItem: (item: CartItem, restaurantId: number, restaurantName: string) => void;
  removeItem: (menuItemId: number) => void;
  updateQuantity: (menuItemId: number, qty: number) => void;
  setTableNumber: (table: string) => void;
  setServiceType: (type: 'SELF_SERVICE' | 'WAITER_SERVICE') => void;
  clear: () => void;
  total: () => number;
  totalItems: () => number;
}

export const useCartStore = create<CartState>()(
  persist(
    (set, get) => ({
      items: [],
      restaurantId: null,
      restaurantName: '',
      tableNumber: '',
      serviceType: 'SELF_SERVICE',

      addItem: (item, restaurantId, restaurantName) =>
        set((state) => {
          // If adding from a different restaurant, reset cart
          if (state.restaurantId && state.restaurantId !== restaurantId) {
            return {
              items: [{ ...item, quantity: 1 }],
              restaurantId,
              restaurantName,
            };
          }
          const existing = state.items.find((i) => i.menuItemId === item.menuItemId);
          if (existing) {
            return {
              items: state.items.map((i) =>
                i.menuItemId === item.menuItemId ? { ...i, quantity: i.quantity + 1 } : i
              ),
              restaurantId,
              restaurantName,
            };
          }
          return {
            items: [...state.items, { ...item, quantity: 1 }],
            restaurantId,
            restaurantName,
          };
        }),

      removeItem: (menuItemId) =>
        set((state) => ({
          items: state.items.filter((i) => i.menuItemId !== menuItemId),
        })),

      updateQuantity: (menuItemId, qty) =>
        set((state) => ({
          items:
            qty <= 0
              ? state.items.filter((i) => i.menuItemId !== menuItemId)
              : state.items.map((i) =>
                  i.menuItemId === menuItemId ? { ...i, quantity: qty } : i
                ),
        })),

      setTableNumber: (tableNumber) => set({ tableNumber }),
      setServiceType: (serviceType) => set({ serviceType }),
      clear: () => set({ items: [], restaurantId: null, restaurantName: '', tableNumber: '' }),
      total: () => get().items.reduce((sum, i) => sum + i.price * i.quantity, 0),
      totalItems: () => get().items.reduce((sum, i) => sum + i.quantity, 0),
    }),
    { name: 'byo_cart' }
  )
);
