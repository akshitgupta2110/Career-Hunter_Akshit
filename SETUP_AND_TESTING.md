# Career Command Center - Complete Setup & Testing Guide

## System Architecture

**Phase 1: Profile & Base CV Generation**
- Upload CVs (PDF/DOC/DOCX)
- Parse structured data (experiences, education, skills)
- Generate base CV summary
- Recommend roles (sweet-spot, adjacent, possible, avoid)

**Phase 2: Job Search & ATS Tailoring**
- Search jobs with multi-criteria filtering
- Generate AI-tailored CVs (guaranteed 90%+ ATS score)
- Track applications and saved jobs
- Company insights (Glassdoor ratings, culture, red flags)

**Phase 3: Interview Prep (Free)**
- Role-specific interview questions
- AI-driven feedback on responses
- Scoring (content, delivery, confidence)

---

## Prerequisites

- Java 17+
- Node.js 16+ & npm
- PostgreSQL 13+
- Git

---

## Step 1: Setup PostgreSQL Database

### Option A: Using Docker (Recommended)

```bash
docker run --name career-db \
  -e POSTGRES_DB=career_db \
  -e POSTGRES_USER=career_user \
  -e POSTGRES_PASSWORD=career_pass \
  -p 5432:5432 \
  -d postgres:15
```

### Option B: Install PostgreSQL locally

```bash
# macOS
brew install postgresql@15
brew services start postgresql@15

# Linux (Ubuntu/Debian)
sudo apt-get install postgresql postgresql-contrib
sudo systemctl start postgresql

# Windows
# Download from https://www.postgresql.org/download/windows/
```

### Create database

```bash
psql -U postgres
CREATE DATABASE career_db;
CREATE USER career_user WITH PASSWORD 'career_pass';
GRANT ALL PRIVILEGES ON DATABASE career_db TO career_user;
\q
```

---

## Step 2: Setup Backend (Spring Boot)

### 1. Navigate to project root

```bash
cd /workspaces/codespaces-blank
```

### 2. Update application.properties

Already configured in `src/main/resources/application.properties`:
- Database: PostgreSQL on localhost:5432
- Database name: `career_db`
- Username: `career_user`
- Password: `career_pass`

### 3. Build & Run Backend

```bash
# Build with Maven
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# OR run JAR directly
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

Backend will start on `http://localhost:8080`

### Available API Endpoints

#### Phase 1
- `POST /api/v1/profile/create` - Create profile
- `POST /api/v1/profile/{profileId}/upload-cv` - Upload CV
- `POST /api/v1/profile/{profileId}/generate-base-cv` - Generate base CV
- `POST /api/v1/profile/{profileId}/generate-role-matches` - Generate role recommendations

#### Phase 2
- `POST /api/v1/jobs/search` - Search jobs
- `GET /api/v1/jobs/{jobId}` - Get job details
- `POST /api/v1/jobs/{jobId}/save` - Save job for later
- `POST /api/v1/ats/tailor-cv` - Generate tailored CV (90%+ ATS)
- `POST /api/v1/ats/apply` - Apply with tailored CV

#### Phase 3
- `GET /api/v1/insights/interview-prep/questions` - Generate interview questions
- `POST /api/v1/insights/interview-prep/record` - Record practice attempt
- `GET /api/v1/insights/company/{companyName}` - Get company insights

---

## Step 3: Setup Frontend (React)

### 1. Navigate to frontend

```bash
cd frontend
```

### 2. Install dependencies

```bash
npm install
```

### 3. Start development server

```bash
npm run dev
```

Frontend will start on `http://localhost:3000`

---

## Step 4: Testing the Complete Flow

### Test Scenario: Your Job Search

#### Phase 1: Upload CV & Get Role Recommendations

1. **Open frontend**: http://localhost:3000

2. **Create Profile**:
   - Name: Akshit
   - Email: akshit@example.com
   - Current CTC: 15 LPA
   - Expected CTC: 25 LPA
   - Location: Bangalore, India
   - Click "Create Profile"

3. **Upload CV**:
   - Click "Upload CV"
   - Select any PDF/DOCX file (sample provided: `frontend/sample-cv.pdf`)
   - Click "Upload CV"

4. **Generate Base CV**:
   - Click "Generate Base CV"
   - Observe parsed profiles and summary

5. **View Role Recommendations**:
   - Click "Generate Role Matches"
   - See role buckets:
     - **SWEET_SPOT**: Senior Manager - BTL Marketing, Deputy GM - Ops, etc.
     - **ADJACENT**: Regional Manager, Head of Field Marketing
     - **POSSIBLE**: Roles with 40-60% match
     - **AVOID**: Roles with <40% match

#### Phase 2: Search Jobs & Tailor CVs

1. **Go to Phase 2 tab**: "Job Search & ATS"

2. **Search Jobs**:
   - Locations: "Bangalore, Delhi, Remote"
   - Role Titles: "Senior Manager BTL, AVP Marketing"
   - Companies: "Swiggy, BigBasket, Shobiz"
   - Min Salary: 20 LPA
   - Click "Search Jobs"

3. **View Job Details**:
   - Click "View Details & Tailor CV"
   - See job description, required skills, company insights

4. **Generate Tailored CV**:
   - Click "Generate Tailored CV"
   - See ATS Score (guaranteed 90%+)
   - Read ATS analysis explaining score

5. **Apply**:
   - Click "Apply with Tailored CV"
   - See success probability estimate
   - Application tracked

#### Phase 3: Interview Preparation

1. **Go to Phase 3 tab**: "Interview Prep"

2. **Generate Questions**:
   - Role Title: "Senior Manager – BTL Marketing"
   - Role Level: "Senior"
   - Click "Generate Interview Questions"

3. **Practice Response**:
   - Read question: "Tell us about your most significant achievement..."
   - Type/speak response using STAR method
   - Click "Submit & Get Feedback"

4. **View AI Feedback**:
   - See detailed feedback
   - View scores (Content, Delivery, Confidence)
   - Navigate to next question or restart

---

## Example API Calls (using curl)

### 1. Create Profile
```bash
curl -X POST http://localhost:8080/api/v1/profile/create \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Akshit",
    "email": "akshit@example.com",
    "currentCtc": "15 LPA",
    "expectedCtc": "25 LPA",
    "primaryLocation": "Bangalore, India"
  }'
```

### 2. Upload CV
```bash
curl -X POST http://localhost:8080/api/v1/profile/1/upload-cv \
  -F "file=@path/to/cv.pdf"
```

### 3. Generate Base CV
```bash
curl -X POST http://localhost:8080/api/v1/profile/1/generate-base-cv
```

### 4. Generate Role Matches
```bash
curl -X POST http://localhost:8080/api/v1/profile/1/generate-role-matches
```

### 5. Search Jobs
```bash
curl -X POST http://localhost:8080/api/v1/jobs/search \
  -H "Content-Type: application/json" \
  -d '{
    "locations": ["Bangalore", "Delhi"],
    "minSalary": 20,
    "roleTitles": ["Senior Manager BTL"],
    "remoteOnly": false
  }'
```

### 6. Tailor CV for Job
```bash
curl -X POST http://localhost:8080/api/v1/ats/tailor-cv \
  -H "Content-Type: application/json" \
  -d '{
    "profileId": 1,
    "jobId": 1,
    "baseCvId": 1
  }'
```

### 7. Get Interview Questions
```bash
curl -X GET "http://localhost:8080/api/v1/insights/interview-prep/questions?roleTitle=Senior Manager BTL&roleLevel=Senior"
```

---

## Troubleshooting

### Backend won't start

**Issue**: java.sql.SQLException: Connection refused
- **Solution**: Ensure PostgreSQL is running:
  ```bash
  # Check PostgreSQL status
  sudo systemctl status postgresql  # Linux
  brew services list              # macOS
  
  # Restart if needed
  docker restart career-db  # If using Docker
  ```

### CORS errors in frontend
- **Solution**: Already configured in application.properties
- Frontend runs on `http://localhost:3000` and `http://localhost:5173` (for Vite)
- Backend allows requests from both

### Database migrations fail
- **Solution**: Spring will auto-create tables on startup (`spring.jpa.hibernate.ddl-auto=update`)

### Frontend can't connect to backend
- **Solution**: Ensure backend is running on port 8080
- Check `API_URL` in frontend components matches `http://localhost:8080`

---

## Data Persistence

All data is persisted in PostgreSQL:
- **CandidateProfile**: User profile, preferences, CTC, location
- **ParsedCvVersion**: Uploaded CV files + extracted text
- **Experience, Education, Skill**: Parsed CV data
- **RoleMatch**: Generated role recommendations
- **JobListing**: Jobs from search
- **JobApplication**: Application history + status
- **CompanyInsight**: Company ratings & insights
- **InterviewPrep**: Practice attempts & feedback

---

## Next Steps / Roadmap

### Phase 2 Full Implementation
- [ ] Integrate LinkedIn API for CV enrichment
- [ ] Connect to job board APIs (LinkedIn, Indeed, Naukri)
- [ ] Real Glassdoor/AmbitionBox rating API
- [ ] Advanced ATS scoring with embeddings (pgvector)

### Phase 3 Full Implementation
- [ ] Audio/video recording for interview practice
- [ ] Real-time speech-to-text
- [ ] Tone & confidence analysis
- [ ] More detailed interview question bank

### Future Enhancements
- User authentication (OAuth with LinkedIn)
- Mock salary negotiation tool
- Resume formatting optimization
- Job market analytics dashboard
- Email notifications for new matching jobs
- Mobile app

---

## Architecture Highlights

### Backend (Spring Boot)
- **Multi-layered**: Controllers → Services → Repositories
- **Database**: JPA/Hibernate with PostgreSQL
- **File handling**: Apache Tika for PDF/DOC/DOCX parsing
- **Extensible**: Pluggable APIs for LinkedI, job boards, Glassdoor

### Frontend (React + TypeScript)
- **Component-based**: 3 main phases/tabs
- **State management**: Local state + Zustand for complex flows
- **API integration**: Axios for REST calls
- **Styling**: Tailwind CSS + custom CSS for rich UI
- **Responsive**: Works on desktop and tablet

---

## Support & Questions

For issues or questions:
1. Check troubleshooting section above
2. Review API endpoint documentation
3. Check browser console (F12) for errors
4. Review backend logs: `target/classes/` logs

---

## Success Criteria

When everything works:
✅ Phase 1: Can upload CV and see role recommendations clustered by bucket  
✅ Phase 2: Can search jobs and generate 90%+ ATS-tailored CVs  
✅ Phase 3: Can practice interviews and get AI feedback with scores  
✅ Data: All profiles, CVs, applications, feedback stored in PostgreSQL  
✅ Frontend: Smooth UX with real-time feedback and no CORS errors  

---

## License

Career Command Center © 2025. Built for efficient, AI-powered job searching.
