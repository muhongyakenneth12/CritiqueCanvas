/*
  # Critique Canvas Database Schema
  
  ## Overview
  Creates the complete database schema for the Critique Canvas application - an IB Visual Arts 
  reflection management system for students and teachers.
  
  ## New Tables
  
  1. **teachers**
     - teacherID (uuid, primary key)
     - username (text, unique)
     - email (text, unique)
     - password (text, hashed)
     - firstName (text)
     - lastName (text)
     - createdAt (timestamp)
  
  2. **students**
     - studentID (uuid, primary key)
     - profileAddress (text, unique identifier)
     - emailAddress (text, unique)
     - password (text, hashed)
     - firstName (text)
     - lastName (text)
     - teacherID (uuid, foreign key to teachers)
     - createdAt (timestamp)
  
  3. **portfolios**
     - portfolioID (uuid, primary key)
     - studentID (uuid, foreign key to students)
     - createdAt (timestamp)
  
  4. **reflections**
     - reflectionID (uuid, primary key)
     - studentID (uuid, foreign key to students)
     - portfolioID (uuid, foreign key to portfolios)
     - title (text)
     - reflectionType (text)
     - content (text)
     - tags (text)
     - attachmentUrl (text, optional)
     - submissionDate (timestamp)
     - lastUpdated (timestamp)
     - status (text: draft, submitted, reviewed)
  
  5. **feedback**
     - feedbackID (uuid, primary key)
     - reflectionID (uuid, foreign key to reflections)
     - teacherID (uuid, foreign key to teachers)
     - feedbackText (text)
     - strengths (text)
     - improvements (text)
     - grade (integer, 1-5)
     - feedbackDate (timestamp)
  
  6. **student_notifications**
     - notificationID (uuid, primary key)
     - studentID (uuid, foreign key to students)
     - message (text)
     - isRead (boolean, default false)
     - dateSent (timestamp)
  
  7. **teacher_notifications**
     - notificationID (uuid, primary key)
     - teacherID (uuid, foreign key to teachers)
     - message (text)
     - isRead (boolean, default false)
     - dateSent (timestamp)
  
  ## Security
  - Row Level Security (RLS) enabled on all tables
  - Teachers can only access their own data and their students' data
  - Students can only access their own data
  - Authentication required for all operations
*/

-- Create teachers table
CREATE TABLE IF NOT EXISTS teachers (
  teacherID uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  username text UNIQUE NOT NULL,
  email text UNIQUE NOT NULL,
  password text NOT NULL,
  firstName text NOT NULL,
  lastName text NOT NULL,
  createdAt timestamptz DEFAULT now()
);

-- Create students table
CREATE TABLE IF NOT EXISTS students (
  studentID uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  profileAddress text UNIQUE NOT NULL,
  emailAddress text UNIQUE NOT NULL,
  password text NOT NULL,
  firstName text NOT NULL,
  lastName text NOT NULL,
  teacherID uuid REFERENCES teachers(teacherID) ON DELETE SET NULL,
  createdAt timestamptz DEFAULT now()
);

-- Create portfolios table
CREATE TABLE IF NOT EXISTS portfolios (
  portfolioID uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  studentID uuid UNIQUE NOT NULL REFERENCES students(studentID) ON DELETE CASCADE,
  createdAt timestamptz DEFAULT now()
);

-- Create reflections table
CREATE TABLE IF NOT EXISTS reflections (
  reflectionID uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  studentID uuid NOT NULL REFERENCES students(studentID) ON DELETE CASCADE,
  portfolioID uuid NOT NULL REFERENCES portfolios(portfolioID) ON DELETE CASCADE,
  title text NOT NULL,
  reflectionType text DEFAULT '',
  content text NOT NULL,
  tags text DEFAULT '',
  attachmentUrl text DEFAULT '',
  submissionDate timestamptz DEFAULT now(),
  lastUpdated timestamptz DEFAULT now(),
  status text DEFAULT 'draft' CHECK (status IN ('draft', 'submitted', 'reviewed'))
);

-- Create feedback table
CREATE TABLE IF NOT EXISTS feedback (
  feedbackID uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  reflectionID uuid NOT NULL REFERENCES reflections(reflectionID) ON DELETE CASCADE,
  teacherID uuid NOT NULL REFERENCES teachers(teacherID) ON DELETE CASCADE,
  feedbackText text DEFAULT '',
  strengths text DEFAULT '',
  improvements text DEFAULT '',
  grade integer CHECK (grade >= 1 AND grade <= 5),
  feedbackDate timestamptz DEFAULT now()
);

-- Create student_notifications table
CREATE TABLE IF NOT EXISTS student_notifications (
  notificationID uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  studentID uuid NOT NULL REFERENCES students(studentID) ON DELETE CASCADE,
  message text NOT NULL,
  isRead boolean DEFAULT false,
  dateSent timestamptz DEFAULT now()
);

-- Create teacher_notifications table
CREATE TABLE IF NOT EXISTS teacher_notifications (
  notificationID uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  teacherID uuid NOT NULL REFERENCES teachers(teacherID) ON DELETE CASCADE,
  message text NOT NULL,
  isRead boolean DEFAULT false,
  dateSent timestamptz DEFAULT now()
);

-- Enable Row Level Security
ALTER TABLE teachers ENABLE ROW LEVEL SECURITY;
ALTER TABLE students ENABLE ROW LEVEL SECURITY;
ALTER TABLE portfolios ENABLE ROW LEVEL SECURITY;
ALTER TABLE reflections ENABLE ROW LEVEL SECURITY;
ALTER TABLE feedback ENABLE ROW LEVEL SECURITY;
ALTER TABLE student_notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE teacher_notifications ENABLE ROW LEVEL SECURITY;

-- RLS Policies for teachers table
CREATE POLICY "Teachers can view own profile"
  ON teachers FOR SELECT
  TO authenticated
  USING (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

CREATE POLICY "Teachers can update own profile"
  ON teachers FOR UPDATE
  TO authenticated
  USING (teacherID = (current_setting('app.current_teacher_id', true))::uuid)
  WITH CHECK (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

-- RLS Policies for students table
CREATE POLICY "Students can view own profile"
  ON students FOR SELECT
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Students can update own profile"
  ON students FOR UPDATE
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid)
  WITH CHECK (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Teachers can view their students"
  ON students FOR SELECT
  TO authenticated
  USING (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

CREATE POLICY "Teachers can create students"
  ON students FOR INSERT
  TO authenticated
  WITH CHECK (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

-- RLS Policies for portfolios table
CREATE POLICY "Students can view own portfolio"
  ON portfolios FOR SELECT
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Teachers can view student portfolios"
  ON portfolios FOR SELECT
  TO authenticated
  USING (studentID IN (
    SELECT studentID FROM students 
    WHERE teacherID = (current_setting('app.current_teacher_id', true))::uuid
  ));

-- RLS Policies for reflections table
CREATE POLICY "Students can view own reflections"
  ON reflections FOR SELECT
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Students can create own reflections"
  ON reflections FOR INSERT
  TO authenticated
  WITH CHECK (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Students can update own reflections"
  ON reflections FOR UPDATE
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid)
  WITH CHECK (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Students can delete own reflections"
  ON reflections FOR DELETE
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Teachers can view student reflections"
  ON reflections FOR SELECT
  TO authenticated
  USING (studentID IN (
    SELECT studentID FROM students 
    WHERE teacherID = (current_setting('app.current_teacher_id', true))::uuid
  ));

-- RLS Policies for feedback table
CREATE POLICY "Students can view feedback on their reflections"
  ON feedback FOR SELECT
  TO authenticated
  USING (reflectionID IN (
    SELECT reflectionID FROM reflections 
    WHERE studentID = (current_setting('app.current_student_id', true))::uuid
  ));

CREATE POLICY "Teachers can create feedback"
  ON feedback FOR INSERT
  TO authenticated
  WITH CHECK (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

CREATE POLICY "Teachers can view own feedback"
  ON feedback FOR SELECT
  TO authenticated
  USING (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

CREATE POLICY "Teachers can update own feedback"
  ON feedback FOR UPDATE
  TO authenticated
  USING (teacherID = (current_setting('app.current_teacher_id', true))::uuid)
  WITH CHECK (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

-- RLS Policies for student_notifications table
CREATE POLICY "Students can view own notifications"
  ON student_notifications FOR SELECT
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid);

CREATE POLICY "Students can update own notifications"
  ON student_notifications FOR UPDATE
  TO authenticated
  USING (studentID = (current_setting('app.current_student_id', true))::uuid)
  WITH CHECK (studentID = (current_setting('app.current_student_id', true))::uuid);

-- RLS Policies for teacher_notifications table
CREATE POLICY "Teachers can view own notifications"
  ON teacher_notifications FOR SELECT
  TO authenticated
  USING (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

CREATE POLICY "Teachers can update own notifications"
  ON teacher_notifications FOR UPDATE
  TO authenticated
  USING (teacherID = (current_setting('app.current_teacher_id', true))::uuid)
  WITH CHECK (teacherID = (current_setting('app.current_teacher_id', true))::uuid);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_students_teacher ON students(teacherID);
CREATE INDEX IF NOT EXISTS idx_portfolios_student ON portfolios(studentID);
CREATE INDEX IF NOT EXISTS idx_reflections_student ON reflections(studentID);
CREATE INDEX IF NOT EXISTS idx_reflections_portfolio ON reflections(portfolioID);
CREATE INDEX IF NOT EXISTS idx_reflections_status ON reflections(status);
CREATE INDEX IF NOT EXISTS idx_feedback_reflection ON feedback(reflectionID);
CREATE INDEX IF NOT EXISTS idx_feedback_teacher ON feedback(teacherID);
CREATE INDEX IF NOT EXISTS idx_student_notifications_student ON student_notifications(studentID);
CREATE INDEX IF NOT EXISTS idx_teacher_notifications_teacher ON teacher_notifications(teacherID);
