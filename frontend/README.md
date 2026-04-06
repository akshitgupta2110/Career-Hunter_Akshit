# Career Command Center Frontend

This is the React TypeScript frontend for the Career Command Center job search platform.

## Setup

```bash
cd frontend
npm install
npm run dev
```

The frontend will start on `http://localhost:3000`

## Architecture

###Phase 1: Profile & CV
- Upload and parse CVs (PDF, DOC, DOCX)
- Generate base CV summary
- View role recommendations (sweet-spot, adjacent, possible, avoid)

### Phase 2: Job Search & ATS
- Search jobs with filters (location, salary, role, company, remote)
- View job details and company insights
- Generate ATS-tailored CVs (90%+ guarantee)
- Track applications and saved jobs

### Phase 3: Interview Prep
- Generate role-specific interview questions
- Record practice responses
- Get AI-driven feedback
- Score responses (content, delivery, confidence)

## API Integration

Backend API runs on `http://localhost:8080/api/v1`

### Endpoints Used:

**Phase 1:**
- `POST /profile/create` - Create candidate profile
- `POST /profile/{profileId}/upload-cv` - Upload CV
- `POST /profile/{profileId}/generate-base-cv` - Generate base CV summary
- `POST /profile/{profileId}/generate-role-matches` - Generate role recommendations

**Phase 2:**
- `POST /jobs/search` - Search jobs
- `GET /jobs/{jobId}` - Get job details
- `POST /jobs/{jobId}/save` - Save job
- `POST /ats/tailor-cv` - Generate tailored CV
- `POST /ats/apply` - Apply with tailored CV

**Phase 3:**
- `GET /insights/interview-prep/questions` - Generate interview questions
- `POST /insights/interview-prep/record` - Record practice attempt
- `GET /insights/company/{companyName}` - Get company insights
