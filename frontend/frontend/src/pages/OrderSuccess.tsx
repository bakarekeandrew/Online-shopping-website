import React from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle, Home, Package } from 'lucide-react';

const OrderSuccess: React.FC = () => {
  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-16 text-center">
      <div className="bg-white rounded-lg shadow-lg p-8">
        <CheckCircle className="mx-auto h-24 w-24 text-green-500 mb-6" />
        
        <h1 className="text-3xl font-bold text-gray-900 mb-4">Order Placed Successfully!</h1>
        
        <p className="text-lg text-gray-600 mb-8">
          Thank you for your order. We've received your order and will begin processing it right away.
        </p>
        
        <div className="bg-gray-50 rounded-lg p-6 mb-8">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">What happens next?</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm text-gray-600">
            <div>
              <Package className="h-8 w-8 text-blue-600 mx-auto mb-2" />
              <p>Order Confirmation</p>
              <p className="text-xs">You'll receive an email confirmation</p>
            </div>
            <div>
              <Package className="h-8 w-8 text-blue-600 mx-auto mb-2" />
              <p>Processing</p>
              <p className="text-xs">We'll prepare your order for shipping</p>
            </div>
            <div>
              <Package className="h-8 w-8 text-blue-600 mx-auto mb-2" />
              <p>Shipping</p>
              <p className="text-xs">You'll get tracking information</p>
            </div>
          </div>
        </div>
        
        <div className="flex flex-col sm:flex-row justify-center gap-4">
          <Link to="/" className="btn-primary flex items-center justify-center">
            <Home className="h-5 w-5 mr-2" />
            Continue Shopping
          </Link>
          <Link to="/orders" className="btn-outline flex items-center justify-center">
            <Package className="h-5 w-5 mr-2" />
            View Orders
          </Link>
        </div>
      </div>
    </div>
  );
};

export default OrderSuccess;
