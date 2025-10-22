# Critique Canvas - IB Visual Arts Reflection Management System

A JavaFX desktop application designed for IB Visual Arts teachers and students to manage, submit, review, and grade artistic reflections in the Process Portfolio.

## Project Overview

**Client:** Ms. Gloria Achola, IB Visual Arts Teacher

**Purpose:** Help Visual Arts students assess the quality of their reflections in the Process Portfolio, enabling teachers to provide structured feedback and grades.

## Features

### For Students
- Create, edit, and delete reflections
- Submit reflections for teacher review
- View teacher feedback and grades (1-5 scale)
- Manage personal portfolio
- Track reflection status (draft, submitted, reviewed)
- Upload attachments to reflections

### For Teachers
- Review student reflections
- Provide qualitative feedback with strengths and improvements
- Grade reflections on a 1-5 scale
- Create student accounts
- View all students and their portfolios
- Track pending reviews

## Technology Stack

- **Language:** Java 11
- **UI Framework:** JavaFX 17
- **Database:** Supabase (PostgreSQL)
- **Build Tool:** Maven
- **Password Hashing:** BCrypt
- **HTTP Client:** OkHttp
- **JSON Processing:** Gson

## Database Schema

The application uses the following tables:
- `teachers` - Teacher account information
- `students` - Student account information
- `portfolios` - Student portfolios
- `reflections` - Student reflection entries
- `feedback` - Teacher feedback and grades
- `student_notifications` - Student notifications
- `teacher_notifications` - Teacher notifications

## Prerequisites

1. **Java Development Kit (JDK) 11 or higher**
   - Download from: https://adoptium.net/

2. **Apache Maven 3.6+**
   - Download from: https://maven.apache.org/download.cgi

3. **Eclipse IDE**
   - Download from: https://www.eclipse.org/downloads/

4. **Supabase Account**
   - The database is already configured and available
   - Environment variables are pre-configured

## Importing into Eclipse

### Method 1: Import as Maven Project

1. **Open Eclipse**

2. **Import the Project**
   - Go to `File` → `Import...`
   - Select `Maven` → `Existing Maven Projects`
   - Click `Next`

3. **Select the Project Directory**
   - Browse to the project root directory (where `pom.xml` is located)
   - Eclipse will automatically detect the Maven project
   - Click `Finish`

4. **Wait for Maven to Download Dependencies**
   - Eclipse will automatically download all required dependencies
   - This may take a few minutes on first import

### Method 2: Import as General Project (Alternative)

1. **Open Eclipse**

2. **Import the Project**
   - Go to `File` → `Import...`
   - Select `General` → `Existing Projects into Workspace`
   - Click `Next`

3. **Select the Project Directory**
   - Browse to the project root directory
   - Click `Finish`

4. **Configure as Maven Project**
   - Right-click on the project in Project Explorer
   - Select `Configure` → `Convert to Maven Project`

## Building the Project

### Using Maven Command Line

```bash
cd /path/to/critique-canvas
mvn clean install
```

### Using Eclipse

1. Right-click on the project in Project Explorer
2. Select `Run As` → `Maven build...`
3. In Goals, enter: `clean install`
4. Click `Run`

## Running the Application

### Method 1: Run from Eclipse

1. **Navigate to Main Class**
   - Open `src/main/java/com/critiquecanvas/CritiqueCanvasApp.java`

2. **Run the Application**
   - Right-click on the file
   - Select `Run As` → `Java Application`

### Method 2: Run with Maven

```bash
mvn javafx:run
```

### Method 3: Run JAR File

After building:

```bash
java -jar target/critique-canvas-1.0.0.jar
```

## Default Login Credentials

The application requires database access. You can:

### For Teachers:
1. Register a new teacher account through the registration page
2. Use the account to log in

### For Students:
1. Teacher must create a student account first
2. Students log in using:
   - Profile Address (assigned by teacher)
   - Email Address (assigned by teacher)

## Project Structure

```
critique-canvas/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── critiquecanvas/
│   │   │           ├── model/           # Data models
│   │   │           ├── database/        # Database services
│   │   │           ├── view/            # JavaFX views
│   │   │           ├── controller/      # Controllers
│   │   │           ├── util/            # Utility classes
│   │   │           └── CritiqueCanvasApp.java
│   │   └── resources/
│   │       ├── css/
│   │       │   └── styles.css          # Application styling
│   │       └── config.properties       # Configuration
├── pom.xml                             # Maven configuration
└── README.md                           # This file
```

## Key Classes

### Model Classes
- `Teacher.java` - Teacher data model
- `Student.java` - Student data model
- `Reflection.java` - Reflection data model
- `Feedback.java` - Feedback data model
- `Portfolio.java` - Portfolio data model

### Service Classes
- `AuthService.java` - Authentication and registration
- `ReflectionService.java` - Reflection CRUD operations
- `FeedbackService.java` - Feedback management
- `StudentService.java` - Student management

### View Classes
- `LoginView.java` - Login screen
- `TeacherRegistrationView.java` - Teacher registration
- `TeacherDashboardView.java` - Teacher dashboard
- `StudentDashboardView.java` - Student dashboard

## Success Criteria

✅ Teacher and student registration and login
✅ Clean, intuitive user interface
✅ Navigation menu (Home, Profile, Portfolio, Settings)
✅ Students can submit, edit, and delete reflections
✅ Teachers can view, provide feedback, and grade reflections (1-5)
✅ Data integrity and error handling
✅ Secure password validation

## Troubleshooting

### JavaFX Not Found

If you get JavaFX errors:

1. **Verify JDK Installation**
   - Ensure Java 11+ is installed
   - Check with: `java -version`

2. **Maven Clean**
   ```bash
   mvn clean install -U
   ```

3. **Eclipse Maven Update**
   - Right-click project → `Maven` → `Update Project`
   - Check "Force Update of Snapshots/Releases"

### Database Connection Issues

If database connection fails:

1. Check environment variables are set:
   - `VITE_SUPABASE_URL`
   - `VITE_SUPABASE_ANON_KEY`
   - `SUPABASE_DB_URL`

2. Verify database is accessible

### Build Errors

1. **Clean and Rebuild**
   ```bash
   mvn clean compile
   ```

2. **Update Maven Dependencies**
   - In Eclipse: Right-click project → `Maven` → `Update Project`

## Future Enhancements

- Email notifications for feedback
- File upload functionality for attachments
- Advanced search and filtering
- Export reflections to PDF
- Analytics dashboard for teachers
- Mobile application version

## Support

For issues or questions:
- Check the Eclipse Error Log: `Window` → `Show View` → `Error Log`
- Review Maven Console output
- Verify all dependencies are downloaded

## License

Educational use only - IB Computer Science Internal Assessment

## Acknowledgments

- Ms. Gloria Achola - Client and IB Visual Arts Teacher
- IB Diploma Programme Visual Arts Curriculum
- Supabase for database services
