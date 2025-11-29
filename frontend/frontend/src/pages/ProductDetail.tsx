import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { ArrowLeft, ShoppingCart, Package, LogOut } from 'lucide-react';
import { useAuth } from '../contexts/AuthContext';
import type { Product } from '../types/index';
import productService from '../services/productService';

const ProductDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const { logout } = useAuth();

  useEffect(() => {
    if (id) {
      const fetchProduct = async () => {
        try {
          const productData = await productService.getProductById(parseInt(id));
          setProduct(productData);
        } catch (error) {
          console.error('Error fetching product:', error);
        } finally {
          setLoading(false);
        }
      };
      fetchProduct();
    }
  }, [id]);

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-screen">
        <div className="animate-spin rounded-full h-32 w-32 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!product) {
    return (
      <div className="container mx-auto px-4 py-8 text-center">
        <h1 className="text-2xl font-bold text-gray-900 mb-4">Product Not Found</h1>
        <Link to="/" className="btn-primary">
          <ArrowLeft className="h-4 w-4 mr-2 inline" />
          Back to Home
        </Link>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="mb-6 flex justify-between items-center">
        <Link to="/" className="flex items-center text-blue-600 hover:text-blue-800">
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Home
        </Link>
        <button
          onClick={() => {
            logout();
            window.location.href = '/';
          }}
          className="inline-flex items-center px-4 py-2 bg-red-600 hover:bg-red-700 text-white font-semibold rounded-lg shadow-md hover:shadow-lg transition-all duration-200 transform hover:-translate-y-0.5"
        >
          <LogOut className="h-4 w-4 mr-2" />
          Logout
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Product Image */}
        <div className="bg-gray-200 rounded-lg p-8 flex items-center justify-center">
          {product.imageUrl ? (
            <img
              src={product.imageUrl}
              alt={product.name}
              className="max-w-full max-h-96 object-contain"
            />
          ) : (
            <Package className="h-32 w-32 text-gray-400" />
          )}
        </div>

        {/* Product Info */}
        <div>
          <h1 className="text-3xl font-bold text-gray-900 mb-4">{product.name}</h1>
          
          <div className="text-3xl font-bold text-blue-600 mb-6">${product.price}</div>
          
          <p className="text-gray-700 mb-6">{product.description}</p>

          <div className="space-y-4 mb-8">
            <div>
              <span className="font-semibold text-gray-900">Category:</span> {product.category || 'N/A'}
            </div>
            <div>
              <span className="font-semibold text-gray-900">Stock:</span> {product.stock} units
            </div>
            <div>
              <span className="font-semibold text-gray-900">Status:</span> 
              <span className={`ml-2 px-2 py-1 rounded-full text-xs font-semibold ${
                product.status === 'ACTIVE' ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
              }`}>
                {product.status}
              </span>
            </div>
          </div>

          <div className="flex space-x-4">
            <button className="btn-primary flex-1 flex items-center justify-center">
              <ShoppingCart className="h-5 w-5 mr-2" />
              Add to Cart
            </button>
            <button className="btn-outline flex-1">
              Buy Now
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProductDetail;
