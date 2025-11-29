import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Upload, X, LogOut, Plus } from 'lucide-react';
import type { Product, ProductCategory } from '../../types/index';
import productService from '../../services/productService';
import imageUploadService from '../../services/imageUploadService';
import { useAuth } from '../../contexts/AuthContext';

const CreateProduct: React.FC = () => {
  const navigate = useNavigate();
  const { logout } = useAuth();
  const [loading, setLoading] = useState(false);
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    stock: '',
    weight: '',
    category: '',
    featured: false
  });
  const [images, setImages] = useState<File[]>([]);
  const [imageUrls, setImageUrls] = useState<string[]>([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Dynamic categories from backend
  const [categories, setCategories] = useState<ProductCategory[]>([]);

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        console.log('Fetching categories for CreateProduct...');
        const categoriesData = await productService.getAllCategories();
        console.log('Categories fetched successfully:', categoriesData);
        setCategories(categoriesData);
      } catch (error) {
        console.error('Error fetching categories:', error);
        // Fallback to static categories if API fails
        setCategories([
          { id: 1, name: 'Shoes', slug: 'shoes', description: 'All types of shoes and footwear' },
          { id: 2, name: 'Clothes', slug: 'clothes', description: 'Clothes, shoes, and fashion accessories' },
          { id: 3, name: 'Electronics', slug: 'electronics', description: 'Electronic devices and gadgets' },
          { id: 4, name: 'Beauty and Cosmetics', slug: 'beauty', description: 'Beauty products, cosmetics, and personal care' },
          { id: 5, name: 'Consumer Products', slug: 'consumer', description: 'General consumer goods and household items' },
          { id: 6, name: 'Manufacturing Products', slug: 'manufacturing', description: 'Industrial and manufacturing equipment' }
        ]);
      } finally {
        setLoading(false);
      }
    };

    fetchCategories();
  }, []);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value, type } = e.target;
    
    if (type === 'checkbox') {
      const checked = (e.target as HTMLInputElement).checked;
      setFormData(prev => ({ ...prev, [name]: checked }));
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const handleImageUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    
    // Validate files
    const validFiles = files.filter(file => {
      if (!imageUploadService.validateFileType(file)) {
        alert(`Invalid file type: ${file.name}. Please upload only images (JPEG, PNG, GIF, WebP).`);
        return false;
      }
      if (!imageUploadService.validateFileSize(file)) {
        alert(`File too large: ${file.name}. Maximum size is 10MB.`);
        return false;
      }
      return true;
    });
    
    if (validFiles.length === 0) return;
    
    setImages(prev => [...prev, ...validFiles]);
    
    // Create preview URLs
    validFiles.forEach(file => {
      const previewUrl = imageUploadService.getFilePreview(file);
      setImageUrls(prev => [...prev, previewUrl]);
    });
  };

  const removeImage = (index: number) => {
    setImages(prev => prev.filter((_, i) => i !== index));
    setImageUrls(prev => {
      const newUrls = prev.filter((_, i) => i !== index);
      // Revoke the removed preview URL to prevent memory leaks
      if (prev[index]) {
        imageUploadService.revokePreview(prev[index]);
      }
      return newUrls;
    });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    console.log('=== FORM SUBMISSION STARTED ===');
    console.log('Form event:', e);
    console.log('Form data state:', formData);
    
    setLoading(true);
    setError('');
    setSuccess('');
    
    // Client-side validation
    console.log('=== CLIENT-SIDE VALIDATION ===');
    console.log('Form data at validation start:', formData);
    console.log('Category field at validation:', formData.category);
    console.log('Category field type at validation:', typeof formData.category);
    
    if (!formData.name.trim()) {
      console.log('❌ Validation failed: Product name is required');
      setError('Product name is required');
      setLoading(false);
      return;
    }
    console.log('✅ Product name validation passed');
    
    if (!formData.description.trim()) {
      console.log('❌ Validation failed: Product description is required');
      setError('Product description is required');
      setLoading(false);
      return;
    }
    console.log('✅ Product description validation passed');
    
    if (!formData.price || parseFloat(formData.price) <= 0) {
      console.log('❌ Validation failed: Valid price is required');
      setError('Valid price is required');
      setLoading(false);
      return;
    }
    console.log('✅ Price validation passed:', formData.price);
    
    if (!formData.stock || parseInt(formData.stock) < 0) {
      console.log('❌ Validation failed: Valid stock quantity is required');
      setError('Valid stock quantity is required');
      setLoading(false);
      return;
    }
    console.log('✅ Stock validation passed:', formData.stock);
    
    if (!formData.category) {
      console.log('❌ Validation failed: Product category is required');
      setError('Product category is required');
      setLoading(false);
      return;
    }
    console.log('✅ Category validation passed:', formData.category);
    console.log('✅ Category value that passed validation:', formData.category);
    console.log('✅ Category type that passed validation:', typeof formData.category);
    
    console.log('=== ALL VALIDATIONS PASSED ===');
    
    try {
      console.log('=== PROCESSING PRODUCT DATA ===');
      console.log('Raw form data:', formData);
      
      const productData: Partial<Product> = {
        name: formData.name.trim(),
        description: formData.description.trim(),
        price: parseFloat(formData.price),
        stock: parseInt(formData.stock),
        weight: formData.weight ? parseFloat(formData.weight) : undefined,
        category: formData.category,
        featured: formData.featured,
        status: 'ACTIVE' as const
      };

      console.log('=== FORM DATA DEBUG ===');
      console.log('Raw formData.category:', formData.category);
      console.log('formData.category type:', typeof formData.category);
      console.log('formData.category length:', formData.category?.length);
      console.log('formData.category === "":', formData.category === "");
      console.log('formData.category === null:', formData.category === null);
      console.log('formData.category === undefined:', formData.category === undefined);
      
      console.log('=== PRODUCT DATA DEBUG ===');
      console.log('productData.category:', productData.category);
      console.log('productData.category type:', typeof productData.category);
      console.log('productData keys:', Object.keys(productData));
      console.log('productData values:', Object.values(productData));
      console.log('Full productData object:', JSON.stringify(productData, null, 2));

      // Handle image uploads if any
      if (images.length > 0) {
        try {
          console.log('=== IMAGE UPLOAD STARTED ===');
          console.log('Number of images to upload:', images.length);
          console.log('Image files:', images);
          
          const uploadedImages = await imageUploadService.uploadMultipleImages(images);
          console.log('Images uploaded successfully:', uploadedImages);
          
          // Add imageUrls to the product data
          (productData as any).imageUrls = uploadedImages.map(img => img.fileUrl);
          console.log('Product data with images:', productData);
        } catch (uploadError) {
          console.error('❌ Error uploading images:', uploadError);
          setError('Failed to upload images. Please try again.');
          setLoading(false);
          return;
        }
      } else {
        console.log('No images to upload');
      }

      console.log('=== AUTHENTICATION CHECK ===');
      // Check if we're authenticated
      const token = localStorage.getItem('token');
      console.log('Token from localStorage:', token ? 'Token exists' : 'No token found');
      
      if (!token) {
        console.log('❌ Authentication failed: No token found');
        setError('You are not authenticated. Please log in again.');
        setLoading(false);
        return;
      }
      console.log('✅ Authentication check passed');
      
      console.log('=== API CALL STARTED ===');
      console.log('Calling productService.createProduct with data:', productData);
      console.log('API endpoint will be: /products/api/seller');
      console.log('=== FINAL DATA BEING SENT ===');
      console.log('productData.category before API call:', productData.category);
      console.log('productData.category type before API call:', typeof productData.category);
      console.log('Full JSON being sent:', JSON.stringify(productData, null, 2));
      
      const createdProduct = await productService.createProduct(productData);
      console.log('✅ Product created successfully:', createdProduct);
      
      console.log('=== SUCCESS HANDLING ===');
      // Clear form and redirect
      setFormData({
        name: '',
        description: '',
        price: '',
        stock: '',
        weight: '',
        category: '',
        featured: false
      });
      setImages([]);
      setImageUrls([]);
      setSuccess('Product created successfully!');
      console.log('Form cleared and success message set');
      
      setTimeout(() => setSuccess(''), 5000); // Clear success message after 5 seconds
      
      console.log('=== REDIRECTING TO DASHBOARD ===');
      navigate('/seller/dashboard');
      
    } catch (error: any) {
      console.error('=== ERROR HANDLING ===');
      console.error('Error creating product:', error);
      console.error('Error type:', typeof error);
      console.error('Error message:', error.message);
      console.error('Error response:', error.response);
      console.error('Error status:', error.response?.status);
      console.error('Error data:', error.response?.data);
      
      // Provide user-friendly error messages
      if (error.response?.status === 400) {
        console.log('❌ 400 Bad Request - Invalid product data');
        setError('Invalid product data. Please check your inputs.');
      } else if (error.response?.status === 401) {
        console.log('❌ 401 Unauthorized - Not authorized to create products');
        setError('You are not authorized to create products. Please log in again.');
      } else if (error.response?.status === 403) {
        console.log('❌ 403 Forbidden - Access denied');
        setError('Access denied. You do not have permission to create products.');
      } else if (error.response?.status === 500) {
        console.log('❌ 500 Server Error - Server error occurred');
        setError('Server error. Please try again later.');
      } else if (error.code === 'NETWORK_ERROR') {
        console.log('❌ Network Error - Cannot connect to server');
        setError('Network error. Please check your connection and try again.');
      } else {
        console.log('❌ Unknown error occurred');
        setError(error.message || 'Failed to create product. Please try again.');
      }
    } finally {
      console.log('=== FORM SUBMISSION COMPLETED ===');
      setLoading(false);
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-8">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Create New Product</h1>
            <p className="text-gray-600 mt-2">Add a new product to your inventory</p>
          </div>
          <button
            onClick={handleLogout}
            className="btn-outline text-red-600 border-red-300 hover:bg-red-50 hover:text-red-700 flex items-center"
          >
            <LogOut className="h-4 w-4 mr-2" />
            Logout
          </button>
        </div>
      </div>

      {/* Error Display */}
      {error && (
        <div className="mb-6 bg-red-50 border border-red-200 rounded-md p-4">
          <div className="flex">
            <div className="flex-shrink-0">
              <svg className="h-5 w-5 text-red-400" viewBox="0 0 20 20" fill="currentColor">
                <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
              </svg>
            </div>
            <div className="ml-3">
              <p className="text-sm text-red-800">{error}</p>
            </div>
          </div>
        </div>
      )}

      {/* Success Display */}
      {success && (
        <div className="mb-6 bg-green-50 border border-green-200 rounded-md p-4">
          <div className="flex">
            <div className="flex-shrink-0">
              <svg className="h-5 w-5 text-green-400" viewBox="0 0 20 20" fill="currentColor">
                <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
              </svg>
            </div>
            <div className="ml-3">
              <p className="text-sm text-green-800">{success}</p>
            </div>
          </div>
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-6">
        {/* Basic Information */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Basic Information</h2>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label htmlFor="name" className="block text-sm font-medium text-gray-700 mb-2">
                Product Name *
              </label>
              <input
                type="text"
                id="name"
                name="name"
                value={formData.name}
                onChange={handleInputChange}
                required
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="Enter product name"
              />
            </div>

            <div>
              <label htmlFor="description" className="block text-sm font-medium text-gray-700 mb-2">
                Description *
              </label>
              <textarea
                id="description"
                name="description"
                value={formData.description}
                onChange={handleInputChange}
                required
                rows={4}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="Describe your product..."
              />
            </div>
          </div>

          <div className="mt-6">
            <label htmlFor="price" className="block text-sm font-medium text-gray-700 mb-2">
              Price *
            </label>
            <div className="relative">
              <span className="absolute left-3 top-2 text-gray-500">$</span>
              <input
                type="number"
                id="price"
                name="price"
                value={formData.price}
                onChange={handleInputChange}
                required
                min="0"
                step="0.01"
                className="w-full pl-8 pr-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="0.00"
              />
            </div>
          </div>

          <div className="mt-6">
            <label htmlFor="stock" className="block text-sm font-medium text-gray-700 mb-2">
              Stock Quantity *
            </label>
            <input
              type="number"
              id="stock"
              name="stock"
              value={formData.stock}
              onChange={handleInputChange}
              required
              min="0"
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="0"
            />
          </div>

          <div className="mt-6">
            <label htmlFor="weight" className="block text-sm font-medium text-gray-700 mb-2">
              Weight (kg)
            </label>
            <input
              type="number"
              id="weight"
              name="weight"
              value={formData.weight}
              onChange={handleInputChange}
              min="0"
              step="0.01"
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="0.00"
            />
          </div>
        </div>

        {/* Categories */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Categories</h2>
          
          <div>
            <label htmlFor="category" className="block text-sm font-medium text-gray-700 mb-2">
              Product Category *
            </label>
            <select
              id="category"
              name="category"
              value={formData.category}
              onChange={handleInputChange}
              required
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">Select a category</option>
              {categories.map((category) => (
                <option key={category.id} value={category.slug}>
                  {category.name}
                </option>
              ))}
            </select>
          </div>

          <div className="mt-6">
            <label className="flex items-center">
              <input
                type="checkbox"
                name="featured"
                checked={formData.featured}
                onChange={handleInputChange}
                className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
              />
              <span className="ml-2 text-sm text-gray-700">Feature this product on homepage</span>
            </label>
          </div>
        </div>

        {/* Images */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Product Images</h2>
          
          <div className="border-2 border-dashed border-gray-300 rounded-lg p-6 text-center">
            <input
              type="file"
              id="images"
              multiple
              accept="image/*"
              onChange={handleImageUpload}
              className="hidden"
            />
            <label htmlFor="images" className="cursor-pointer">
              <Upload className="mx-auto h-12 w-12 text-gray-400" />
              <p className="mt-2 text-sm text-gray-600">
                Click to upload images or drag and drop
              </p>
              <p className="text-xs text-gray-500">PNG, JPG, GIF up to 10MB each</p>
            </label>
          </div>

          {imageUrls.length > 0 && (
            <div className="mt-6">
              <h3 className="text-sm font-medium text-gray-700 mb-3">Uploaded Images</h3>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                {imageUrls.map((url, index) => (
                  <div key={index} className="relative group">
                    <img
                      src={url}
                      alt={`Preview ${index + 1}`}
                      className="w-full h-24 object-cover rounded-lg"
                    />
                    <button
                      type="button"
                      onClick={() => removeImage(index)}
                      className="absolute top-1 right-1 bg-red-500 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity"
                    >
                      <X className="h-3 w-3" />
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Submit */}
        <div className="flex justify-end space-x-4">
          <button
            type="button"
            onClick={() => navigate('/seller/dashboard')}
            className="btn-outline"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={loading}
            className="w-full bg-gradient-to-r from-blue-600 to-blue-700 hover:from-blue-700 hover:to-blue-800 text-white font-bold py-4 px-6 rounded-xl shadow-lg hover:shadow-xl transform hover:-translate-y-1 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center"
          >
            {loading ? (
              <>
                <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white mr-2"></div>
                Creating Product...
              </>
            ) : (
              <>
                <Plus className="h-5 w-5 mr-2" />
                Create Product
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
};

export default CreateProduct;
