package com.critiquecanvas.view;

import com.critiquecanvas.database.*;
import com.critiquecanvas.model.*;
import com.critiquecanvas.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.List;

public class TeacherDashboardView {
    private final Stage stage;
    private final BorderPane root;
    private final Teacher currentTeacher;
    private VBox contentArea;

    public TeacherDashboardView(Stage stage) {
        this.stage = stage;
        this.root = new BorderPane();
        this.currentTeacher = SessionManager.getInstance().getCurrentTeacher();
        setupView();
    }

    private void setupView() {
        root.getStyleClass().add("dashboard-container");

        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        contentArea = new VBox(20);
        contentArea.setPadding(new Insets(30));
        contentArea.getStyleClass().add("content-area");

        showDashboard();

        root.setCenter(contentArea);
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(250);
        sidebar.getStyleClass().add("sidebar");

        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("sidebar-header");

        Text logo = new Text("Critique Canvas");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        logo.getStyleClass().add("sidebar-logo");

        header.getChildren().add(logo);

        VBox navButtons = new VBox(0);

        Button dashboardBtn = createNavButton("Dashboard");
        Button createStudentsBtn = createNavButton("+Create Students");
        Button reviewBtn = createNavButton("Review Reflections");
        Button studentsBtn = createNavButton("Students");
        Button profileBtn = createNavButton("Profile");
        Button settingsBtn = createNavButton("Settings");

        dashboardBtn.setOnAction(e -> showDashboard());
        createStudentsBtn.setOnAction(e -> showCreateStudent());
        reviewBtn.setOnAction(e -> showReviewReflections());
        studentsBtn.setOnAction(e -> showStudents());
        profileBtn.setOnAction(e -> showProfile());
        settingsBtn.setOnAction(e -> showSettings());

        Button logoutBtn = createNavButton("Logout");
        logoutBtn.getStyleClass().add("logout-button");
        logoutBtn.setOnAction(e -> handleLogout());

        navButtons.getChildren().addAll(
            dashboardBtn,
            createStudentsBtn,
            reviewBtn,
            studentsBtn,
            profileBtn,
            settingsBtn
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(header, navButtons, spacer, logoutBtn);
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-button");
        return btn;
    }

    private void showDashboard() {
        contentArea.getChildren().clear();

        Text welcomeText = new Text("Welcome back, " + currentTeacher.getFullName() + "!");
        welcomeText.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        List<Reflection> pendingReflections = ReflectionService.getInstance()
            .getSubmittedReflectionsByTeacher(currentTeacher.getTeacherID());
        List<Student> students = StudentService.getInstance()
            .getStudentsByTeacher(currentTeacher.getTeacherID());

        HBox statsBox = new HBox(20);
        statsBox.getChildren().addAll(
            createStatCard("Pending Reviews", String.valueOf(pendingReflections.size()), "#ff9999"),
            createStatCard("Total Critiques", "0", "#99ccff"),
            createStatCard("Active Students", String.valueOf(students.size()), "#99ff99")
        );

        Text pendingTitle = new Text("Pending Reflections for Review");
        pendingTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        if (pendingReflections.isEmpty()) {
            Label noReflections = new Label("No reflections pending review.");
            noReflections.getStyleClass().add("empty-message");
            contentArea.getChildren().addAll(welcomeText, statsBox, pendingTitle, noReflections);
        } else {
            VBox reflectionsList = new VBox(10);
            for (Reflection reflection : pendingReflections) {
                reflectionsList.getChildren().add(createReflectionCard(reflection));
            }
            ScrollPane scrollPane = new ScrollPane(reflectionsList);
            scrollPane.setFitToWidth(true);
            contentArea.getChildren().addAll(welcomeText, statsBox, pendingTitle, scrollPane);
        }
    }

    private VBox createStatCard(String label, String value, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("stat-card");
        card.setStyle("-fx-background-color: " + color + ";");

        Text valueText = new Text(value);
        valueText.setFont(Font.font("Arial", FontWeight.BOLD, 32));

        Text labelText = new Text(label);
        labelText.setFont(Font.font("Arial", 14));

        card.getChildren().addAll(valueText, labelText);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private HBox createReflectionCard(Reflection reflection) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("reflection-card");
        card.setAlignment(Pos.CENTER_LEFT);

        Student student = StudentService.getInstance().getStudentById(reflection.getStudentID());

        VBox info = new VBox(5);
        Text title = new Text(reflection.getTitle());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Text studentName = new Text("By: " + (student != null ? student.getFullName() : "Unknown"));
        Text date = new Text("Submitted: " + reflection.getSubmissionDate().toLocalDate());

        info.getChildren().addAll(title, studentName, date);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewBtn = new Button("View/Edit Review");
        viewBtn.getStyleClass().add("secondary-button");
        viewBtn.setOnAction(e -> showReviewDialog(reflection));

        card.getChildren().addAll(info, spacer, viewBtn);
        return card;
    }

    private void showCreateStudent() {
        contentArea.getChildren().clear();

        Text title = new Text("+ Create Students");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Text subtitle = new Text("Add Students to Critique Canvas");
        subtitle.getStyleClass().add("subtitle");

        VBox form = new VBox(15);
        form.setMaxWidth(600);

        Label firstNameLabel = new Label("First Name:");
        TextField firstNameField = new TextField();

        Label lastNameLabel = new Label("Last Name:");
        TextField lastNameField = new TextField();

        Label emailLabel = new Label("Email Address:");
        TextField emailField = new TextField();

        Label profileLabel = new Label("Profile Address:");
        TextField profileField = new TextField();

        Button createBtn = new Button("Create New Student");
        createBtn.getStyleClass().add("primary-button");
        createBtn.setOnAction(e -> {
            String firstName = firstNameField.getText();
            String lastName = lastNameField.getText();
            String email = emailField.getText();
            String profile = profileField.getText();

            if (!firstName.isEmpty() && !lastName.isEmpty() && !email.isEmpty() && !profile.isEmpty()) {
                Student student = AuthService.getInstance().registerStudent(
                    profile, email, firstName, lastName, currentTeacher.getTeacherID()
                );
                if (student != null) {
                    showAlert("Success", "Student account created successfully!");
                    firstNameField.clear();
                    lastNameField.clear();
                    emailField.clear();
                    profileField.clear();
                } else {
                    showAlert("Error", "Failed to create student account. Profile or email may already exist.");
                }
            } else {
                showAlert("Error", "Please fill in all fields.");
            }
        });

        form.getChildren().addAll(
            firstNameLabel, firstNameField,
            lastNameLabel, lastNameField,
            emailLabel, emailField,
            profileLabel, profileField,
            createBtn
        );

        contentArea.getChildren().addAll(title, subtitle, form);
    }

    private void showReviewReflections() {
        contentArea.getChildren().clear();

        Text title = new Text("Review Reflections");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        List<Reflection> reflections = ReflectionService.getInstance()
            .getSubmittedReflectionsByTeacher(currentTeacher.getTeacherID());

        if (reflections.isEmpty()) {
            Label noReflections = new Label("No reflections pending review.");
            contentArea.getChildren().addAll(title, noReflections);
        } else {
            VBox reflectionsList = new VBox(10);
            for (Reflection reflection : reflections) {
                reflectionsList.getChildren().add(createReflectionCard(reflection));
            }
            ScrollPane scrollPane = new ScrollPane(reflectionsList);
            scrollPane.setFitToWidth(true);
            contentArea.getChildren().addAll(title, scrollPane);
        }
    }

    private void showReviewDialog(Reflection reflection) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Review Reflection");
        dialog.setHeaderText(reflection.getTitle());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextArea contentArea = new TextArea(reflection.getContent());
        contentArea.setEditable(false);
        contentArea.setPrefRowCount(5);

        TextArea strengthsArea = new TextArea();
        strengthsArea.setPromptText("Enter strengths...");
        strengthsArea.setPrefRowCount(3);

        TextArea improvementsArea = new TextArea();
        improvementsArea.setPromptText("Enter areas of improvement...");
        improvementsArea.setPrefRowCount(3);

        ToggleGroup gradeGroup = new ToggleGroup();
        HBox gradeBox = new HBox(10);
        for (int i = 1; i <= 5; i++) {
            ToggleButton btn = new ToggleButton(String.valueOf(i));
            btn.setToggleGroup(gradeGroup);
            btn.setUserData(i);
            gradeBox.getChildren().add(btn);
        }

        grid.add(new Label("Content:"), 0, 0);
        grid.add(contentArea, 0, 1, 2, 1);
        grid.add(new Label("Strengths:"), 0, 2);
        grid.add(strengthsArea, 0, 3, 2, 1);
        grid.add(new Label("Areas of Improvement:"), 0, 4);
        grid.add(improvementsArea, 0, 5, 2, 1);
        grid.add(new Label("Grade (1-5):"), 0, 6);
        grid.add(gradeBox, 0, 7, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Toggle selectedToggle = gradeGroup.getSelectedToggle();
                if (selectedToggle != null) {
                    int grade = (int) selectedToggle.getUserData();
                    FeedbackService.getInstance().createFeedback(
                        reflection.getReflectionID(),
                        currentTeacher.getTeacherID(),
                        "Feedback provided",
                        strengthsArea.getText(),
                        improvementsArea.getText(),
                        grade
                    );
                    showAlert("Success", "Feedback submitted successfully!");
                    showReviewReflections();
                }
            }
        });
    }

    private void showStudents() {
        contentArea.getChildren().clear();

        Text title = new Text("Students");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        List<Student> students = StudentService.getInstance()
            .getStudentsByTeacher(currentTeacher.getTeacherID());

        if (students.isEmpty()) {
            Label noStudents = new Label("No students found. Create a student account to get started.");
            contentArea.getChildren().addAll(title, noStudents);
        } else {
            VBox studentsList = new VBox(10);
            for (Student student : students) {
                studentsList.getChildren().add(createStudentCard(student));
            }
            ScrollPane scrollPane = new ScrollPane(studentsList);
            scrollPane.setFitToWidth(true);
            contentArea.getChildren().addAll(title, scrollPane);
        }
    }

    private HBox createStudentCard(Student student) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("student-card");
        card.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(5);
        Text name = new Text(student.getFullName());
        name.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Text email = new Text(student.getEmailAddress());
        Text profile = new Text("Profile: " + student.getProfileAddress());

        info.getChildren().addAll(name, email, profile);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewBtn = new Button("View Portfolio");
        viewBtn.getStyleClass().add("secondary-button");

        card.getChildren().addAll(info, spacer, viewBtn);
        return card;
    }

    private void showProfile() {
        contentArea.getChildren().clear();

        Text title = new Text("Profile Settings");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox profileInfo = new VBox(15);
        profileInfo.setMaxWidth(600);

        Label fullNameLabel = new Label("Full Name:");
        Text fullNameText = new Text(currentTeacher.getFullName());

        Label usernameLabel = new Label("Username:");
        Text usernameText = new Text(currentTeacher.getUsername());

        Label emailLabel = new Label("Email:");
        Text emailText = new Text(currentTeacher.getEmail());

        Label accountTypeLabel = new Label("Account Type:");
        Text accountTypeText = new Text("Teacher");

        profileInfo.getChildren().addAll(
            fullNameLabel, fullNameText,
            usernameLabel, usernameText,
            emailLabel, emailText,
            accountTypeLabel, accountTypeText
        );

        contentArea.getChildren().addAll(title, profileInfo);
    }

    private void showSettings() {
        contentArea.getChildren().clear();

        Text title = new Text("Settings");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Label settingsLabel = new Label("Settings page - Coming soon");

        contentArea.getChildren().addAll(title, settingsLabel);
    }

    private void handleLogout() {
        SessionManager.getInstance().logout();
        LoginView loginView = new LoginView(stage);
        Scene scene = new Scene(loginView.getView(), 900, 650);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        stage.setScene(scene);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() {
        return root;
    }
}
