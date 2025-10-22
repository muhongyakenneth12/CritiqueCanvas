package com.critiquecanvas.view;

import com.critiquecanvas.database.AuthService;
import com.critiquecanvas.model.Teacher;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class TeacherRegistrationView {
    private final Stage stage;
    private final BorderPane root;

    public TeacherRegistrationView(Stage stage) {
        this.stage = stage;
        this.root = new BorderPane();
        setupView();
    }

    private void setupView() {
        root.getStyleClass().add("login-container");

        HBox mainLayout = new HBox();
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setSpacing(40);

        VBox leftPanel = createLeftPanel();
        VBox rightPanel = createRegistrationPanel();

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

    private VBox createRegistrationPanel() {
        VBox regPanel = new VBox(20);
        regPanel.setAlignment(Pos.CENTER);
        regPanel.setPrefWidth(450);
        regPanel.setPadding(new Insets(40));
        regPanel.getStyleClass().add("login-panel");

        Text title = new Text("Choose Your Account Type:");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Button educatorBtn = new Button("Educator");
        educatorBtn.getStyleClass().addAll("toggle-button", "active");
        educatorBtn.setPrefWidth(150);

        HBox nameBox = new HBox(10);
        VBox firstNameBox = new VBox(5);
        Label firstNameLabel = new Label("First Name:");
        firstNameLabel.getStyleClass().add("form-label");
        TextField firstNameField = new TextField();
        firstNameField.getStyleClass().add("text-input");
        firstNameBox.getChildren().addAll(firstNameLabel, firstNameField);

        VBox lastNameBox = new VBox(5);
        Label lastNameLabel = new Label("Last Name:");
        lastNameLabel.getStyleClass().add("form-label");
        TextField lastNameField = new TextField();
        lastNameField.getStyleClass().add("text-input");
        lastNameBox.getChildren().addAll(lastNameLabel, lastNameField);

        nameBox.getChildren().addAll(firstNameBox, lastNameBox);
        HBox.setHgrow(firstNameBox, Priority.ALWAYS);
        HBox.setHgrow(lastNameBox, Priority.ALWAYS);

        Label usernameLabel = new Label("Username:");
        usernameLabel.getStyleClass().add("form-label");
        TextField usernameField = new TextField();
        usernameField.getStyleClass().add("text-input");

        Label emailLabel = new Label("Email Address:");
        emailLabel.getStyleClass().add("form-label");
        TextField emailField = new TextField();
        emailField.getStyleClass().add("text-input");

        HBox passwordBox = new HBox(10);
        VBox passwordBoxLeft = new VBox(5);
        Label passwordLabel = new Label("Password:");
        passwordLabel.getStyleClass().add("form-label");
        PasswordField passwordField = new PasswordField();
        passwordField.getStyleClass().add("text-input");
        passwordBoxLeft.getChildren().addAll(passwordLabel, passwordField);

        VBox confirmPasswordBox = new VBox(5);
        Label confirmPasswordLabel = new Label("Confirm Password:");
        confirmPasswordLabel.getStyleClass().add("form-label");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.getStyleClass().add("text-input");
        confirmPasswordBox.getChildren().addAll(confirmPasswordLabel, confirmPasswordField);

        passwordBox.getChildren().addAll(passwordBoxLeft, confirmPasswordBox);
        HBox.setHgrow(passwordBoxLeft, Priority.ALWAYS);
        HBox.setHgrow(confirmPasswordBox, Priority.ALWAYS);

        Button createAccountBtn = new Button("Create Account");
        createAccountBtn.getStyleClass().addAll("primary-button", "sign-in-button");
        createAccountBtn.setMaxWidth(Double.MAX_VALUE);

        createAccountBtn.setOnAction(e -> {
            handleRegistration(
                firstNameField.getText(),
                lastNameField.getText(),
                usernameField.getText(),
                emailField.getText(),
                passwordField.getText(),
                confirmPasswordField.getText()
            );
        });

        Hyperlink signInLink = new Hyperlink("Sign in here");
        signInLink.getStyleClass().add("link");
        Label signInLabel = new Label("Already have an Account? ");
        signInLabel.getStyleClass().add("small-text");

        HBox signInBox = new HBox(5);
        signInBox.setAlignment(Pos.CENTER);
        signInBox.getChildren().addAll(signInLabel, signInLink);

        signInLink.setOnAction(e -> {
            LoginView loginView = new LoginView(stage);
            Scene scene = new Scene(loginView.getView(), 900, 650);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
        });

        regPanel.getChildren().addAll(
            title,
            educatorBtn,
            nameBox,
            usernameLabel, usernameField,
            emailLabel, emailField,
            passwordBox,
            createAccountBtn,
            signInBox
        );

        return regPanel;
    }

    private void handleRegistration(String firstName, String lastName, String username,
                                     String email, String password, String confirmPassword) {
        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() ||
            email.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please fill in all fields");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Error", "Passwords do not match");
            return;
        }

        if (password.length() < 6) {
            showAlert("Error", "Password must be at least 6 characters long");
            return;
        }

        Teacher teacher = AuthService.getInstance().registerTeacher(username, email, password, firstName, lastName);
        if (teacher != null) {
            showAlert("Success", "Account created successfully! Please log in.");
            LoginView loginView = new LoginView(stage);
            Scene scene = new Scene(loginView.getView(), 900, 650);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
        } else {
            showAlert("Registration Failed", "Username or email already exists");
        }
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
