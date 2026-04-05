export const mockRestaurants = [
  {
    id: 1,
    name: "Spice Garden",
    description: "Authentic North Indian cuisine with a modern twist",
    cuisineTypes: ["Indian", "North Indian"],
    dietType: "Both",
    rating: 4.5,
    reviewCount: 234,
    averageCostForTwo: 600,
    address: "12, MG Road",
    city: "Bengaluru",
    openingTime: "10:00",
    closingTime: "23:00",
    isActive: true,
    serviceType: "BOTH",
    priceRange: "MODERATE",
    hasWifi: true,
    hasParking: true,
    images: [{ url: "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400", role: "LOGO" }]
  },
  {
    id: 2,
    name: "Dragon Wok",
    description: "Fast & fresh Pan-Asian street flavors",
    cuisineTypes: ["Chinese", "Thai", "Asian"],
    dietType: "Both",
    rating: 4.2,
    reviewCount: 189,
    averageCostForTwo: 400,
    address: "56, Brigade Road",
    city: "Bengaluru",
    openingTime: "11:00",
    closingTime: "22:30",
    isActive: true,
    serviceType: "SELF_SERVICE",
    priceRange: "BUDGET",
    hasWifi: false,
    hasParking: false,
    images: [{ url: "https://images.unsplash.com/photo-1563245372-f21724e3856d?w=400", role: "LOGO" }]
  },
  {
    id: 3,
    name: "Café Mocha",
    description: "Specialty coffees, sandwiches & all-day breakfast",
    cuisineTypes: ["Café", "Continental", "Beverages"],
    dietType: "Veg",
    rating: 4.7,
    reviewCount: 312,
    averageCostForTwo: 350,
    address: "8, Indiranagar",
    city: "Bengaluru",
    openingTime: "08:00",
    closingTime: "22:00",
    isActive: true,
    serviceType: "WAITER_SERVICE",
    priceRange: "MODERATE",
    hasWifi: true,
    hasParking: false,
    images: [{ url: "https://images.unsplash.com/photo-1521017432531-fbd92d768814?w=400", role: "LOGO" }]
  },
  {
    id: 4,
    name: "The BBQ Pit",
    description: "Smoky grills & bold flavors — charcoal-grilled meats",
    cuisineTypes: ["BBQ", "American", "Grills"],
    dietType: "Non-Veg",
    rating: 4.3,
    reviewCount: 156,
    averageCostForTwo: 900,
    address: "22, Koramangala",
    city: "Bengaluru",
    openingTime: "12:00",
    closingTime: "23:30",
    isActive: true,
    serviceType: "BOTH",
    priceRange: "PREMIUM",
    hasWifi: true,
    hasParking: true,
    images: [{ url: "https://images.unsplash.com/photo-1529193591184-b1d58069ecdd?w=400", role: "LOGO" }]
  },
  {
    id: 5,
    name: "Sushi House",
    description: "Premium Japanese sushi & ramen experience",
    cuisineTypes: ["Japanese", "Sushi", "Ramen"],
    dietType: "Both",
    rating: 4.8,
    reviewCount: 98,
    averageCostForTwo: 1400,
    address: "3, UB City Mall",
    city: "Bengaluru",
    openingTime: "12:00",
    closingTime: "22:00",
    isActive: true,
    serviceType: "WAITER_SERVICE",
    priceRange: "PREMIUM",
    hasWifi: true,
    hasParking: true,
    images: [{ url: "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=400", role: "LOGO" }]
  },
  {
    id: 6,
    name: "Pizza Republic",
    description: "Wood-fired artisan pizzas & pastas",
    cuisineTypes: ["Italian", "Pizza", "Pasta"],
    dietType: "Both",
    rating: 4.4,
    reviewCount: 267,
    averageCostForTwo: 700,
    address: "14, Sadashivanagar",
    city: "Bengaluru",
    openingTime: "11:00",
    closingTime: "23:00",
    isActive: true,
    serviceType: "BOTH",
    priceRange: "MODERATE",
    hasWifi: true,
    hasParking: false,
    images: [{ url: "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400", role: "LOGO" }]
  }
];

export const mockMenuGrouped = [
  {
    category: "Starters",
    items: [
      { id: 1, name: "Paneer Tikka", description: "Cottage cheese marinated in spices, grilled", price: 220, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1567188040759-fb8a883dc6d8?w=300" }] },
      { id: 2, name: "Chicken 65", description: "Spicy deep-fried chicken — South Indian style", price: 280, dietType: "Non-Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?w=300" }] },
      { id: 3, name: "Veg Spring Rolls", description: "Crispy rolls with mixed veggies & sauces", price: 160, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1637806930601-05823b6097c1?w=300" }] },
    ]
  },
  {
    category: "Main Course",
    items: [
      { id: 4, name: "Butter Chicken", description: "Creamy tomato-based chicken curry", price: 340, dietType: "Non-Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=300" }] },
      { id: 5, name: "Dal Makhani", description: "Slow-cooked black lentils in butter & cream", price: 220, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=300" }] },
      { id: 6, name: "Paneer Butter Masala", description: "Rich tomato gravy with soft paneer cubes", price: 280, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=300" }] },
    ]
  },
  {
    category: "Breads & Rice",
    items: [
      { id: 7, name: "Butter Naan", description: "Soft leavened bread with butter", price: 45, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=300" }] },
      { id: 8, name: "Jeera Rice", description: "Fragrant basmati rice with cumin", price: 120, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1596797038530-2c107229654b?w=300" }] },
      { id: 9, name: "Garlic Cheese Naan", description: "Naan topped with garlic butter & cheese", price: 75, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1604152135912-04a022e23696?w=300" }] },
    ]
  },
  {
    category: "Desserts",
    items: [
      { id: 10, name: "Gulab Jamun", description: "Soft milk-solid dumplings in sugar syrup", price: 90, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1666264859367-e60a79178e31?w=300" }] },
      { id: 11, name: "Kulfi Falooda", description: "Indian ice cream with rose falooda", price: 130, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1570197788417-0e82375c9371?w=300" }] },
    ]
  },
  {
    category: "Beverages",
    items: [
      { id: 12, name: "Mango Lassi", description: "Thick Alphonso mango yogurt drink", price: 100, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1553361371-9b22f78e8b1d?w=300" }] },
      { id: 13, name: "Masala Chai", description: "Spiced Indian tea with milk", price: 60, dietType: "Veg", isAvailable: true, images: [{ url: "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=300" }] },
    ]
  },
];
