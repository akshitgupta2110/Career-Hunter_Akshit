// Authentication Service - Handle user login, signup, and session management

interface User {
  id: number;
  name: string;
  email: string;
  linkedinConnected: boolean;
  naukriConnected: boolean;
  linkedinUrl?: string;
  naukriUrl?: string;
}

interface AuthResponse {
  user: User;
  token: string;
  message: string;
}

const API_BASE = 'http://localhost:8080/api/v1';

// Get stored token from localStorage
export const getToken = (): string | null => {
  return localStorage.getItem('authToken');
};

// Get current user from localStorage
export const getCurrentUser = (): User | null => {
  const user = localStorage.getItem('currentUser');
  return user ? JSON.parse(user) : null;
};

// Check if user is authenticated
export const isAuthenticated = (): boolean => {
  return !!getToken() && !!getCurrentUser();
};

// Login user
export const loginUser = async (email: string, password: string): Promise<AuthResponse> => {
  try {
    const response = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ email, password }),
    });

    if (!response.ok) {
      throw new Error('Login failed');
    }

    const data = await response.json();
    
    // Store token and user in localStorage
    localStorage.setItem('authToken', data.token);
    localStorage.setItem('currentUser', JSON.stringify(data.user));
    
    return data;
  } catch (error) {
    console.error('Login error:', error);
    throw error;
  }
};

// Signup user
export const signupUser = async (
  name: string,
  email: string,
  password: string
): Promise<AuthResponse> => {
  try {
    const response = await fetch(`${API_BASE}/auth/signup`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ name, email, password }),
    });

    if (!response.ok) {
      throw new Error('Signup failed');
    }

    const data = await response.json();
    
    // Store token and user in localStorage
    localStorage.setItem('authToken', data.token);
    localStorage.setItem('currentUser', JSON.stringify(data.user));
    
    return data;
  } catch (error) {
    console.error('Signup error:', error);
    throw error;
  }
};

// Connect LinkedIn account
export const connectLinkedIn = async (linkedinUrl: string): Promise<User> => {
  try {
    const token = getToken();
    const response = await fetch(`${API_BASE}/auth/connect-linkedin`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
      },
      body: JSON.stringify({ linkedinUrl }),
    });

    if (!response.ok) {
      throw new Error('LinkedIn connection failed');
    }

    const data = await response.json();
    
    // Update user in localStorage
    localStorage.setItem('currentUser', JSON.stringify(data.user));
    
    return data.user;
  } catch (error) {
    console.error('LinkedIn connection error:', error);
    throw error;
  }
};

// Connect Naukri account
export const connectNaukri = async (naukriUrl: string): Promise<User> => {
  try {
    const token = getToken();
    const response = await fetch(`${API_BASE}/auth/connect-naukri`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
      },
      body: JSON.stringify({ naukriUrl }),
    });

    if (!response.ok) {
      throw new Error('Naukri connection failed');
    }

    const data = await response.json();
    
    // Update user in localStorage
    localStorage.setItem('currentUser', JSON.stringify(data.user));
    
    return data.user;
  } catch (error) {
    console.error('Naukri connection error:', error);
    throw error;
  }
};

// Logout user
export const logoutUser = (): void => {
  localStorage.removeItem('authToken');
  localStorage.removeItem('currentUser');
};

export default {
  getToken,
  getCurrentUser,
  isAuthenticated,
  loginUser,
  signupUser,
  connectLinkedIn,
  connectNaukri,
  logoutUser,
};
