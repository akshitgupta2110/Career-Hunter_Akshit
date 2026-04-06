import { useState } from 'react';
import axios from 'axios';
import toast from 'react-hot-toast';
import '../../styles/Phase2.css';

interface Phase2Props {
  profileId: number | null;
  onSetProfileId: (id: number) => void;
}

interface JobListing {
  id: number;
  jobTitle: string;
  companyName: string;
  jobLocation: string;
  salaryMin: number;
  salaryMax: number;
  jobDescription: string;
  requiredSkills: string[];
  isRemote: boolean;
}

export default function JobSearchPage({ profileId }: Phase2Props) {
  const [locations, setLocations] = useState('');
  const [minSalary, setMinSalary] = useState('');
  const [roleTitles, setRoleTitles] = useState('');
  const [companies, setCompanies] = useState('');
  const [remoteOnly, setRemoteOnly] = useState(false);
  const [loading, setLoading] = useState(false);
  const [jobs, setJobs] = useState<JobListing[]>([]);
  const [selectedJob, setSelectedJob] = useState<JobListing | null>(null);

  const API_URL = 'http://localhost:8080/api/v1';

  const handleSearch = async () => {
    if (!profileId) {
      toast.error('Please create a profile first');
      return;
    }

    setLoading(true);
    try {
      const response = await axios.post(`${API_URL}/jobs/search`, {
        locations: locations.split(',').filter((l) => l.trim()),
        minSalary: minSalary ? parseInt(minSalary) : null,
        roleTitles: roleTitles.split(',').filter((r) => r.trim()),
        companies: companies.split(',').filter((c) => c.trim()),
        remoteOnly,
      });

      setJobs(response.data.jobs || []);
      toast.success(`Found ${response.data.totalResults} jobs!`);
    } catch (error) {
      toast.error('Search failed');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  const handleViewDetails = (job: JobListing) => {
    setSelectedJob(job);
  };

  const handleSaveJob = async (jobId: number) => {
    if (!profileId) return;

    try {
      await axios.post(`${API_URL}/jobs/${jobId}/save?profileId=${profileId}`);
      toast.success('Job saved!');
    } catch (error) {
      toast.error('Failed to save job');
    }
  };

  return (
    <div className="phase2-container">
      <h2>Phase 2: Job Search & ATS Tailoring</h2>

      {!selectedJob ? (
        <>
          <div className="card">
            <h3>Search Jobs</h3>
            <div className="search-form">
              <div className="input-group">
                <label>Locations (comma-separated)</label>
                <input
                  type="text"
                  value={locations}
                  onChange={(e) => setLocations(e.target.value)}
                  placeholder="e.g., Bangalore, Delhi, Remote"
                />
              </div>

              <div className="input-group">
                <label>Role Titles (comma-separated)</label>
                <input
                  type="text"
                  value={roleTitles}
                  onChange={(e) => setRoleTitles(e.target.value)}
                  placeholder="e.g., Senior Manager BTL, AVP Marketing"
                />
              </div>

              <div className="input-group">
                <label>Companies (comma-separated)</label>
                <input
                  type="text"
                  value={companies}
                  onChange={(e) => setCompanies(e.target.value)}
                  placeholder="e.g., Swiggy, BigBasket, Shobiz"
                />
              </div>

              <div className="input-group">
                <label>Minimum Salary (LPA)</label>
                <input
                  type="number"
                  value={minSalary}
                  onChange={(e) => setMinSalary(e.target.value)}
                  placeholder="e.g., 20"
                />
              </div>

              <div className="checkbox-group">
                <input
                  type="checkbox"
                  id="remoteOnly"
                  checked={remoteOnly}
                  onChange={(e) => setRemoteOnly(e.target.checked)}
                />
                <label htmlFor="remoteOnly">Remote Only</label>
              </div>

              <button
                className="button"
                onClick={handleSearch}
                disabled={loading}
              >
                {loading ? 'Searching...' : 'Search Jobs'}
              </button>
            </div>
          </div>

          {jobs.length > 0 && (
            <div className="card">
              <h3>Job Results ({jobs.length})</h3>
              <div className="jobs-list">
                {jobs.map((job) => (
                  <div key={job.id} className="job-card">
                    <div className="job-header">
                      <h4>{job.jobTitle}</h4>
                      <span className="company">{job.companyName}</span>
                    </div>
                    <p className="location">
                      📍 {job.jobLocation} {job.isRemote ? '🌍 Remote' : ''}
                    </p>
                    <p className="salary">
                      💰 ₹{job.salaryMin}–{job.salaryMax} LPA
                    </p>
                    <div className="job-actions">
                      <button
                        className="button secondary"
                        onClick={() => handleViewDetails(job)}
                      >
                        View Details & Tailor CV
                      </button>
                      <button
                        className="button secondary"
                        onClick={() => handleSaveJob(job.id)}
                      >
                        Save
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </>
      ) : (
        <JobDetailsPanel
          job={selectedJob}
          profileId={profileId}
          onBack={() => setSelectedJob(null)}
        />
      )}
    </div>
  );
}

function JobDetailsPanel({
  job,
  profileId,
  onBack,
}: {
  job: JobListing;
  profileId: number | null;
  onBack: () => void;
}) {
  const [atsScore, setAtsScore] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const API_URL = 'http://localhost:8080/api/v1';

  const handleTailorCv = async () => {
    if (!profileId) return;

    setLoading(true);
    try {
      // In a real app, fetch baseCvId from profile
      const response = await axios.post(`${API_URL}/ats/tailor-cv`, {
        profileId,
        jobId: job.id,
        baseCvId: 1, // Placeholder
      });

      setAtsScore(response.data.atsScore);
      toast.success(`CV tailored! ATS Score: ${response.data.atsScore}%`);
    } catch (error) {
      toast.error('Failed to tailor CV');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card job-details-panel">
      <button className="button secondary" onClick={onBack}>
        ← Back to Results
      </button>

      <h3>{job.jobTitle}</h3>
      <p className="company">{job.companyName}</p>

      <div className="details-grid">
        <div>
          <h4>Location</h4>
          <p>{job.jobLocation} {job.isRemote ? '(Remote)' : ''}</p>
        </div>
        <div>
          <h4>Salary</h4>
          <p>₹{job.salaryMin}–{job.salaryMax} LPA</p>
        </div>
      </div>

      <h4>Job Description</h4>
      <p className="description">{job.jobDescription}</p>

      <h4>Required Skills</h4>
      <div className="skills-list">
        {job.requiredSkills.map((skill, idx) => (
          <span key={idx} className="skill-tag">
            {skill}
          </span>
        ))}
      </div>

      <div className="ats-section">
        <h4>Tailor Your CV for This Role</h4>
        <button
          className="button"
          onClick={handleTailorCv}
          disabled={loading}
        >
          {loading ? 'Tailoring...' : 'Generate Tailored CV'}
        </button>

        {atsScore !== null && (
          <div className={`ats-result ${atsScore >= 90 ? 'excellent' : 'good'}`}>
            <h5>ATS Score: {atsScore}%</h5>
            <p>
              {atsScore >= 90
                ? '✅ Excellent! Your CV will likely pass ATS screening.'
                : atsScore >= 75
                ? '⚠️ Good, but consider improving alignment.'
                : '❌ Below optimal. Additional tailoring recommended.'}
            </p>
          </div>
        )}

        <button className="button" onClick={() => toast.success('Applied!')}>
          Apply with Tailored CV
        </button>
      </div>
    </div>
  );
}
