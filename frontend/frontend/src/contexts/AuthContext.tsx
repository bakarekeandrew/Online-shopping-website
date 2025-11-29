import React, { createContext, useContext, useState, useEffect, type ReactNode } from 'react';
import type { User, LoginRequest, SignupRequest } from '../types/index';
import authService from '../services/authService';

interface AuthContextType {
  user: User | null;
  loading: boolean;
  login: (credentials: LoginRequest) => Promise<void>;
  signup: (userData: SignupRequest) => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
  isSeller: boolean;
  isAdmin: boolean;
  isBuyer: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Check if user is logged in on app start
    const currentUser = authService.getCurrentUser();
    setUser(currentUser);
    setLoading(false);
  }, []);

  const login = async (credentials: LoginRequest) => {
    try {
      console.log('Attempting login with credentials:', credentials);
      const authData = await authService.login(credentials);
      console.log('Login successful, auth data:', authData);
      
      // Validate the user data before setting it
      if (!authData.user || !authData.user.id || !authData.user.username) {
        throw new Error('Invalid user data received from server');
      }
      
      setUser(authData.user);
    } catch (error) {
      console.error('Login failed in AuthContext:', error);
      throw error;
    }
  };

  const signup = async (userData: SignupRequest) => {
    try {
      console.log('Attempting signup with user data:', userData);
      await authService.signup(userData);
      console.log('Signup successful');
    } catch (error) {
      console.error('Signup failed in AuthContext:', error);
      throw error;
    }
  };

  const logout = () => {
    authService.logout();
    setUser(null);
  };

  const value: AuthContextType = {
    user,
    loading,
    login,
    signup,
    logout,
    isAuthenticated: !!user,
    isSeller: authService.isSeller(),
    isAdmin: authService.isAdmin(),
    isBuyer: authService.isBuyer(),
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
