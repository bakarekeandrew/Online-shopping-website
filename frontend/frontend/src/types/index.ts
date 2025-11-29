export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  userType: 'BUYER' | 'SELLER' | 'ADMIN';
  roles: string[]; // Backend sends: ["BUYER"], ["SELLER"], ["ADMIN"]
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface SignupRequest {
  username: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
  userType: 'BUYER' | 'SELLER' | 'ADMIN';
  companyName?: string;
  businessEmail?: string;
  businessPhone?: string;
  businessAddress?: string;
  description?: string;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stock: number;
  imageUrl?: string;
  category?: string; // Simplified category field
  weight?: number;
  status: 'ACTIVE' | 'INACTIVE' | 'DRAFT';
  featured: boolean;
  createdAt: string;
  updatedAt: string;
  categoryIds?: number[];
  categoryNames?: string[];
  sellerId?: number;
  sellerName?: string;
  warehouseId?: number;
  warehouseName?: string;
  imageUrls?: string[];
  averageRating?: number;
  reviewCount?: number;
  brand?: Brand;
  variants?: ProductVariant[];
}

export interface Brand {
  id: number;
  name: string;
  description: string;
  logoUrl?: string;
  website?: string;
  country?: string;
  foundedYear?: number;
  verificationStatus: string;
  isActive: boolean;
  isFeatured: boolean;
  createdAt: string;
  updatedAt: string;
  productCount: number;
}

export interface ProductVariant {
  id: number;
  productId: number;
  sku: string;
  name: string;
  type: string;
  value: string;
  price: number;
  stock: number;
  imageUrl?: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ProductCategory {
  id: number;
  name: string;
  description: string;
  slug: string;
  imageUrl?: string;
}

export interface CartItem {
  id: number;
  product: Product;
  quantity: number;
  subtotal: number;
}

export interface WishlistItem {
  id: number;
  product: Product;
  createdAt: string;
  notes?: string;
}

export interface ApiResponse<T> {
  data: T;
  message?: string;
  success: boolean;
}
