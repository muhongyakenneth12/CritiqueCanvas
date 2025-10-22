package com.critiquecanvas.view;

import com.critiquecanvas.database.AuthService;
import com.critiquecanvas.model.Student;
import com.critiquecanvas.model.Teacher;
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

public class LoginView {
    private final Stage stage;
    private final BorderPane root;
    private final VBox mainContent;
    private boolean isTeacherMode = true;

    public LoginView(Stage stage) {
        this.stage = stage;
        this.root = new BorderPane();
        this.mainContent = new VBox(20);
        setupView();
    }

    private void setupView() {
        root.getStyleClass().add("login-container");

        HBox mainLayout = new HBox();
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setSpacing(40);

        VBox leftPanel = createLeftPanel();
        VBox rightPanel = createLoginPanel();

        mainLayout.getChildren().addAll(leftPanel, rightPanel);
        root.setCenter(mainLayout);
    }

    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(20);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(300);
        leftPanel.getStyleClass().add("left-panel");

        Text logo = new Text("Critique\nCanvas");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        logo.getStyleClass().add("logo-text");

        leftPanel.getChildren().add(logo);
        return leftPanel;
    }

    private VBox createLoginPanel() {
        VBox loginPanel = new VBox(20);
        loginPanel.setAlignment(Pos.CENTER);
        loginPanel.setPrefWidth(450);
        loginPanel.setPadding(new Insets(40));
        loginPanel.getStyleClass().add("login-panel");

        Text welcomeText = new Text("Welcome back");
        welcomeText.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        welcomeText.getStyleClass().add("welcome-text");

        Text subtitleText = new Text("Sign in to continue your Artist Journey");
        subtitleText.getStyleClass().add("subtitle-text");

        HBox toggleBox = createToggleBox();

        if (isTeacherMode) {
            loginPanel.getChildren().addAll(
                welcomeText,
                subtitleText,
                toggleBox,
                createTeacherLoginForm()
            );
        } else {
            loginPanel.getChildren().addAll(
                welcomeText,
                subtitleText,
                toggleBox,
                createStudentLoginForm()
            );
        }

        return loginPanel;
    }

    private HBox createToggleBox() {
        HBox toggleBox = new HBox(10);
        toggleBox.setAlignment(Pos.CENTER);

        Button teacherBtn = new Button("Educator");
        Button studentBtn = new Button("Student");

        teacherBtn.getStyleClass().add("toggle-button");
        studentBtn.getStyleClass().add("toggle-button");

        if (isTeacherMode) {
            teacherBtn.getStyleClass().add("active");
        } else {
            studentBtn.getStyleClass().add("active");
        }

        teacherBtn.setOnAction(e -> {
            if (!isTeacherMode) {
                isTeacherMode = true;
                setupView();
            }
        });

        studentBtn.setOnAction(e -> {
            if (isTeacherMode) {
                isTeacherMode = false;
                setupView();
            }
        });

        toggleBox.getChildren().addAll(teacherBtn, studentBtn);
        return toggleBox;
    }

    private VBox createTeacherLoginForm() {
        VBox form = new VBox(15);
        form.setAlignment(Pos.CENTER_LEFT);

        Label usernameLabel = new Label("Username or Email Address:");
        usernameLabel.getStyleClass().add("form-label");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username or email");
        usernameField.getStyleClass().add("text-input");

        Label passwordLabel = new Label("Password:");
        passwordLabel.getStyleClass().add("form-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.getStyleClass().add("text-input");

        Button signInBtn = new Button("Sign In");
        signInBtn.getStyleClass().addAll("primary-button", "sign-in-button");
        signInBtn.setMaxWidth(Double.MAX_VALUE);

        signInBtn.setOnAction(e -> handleTeacherLogin(usernameField.getText(), passwordField.getText()));

        Hyperlink registerLink = new Hyperlink("Create one here");
        registerLink.getStyleClass().add("link");
        Label registerLabel = new Label("Don't have an Account? ");
        registerLabel.getStyleClass().add("small-text");

        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);
        registerBox.getChildren().addAll(registerLabel, registerLink);

        registerLink.setOnAction(e -> showTeacherRegistration());

        form.getChildren().addAll(
            usernameLabel, usernameField,
            passwordLabel, passwordField,
            signInBtn,
            registerBox
        );

        return form;
    }

    private VBox createStudentLoginForm() {
        VBox form = new VBox(15);
        form.setAlignment(Pos.CENTER_LEFT);

        Label profileLabel = new Label("Profile Address:");
        profileLabel.getStyleClass().add("form-label");
        TextField profileField = new TextField();
        profileField.setPromptText("Enter profile address");
        profileField.getStyleClass().add("text-input");

        Label emailLabel = new Label("Email Address:");
        emailLabel.getStyleClass().add("form-label");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter email address");
        emailField.getStyleClass().add("text-input");

        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().addAll("primary-button", "sign-in-button");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        loginBtn.setOnAction(e -> handleStudentLogin(profileField.getText(), emailField.getText()));

        Hyperlink requestLink = new Hyperlink("Request Teacher For Registration");
        requestLink.getStyleClass().add("link");
        Label requestLabel = new Label("Don't have an Account? ");
        requestLabel.getStyleClass().add("small-text");

        HBox requestBox = new HBox(5);
        requestBox.setAlignment(Pos.CENTER);
        requestBox.getChildren().addAll(requestLabel, requestLink);

        requestLink.setOnAction(e -> showStudentRegistrationRequest());

        form.getChildren().addAll(
            profileLabel, profileField,
            emailLabel, emailField,
            loginBtn,
            requestBox
        );

        return form;
    }

    private void handleTeacherLogin(String usernameOrEmail, String password) {
        if (usernameOrEmail.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please fill in all fields");
            return;
        }

        Teacher teacher = AuthService.getInstance().teacherLogin(usernameOrEmail, password);
        if (teacher != null) {
            SessionManager.getInstance().loginTeacher(teacher);
            TeacherDashboardView dashboardView = new TeacherDashboardView(stage);
            Scene scene = new Scene(dashboardView.getView(), 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
        } else {
            showAlert("Login Failed", "Invalid credentials. Please try again.");
        }
    }

    private void handleStudentLogin(String profileAddress, String emailAddress) {
        if (profileAddress.isEmpty() || emailAddress.isEmpty()) {
            showAlert("Error", "Please fill in all fields");
            return;
        }

        Student student = AuthService.getInstance().studentLogin(profileAddress, emailAddress);
        if (student != null) {
            SessionManager.getInstance().loginStudent(student);
            StudentDashboardView dashboardView = new StudentDashboardView(stage);
            Scene scene = new Scene(dashboardView.getView(), 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
        } else {
            showAlert("Login Failed", "Invalid credentials. Please try again.");
        }
    }

    private void showTeacherRegistration() {
        TeacherRegistrationView regView = new TeacherRegistrationView(stage);
        Scene scene = new Scene(regView.getView(), 900, 650);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        stage.setScene(scene);
    }

    private void showStudentRegistrationRequest() {
        showAlert("Student Registration",
            "Please contact your teacher to create a student account for you.");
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
