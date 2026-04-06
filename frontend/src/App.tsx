import { useState, useEffect } from 'react';
import CvUploadPage from './pages/Phase1/CvUploadPage';
import JobSearchPage from './pages/Phase2/JobSearchPage';
import InterviewPrepPage from './pages/Phase3/InterviewPrepPage';
import LoginPage from './pages/LoginPage';
import EnhancedLoginPage from './pages/EnhancedLoginPage';
import AccountBindingPage from './pages/AccountBindingPage';
import BaseCVGeneration from './pages/BaseCVGeneration';
import AdvancedJobSearch from './pages/AdvancedJobSearch';
import { isAuthenticated, logoutUser, getCurrentUser } from './services/authService';
import './App.css';

interface User {
  id: number;
  name: string;
  email: string;
  linkedinConnected: boolean;
  naukriConnected: boolean;
  linkedinUrl?: string;
  naukriUrl?: string;
}

function App() {
  const [isLoggedIn, setIsLoggedIn] = useState(isAuthenticated());
  const [activeTab, setActiveTab] = useState(0);
  const [profileId, setProfileId] = useState<number | null>(null);
  const [currentUser, setCurrentUser] = useState<User | null>(getCurrentUser());
  const [showAccountBinding, setShowAccountBinding] = useState(false);

  useEffect(() => {
    const user = getCurrentUser();
    setCurrentUser(user);
    setIsLoggedIn(isAuthenticated());
  }, []);

  const handleLoginSuccess = () => {
    setIsLoggedIn(true);
    const user = getCurrentUser();
    setCurrentUser(user);
  };

  const handleLogout = () => {
    logoutUser();
    setIsLoggedIn(false);
    setCurrentUser(null);
    setActiveTab(0);
    setProfileId(null);
  };

  if (!isLoggedIn) {
    return <EnhancedLoginPage onLoginSuccess={handleLoginSuccess} />;
  }

  if (showAccountBinding) {
    return (
      <div className="app">
        <header className="app-header">
          <div className="header-top">
            <div>
              <h1>Career Command Center</h1>
              <p>Your AI-powered job search platform</p>
            </div>
            <div className="header-actions">
              <button onClick={() => setShowAccountBinding(false)} className="back-button">
                Back to App
              </button>
              <button onClick={handleLogout} className="logout-button">
                Logout
              </button>
            </div>
          </div>
        </header>
        <main className="app-content">
          <AccountBindingPage onClose={() => setShowAccountBinding(false)} />
        </main>
      </div>
    );
  }

  const tabs = [
    { label: '✨ Base CV Generation', component: BaseCVGeneration },
    { label: '🔍 Advanced Job Search', component: AdvancedJobSearch },
    { label: 'Phase 1: Profile & CV', component: CvUploadPage },
    { label: 'Phase 2: Job Search & ATS', component: JobSearchPage },
    { label: 'Phase 3: Interview Prep', component: InterviewPrepPage },
  ];

  const CurrentComponent = tabs[activeTab].component;

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-top">
          <div>
            <h1>Career Command Center</h1>
            <p>Your AI-powered job search platform</p>
          </div>
          <div className="header-actions">
            <div className="user-info">
              <span className="user-name">{currentUser?.name}</span>
              <span className="user-connections">
                {currentUser?.linkedinConnected && <span className="connection-badge linkedin">LinkedIn</span>}
                {currentUser?.naukriConnected && <span className="connection-badge naukri">Naukri</span>}
              </span>
            </div>
            <button onClick={() => setShowAccountBinding(true)} className="account-button">
              Account Binding
            </button>
            <button onClick={handleLogout} className="logout-button">
              Logout
            </button>
          </div>
        </div>
      </header>

      <nav className="tabs-nav">
        {tabs.map((tab, idx) => (
          <button
            key={idx}
            className={`tab-button ${activeTab === idx ? 'active' : ''}`}
            onClick={() => setActiveTab(idx)}
          >
            {tab.label}
          </button>
        ))}
      </nav>

      <main className="app-content">
        <CurrentComponent profileId={profileId} onSetProfileId={setProfileId} />
      </main>
    </div>
  );
}

export default App;
