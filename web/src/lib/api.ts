import axios from 'axios';

const BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

export const api = axios.create({
  baseURL: `${BASE_URL}/v1`,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// Attach JWT token from Zustand persisted store
api.interceptors.request.use((config) => {
  if (typeof window !== 'undefined') {
    try {
      const raw = localStorage.getItem('byo_auth');
      if (raw) {
        const { state } = JSON.parse(raw);
        if (state?.token) config.headers.Authorization = `Bearer ${state.token}`;
      }
    } catch {}
  }
  return config;
});

// Global error handling
api.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401) {
      if (typeof window !== 'undefined') {
        // Clear Zustand persisted auth store
        localStorage.removeItem('byo_auth');
        // Only redirect to login if not already on auth pages
        if (!window.location.pathname.startsWith('/login') && 
            !window.location.pathname.startsWith('/verify') && 
            !window.location.pathname.startsWith('/register')) {
          window.location.href = '/login';
        }
      }
    }
    return Promise.reject(error);
  }
);

// ─── Auth ───────────────────────────────────────────────────
export const authApi = {
  sendOtp: (phoneNumber: string) =>
    api.post('/auth/send-otp', { phoneNumber }),

  verifyOtp: (phoneNumber: string, otp: string) =>
    api.post('/auth/verify-otp', { phoneNumber, otp }),

  register: (name: string, phoneNumber: string) =>
    api.post('/auth/signup', { name, phoneNumber }),
};

// ─── Restaurants ────────────────────────────────────────────
export const restaurantApi = {
  listActive: () =>
    api.get('/restaurant/list/active'),

  getById: (id: number) =>
    api.get(`/restaurant/${id}`),

  searchByName: (name: string, page = 1, size = 10, sortBy = 'relevance') =>
    api.get('/restaurant/search/by-name', { params: { name, page, size, sortBy } }),

  searchAdvanced: (filters: Record<string, unknown>) =>
    api.get('/restaurant/search/advanced', { params: filters }),

  getMyRestaurants: () =>
    api.get('/restaurant/my-restaurants'),
};

// ─── Menu ────────────────────────────────────────────────────
export const menuApi = {
  getByRestaurant: (restaurantId: number, page = 1, size = 50) =>
    api.get(`/menu/restaurant/${restaurantId}`, { params: { page, size } }),

  getGrouped: (restaurantId: number) =>
    api.get(`/menu/restaurant/${restaurantId}/grouped-by-category`),

  getAvailable: (restaurantId: number, page = 1, size = 50) =>
    api.get(`/menu/restaurant/${restaurantId}/available`, { params: { page, size } }),

  getCategories: (restaurantId: number) =>
    api.get(`/menu/restaurant/${restaurantId}/categories-with-count`),
};

// ─── Orders ──────────────────────────────────────────────────
export const orderApi = {
  create: (payload: {
    userId: number;
    restaurantId: number;
    tableNumber?: string;
    serviceType: 'SELF_SERVICE' | 'WAITER_SERVICE';
    items: { menuItemId: number; quantity: number }[];
  }) => api.post('/order/create', payload),

  getById: (id: number) =>
    api.get(`/order/${id}`),

  getMyOrders: (userId: number) =>
    api.get(`/order/history/user/${userId}`),

  getByRestaurant: (restaurantId: number) =>
    api.get(`/order/restaurant/${restaurantId}`),

  getActiveByRestaurant: (restaurantId: number) =>
    api.get(`/order/restaurant/${restaurantId}/active`),

  getByStatus: (restaurantId: number, status: string) =>
    api.get(`/order/restaurant/${restaurantId}/status/${status}`),

  updateStatus: (id: number, status: string, reason?: string) =>
    api.put(`/order/${id}/status`, { status, reason }),

  addWaiterNotes: (id: number, waiterNotes: string) =>
    api.put(`/order/${id}/waiter-notes`, { waiterNotes }),
};

// ─── Admin ───────────────────────────────────────────────────
export const adminApi = {
  // All restaurants (admin sees all active)
  listRestaurants: () =>
    api.get('/restaurant/list/active'),

  // My restaurants (admin's own)
  myRestaurants: () =>
    api.get('/restaurant/my-restaurants'),

  // Update restaurant (PUT with full CreateRestaurantRequest body)
  updateRestaurant: (id: number, data: Record<string, unknown>) =>
    api.put(`/restaurant/${id}`, data),

  deleteRestaurant: (id: number) =>
    api.delete(`/restaurant/${id}`),

  // Menu management
  toggleMenuItemAvailability: (id: number, restaurantId: number) =>
    api.patch(`/menu/${id}/restaurant/${restaurantId}/toggle-availability`),

  deleteMenuItem: (id: number, restaurantId: number) =>
    api.delete(`/menu/${id}/restaurant/${restaurantId}`),
};
