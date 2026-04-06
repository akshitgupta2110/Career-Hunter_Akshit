import { useState, useEffect } from 'react';
import { connectLinkedIn, connectNaukri, getCurrentUser } from '../services/authService';
import '../styles/AccountBinding.css';

interface User {
  id: number;
  name: string;
  email: string;
  linkedinConnected: boolean;
  naukriConnected: boolean;
  linkedinUrl?: string;
  naukriUrl?: string;
}

interface AccountBindingPageProps {
  onClose?: () => void;
}

function AccountBindingPage({ onClose }: AccountBindingPageProps) {
  const [user, setUser] = useState<User | null>(null);
  const [linkedinUrl, setLinkedinUrl] = useState('');
  const [naukriUrl, setNaukriUrl] = useState('');
  const [linkedinLoading, setLinkedinLoading] = useState(false);
  const [naukriLoading, setNaukriLoading] = useState(false);
  const [linkedinError, setLinkedinError] = useState('');
  const [naukriError, setNaukriError] = useState('');
  const [linkedinSuccess, setLinkedinSuccess] = useState('');
  const [naukriSuccess, setNaukriSuccess] = useState('');

  useEffect(() => {
    const currentUser = getCurrentUser();
    if (currentUser) {
      setUser(currentUser);
      if (currentUser.linkedinUrl) setLinkedinUrl(currentUser.linkedinUrl);
      if (currentUser.naukriUrl) setNaukriUrl(currentUser.naukriUrl);
    }
  }, []);

  const handleConnectLinkedIn = async () => {
    if (!linkedinUrl.trim()) {
      setLinkedinError('Please enter your LinkedIn profile URL');
      return;
    }

    setLinkedinLoading(true);
    setLinkedinError('');
    setLinkedinSuccess('');

    try {
      const updatedUser = await connectLinkedIn(linkedinUrl);
      setUser(updatedUser);
      setLinkedinSuccess('LinkedIn account connected successfully!');
      setTimeout(() => setLinkedinSuccess(''), 3000);
    } catch (error) {
      setLinkedinError('Failed to connect LinkedIn account. Please check your URL and try again.');
      console.error(error);
    } finally {
      setLinkedinLoading(false);
    }
  };

  const handleConnectNaukri = async () => {
    if (!naukriUrl.trim()) {
      setNaukriError('Please enter your Naukri profile URL');
      return;
    }

    setNaukriLoading(true);
    setNaukriError('');
    setNaukriSuccess('');

    try {
      const updatedUser = await connectNaukri(naukriUrl);
      setUser(updatedUser);
      setNaukriSuccess('Naukri account connected successfully!');
      setTimeout(() => setNaukriSuccess(''), 3000);
    } catch (error) {
      setNaukriError('Failed to connect Naukri account. Please check your URL and try again.');
      console.error(error);
    } finally {
      setNaukriLoading(false);
    }
  };

  if (!user) {
    return <div className="account-binding">Please log in first</div>;
  }

  return (
    <div className="account-binding">
      <div className="binding-header">
        <h2>Connected Accounts</h2>
        <p>Connect your LinkedIn and Naukri accounts to sync your profile data and job applications</p>
      </div>

      <div className="bindings-container">
        {/* LinkedIn Section */}
        <div className="binding-card">
          <div className="binding-icon linkedin-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="currentColor">
              <path d="M19 0h-14c-2.761 0-5 2.239-5 5v14c0 2.761 2.239 5 5 5h14c2.762 0 5-2.239 5-5v-14c0-2.761-2.238-5-5-5zm-11 19h-3v-11h3v11zm-1.5-12.268c-.966 0-1.75-.79-1.75-1.764s.784-1.764 1.75-1.764 1.75.79 1.75 1.764-.783 1.764-1.75 1.764zm13.5 12.268h-3v-5.604c0-3.368-4-3.113-4 0v5.604h-3v-11h3v1.765c1.396-2.586 7-2.777 7 2.476v6.759z" />
            </svg>
          </div>

          <div className="binding-content">
            <h3>LinkedIn</h3>
            <p className="binding-description">
              Connect your LinkedIn profile to automatically sync your experiences, skills, and job applications
            </p>

            {user.linkedinConnected && (
              <div className="connection-status connected">
                <span className="status-badge">✓ Connected</span>
                <p className="status-text">{user.linkedinUrl}</p>
              </div>
            )}

            <div className="binding-input-group">
              <input
                type="url"
                value={linkedinUrl}
                onChange={(e) => setLinkedinUrl(e.target.value)}
                placeholder="https://www.linkedin.com/in/yourprofile"
                disabled={linkedinLoading}
                className="binding-input"
              />
              <button
                onClick={handleConnectLinkedIn}
                disabled={linkedinLoading}
                className="connect-button"
              >
                {linkedinLoading ? 'Connecting...' : user.linkedinConnected ? 'Update' : 'Connect'}
              </button>
            </div>

            {linkedinError && <div className="error-text">{linkedinError}</div>}
            {linkedinSuccess && <div className="success-text">{linkedinSuccess}</div>}
          </div>
        </div>

        {/* Naukri Section */}
        <div className="binding-card">
          <div className="binding-icon naukri-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 6.5c2.33 0 4.31-1.46 5.11-3.5H6.89c.8 2.04 2.78 3.5 5.11 3.5z" />
            </svg>
          </div>

          <div className="binding-content">
            <h3>Naukri</h3>
            <p className="binding-description">
              Connect your Naukri profile to get job recommendations and track applications across platforms
            </p>

            {user.naukriConnected && (
              <div className="connection-status connected">
                <span className="status-badge">✓ Connected</span>
                <p className="status-text">{user.naukriUrl}</p>
              </div>
            )}

            <div className="binding-input-group">
              <input
                type="url"
                value={naukriUrl}
                onChange={(e) => setNaukriUrl(e.target.value)}
                placeholder="https://www.naukri.com/mprofile"
                disabled={naukriLoading}
                className="binding-input"
              />
              <button
                onClick={handleConnectNaukri}
                disabled={naukriLoading}
                className="connect-button"
              >
                {naukriLoading ? 'Connecting...' : user.naukriConnected ? 'Update' : 'Connect'}
              </button>
            </div>

            {naukriError && <div className="error-text">{naukriError}</div>}
            {naukriSuccess && <div className="success-text">{naukriSuccess}</div>}
          </div>
        </div>
      </div>

      {/* Features Section */}
      <div className="binding-features">
        <h3>Why Connect Your Accounts?</h3>
        <div className="features-grid">
          <div className="feature-item">
            <span className="feature-icon">📊</span>
            <p>Auto-sync your experiences and skills</p>
          </div>
          <div className="feature-item">
            <span className="feature-icon">🎯</span>
            <p>Get better role recommendations</p>
          </div>
          <div className="feature-item">
            <span className="feature-icon">📱</span>
            <p>One-click job applications</p>
          </div>
          <div className="feature-item">
            <span className="feature-icon">📈</span>
            <p>Track applications across platforms</p>
          </div>
        </div>
      </div>

      {onClose && (
        <button onClick={onClose} className="close-button">
          Close
        </button>
      )}
    </div>
  );
}

export default AccountBindingPage;
