import api from './api';
import type { Product, ProductCategory } from '../types/index';

class ProductService {
  // Public product endpoints
  async getAllProducts(): Promise<Product[]> {
    const response = await api.get('/products/api');
    return response.data;
  }

  async getProductById(id: number): Promise<Product> {
    const response = await api.get(`/products/api/${id}`);
    return response.data;
  }

  async searchProducts(query: string): Promise<Product[]> {
    const response = await api.get(`/products/api/search?query=${encodeURIComponent(query)}`);
    return response.data;
  }

  async getProductsByCategory(categoryId: number): Promise<Product[]> {
    const response = await api.get(`/products/api/category/${categoryId}`);
    return response.data;
  }

  async getFeaturedProducts(): Promise<Product[]> {
    const response = await api.get('/products/api/featured');
    return response.data;
  }

  // Seller product endpoints - FIXED: Changed from /products/api to /products/api/seller
  async createProduct(product: Partial<Product>): Promise<Product> {
    console.log('=== PRODUCT SERVICE - CREATE PRODUCT ===');
    console.log('Input product data:', product);
    console.log('Input product.category:', product.category);
    console.log('Input product.category type:', typeof product.category);
    console.log('Input product.category === "":', product.category === "");
    console.log('Input product.category === null:', product.category === null);
    console.log('Input product.category === undefined:', product.category === undefined);
    console.log('API endpoint: /products/api/seller');
    console.log('Request method: POST');
    console.log('Full product data being sent:', JSON.stringify(product, null, 2));
    
    try {
      console.log('Making API call...');
      const response = await api.post('/products/api/seller', product);
      console.log('✅ API call successful!');
      console.log('Response status:', response.status);
      console.log('Response data:', response.data);
      console.log('Response data.category:', response.data.category);
      return response.data;
    } catch (error) {
      console.error('❌ API call failed in productService:');
      console.error('Error:', error);
      console.error('Error response:', (error as any).response);
      console.error('Error status:', (error as any).response?.status);
      console.error('Error data:', (error as any).response?.data);
      throw error;
    }
  }

  // FIXED: Changed from /products/api/seller/my-products to /products/api
  async getMyProducts(): Promise<Product[]> {
    const response = await api.get('/products/api');
    return response.data;
  }

  async updateProduct(id: number, product: Partial<Product>): Promise<Product> {
    const response = await api.put(`/products/api/${id}`, product);
    return response.data;
  }

  async deleteProduct(id: number): Promise<void> {
    await api.delete(`/products/api/${id}`);
  }

  // Categories - FIXED: Changed from /categories/api to /categories
  async getAllCategories(): Promise<ProductCategory[]> {
    console.log('=== PRODUCT SERVICE: GET ALL CATEGORIES ===');
    console.log('Making API call to: /categories');
    console.log('Request method: GET');
    
    try {
      console.log('Making API call...');
      const response = await api.get('/categories');
      console.log('✅ Categories API call successful!');
      console.log('Response status:', response.status);
      console.log('Response data:', response.data);
      console.log('Categories count:', response.data.length);
      return response.data;
    } catch (error) {
      console.error('❌ Categories API call failed in productService:');
      console.error('Error:', error);
      console.error('Error response:', (error as any).response);
      console.error('Error status:', (error as any).response?.status);
      console.error('Error data:', (error as any).response?.data);
      throw error;
    }
  }

  // File upload - FIXED: Changed from /files/upload to /api/files/upload
  async uploadImage(file: File): Promise<{ fileName: string; fileUrl: string }> {
    const formData = new FormData();
    formData.append('file', file);
    
    const response = await api.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    
    return response.data;
  }
}

const productService = new ProductService();
export default productService;
