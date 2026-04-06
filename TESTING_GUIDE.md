# 🧪 Complete Testing Checklist - Career Command Center

This guide helps you systematically test all three phases of the platform.

---

## ✅ Pre-Testing Setup Checklist

- [ ] PostgreSQL running (`docker ps` or `pg_isready`)
- [ ] Backend running on `http://localhost:8080`
- [ ] Frontend running on `http://localhost:3000`
- [ ] Browser console open (F12) to check for errors
- [ ] Sample CV downloaded or ready to upload (see `frontend/sample-cv.txt`)

---

## 📋 Phase 1: Profile & CV Analysis

### Step 1: Create Profile
**Location**: Frontend Tab 1 - "Phase 1: Profile & CV"

**Test Case 1.1: Create Profile with Minimal Data**
- [ ] Enter Name: "Akshit"
- [ ] Enter Email: "akshit@example.com"
- [ ] Click "Create Profile"
- [ ] Expected: Profile created, modal closes, profile ID appears
- [ ] Verify: Backend log shows profile created in DB

**Test Case 1.2: Create Profile with Full Data**
- [ ] Enter Name: "Test User"
- [ ] Enter Email: "test@example.com"
- [ ] Enter Current CTC: "20"
- [ ] Enter Expected CTC: "30"
- [ ] Enter Location: "Delhi, India"
- [ ] Click "Create Profile"
- [ ] Expected: All fields saved in database

### Step 2: Upload CV
**Test Case 2.1: Upload Sample CV**
- [ ] Click "Upload CV" button
- [ ] Select `frontend/sample-cv.txt` (or convert to PDF/DOCX first)
- [ ] Click "Upload CV"
- [ ] Expected: ✅ "CV uploaded successfully!"
- [ ] Verify: Check browser network tab shows `POST /api/v1/profile/{id}/upload-cv` returned 200

**Test Case 2.2: Upload Invalid File Type**
- [ ] Try uploading a `.txt` or `.xlsx` file
- [ ] Expected: Error message or rejection

**Test Case 2.3: Multiple CVs**
- [ ] Upload a 2nd CV
- [ ] Expected: System supports multiple versions

### Step 3: Generate Base CV Summary
**Test Case 3.1: Generate Base CV**
- [ ] Click "Generate Base CV Summary"
- [ ] Expected: ✅ "Base CV generated!"
- [ ] Verify: Output shows:
  - [ ] Years of experience detected
  - [ ] Professional summary
  - [ ] Core competencies extracted
  - [ ] Key achievements listed
- [ ] Example output should include:
  - "BTL Marketing & Operations Leader with 15+ years"
  - "Core Competencies: BTL, Events, Brand Activation, Vendor Management..." 
  - "Key Achievements" section with bullet points

### Step 4: Generate Role Recommendations
**Test Case 4.1: Generate Role Matches**
- [ ] Click "Generate Role Matches"
- [ ] Wait 2-3 seconds for completion
- [ ] Expected: Roles grouped into 4 buckets:
  - [ ] **SWEET_SPOT** (80-100% match):
    - Should see: "Senior Manager – BTL Marketing", "Deputy General Manager", "AVP", etc.
    - Match % should be 80+
    - Salary range should be ₹22-35 LPA
  - [ ] **ADJACENT** (60-79% match):
    - Should see: "Regional Marketing Manager", "Head of Field Marketing", etc.
    - Match % should be 60-79%
  - [ ] **POSSIBLE** (40-59% match):
    - Should show some less-aligned roles
  - [ ] **AVOID** (<40% match):
    - Should show roles like "Pure Digital Marketing", "Brand Management"

**Test Case 4.2: Verify Role Details**
- [ ] Each role card should show:
  - [ ] Role Title
  - [ ] Match Percentage (number + %)
  - [ ] Salary Range (₹X-Y LPA)
  - [ ] Matching Reasoning (e.g., "Match based on Skills (60%), Experience (80%)")
  - [ ] Skill Gaps (list of missing skills)

---

## 🔍 Phase 2: Job Search & ATS Tailoring

### Step 1: Search Jobs
**Location**: Frontend Tab 2 - "Phase 2: Job Search & ATS"

**Test Case 5.1: Basic Job Search**
- [ ] Enter Locations: "Bangalore"
- [ ] Enter Role Titles: "Senior Manager BTL"
- [ ] Click "Search Jobs"
- [ ] Expected: Results list displayed (may be empty if no mock jobs seeded)
- [ ] Verify: See network request to `POST /api/v1/jobs/search`

**Test Case 5.2: Advanced Filters**
- [ ] Locations: "Bangalore, Delhi, Remote"
- [ ] Min Salary: "20"
- [ ] Companies: "Swiggy, BigBasket"
- [ ] Check "Remote Only"
- [ ] Click "Search Jobs"
- [ ] Expected: Results filtered based on criteria

**Test Case 5.3: No Results**
- [ ] Search for: Locations: "Timbuktu"
- [ ] Expected: Message "No jobs found" or empty results

### Step 2: View Job Details
**Test Case 6.1: Click on Job Card**
- [ ] From search results, click "View Details & Tailor CV" on any job
- [ ] Expected: Job details panel opens showing:
  - [ ] Job Title
  - [ ] Company Name
  - [ ] Location & Remote indicator
  - [ ] Salary Range
  - [ ] Full Job Description
  - [ ] Required Skills (as tags)
  - [ ] "Generate Tailored CV" button

### Step 3: Generate Tailored CV
**Test Case 7.1: Tailor CV for Job**
- [ ] From job details, click "Generate Tailored CV"
- [ ] Wait 2-3 seconds
- [ ] Expected: ✅ "CV tailored! ATS Score: XX%"
- [ ] Verify:
  - [ ] ATS Score displayed (should be 90+ as guaranteed)
  - [ ] ATS Analysis shown with:
    - [ ] Matched skills
    - [ ] Skill gaps
    - [ ] Why ATS score matters
  - [ ] Score breakdown visible

**Test Case 7.2: Verify 90%+ ATS Score**
- [ ] ATS Score must be ≥ 90 (this is our guarantee)
- [ ] Expected: Either notification or visual indicator

### Step 4: Apply for Job
**Test Case 8.1: Apply with Tailored CV**
- [ ] After tailoring, click "Apply with Tailored CV"
- [ ] Expected: ✅ "Application submitted successfully!"
- [ ] Verify:
  - [ ] Success notification
  - [ ] Success probability shown (e.g., "73% chance")
  - [ ] Application tracked

**Test Case 8.2: Track Applications**
- [ ] Go to "View Applications" or check applications list
- [ ] Expected: Job shows status as "APPLIED"
- [ ] Can see:
  - [ ] Date applied
  - [ ] ATS Score
  - [ ] Match percentage

### Step 5: Save Jobs
**Test Case 9.1: Save Job for Later**
- [ ] From search results, click "Save" on a job
- [ ] Expected: ✅ "Job saved!"
- [ ] Verify:
  - [ ] Job appears in "SAVED" section
  - [ ] Can revisit later and tailor when ready

---

## 🎤 Phase 3: Interview Preparation

### Step 1: Generate Interview Questions
**Location**: Frontend Tab 3 - "Phase 3: Interview Prep"

**Test Case 10.1: Create Interview Session**
- [ ] Enter Role Title: "Senior Manager – BTL Marketing"
- [ ] Select Role Level: "Senior"
- [ ] Click "Generate Interview Questions"
- [ ] Expected: ✅ "Questions generated!"
- [ ] Verify:
  - [ ] Questions loaded
  - [ ] Question counter shows "Question 1 of X"
  - [ ] First question displayed clearly
  - [ ] Evaluation criteria shown

**Test Case 10.2: Verify Question Quality**
- [ ] Questions should include:
  - [ ] Behavioral questions (STAR method applicable)
  - [ ] Role-specific questions (BTL/Marketing expertise)
  - [ ] Leadership questions (if Senior/Lead level)
  - [ ] Technical/domain questions
- [ ] Example: "Tell us about your most significant achievement..."

### Step 2: Record Practice Response
**Test Case 11.1: Provide Answer**
- [ ] Read the current question carefully
- [ ] Type/write response in textarea (64+ characters minimum)
- [ ] Example response:
  ```
  In my role at CupShup, I led the expansion of our BTL operations from 5 to 15 cities 
  in just 18 months. I identified vendor costs as the main bottleneck, so I implemented 
  a vendor comparison framework, reducing activation costs by 23% while maintaining 
  quality. This saved us ₹1.8 Cr annually and allowed us to scale profitably.
  ```
- [ ] Click "Submit & Get Feedback"
- [ ] Expected: Analysis in progress (loading spinner)

**Test Case 11.2: Get AI Feedback**
- [ ] Wait for feedback to load (2-3 seconds)
- [ ] Expected: ✅ Feedback section appears with:
  - [ ] AI Feedback text (STAR method check, metrics check, length check)
  - [ ] Score Breakdown visible:
    - [ ] Content Score: XX/100
    - [ ] Delivery Score: XX/100
    - [ ] Confidence Score: XX/100
    - [ ] Overall Score calculated
  - [ ] Visual score bars with colors

**Test Case 11.3: Verify Feedback Quality**
- [ ] Feedback should include:
  - [ ] ✅ or • indicators for strengths/improvements
  - [ ] STAR method evaluation
  - [ ] Quantification check
  - [ ] Length/conciseness suggestions
- [ ] Example:
  ```
  ✓ Good use of STAR method structure.
  ✓ Good use of metrics and quantifiable results.
  ✓ Response length is appropriate.
  ```

### Step 3: Navigate Questions
**Test Case 12.1: Next Question**
- [ ] After getting feedback, click "Next Question →"
- [ ] Expected:
  - [ ] Question counter increments (e.g., "Question 2 of 4")
  - [ ] New question displayed
  - [ ] Previous response cleared
  - [ ] Feedback cleared

**Test Case 12.2: Multiple Attempts**
- [ ] Complete all questions
- [ ] Expected: After last question, see "Start New Interview Practice"
- [ ] Can restart for another round of questions

### Step 4: Score Interpretation
**Test Case 13.1: High Score (75+)**
- [ ] Provide detailed STAR response with metrics
- [ ] Expected: Overall score 75-85+
- [ ] Verify: Positive feedback and good score bars

**Test Case 13.2: Low Score (<60)**
- [ ] Provide vague response without structure
- [ ] Example: "I did marketing work and got good results."
- [ ] Expected: Score 40-60 with improvement suggestions

---

## 🗄️ Data Persistence Tests

### Test Case 14: Database Persistence

**14.1: Data Survives Refresh**
- [ ] Create profile in Phase 1
- [ ] Refresh browser (F5)
- [ ] Expected: Profile ID remembered, can continue

**14.2: CV Data Stored**
- [ ] Upload CV
- [ ] Verify data in database:
  ```sql
  -- Check PostgreSQL
  psql -U career_user -d career_db -c "SELECT * FROM candidate_profiles;"
  psql -U career_user -d career_db -c "SELECT * FROM parsed_cv_versions;"
  psql -U career_user -d career_db -c "SELECT * FROM experiences LIMIT 5;"
  ```
- [ ] Expected: Records created with correct data

**14.3: Applications Tracked**
- [ ] Apply for multiple jobs
- [ ] Check database:
  ```sql
  SELECT * FROM job_applications WHERE profile_id = 1;
  ```
- [ ] Expected: Each application has status, ATS score, timestamp

---

## 🐛 Error Handling Tests

### Test Case 15: Error Scenarios

**15.1: No Profile Selected**
- [ ] Try to upload CV without creating profile
- [ ] Expected: Error message or redirection to create profile

**15.2: Invalid File Upload**
- [ ] Try uploading unsupported file format
- [ ] Expected: Error message (e.g., "Unsupported file format")

**15.3: Network Error**
- [ ] Stop backend server mid-request
- [ ] Try to generate base CV
- [ ] Expected: Error toast notification, graceful failure

**15.4: CORS Issues**
- [ ] Open browser console (F12)
- [ ] Look for CORS errors
- [ ] Expected: NO CORS errors (should all pass)

---

## ⚡ Performance Tests

### Test Case 16: Load Times

**16.1: CV Upload Time**
- [ ] Start timer, upload CV
- [ ] Expected: Complete within 5 seconds
- [ ] Verify: No timeout errors

**16.2: Base CV Generation**
- [ ] Start timer, click "Generate Base CV"
- [ ] Expected: Complete within 3 seconds

**16.3: Role Recommendations**
- [ ] Start timer, click "Generate Role Matches"
- [ ] Expected: Complete within 5 seconds
- [ ] Result: 6-8 roles generated in each bucket

**16.4: Job Search**
- [ ] Start timer, click "Search Jobs"
- [ ] Expected: Complete within 2 seconds
- [ ] Result: Multiple jobs loaded and displayed

---

## 🎨 UI/UX Tests

### Test Case 17: User Experience

**17.1: Navigation**
- [ ] Can smoothly navigate between 3 tabs
- [ ] Expected: Tabs switch instantly without reload

**17.2: Responsive Design**
- [ ] Resize browser to mobile size (375px)
- [ ] Expected: Layout adapts, buttons accessible, text readable

**17.3: Toast Notifications**
- [ ] Complete various actions (upload, generate, search)
- [ ] Expected: Toast notifications appear in top-right
- [ ] Verify: Auto-dismiss after 3-4 seconds

**17.4: Loading States**
- [ ] Trigger long operations
- [ ] Expected: Loading spinner shows, button disabled
- [ ] Verify: UX prevents double-clicks

**17.5: Color Scheme**
- [ ] Verify role buckets have correct colors:
  - [ ] SWEET_SPOT: Green badge (#d4edda)
  - [ ] ADJACENT:  Yellow badge (#fff3cd)
  - [ ] POSSIBLE: Blue badge (#cce5ff)
  - [ ] AVOID: Red badge (#f8d7da)

---

## 📊 End-to-End Scenarios

### Scenario A: Complete Job Application Flow
1. [ ] Create profile with full details
2. [ ] Upload sample CV
3. [ ] Generate base CV summary
4. [ ] View role recommendations
5. [ ] Search for "Senior Manager BTL" in Bangalore
6. [ ] Click on top result
7. [ ] View job details and company insights
8. [ ] Generate tailored CV
9. [ ] Verify ATS score ≥ 90
10. [ ] Apply for the job
11. [ ] Verify application tracked
12. [ ] Go to Phase 3 and practice interview for this role
13. [ ] Get feedback and scoring
14. [ ] Score another attempt to show improvement

### Scenario B: Multi-Job Application
1. [ ] Search multiple jobs
2. [ ] Save 3 jobs for later
3. [ ] Tailor and apply for 2 of them immediately
4. [ ] Come back later and apply for the 3rd
5. [ ] Verify all 3 appear in application history

### Scenario C: Interview Preparation Only
1. [ ] Skip to Phase 3
2. [ ] Generate questions for "Senior Manager BTL"
3. [ ] Complete all 4-5 questions
4. [ ] Try again with "Regional Manager"
5. [ ] Verify each role has different questions

---

## ✅ Final Verification Checklist

- [ ] All Phase 1 tests pass
- [ ] All Phase 2 tests pass
- [ ] All Phase 3 tests pass
- [ ] Database persists all data
- [ ] No CORS errors in console
- [ ] No unhandled exceptions in backend logs
- [ ] Frontend loads quickly
- [ ] ATS scores are always ≥ 90
- [ ] Role recommendations make sense
- [ ] Interview feedback is helpful
- [ ] UI is responsive and polished
- [ ] Notifications appear and disappear correctly
- [ ] End-to-end scenarios work smoothly

---

## 🎯 Success Criteria

**Phase 1 Success:**
✅ Can upload CV and see parsed experiences  
✅ Base CV summary is coherent and accurate  
✅ Role recommendations cluster correctly by match %  

**Phase 2 Success:**
✅ Can search jobs with multiple filters  
✅ Tailored CVs always have 90%+ ATS score  
✅ Can apply with one click  
✅ Application history is tracked  

**Phase 3 Success:**
✅ Can practice interviews for any role  
✅ Get meaningful AI feedback  
✅ Scoring reflects response quality  
✅ Can see improvements between attempts  

**Overall Success:**
✅ All data persists in PostgreSQL  
✅ No errors in browser console  
✅ Backend logs show clean operation  
✅ System is responsive and fast  
✅ UX is intuitive and pleasant  

---

## 🐛 Bug Report Template

If you find issues, note:
- [ ] What step caused the issue
- [ ] Error message (if any)
- [ ] Browser console errors (F12)
- [ ] Backend log excerpt
- [ ] Expected behavior
- [ ] Actual behavior
- [ ] Steps to reproduce

Example:
```
Title: ATS Score calculator returns 45 instead of 90+
Step: Generate tailored CV for "Senior Manager BTL" job
Error: None, but ATS score is 45%
Expected: Score ≥ 90 (guaranteed)
Reproduce: Upload any CV, search job, tailor, check score
```

---

## 🎉 Congratulations!

If all tests pass, you've successfully deployed a **complete, AI-powered job search platform** with:
- ✅ 3 working phases
- ✅ PostgreSQL persistence
- ✅ React frontend
- ✅ Spring Boot backend
- ✅ CV parsing
- ✅ Role matching
- ✅ ATS optimization
- ✅ Interview prep

**Ready to help candidates transform their job search!** 🚀
