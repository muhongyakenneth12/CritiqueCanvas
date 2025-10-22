# Quick Start Guide - Critique Canvas

## Quick Import to Eclipse (5 Steps)

### Step 1: Prerequisites Check
- [ ] Java 11 or higher installed
- [ ] Eclipse IDE installed
- [ ] Internet connection (for Maven dependencies)

### Step 2: Import Project
1. Open Eclipse
2. Go to: `File` → `Import...`
3. Choose: `Maven` → `Existing Maven Projects`
4. Click `Next`
5. Browse to project folder and select it
6. Click `Finish`

### Step 3: Wait for Dependencies
- Eclipse will automatically download dependencies
- Wait for progress bar to complete (2-5 minutes)
- Look for "Build Success" in console

### Step 4: Run the Application
1. Open: `src/main/java/com/critiquecanvas/CritiqueCanvasApp.java`
2. Right-click the file
3. Select: `Run As` → `Java Application`
4. Application window should open

### Step 5: Test the Application

**Create Teacher Account:**
1. Click "Create one here" link
2. Fill in registration form
3. Click "Create Account"

**Login as Teacher:**
1. Enter username/email and password
2. Click "Sign In"

**Create Student:**
1. Click "+Create Students" in sidebar
2. Fill in student details
3. Click "Create New Student"

**Test Student Login:**
1. Logout from teacher account
2. Switch to "Student" toggle
3. Enter student profile address and email
4. Click "Login"

## Common Issues & Solutions

### Issue: "JavaFX runtime components are missing"
**Solution:**
```bash
# Run with Maven instead
mvn clean javafx:run
```

### Issue: Database connection error
**Solution:**
- Check that `.env` file has Supabase credentials
- Verify internet connection

### Issue: Maven dependencies not downloading
**Solution:**
1. Right-click project
2. `Maven` → `Update Project`
3. Check "Force Update"
4. Click `OK`

### Issue: Application won't run
**Solution:**
```bash
# Clean and rebuild
mvn clean install
```

## Application Overview

### Teacher Features
- Dashboard with pending reviews
- Create student accounts
- Review and grade reflections (1-5 scale)
- Provide detailed feedback
- View all students

### Student Features
- Create reflections (drafts or submit)
- Edit reflections before review
- View teacher feedback and grades
- Manage portfolio
- Track reflection status

## Test Data Suggestions

### Test Teacher
- First Name: Gloria
- Last Name: Achola
- Username: gachola
- Email: gloria.achola@school.edu
- Password: teacher123

### Test Student (created by teacher)
- First Name: Tasha
- Last Name: Smith
- Profile Address: Tath@RT
- Email: tasha.smith@gmail.com

### Sample Reflection
- Title: "Concept Development"
- Type: "Exploration"
- Content: "Today I began exploring different approaches to my final artwork. I started with quick gesture drawings to capture the essence of movement in nature..."
- Tags: "sketching, inspiration, movement"

## File Structure Quick Reference

```
critique-canvas/
├── src/main/java/com/critiquecanvas/
│   ├── CritiqueCanvasApp.java       ← Main application
│   ├── model/                        ← Data models
│   ├── database/                     ← Database services
│   ├── view/                         ← UI screens
│   └── util/                         ← Helper classes
├── src/main/resources/
│   ├── css/styles.css               ← Styling
│   └── config.properties            ← Configuration
└── pom.xml                          ← Maven config
```

## Keyboard Shortcuts (Eclipse)

- `Ctrl + Shift + O` - Organize imports
- `Ctrl + Shift + F` - Format code
- `Ctrl + F11` - Run last application
- `Alt + Shift + X, J` - Run as Java Application

## Next Steps

1. ✅ Import and run the application
2. ✅ Create a teacher account
3. ✅ Create a student account
4. ✅ Login as student and create reflection
5. ✅ Login as teacher and provide feedback
6. ✅ Review the code structure
7. ✅ Customize and extend features

## Need Help?

- Check README.md for detailed documentation
- Review Eclipse Error Log: `Window` → `Show View` → `Error Log`
- Check Maven console output for build errors

## Success Checklist

- [ ] Project imported successfully
- [ ] Dependencies downloaded
- [ ] Application runs without errors
- [ ] Teacher registration works
- [ ] Teacher login works
- [ ] Student creation works
- [ ] Student login works
- [ ] Reflection creation works
- [ ] Feedback system works

---

**Ready to start!** Open Eclipse and follow Step 1. 🚀
