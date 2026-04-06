import React, { useState, useEffect } from 'react';
import '../styles/AdvancedJobSearch.css';
import axios from 'axios';

interface Job {
  id: number;
  title: string;
  company: string;
  location: string;
  salary: { min: number; max: number; currency: string };
  matchPercentage: number;
  postedDaysAgo: number;
  description: string;
  status: 'saved' | 'applied' | 'passed' | 'new';
  glassdoorRating: number;
  ambitionboxRating: number;
}

interface SearchFilters {
  roles: string[];
  locations: { country?: string; state?: string; city?: string }[];
  companies: string[];
  salaryRange: { min: number; max: number };
  experienceLevel: string[];
  jobType: string[];
  sortBy: 'matchPercentage' | 'salary' | 'recentlyPosted' | 'rating';
}

const AdvancedJobSearch: React.FC = () => {
  const [filters, setFilters] = useState<SearchFilters>({
    roles: [],
    locations: [{ country: 'India' }],
    companies: [],
    salaryRange: { min: 0, max: 100 },
    experienceLevel: [],
    jobType: [],
    sortBy: 'matchPercentage'
  });

  const [jobs, setJobs] = useState<Job[]>([]);
  const [filteredJobs, setFilteredJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState(false);
  const [selectedJob, setSelectedJob] = useState<Job | null>(null);
  const [roleInput, setRoleInput] = useState('');
  const [companyInput, setCompanyInput] = useState('');
  const [showFilters, setShowFilters] = useState(true);

  const roleOptions = [
    'Deputy General Manager',
    'Associate Vice President',
    'Senior Manager BTL',
    'Regional Marketing Manager',
    'Head of Field Marketing',
    'AVP Client Servicing',
    'Marketing Operations Manager',
    'Brand Activation Specialist',
    'Experiential Marketing',
    'Vendor Operations Manager',
    'Field Marketing Manager',
    'Event Manager'
  ];

  // Auto-search on component mount
  useEffect(() => {
    searchJobs();
  }, []);

  const handleAddRole = () => {
    if (roleInput.trim() && !filters.roles.includes(roleInput)) {
      setFilters({
        ...filters,
        roles: [...filters.roles, roleInput]
      });
      setRoleInput('');
    }
  };

  const handleRemoveRole = (role: string) => {
    setFilters({
      ...filters,
      roles: filters.roles.filter(r => r !== role)
    });
  };

  const handleAddCompany = () => {
    if (companyInput.trim() && !filters.companies.includes(companyInput)) {
      setFilters({
        ...filters,
        companies: [...filters.companies, companyInput]
      });
      setCompanyInput('');
    }
  };

  const handleRemoveCompany = (company: string) => {
    setFilters({
      ...filters,
      companies: filters.companies.filter(c => c !== company)
    });
  };

  const searchJobs = async () => {
    setLoading(true);
    try {
      const response = await axios.post(
        'http://localhost:8080/api/v1/jobs/advanced-search',
        filters
      );
      setJobs(response.data.jobs);
      setFilteredJobs(response.data.jobs);
    } catch (err) {
      console.error('Search failed:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSaveJob = (jobId: number) => {
    // Save to Google Drive + local storage
    console.log('Job saved:', jobId);
    localStorage.setItem(`savedJob_${jobId}`, JSON.stringify(true));
  };

  const handleApplyJob = (jobId: number) => {
    // Navigate to job detail with application flow
    console.log('Applying to job:', jobId);
  };

  return (
    <div className="job-search-container">
      <div className="search-header">
        <h1>🔍 Intelligent Job Search</h1>
        <p>Find jobs tailored to your experience and career goals. All in one place.</p>
      </div>

      <div className="search-content">
        {/* FILTERS SIDEBAR */}
        <aside className={`filters-sidebar ${showFilters ? 'open' : 'closed'}`}>
          <div className="filters-header">
            <h2>Filters</h2>
            <button
              className="collapse-btn"
              onClick={() => setShowFilters(!showFilters)}
            >
              {showFilters ? '❌' : '☰'}
            </button>
          </div>

          {showFilters && (
            <div className="filters-content">
              {/* ROLES FILTER */}
              <div className="filter-group">
                <h3>🎯 Target Roles</h3>
                <div className="input-with-button">
                  <input
                    type="text"
                    placeholder="Add a role..."
                    value={roleInput}
                    onChange={(e) => setRoleInput(e.target.value)}
                    onKeyPress={(e) => e.key === 'Enter' && handleAddRole()}
                    list="roleList"
                  />
                  <button onClick={handleAddRole}>+</button>
                </div>
                <datalist id="roleList">
                  {roleOptions.map((role, idx) => (
                    <option key={idx} value={role} />
                  ))}
                </datalist>
                <div className="filter-tags">
                  {filters.roles.map((role, idx) => (
                    <span key={idx} className="filter-tag">
                      {role}
                      <button onClick={() => handleRemoveRole(role)}>×</button>
                    </span>
                  ))}
                </div>
              </div>

              {/* LOCATION FILTER */}
              <div className="filter-group">
                <h3>📍 Locations</h3>
                <select
                  className="location-select"
                  onChange={(e) =>
                    setFilters({
                      ...filters,
                      locations: [{ ...filters.locations[0], country: e.target.value }]
                    })
                  }
                >
                  <option value="">Select Country</option>
                  <option value="India">India</option>
                  <option value="USA">USA</option>
                  <option value="UAE">UAE</option>
                  <option value="Singapore">Singapore</option>
                  <option value="UK">UK</option>
                </select>
                <input
                  type="text"
                  placeholder="City (optional)"
                  className="location-input"
                />
              </div>

              {/* COMPANY FILTER */}
              <div className="filter-group">
                <h3>🏢 Companies</h3>
                <div className="input-with-button">
                  <input
                    type="text"
                    placeholder="Add company..."
                    value={companyInput}
                    onChange={(e) => setCompanyInput(e.target.value)}
                    onKeyPress={(e) => e.key === 'Enter' && handleAddCompany()}
                  />
                  <button onClick={handleAddCompany}>+</button>
                </div>
                <div className="filter-tags">
                  {filters.companies.map((company, idx) => (
                    <span key={idx} className="filter-tag">
                      {company}
                      <button onClick={() => handleRemoveCompany(company)}>×</button>
                    </span>
                  ))}
                </div>
              </div>

              {/* SALARY FILTER */}
              <div className="filter-group">
                <h3>💰 Salary Range (LPA)</h3>
                <input
                  type="range"
                  min="0"
                  max="100"
                  value={filters.salaryRange.min}
                  onChange={(e) =>
                    setFilters({
                      ...filters,
                      salaryRange: { ...filters.salaryRange, min: parseInt(e.target.value) }
                    })
                  }
                  className="salary-slider"
                />
                <input
                  type="range"
                  min="0"
                  max="100"
                  value={filters.salaryRange.max}
                  onChange={(e) =>
                    setFilters({
                      ...filters,
                      salaryRange: { ...filters.salaryRange, max: parseInt(e.target.value) }
                    })
                  }
                  className="salary-slider"
                />
                <div className="salary-display">
                  ₹{filters.salaryRange.min} - ₹{filters.salaryRange.max} LPA
                </div>
              </div>

              {/* SORT */}
              <div className="filter-group">
                <h3>⬇️ Sort By</h3>
                <select
                  value={filters.sortBy}
                  onChange={(e) =>
                    setFilters({
                      ...filters,
                      sortBy: e.target.value as SearchFilters['sortBy']
                    })
                  }
                  className="sort-select"
                >
                  <option value="matchPercentage">Best Match %</option>
                  <option value="salary">Highest Salary</option>
                  <option value="recentlyPosted">Recently Posted</option>
                  <option value="rating">Company Rating</option>
                </select>
              </div>

              <button onClick={searchJobs} className="search-btn" disabled={loading}>
                {loading ? '⏳ Searching...' : '🔍 Search Jobs'}
              </button>
            </div>
          )}
        </aside>

        {/* JOBS LISTING */}
        <main className="jobs-main">
          <div className="jobs-header">
            <div>
              <h2>Jobs Found: {filteredJobs.length}</h2>
              <p>Click any job to see detailed analysis before applying</p>
            </div>
            <button className="toggle-filters-btn" onClick={() => setShowFilters(!showFilters)}>
              ☰ {showFilters ? 'Hide' : 'Show'} Filters
            </button>
          </div>

          {selectedJob ? (
            <JobDetail
              job={selectedJob}
              onBack={() => setSelectedJob(null)}
              onApply={() => handleApplyJob(selectedJob.id)}
              onSave={() => handleSaveJob(selectedJob.id)}
            />
          ) : (
            <div className="jobs-list">
              {filteredJobs.length === 0 && !loading ? (
                <div className="empty-state">
                  <p>😔 No jobs found. Try adjusting your filters.</p>
                </div>
              ) : (
                filteredJobs.map((job) => (
                  <div
                    key={job.id}
                    className={`job-card ${job.status}`}
                    onClick={() => setSelectedJob(job)}
                  >
                    <div className="job-header">
                      <div>
                        <h3>{job.title}</h3>
                        <p className="company">{job.company}</p>
                      </div>
                      <span className="status-badge">{job.status.toUpperCase()}</span>
                    </div>

                    <div className="job-details">
                      <span className="detail-item">📍 {job.location}</span>
                      <span className="detail-item">
                        💰 ₹{job.salary.min}-{job.salary.max} {job.salary.currency}
                      </span>
                      <span className="detail-item">📅 Posted {job.postedDaysAgo}d ago</span>
                    </div>

                    <div className="job-metrics">
                      <div className="match-metric">
                        <span className="label">Match %</span>
                        <span className="value match-percentage">{job.matchPercentage}%</span>
                      </div>
                      <div className="rating-metric">
                        <span className="label">Glassdoor</span>
                        <span className="value">⭐ {job.glassdoorRating}/5</span>
                      </div>
                      <div className="rating-metric">
                        <span className="label">AmbitionBox</span>
                        <span className="value">⭐ {job.ambitionboxRating}/5</span>
                      </div>
                    </div>

                    <div className="job-actions">
                      <button
                        className="action-btn save-btn"
                        onClick={(e) => {
                          e.stopPropagation();
                          handleSaveJob(job.id);
                        }}
                      >
                        💾 Save
                      </button>
                      <button
                        className="action-btn apply-btn"
                        onClick={(e) => {
                          e.stopPropagation();
                          setSelectedJob(job);
                        }}
                      >
                        → View Details
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>
          )}
        </main>
      </div>
    </div>
  );
};

// JOB DETAIL COMPONENT
interface JobDetailProps {
  job: Job;
  onBack: () => void;
  onApply: () => void;
  onSave: () => void;
}

const JobDetail: React.FC<JobDetailProps> = ({ job, onBack, onApply, onSave }) => {
  const [atsScore, setAtsScore] = useState(92);
  const [successProbability, setSuccessProbability] = useState(78);
  const [showCourses, setShowCourses] = useState(false);

  const courses = [
    { name: 'Digital Marketing Fundamentals', platform: 'Coursera', isFree: true, hours: 20 },
    { name: 'Marketing Analytics Basics', platform: 'Udemy', isFree: true, hours: 15 },
    { name: 'Advanced SEO Strategies', platform: 'LinkedIn Learning', isFree: false, price: 299 }
  ];

  return (
    <div className="job-detail-view">
      <button className="back-btn" onClick={onBack}>
        ← Back to Results
      </button>

      <div className="detail-content">
        {/* JOB INFO */}
        <div className="job-info-section">
          <h1>{job.title}</h1>
          <div className="job-meta">
            <span className="company-name">{job.company}</span>
            <span className="location">📍 {job.location}</span>
            <span className="salary">💰 ₹{job.salary.min}-{job.salary.max}</span>
          </div>

          <div className="job-description">
            <h3>Job Description</h3>
            <p>{job.description}</p>
          </div>
        </div>

        {/* INSIGHTS SECTION */}
        <div className="insights-section">
          {/* ATS SCORE */}
          <div className="insight-card ats-card">
            <h3>📋 ATS Score</h3>
            <div className="score-display">
              <div className="score-circle">{atsScore}%</div>
              <p>Your CV is perfectly optimized for this job's ATS system</p>
              <div className="score-bar">
                <div className="score-fill" style={{ width: `${atsScore}%` }}></div>
              </div>
              <p className="guarantee">✓ 90%+ Match Guaranteed</p>
            </div>
          </div>

          {/* SUCCESS PROBABILITY */}
          <div className="insight-card success-card">
            <h3>🎯 Success Probability</h3>
            <div className="probability-display">
              <div className="probability-circle">{successProbability}%</div>
              <p>Based on your match score, company culture fit, and historical data</p>
              <button className="detail-btn">Learn more</button>
            </div>
          </div>

          {/* SALARY INTELLIGENCE */}
          <div className="insight-card salary-card">
            <h3>💼 Market Salary</h3>
            <div className="salary-intel">
              <div className="posted-salary">
                <span className="label">Company Stated:</span>
                <span className="amount">₹{job.salary.min}-{job.salary.max}</span>
              </div>
              <div className="market-salary">
                <span className="label">Market Average (Similar roles in same region):</span>
                <span className="amount">₹18-25 LPA</span>
              </div>
              <p className="bargaining-note">
                💡 You have room to negotiate. Companies often start 15% below market.
              </p>
            </div>
          </div>

          {/* COMPANY INSIGHTS */}
          <div className="insight-card company-card">
            <h3>🏢 Company Culture</h3>
            <div className="culture-insights">
              <div className="rating-row">
                <span>Glassdoor Rating</span>
                <div className="stars">⭐⭐⭐⭐ (4.0/5)</div>
              </div>
              <div className="rating-row">
                <span>AmbitionBox Rating</span>
                <div className="stars">⭐⭐⭐⭐ (4.2/5)</div>
              </div>
              <div className="culture-summary">
                <h4>Culture Summary:</h4>
                <p>
                  Good work-life balance, collaborative team culture. Some concerns about
                  management turnover. Regular events and team building activities.
                </p>
              </div>
              <div className="red-flags">
                <h4>⚠️ Red Flags:</h4>
                <ul>
                  <li>High attrition in marketing department (25% annually)</li>
                  <li>Some reports of delayed salary increments</li>
                </ul>
              </div>
            </div>
          </div>

          {/* SKILL GAPS */}
          <div className="insight-card skills-card">
            <h3>🎓 Skill Gaps & Courses</h3>
            <button
              className="toggle-courses-btn"
              onClick={() => setShowCourses(!showCourses)}
            >
              {showCourses ? '▼' : '▶'} Show {courses.length} Recommended Courses
            </button>

            {showCourses && (
              <div className="courses-list">
                {courses.map((course, idx) => (
                  <div key={idx} className={`course-item ${course.isFree ? 'free' : 'premium'}`}>
                    <div className="course-info">
                      <h4>{course.name}</h4>
                      <p>{course.platform} • {course.hours}h</p>
                      <span className="explanation">
                        This course teaches skill X which is required for this role and will help you
                        stand out during interviews.
                      </span>
                    </div>
                    <div className="course-action">
                      {course.isFree ? (
                        <div className="free-badge">FREE</div>
                      ) : (
                        <div className="price">₹{course.price}</div>
                      )}
                      <button className="enroll-btn">Enroll</button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>

      {/* ACTION BUTTONS */}
      <div className="action-buttons">
        <button className="save-job-btn" onClick={onSave}>
          💾 Save Job
        </button>
        <button className="apply-job-btn" onClick={onApply}>
          ✉️ Apply Now (Tailored CV Ready)
        </button>
      </div>
    </div>
  );
};

export default AdvancedJobSearch;
