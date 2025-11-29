import api from './api';
import type { Product } from '../types/index';

class WishlistService {
  // Get user's wishlist
  async getUserWishlist(userId: number): Promise<Product[]> {
    const response = await api.get(`/api/wishlist/user/${userId}`);
    return response.data;
  }

  // Add product to wishlist
  async addToWishlist(userId: number, productId: number, notes?: string): Promise<void> {
    await api.post('/api/wishlist/add', {
      user: { id: userId },
      product: { id: productId },
      notes
    });
  }

  // Remove product from wishlist
  async removeFromWishlist(userId: number, productId: number): Promise<void> {
    await api.delete(`/api/wishlist/remove?userId=${userId}&productId=${productId}`);
  }

  // Check if product is in wishlist
  async checkInWishlist(userId: number, productId: number): Promise<boolean> {
    const response = await api.get(`/api/wishlist/check?userId=${userId}&productId=${productId}`);
    return response.data;
  }
}

const wishlistService = new WishlistService();
export default wishlistService;
