import api from './api';
import type { AuthResponse, LoginRequest, SignupRequest, User } from '../types/index';

class AuthService {
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    try {
      console.log('Sending login request to:', '/api/auth/signin');
      const response = await api.post('/api/auth/signin', credentials);
      const authData = response.data;
      
      console.log('Raw response from server:', authData);
      
      // Validate required fields
      if (!authData.token || !authData.id || !authData.username) {
        throw new Error('Invalid response format from server');
      }
      
      // Backend sends JwtResponse format, we need to transform it
      const transformedAuthData = {
        token: authData.token,
                  user: {
            id: authData.id,
            username: authData.username,
            email: authData.email || '',
            firstName: authData.firstName || '',
            lastName: authData.lastName || '',
            phone: authData.phone || '',
            userType: authData.userType || 'BUYER',
            roles: authData.roles ? authData.roles.map((role: string) => role.replace('ROLE_', '')) : ['BUYER']
          }
      };
      
      console.log('Transformed auth data:', transformedAuthData);
      
      // Store token and user data
      localStorage.setItem('token', transformedAuthData.token);
      localStorage.setItem('user', JSON.stringify(transformedAuthData.user));
      
      return transformedAuthData;
    } catch (error) {
      console.error('Login error:', error);
      throw error;
    }
  }

  async signup(userData: SignupRequest): Promise<{ message: string }> {
    try {
      const response = await api.post('/api/auth/signup', userData);
      return response.data;
    } catch (error) {
      console.error('Signup error:', error);
      throw error;
    }
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  }

  getCurrentUser(): User | null {
    const userStr = localStorage.getItem('user');
    if (userStr) {
      try {
        return JSON.parse(userStr);
      } catch (error) {
        console.error('Error parsing user data:', error);
        localStorage.removeItem('user');
        return null;
      }
    }
    return null;
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  hasRole(role: string): boolean {
    const user = this.getCurrentUser();
    if (!user || !user.roles) return false;
    
    // Frontend now receives roles like "BUYER", "SELLER", "ADMIN" (ROLE_ prefix removed)
    return user.roles.includes(role);
  }

  isSeller(): boolean {
    return this.hasRole('SELLER');
  }

  isAdmin(): boolean {
    return this.hasRole('ADMIN');
  }

  isBuyer(): boolean {
    return this.hasRole('BUYER');
  }
}

const authService = new AuthService();
export default authService;
