import React from 'react';
import { Link } from 'react-router-dom';
import { Store, Mail, Phone } from 'lucide-react';

const Footer: React.FC = () => {
  return (
    <footer className="bg-gray-900 text-white">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          {/* Logo and Description */}
          <div className="col-span-1 md:col-span-2">
            <Link to="/" className="flex items-center space-x-2 mb-4">
              <Store className="h-8 w-8 text-blue-400" />
              <span className="text-2xl font-bold">MarketPlace</span>
            </Link>
            <p className="text-gray-300 mb-4">
              Your one-stop destination for electronics, clothing, beauty products, and more. 
              Connecting buyers with trusted sellers worldwide.
            </p>
            <div className="flex space-x-4">
              <div className="flex items-center text-gray-300">
                <Mail className="h-4 w-4 mr-2" />
                support@marketplace.com
              </div>
              <div className="flex items-center text-gray-300">
                <Phone className="h-4 w-4 mr-2" />
                +1 (555) 123-4567
              </div>
            </div>
          </div>

          {/* Quick Links */}
          <div>
            <h3 className="text-lg font-semibold mb-4">Quick Links</h3>
            <ul className="space-y-2">
              <li>
                <Link to="/categories" className="text-gray-300 hover:text-white transition-colors">
                  Categories
                </Link>
              </li>
              <li>
                <Link to="/products" className="text-gray-300 hover:text-white transition-colors">
                  All Products
                </Link>
              </li>
              <li>
                <Link to="/featured" className="text-gray-300 hover:text-white transition-colors">
                  Featured Products
                </Link>
              </li>
              <li>
                <Link to="/about" className="text-gray-300 hover:text-white transition-colors">
                  About Us
                </Link>
              </li>
            </ul>
          </div>

          {/* Customer Service */}
          <div>
            <h3 className="text-lg font-semibold mb-4">Customer Service</h3>
            <ul className="space-y-2">
              <li>
                <Link to="/contact" className="text-gray-300 hover:text-white transition-colors">
                  Contact Us
                </Link>
              </li>
              <li>
                <Link to="/faq" className="text-gray-300 hover:text-white transition-colors">
                  FAQ
                </Link>
              </li>
              <li>
                <Link to="/shipping" className="text-gray-300 hover:text-white transition-colors">
                  Shipping Info
                </Link>
              </li>
              <li>
                <Link to="/returns" className="text-gray-300 hover:text-white transition-colors">
                  Returns
                </Link>
              </li>
            </ul>
          </div>
        </div>

        {/* Categories */}
        <div className="border-t border-gray-700 mt-8 pt-8">
          <h3 className="text-lg font-semibold mb-4">Shop by Category</h3>
          <div className="grid grid-cols-2 md:grid-cols-6 gap-4">
            <Link to="/category/electronics" className="text-gray-300 hover:text-white transition-colors">
              Electronics
            </Link>
            <Link to="/category/clothing" className="text-gray-300 hover:text-white transition-colors">
              Clothing
            </Link>
            <Link to="/category/shoes" className="text-gray-300 hover:text-white transition-colors">
              Shoes
            </Link>
            <Link to="/category/beauty" className="text-gray-300 hover:text-white transition-colors">
              Beauty
            </Link>
            <Link to="/category/consumer" className="text-gray-300 hover:text-white transition-colors">
              Consumer Products
            </Link>
            <Link to="/category/manufacturing" className="text-gray-300 hover:text-white transition-colors">
              Manufacturing
            </Link>
          </div>
        </div>

        {/* Bottom Bar */}
        <div className="border-t border-gray-700 mt-8 pt-8 flex flex-col md:flex-row justify-between items-center">
          <p className="text-gray-400">
            © 2024 MarketPlace. All rights reserved.
          </p>
          <div className="flex space-x-6 mt-4 md:mt-0">
            <Link to="/privacy" className="text-gray-400 hover:text-white transition-colors">
              Privacy Policy
            </Link>
            <Link to="/terms" className="text-gray-400 hover:text-white transition-colors">
              Terms of Service
            </Link>
          </div>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
