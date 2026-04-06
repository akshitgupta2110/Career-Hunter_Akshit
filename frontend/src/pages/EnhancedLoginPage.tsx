import React, { useState } from 'react';
import axios from 'axios';
import '../styles/EnhancedLoginPage.css';
import { loginUser } from '../services/authService';

interface EnhancedLoginPageProps {
  onLoginSuccess: () => void;
}

const EnhancedLoginPage: React.FC<EnhancedLoginPageProps> = ({ onLoginSuccess }) => {
  const [isSignup, setIsSignup] = useState(false);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [name, setName] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [linkedinConnecting, setLinkedinConnecting] = useState(false);
  const [naukriConnecting, setNaukriConnecting] = useState(false);
  const [googleConnecting, setGoogleConnecting] = useState(false);

  const handleEmailLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      if (isSignup) {
        await axios.post('http://localhost:8080/api/auth/signup', {
          name,
          email,
          password
        });
        loginUser(email, password);
      } else {
        loginUser(email, password);
      }
      onLoginSuccess();
    } catch (err: any) {
      setError(err.response?.data?.error || 'Authentication failed');
    } finally {
      setLoading(false);
    }
  };

  const handleLinkedInConnect = async () => {
    setLinkedinConnecting(true);
    setTimeout(() => {
      setLinkedinConnecting(false);
      alert('LinkedIn connected! (Demo mode)');
    }, 1000);
  };

  const handleNaukriConnect = async () => {
    setNaukriConnecting(true);
    setTimeout(() => {
      setNaukriConnecting(false);
      alert('Naukri connected! (Demo mode)');
    }, 1000);
  };

  const handleGoogleDriveConnect = async () => {
    setGoogleConnecting(true);
    setTimeout(() => {
      setGoogleConnecting(false);
      alert('Google Drive connected! (Demo mode)');
    }, 1000);
  };

  return (
    <div className="enhanced-login-container">
      <div className="login-left">
        <div className="login-branding">
          <h1>🚀 Career Command Center</h1>
          <p className="tagline">Intelligent Job Search Platform for Professionals</p>
        </div>

        <div className="value-propositions">
          <div className="value-prop">
            <span className="icon">✨</span>
            <h3>Intelligent CV Analysis</h3>
            <p>Consolidate your experience into a powerful base CV</p>
          </div>

          <div className="value-prop">
            <span className="icon">🎯</span>
            <h3>Personalized Recommendations</h3>
            <p>Get tailored role suggestions based on your background</p>
          </div>

          <div className="value-prop">
            <span className="icon">🔍</span>
            <h3>Smart Job Search</h3>
            <p>Search all jobs in one place with advanced filters</p>
          </div>

          <div className="value-prop">
            <span className="icon">📊</span>
            <h3>Complete Job Insights</h3>
            <p>ATS scores, company culture, salary - all before you apply</p>
          </div>

          <div className="value-prop">
            <span className="icon">🎓</span>
            <h3>Upskilling Path</h3>
            <p>Get recommended FREE courses to strengthen your profile</p>
          </div>

          <div className="value-prop">
            <span className="icon">🔒</span>
            <h3>Your Data, Your Control</h3>
            <p>All data stored in YOUR Google Drive - never on our servers</p>
          </div>
        </div>

        <div className="testimonial">
          <p className="testimonial-text">
            Stop wasting time applying to random jobs. Make informed decisions.
          </p>
        </div>
      </div>

      <div className="login-right">
        <div className="login-card">
          <h2>{isSignup ? '📝 Create Account' : '🔓 Welcome Back'}</h2>
          <p className="login-subtitle">
            {isSignup
              ? 'Start your intelligent job search'
              : 'Login to access your career platform'}
          </p>

          <div className="oauth-section">
            <h3>Quick Start (Recommended)</h3>
            <p className="oauth-description">Connect with your professional profile</p>

            <button
              className="oauth-button linkedin"
              onClick={handleLinkedInConnect}
              disabled={linkedinConnecting}
            >
              <span className="oauth-icon">🔗</span>
              <span className="oauth-text">
                {linkedinConnecting ? 'Connecting...' : 'Continue with LinkedIn'}
              </span>
            </button>

            <button
              className="oauth-button naukri"
              onClick={handleNaukriConnect}
              disabled={naukriConnecting}
            >
              <span className="oauth-icon">📋</span>
              <span className="oauth-text">
                {naukriConnecting ? 'Connecting...' : 'Continue with Naukri'}
              </span>
            </button>

            <button
              className="oauth-button google-drive"
              onClick={handleGoogleDriveConnect}
              disabled={googleConnecting}
            >
              <span className="oauth-icon">📁</span>
              <span className="oauth-text">
                {googleConnecting ? 'Connecting...' : 'Continue with Google Drive'}
              </span>
            </button>
          </div>

          <div className="divider">
            <span>Or use Email</span>
          </div>

          <form onSubmit={handleEmailLogin} className="login-form">
            {isSignup && (
              <div className="form-group">
                <label htmlFor="name">Full Name</label>
                <input
                  id="name"
                  type="text"
                  placeholder="John Doe"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                  className="form-input"
                />
              </div>
            )}

            <div className="form-group">
              <label htmlFor="email">Email Address</label>
              <input
                id="email"
                type="email"
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label htmlFor="password">Password</label>
              <input
                id="password"
                type="password"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                className="form-input"
              />
            </div>

            {error && <div className="error-message">{error}</div>}

            <button
              type="submit"
              disabled={loading}
              className="submit-button"
            >
              {loading ? '⏳ Please wait...' : isSignup ? '✓ Create Account' : '🔓 Login'}
            </button>
          </form>

          <div className="toggle-auth">
            <p>
              {isSignup ? 'Already have an account?' : "Don't have an account?"}
              <button
                type="button"
                onClick={() => {
                  setIsSignup(!isSignup);
                  setError('');
                }}
                className="toggle-button"
              >
                {isSignup ? 'Login' : 'Sign Up'}
              </button>
            </p>
          </div>

          <div className="privacy-notice">
            <span className="lock-icon">🔒</span>
            <p>
              <strong>Your Data is Safe:</strong> We never store your personal information on our servers.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default EnhancedLoginPage;
