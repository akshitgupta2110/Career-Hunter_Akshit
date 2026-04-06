import React, { useState } from 'react';
import '../styles/BaseCVGeneration.css';
import axios from 'axios';

interface CVVersion {
  id: number;
  fileName: string;
  fileType: string;
  extractedContent: string;
}

interface BaseCVAnalysis {
  baseCvSummary: string;
  sweetSpotRoles: Array<{
    role: string;
    description: string;
    matchPercentage: number;
    targetCompanies: string[];
    salaryRange: { min: number; max: number; currency: string };
  }>;
  adjacentRoles: Array<{
    role: string;
    description: string;
    matchPercentage: number;
    targetCompanies: string[];
    salaryRange: { min: number; max: number; currency: string };
  }>;
  rolesAvoid: string[];
  marketInsights: {
    demandLevel: string;
    geographies: string[];
    industryTrends: string;
  };
  skillGaps: string[];
  recommendedUpskills: string[];
}

const BaseCVGeneration: React.FC = () => {
  const [profileId, setProfileId] = useState<number | null>(null);
  const [cvVersions, setCvVersions] = useState<CVVersion[]>([]);
  const [linkedinProfile, setLinkedinProfile] = useState<string>('');
  const [currentCTC, setCurrentCTC] = useState<string>('');
  const [analysis, setAnalysis] = useState<BaseCVAnalysis | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [uploadedCVs, setUploadedCVs] = useState<File[]>([]);

  const handleCVUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    if (!e.target.files) return;

    const files = Array.from(e.target.files);
    setUploadedCVs(prev => [...prev, ...files]);

    // In production, upload files to backend
    for (const file of files) {
      console.log(`Uploaded: ${file.name}`);
    }
  };

  const generateBaseCV = async () => {
    if (!linkedinProfile.trim()) {
      setError('Please enter your LinkedIn profile URL');
      return;
    }

    setLoading(true);
    setError('');

    try {
      // Call backend to analyze CVs and LinkedIn profile
      const response = await axios.post(
        'http://localhost:8080/api/v1/cv/generate-intelligent-base-cv',
        {
          linkedinUrl: linkedinProfile,
          currentCTC: currentCTC,
          cvVersions: uploadedCVs.map(f => f.name)
        }
      );

      setAnalysis(response.data);
      // Save to Google Drive
      localStorage.setItem('baseCVAnalysis', JSON.stringify(response.data));
    } catch (err: any) {
      setError(err.response?.data?.error || 'Failed to generate base CV');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="base-cv-container">
      <div className="base-cv-header">
        <h1>📋 Intelligent Base CV Generation</h1>
        <p>Upload your tailored CVs and LinkedIn profile. We'll create a powerful base CV and suggest the best roles for you.</p>
      </div>

      {!analysis ? (
        <div className="base-cv-form">
          <div className="form-section">
            <h2>Step 1: Upload Your CVs</h2>
            <div className="file-upload-area">
              <input
                type="file"
                multiple
                accept=".pdf,.doc,.docx"
                onChange={handleCVUpload}
                id="cv-upload"
              />
              <label htmlFor="cv-upload" className="upload-label">
                📁 Click to upload CVs (PDF, DOC, DOCX)
                <p>Upload all versions of your CV (tailored for different roles, companies, regions)</p>
              </label>
            </div>
            {uploadedCVs.length > 0 && (
              <div className="uploaded-files">
                <h3>Uploaded CVs:</h3>
                <ul>
                  {uploadedCVs.map((file, idx) => (
                    <li key={idx}>{file.name}</li>
                  ))}
                </ul>
              </div>
            )}
          </div>

          <div className="form-section">
            <h2>Step 2: Link Your LinkedIn Profile</h2>
            <p>This helps us understand your complete professional narrative, endorsements, and growth trajectory.</p>
            <input
              type="url"
              placeholder="https://linkedin.com/in/your-profile"
              value={linkedinProfile}
              onChange={(e) => setLinkedinProfile(e.target.value)}
              className="input-field"
            />
            <button className="connect-btn">
              🔗 Import LinkedIn Data
            </button>
          </div>

          <div className="form-section">
            <h2>Step 3: Enter Current CTC</h2>
            <p>This helps us suggest roles with appropriate salary ranges.</p>
            <div className="ctc-input-group">
              <input
                type="number"
                placeholder="e.g., 20"
                value={currentCTC}
                onChange={(e) => setCurrentCTC(e.target.value)}
                className="input-field"
              />
              <span>LPA</span>
            </div>
          </div>

          {error && <div className="error-message">{error}</div>}

          <button
            onClick={generateBaseCVAnalysis}
            disabled={loading || uploadedCVs.length === 0 || !linkedinProfile}
            className="generate-btn"
          >
            {loading ? '⏳ Analyzing...' : '🚀 Generate Intelligent Base CV'}
          </button>
        </div>
      ) : (
        <div className="analysis-results">
          {/* BASE CV SECTION */}
          <div className="analysis-section base-cv-section">
            <h2>✨ Your Consolidated Base CV</h2>
            <div className="base-cv-content">
              <p>{analysis.baseCvSummary}</p>
              <button className="download-btn">⬇️ Download Base CV</button>
            </div>
          </div>

          {/* SWEET SPOT ROLES */}
          <div className="analysis-section">
            <h2>🎯 Sweet-Spot Roles (Strongest Fit: 80%+ Match)</h2>
            <p>These roles leverage all your skills naturally:</p>
            <div className="roles-grid">
              {analysis.sweetSpotRoles.map((role, idx) => (
                <div key={idx} className="role-card sweet-spot">
                  <h3>{role.role}</h3>
                  <p>{role.description}</p>
                  <div className="role-details">
                    <span className="match-badge">{role.matchPercentage}% Match</span>
                    <span className="salary-badge">
                      ₹{role.salaryRange.min}-{role.salaryRange.max} {role.salaryRange.currency}
                    </span>
                  </div>
                  <div className="target-companies">
                    <strong>Target Companies:</strong>
                    <div className="companies-list">
                      {role.targetCompanies.map((company, i) => (
                        <span key={i} className="company-tag">{company}</span>
                      ))}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* ADJACENT ROLES */}
          <div className="analysis-section">
            <h2>📈 Adjacent Stretch Roles (Achievable: 60-79% Match)</h2>
            <p>With right positioning, you can land these:</p>
            <div className="roles-grid">
              {analysis.adjacentRoles.map((role, idx) => (
                <div key={idx} className="role-card adjacent">
                  <h3>{role.role}</h3>
                  <p>{role.description}</p>
                  <div className="role-details">
                    <span className="match-badge">{role.matchPercentage}% Match</span>
                    <span className="salary-badge">
                      ₹{role.salaryRange.min}-{role.salaryRange.max} {role.salaryRange.currency}
                    </span>
                  </div>
                  <div className="target-companies">
                    <strong>Target Companies:</strong>
                    <div className="companies-list">
                      {role.targetCompanies.map((company, i) => (
                        <span key={i} className="company-tag">{company}</span>
                      ))}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* ROLES TO AVOID */}
          <div className="analysis-section avoid-section">
            <h2>⚠️ Roles to Avoid (Not Aligned)</h2>
            <p>These roles don't value your offline/BTL expertise:</p>
            <ul className="avoid-list">
              {analysis.rolesAvoid.map((role, idx) => (
                <li key={idx}>❌ {role}</li>
              ))}
            </ul>
          </div>

          {/* MARKET INSIGHTS */}
          <div className="analysis-section insights-section">
            <h2>📊 Market Insights</h2>
            <div className="insights-grid">
              <div className="insight-card">
                <h3>Demand Level</h3>
                <p>{analysis.marketInsights.demandLevel}</p>
              </div>
              <div className="insight-card">
                <h3>Target Geographies</h3>
                <p>{analysis.marketInsights.geographies.join(', ')}</p>
              </div>
              <div className="insight-card">
                <h3>Industry Trends</h3>
                <p>{analysis.marketInsights.industryTrends}</p>
              </div>
            </div>
          </div>

          {/* SKILL GAPS & UPSKILLING */}
          <div className="analysis-section upskill-section">
            <h2>🎓 Upskilling Opportunities</h2>
            <div className="upskill-content">
              <div className="gaps">
                <h3>Current Skill Gaps:</h3>
                <ul>
                  {analysis.skillGaps.map((skill, idx) => (
                    <li key={idx}>{skill}</li>
                  ))}
                </ul>
              </div>
              <div className="recommended">
                <h3>Recommended Courses:</h3>
                <ul>
                  {analysis.recommendedUpskills.map((course, idx) => (
                    <li key={idx}>
                      ✓ {course}
                      <span className="free-badge">FREE on Udemy/Coursera</span>
                    </li>
                  ))}
                </ul>
              </div>
            </div>
          </div>

          <div className="action-buttons">
            <button className="next-btn">
              ✅ Looks Good! Continue to Job Search
            </button>
            <button className="regenerate-btn" onClick={() => setAnalysis(null)}>
              🔄 Regenerate Analysis
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default BaseCVGeneration;
