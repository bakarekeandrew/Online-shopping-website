import api from './api';
import type { Brand } from '../types/index';

class BrandService {
  // Get all active brands
  async getAllBrands(): Promise<Brand[]> {
    const response = await api.get('/api/brands');
    return response.data;
  }

  // Get featured brands
  async getFeaturedBrands(): Promise<Brand[]> {
    const response = await api.get('/api/brands/featured');
    return response.data;
  }

  // Get brand by ID
  async getBrandById(id: number): Promise<Brand> {
    const response = await api.get(`/api/brands/${id}`);
    return response.data;
  }

  // Search brands
  async searchBrands(query: string): Promise<Brand[]> {
    const response = await api.get(`/api/brands/search?query=${encodeURIComponent(query)}`);
    return response.data;
  }

  // Create new brand (admin only)
  async createBrand(brand: Partial<Brand>): Promise<Brand> {
    const response = await api.post('/api/brands', brand);
    return response.data;
  }

  // Update brand (admin only)
  async updateBrand(id: number, brand: Partial<Brand>): Promise<Brand> {
    const response = await api.put(`/api/brands/${id}`, brand);
    return response.data;
  }

  // Delete brand (admin only)
  async deleteBrand(id: number): Promise<void> {
    await api.delete(`/api/brands/${id}`);
  }
}

const brandService = new BrandService();
export default brandService;
