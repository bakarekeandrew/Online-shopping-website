import React from 'react';
import type { ReactNode } from 'react';
import { useLocation } from 'react-router-dom';
import Header from './Header';
import Footer from './Footer';

interface LayoutProps {
  children: ReactNode;
}

const Layout: React.FC<LayoutProps> = ({ children }) => {
  const location = useLocation();
  
  // Pages where we don't want to show the footer
  const hideFooterPages = [
    '/seller/dashboard',
    '/seller/products',
    '/seller/products/new',
    '/admin',
    '/profile'
  ];
  
  const shouldHideFooter = hideFooterPages.some(page => 
    location.pathname.startsWith(page)
  );

  return (
    <div className="min-h-screen flex flex-col">
      <Header />
      <main className="flex-1">
        {children}
      </main>
      {!shouldHideFooter && <Footer />}
    </div>
  );
};

export default Layout;
