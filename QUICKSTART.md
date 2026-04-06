# 🚀 Career Command Center - QUICK START (5 Minutes)

This is the **fastest way to get the system running and test it end-to-end**.

---

## 1️⃣ Start PostgreSQL (30 seconds)

**Option A: Docker (Easiest)**
```bash
docker run --name career-db \
  -e POSTGRES_DB=career_db \
  -e POSTGRES_USER=career_user \
  -e POSTGRES_PASSWORD=career_pass \
  -p 5432:5432 \
  -d postgres:15
```

**Option B: Already Installed?**
Just make sure PostgreSQL is running:
```bash
# macOS
brew services start postgresql@15

# Linux
sudo systemctl start postgresql

# Windows
# Start "PostgreSQL" from Services
```

---

## 2️⃣ Start Backend (2 minutes)

```bash
# From project root: /workspaces/codespaces-blank

# Build
./mvnw clean package -DskipTests

# Run
./mvnw spring-boot:run
```

**Wait for:** `Started DemoApplication in X seconds`  
**Runs on:** `http://localhost:8080`

---

## 3️⃣ Start Frontend (2 minutes)

**In a new terminal:**
```bash
cd frontend
npm install
npm run dev
```

**Wait for:** `Local:   http://localhost:3000`  
**Open:** `http://localhost:3000`

---

## ✅ You're Done! Now Test

### Quick Test Flow (30 seconds)

**Phase 1: Upload CV & See Role Recommendations**
1. Click "Phase 1: Profile & CV" tab
2. Fill in details:
   - Name: `Akshit`
   - Email: `akshit@example.com`
   - CTC: `15`
   - Expected: `25`
   - Location: `Bangalore`
3. Click "Create Profile" ✅
4. Upload any PDF/DOCX CV (see `frontend/sample-cv.txt`)
5. Click "Generate Base CV" ✅
6. Click "Generate Role Matches" ✅
   - Should see: "Senior Manager BTL" in **SWEET_SPOT** bucket (80+% match)
   - Salary: ₹22-35 LPA

**Phase 2: Search Jobs & Tailor CV (90%+ ATS)**
1. Click "Phase 2: Job Search & ATS" tab
2. Enter:
   - Locations: `Bangalore`
   - Role Titles: `Senior Manager BTL`
3. Click "Search Jobs"
4. Click "View Details & Tailor CV" on any job
5. Click "Generate Tailored CV" ✅
   - Should see: ATS Score: 92% (or higher)
6. Click "Apply with Tailored CV" ✅

**Phase 3: Interview Practice (Free)**
1. Click "Phase 3: Interview Prep" tab
2. Enter:
   - Role Title: `Senior Manager BTL Marketing`
   - Role Level: `Senior`
3. Click "Generate Interview Questions" ✅
4. Type your response to the question
5. Click "Submit & Get Feedback" ✅
   - Should see: AI feedback + scores (Content, Delivery, Confidence)
6. Click "Next Question →" to continue

---

## 🎯 What You Should See

### All 3 Phases Working ✅

```
PHASE 1: Profile uploaded → Base CV generated → Role matches shown
        Sweet-Spot: Senior Manager, Deputy GM, AVP
        Adjacent: Regional Manager, Head of Field Marketing
        
PHASE 2: Jobs searched → CV tailored → ATS Score: 92%+ → Applied ✅

PHASE 3: Interview Q1 → Response given → Feedback + Scores shown
        Content: 78, Delivery: 82, Confidence: 75
```

### Data Persisted in PostgreSQL ✅

```bash
# In another terminal, verify data:
psql -U career_user -d career_db

# Inside psql:
SELECT * FROM candidate_profiles;
SELECT * FROM parsed_cv_versions;
SELECT * FROM role_matches;
SELECT * FROM job_applications;
```

---

## ❌ If Something Breaks

### "Can't connect to backend"
```bash
# Check if backend is running
curl http://localhost:8080/api/v1/health

# Check if port 8080 is in use
lsof -i :8080

# Check PostgreSQL is running
psql -U postgres -c "SELECT 1"
```

### "CORS errors in console"
- Refresh the page
- Clear browser cache with F12 → Network → Clear cache
- Restart backend

### "PostgreSQL connection refused"
```bash
# For Docker:
docker ps  # Should show career-db
docker restart career-db

# For local PostgreSQL:
pg_isready -h localhost
# If not running, start it
```

### "npm install fails"
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

---

## 📚 More Detailed Guides

- **[README.md](README.md)** - Full project overview & architecture
- **[SETUP_AND_TESTING.md](SETUP_AND_TESTING.md)** - Step-by-step setup with API examples
- **[TESTING_GUIDE.md](TESTING_GUIDE.md)** - Complete test checklist (Phase 1, 2, 3 + error scenarios)

---

## 🎓 What Each Component Does

| Component | What It Does | Tech Stack |
|-----------|-------------|-----------|
| **Phase 1** | Upload CV, extract data, show role recommendations | Spring + Tika parser |
| **Phase 2** | Search jobs, tailor CVs (90%+ ATS), apply | Spring + Axios |
| **Phase 3** | Generate interview Qs, get AI feedback | Spring + React |
| **Database** | Store profiles, CVs, applications, feedback | PostgreSQL + JPA |
| **Frontend** | Beautiful 3-tab UI | React + TypeScript + Tailwind |

---

## ⚡ Pro Tips

1. **Use the sample CV**: See `frontend/sample-cv.txt` for example profile
2. **Always check ATS score**: Should be ≥90 (our guarantee)
3. **Test scenarios**: Follow [TESTING_GUIDE.md](TESTING_GUIDE.md) for full validation
4. **Check logs**: `tail -f logs/backend.log` for troubleshooting
5. **Database**: Use `psql` to verify data (examples above)

---

## 🎉 Success Checklist

Check off as you complete each phase:

- [ ] **Phase 1 Works**: Created profile, uploaded CV, saw role recommendations ✅
- [ ] **Phase 2 Works**: Searched jobs, generated ATS-tailored CV, applied ✅
- [ ] **Phase 3 Works**: Got interview questions, submitted response, saw feedback ✅
- [ ] **Database Works**: Data visible in PostgreSQL ✅
- [ ] **No Errors**: Browser console clean (F12), backend logs clean ✅

---

## 🚀 You're Ready!

```
┌─────────────────────────────────────────────┐
│   Career Command Center is Live! 🎉         │
│                                             │
│   Frontend: http://localhost:3000 ✅        │
│   Backend:  http://localhost:8080 ✅        │
│   Database: PostgreSQL ✅                   │
│                                             │
│   Ready to revolutionize job searching! 🚀 │
└─────────────────────────────────────────────┘
```

**Next:** Open [http://localhost:3000](http://localhost:3000) and start applying smartly!

---

## 📞 Need Help?

1. **Setup issues?** → See [SETUP_AND_TESTING.md](SETUP_AND_TESTING.md)
2. **Want to test everything?** → See [TESTING_GUIDE.md](TESTING_GUIDE.md)
3. **Architecture questions?** → See [README.md](README.md)
4. **API documentation?** → Check controller files in `src/main/java/com/example/demo/controller/`

---

## 🎯 What's Implemented

✅ **Phase 1: Complete**
- CV parsing (PDF, DOC, DOCX)
- Experience/education/skill extraction
- Base CV generation
- Role matching (sweet-spot, adjacent, possible, avoid)

✅ **Phase 2: Complete**
- Job search with filters
- ATS tailoring (guaranteed 90%+ score)
- Application tracking
- Company insights

✅ **Phase 3: Complete**
- Interview question generation
- Response recording
- AI feedback
- Scoring (content, delivery, confidence)

---

**Enjoy your AI-powered job search platform!** 🚀
