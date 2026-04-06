import { useState } from 'react';
import axios from 'axios';
import toast from 'react-hot-toast';
import '../../styles/Phase1.css';

interface Phase1Props {
  profileId: number | null;
  onSetProfileId: (id: number) => void;
}

interface RoleMatch {
  id: number;
  roleTitle: string;
  bucket: string;
  matchPercentage: number;
  expectedSalaryMin: number;
  expectedSalaryMax: number;
  matchReasoning: string;
  skillGaps: string;
}

export default function CvUploadPage({ profileId, onSetProfileId }: Phase1Props) {
  const [email, setEmail] = useState('');
  const [name, setName] = useState('');
  const [currentCtc, setCurrentCtc] = useState('');
  const [expectedCtc, setExpectedCtc] = useState('');
  const [location, setLocation] = useState('');
  const [file, setFile] = useState<File | null>(null);
  const [loading, setLoading] = useState(false);
  const [baseCvSummary, setBaseCvSummary] = useState('');
  const [roleMatches, setRoleMatches] = useState<Record<string, RoleMatch[]>>({});

  const API_URL = 'http://localhost:8080/api/v1';

  const handleCreateProfile = async () => {
    if (!email || !name) {
      toast.error('Please fill in email and name');
      return;
    }

    setLoading(true);
    try {
      const response = await axios.post(`${API_URL}/profile/create`, {
        email,
        name,
        currentCtc,
        expectedCtc,
        primaryLocation: location,
      });
      
      onSetProfileId(response.data.id);
      toast.success('Profile created successfully!');
    } catch (error) {
      toast.error('Failed to create profile');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  const handleUploadCv = async () => {
    if (!profileId || !file) {
      toast.error('Please select a file');
      return;
    }

    setLoading(true);
    const formData = new FormData();
    formData.append('file', file);

    try {
      await axios.post(`${API_URL}/profile/${profileId}/upload-cv`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      
      toast.success('CV uploaded successfully!');
      setFile(null);
    } catch (error) {
      toast.error('Failed to upload CV');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateBaseCv = async () => {
    if (!profileId) return;

    setLoading(true);
    try {
      const response = await axios.post(`${API_URL}/profile/${profileId}/generate-base-cv`);
      setBaseCvSummary(response.data.baseCvSummary);
      toast.success('Base CV generated!');
    } catch (error) {
      toast.error('Failed to generate base CV');
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateRoleMatches = async () => {
    if (!profileId) return;

    setLoading(true);
    try {
      const response = await axios.post(`${API_URL}/profile/${profileId}/generate-role-matches`);
      setRoleMatches(response.data.roleMatches);
      toast.success('Role matches generated!');
    } catch (error) {
      toast.error('Failed to generate role matches');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="phase1-container">
      <h2>Phase 1: Profile & Base CV</h2>

      {!profileId ? (
        <div className="card">
          <h3>Create Your Profile</h3>
          <div className="input-group">
            <label>Name</label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Your full name"
            />
          </div>

          <div className="input-group">
            <label>Email</label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="your@email.com"
            />
          </div>

          <div className="input-group">
            <label>Current CTC (LPA)</label>
            <input
              type="text"
              value={currentCtc}
              onChange={(e) => setCurrentCtc(e.target.value)}
              placeholder="e.g., 15 (optional)"
            />
          </div>

          <div className="input-group">
            <label>Expected CTC (LPA)</label>
            <input
              type="text"
              value={expectedCtc}
              onChange={(e) => setExpectedCtc(e.target.value)}
              placeholder="e.g., 25 (optional)"
            />
          </div>

          <div className="input-group">
            <label>Primary Location</label>
            <input
              type="text"
              value={location}
              onChange={(e) => setLocation(e.target.value)}
              placeholder="e.g., Bangalore, India"
            />
          </div>

          <button
            className="button"
            onClick={handleCreateProfile}
            disabled={loading}
          >
            {loading ? 'Creating...' : 'Create Profile'}
          </button>
        </div>
      ) : (
        <>
          <div className="card">
            <h3>Step 1: Upload CV</h3>
            <div className="input-group">
              <label>Select CV File (PDF, DOC, DOCX)</label>
              <input
                type="file"
                onChange={(e) => setFile(e.target.files?.[0] || null)}
                accept=".pdf,.doc,.docx"
              />
            </div>
            <button
              className="button"
              onClick={handleUploadCv}
              disabled={loading || !file}
            >
              {loading ? 'Uploading...' : 'Upload CV'}
            </button>
          </div>

          <div className="card">
            <h3>Step 2: Generate Base CV Summary</h3>
            <button
              className="button"
              onClick={handleGenerateBaseCv}
              disabled={loading}
            >
              {loading ? 'Generating...' : 'Generate Base CV'}
            </button>

            {baseCvSummary && (
              <div className="cv-summary">
                <h4>Your Base CV Summary:</h4>
                <pre>{baseCvSummary}</pre>
              </div>
            )}
          </div>

          <div className="card">
            <h3>Step 3: View Role Recommendations</h3>
            <button
              className="button"
              onClick={handleGenerateRoleMatches}
              disabled={loading}
            >
              {loading ? 'Generating...' : 'Generate Role Matches'}
            </button>

            {Object.keys(roleMatches).length > 0 && (
              <div className="role-matches">
                {Object.entries(roleMatches).map(([bucket, roles]) =>
                  roles.length > 0 && (
                    <div key={bucket} className="bucket-section">
                      <h4 className={`bucket-title ${bucket.toLowerCase()}`}>
                        {bucket.replace(/_/g, ' ')} ({roles.length})
                      </h4>
                      {roles.map((role) => (
                        <div key={role.id} className="role-card">
                          <h5>{role.roleTitle}</h5>
                          <p>Match: {role.matchPercentage.toFixed(0)}%</p>
                          <p>Salary: ₹{role.expectedSalaryMin}–{role.expectedSalaryMax} LPA</p>
                          <p className="reasoning">{role.matchReasoning}</p>
                          {role.skillGaps && (
                            <p className="gaps">
                              <strong>Gaps:</strong> {role.skillGaps}
                            </p>
                          )}
                        </div>
                      ))}
                    </div>
                  )
                )}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}
