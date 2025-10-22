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
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;
import java.util.UUID;

public class StudentDashboardView {
    private final Stage stage;
    private final BorderPane root;
    private final Student currentStudent;
    private VBox contentArea;
    private UUID portfolioID;

    public StudentDashboardView(Stage stage) {
        this.stage = stage;
        this.root = new BorderPane();
        this.currentStudent = SessionManager.getInstance().getCurrentStudent();
        this.portfolioID = getPortfolioID();
        setupView();
    }

    private UUID getPortfolioID() {
        try {
            return UUID.fromString(DatabaseConnection.getInstance().getConnection()
                .prepareStatement("SELECT portfolioID FROM portfolios WHERE studentID = '" + currentStudent.getStudentID() + "'")
                .executeQuery().getString("portfolioID"));
        } catch (Exception e) {
            return null;
        }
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
        Button portfolioBtn = createNavButton("My Portfolio");
        Button newReflectionBtn = createNavButton("New Reflections");
        Button profileBtn = createNavButton("Profile");
        Button settingsBtn = createNavButton("Settings");

        dashboardBtn.setOnAction(e -> showDashboard());
        portfolioBtn.setOnAction(e -> showMyPortfolio());
        newReflectionBtn.setOnAction(e -> showNewReflection());
        profileBtn.setOnAction(e -> showProfile());
        settingsBtn.setOnAction(e -> showSettings());

        Button logoutBtn = createNavButton("Logout");
        logoutBtn.getStyleClass().add("logout-button");
        logoutBtn.setOnAction(e -> handleLogout());

        navButtons.getChildren().addAll(
            dashboardBtn,
            portfolioBtn,
            newReflectionBtn,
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

        Text welcomeText = new Text("Welcome back, " + currentStudent.getFullName() + "!");
        welcomeText.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        List<Reflection> reflections = ReflectionService.getInstance()
            .getReflectionsByStudent(currentStudent.getStudentID());

        long draftCount = reflections.stream().filter(r -> "draft".equals(r.getStatus())).count();
        long submittedCount = reflections.stream().filter(r -> "submitted".equals(r.getStatus())).count();
        long reviewedCount = reflections.stream().filter(r -> "reviewed".equals(r.getStatus())).count();

        HBox statsBox = new HBox(20);
        statsBox.getChildren().addAll(
            createStatCard("Total Reflections", String.valueOf(reflections.size()), "#99ccff"),
            createStatCard("Drafts", String.valueOf(draftCount), "#ffcc99"),
            createStatCard("Submitted", String.valueOf(submittedCount), "#ffff99"),
            createStatCard("Reviewed", String.valueOf(reviewedCount), "#99ff99")
        );

        Text recentTitle = new Text("Recent Reflections");
        recentTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        if (reflections.isEmpty()) {
            Label noReflections = new Label("No reflections yet. Create your first reflection!");
            noReflections.getStyleClass().add("empty-message");
            Button createBtn = new Button("Create First Reflection");
            createBtn.getStyleClass().add("primary-button");
            createBtn.setOnAction(e -> showNewReflection());
            contentArea.getChildren().addAll(welcomeText, statsBox, recentTitle, noReflections, createBtn);
        } else {
            VBox reflectionsList = new VBox(10);
            for (int i = 0; i < Math.min(5, reflections.size()); i++) {
                reflectionsList.getChildren().add(createReflectionCard(reflections.get(i)));
            }
            contentArea.getChildren().addAll(welcomeText, statsBox, recentTitle, reflectionsList);
        }

        Text feedbackTitle = new Text("Recent Feedback");
        feedbackTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label noFeedback = new Label("No feedback yet. Submit reflections to receive teacher critiques.");
        noFeedback.getStyleClass().add("empty-message");

        contentArea.getChildren().addAll(feedbackTitle, noFeedback);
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

        VBox info = new VBox(5);
        Text title = new Text(reflection.getTitle());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Text status = new Text("Status: " + reflection.getStatus().toUpperCase());
        Text date = new Text("Last Updated: " + reflection.getLastUpdated().toLocalDate());

        info.getChildren().addAll(title, status, date);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttons = new HBox(10);
        Button viewBtn = new Button("View");
        viewBtn.getStyleClass().add("secondary-button");
        viewBtn.setOnAction(e -> viewReflection(reflection));

        Button editBtn = new Button("Edit");
        editBtn.getStyleClass().add("secondary-button");
        editBtn.setOnAction(e -> editReflection(reflection));

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("danger-button");
        deleteBtn.setOnAction(e -> deleteReflection(reflection));

        buttons.getChildren().addAll(viewBtn, editBtn, deleteBtn);

        card.getChildren().addAll(info, spacer, buttons);
        return card;
    }

    private void showMyPortfolio() {
        contentArea.getChildren().clear();

        Text title = new Text("My Portfolio");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        HBox filterBox = new HBox(10);
        Button allBtn = new Button("All(0)");
        Button draftsBtn = new Button("Drafts");
        Button submittedBtn = new Button("Submitted");
        Button reviewedBtn = new Button("Reviewed");

        allBtn.getStyleClass().addAll("filter-button", "active");
        draftsBtn.getStyleClass().add("filter-button");
        submittedBtn.getStyleClass().add("filter-button");
        reviewedBtn.getStyleClass().add("filter-button");

        filterBox.getChildren().addAll(allBtn, draftsBtn, submittedBtn, reviewedBtn);

        List<Reflection> reflections = ReflectionService.getInstance()
            .getReflectionsByStudent(currentStudent.getStudentID());

        if (reflections.isEmpty()) {
            Label noReflections = new Label("No Reflections Yet");
            noReflections.getStyleClass().add("empty-message");
            Label subtext = new Label("Start documenting your artistic journey by creating your first reflection.");
            Button createBtn = new Button("Create First Reflection");
            createBtn.getStyleClass().add("primary-button");
            createBtn.setOnAction(e -> showNewReflection());

            contentArea.getChildren().addAll(title, filterBox, noReflections, subtext, createBtn);
        } else {
            VBox reflectionsList = new VBox(10);
            for (Reflection reflection : reflections) {
                reflectionsList.getChildren().add(createReflectionCard(reflection));
            }
            ScrollPane scrollPane = new ScrollPane(reflectionsList);
            scrollPane.setFitToWidth(true);
            contentArea.getChildren().addAll(title, filterBox, scrollPane);
        }
    }

    private void showNewReflection() {
        contentArea.getChildren().clear();

        Text title = new Text("New Reflection");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox form = new VBox(15);
        form.setMaxWidth(800);

        Label titleLabel = new Label("Reflection Title:");
        TextField titleField = new TextField();
        titleField.setPromptText("Enter a title for your reflection");

        Label typeLabel = new Label("Reflection Type:");
        TextField typeField = new TextField();
        typeField.setPromptText("e.g., sketching, inspiration, research");

        Label tagsLabel = new Label("Tags (comma-separated):");
        TextField tagsField = new TextField();
        tagsField.setPromptText("e.g., painting, abstract, color theory");

        Label contentLabel = new Label("Reflection Content:");
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Write your reflection here...");
        contentArea.setPrefRowCount(10);

        Label attachmentLabel = new Label("Optional Upload:");
        HBox uploadBox = new HBox(10);
        TextField filePathField = new TextField();
        filePathField.setEditable(false);
        filePathField.setPromptText("No file selected");
        Button browseBtn = new Button("Browse");
        browseBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select File");
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                filePathField.setText(file.getAbsolutePath());
            }
        });
        HBox.setHgrow(filePathField, Priority.ALWAYS);
        uploadBox.getChildren().addAll(filePathField, browseBtn);

        HBox buttonBox = new HBox(15);
        Button saveDraftBtn = new Button("Save as Draft");
        saveDraftBtn.getStyleClass().add("secondary-button");
        saveDraftBtn.setOnAction(e -> saveReflection(titleField.getText(), typeField.getText(),
            contentArea.getText(), tagsField.getText(), filePathField.getText(), "draft"));

        Button submitBtn = new Button("Submit For Review");
        submitBtn.getStyleClass().add("primary-button");
        submitBtn.setOnAction(e -> saveReflection(titleField.getText(), typeField.getText(),
            contentArea.getText(), tagsField.getText(), filePathField.getText(), "submitted"));

        buttonBox.getChildren().addAll(saveDraftBtn, submitBtn);

        form.getChildren().addAll(
            titleLabel, titleField,
            typeLabel, typeField,
            tagsLabel, tagsField,
            contentLabel, contentArea,
            attachmentLabel, uploadBox,
            buttonBox
        );

        contentArea.getChildren().addAll(title, form);
    }

    private void saveReflection(String title, String type, String content, String tags, String filePath, String status) {
        if (title.isEmpty() || content.isEmpty()) {
            showAlert("Error", "Please fill in at least the title and content fields.");
            return;
        }

        Reflection reflection = ReflectionService.getInstance().createReflection(
            currentStudent.getStudentID(),
            portfolioID,
            title,
            type,
            content,
            tags,
            filePath
        );

        if (reflection != null) {
            ReflectionService.getInstance().updateReflectionStatus(reflection.getReflectionID(), status);
            showAlert("Success", "Reflection " + (status.equals("draft") ? "saved" : "submitted") + " successfully!");
            showMyPortfolio();
        } else {
            showAlert("Error", "Failed to save reflection.");
        }
    }

    private void viewReflection(Reflection reflection) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("View Reflection");
        dialog.setHeaderText(reflection.getTitle());

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label typeLabel = new Label("Type: " + reflection.getReflectionType());
        Label statusLabel = new Label("Status: " + reflection.getStatus().toUpperCase());
        Label dateLabel = new Label("Last Updated: " + reflection.getLastUpdated().toLocalDate());

        TextArea contentArea = new TextArea(reflection.getContent());
        contentArea.setEditable(false);
        contentArea.setPrefRowCount(10);

        content.getChildren().addAll(typeLabel, statusLabel, dateLabel, new Label("Content:"), contentArea);

        Feedback feedback = FeedbackService.getInstance().getFeedbackByReflection(reflection.getReflectionID());
        if (feedback != null) {
            Label feedbackTitle = new Label("Teacher Feedback:");
            feedbackTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            Label gradeLabel = new Label("Grade: " + feedback.getGrade() + "/5");
            TextArea strengthsArea = new TextArea("Strengths:\n" + feedback.getStrengths());
            strengthsArea.setEditable(false);
            strengthsArea.setPrefRowCount(3);
            TextArea improvementsArea = new TextArea("Areas of Improvement:\n" + feedback.getImprovements());
            improvementsArea.setEditable(false);
            improvementsArea.setPrefRowCount(3);

            content.getChildren().addAll(feedbackTitle, gradeLabel, strengthsArea, improvementsArea);
        }

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void editReflection(Reflection reflection) {
        if ("reviewed".equals(reflection.getStatus())) {
            showAlert("Cannot Edit", "This reflection has already been reviewed and cannot be edited.");
            return;
        }

        contentArea.getChildren().clear();

        Text title = new Text("Edit Reflection");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox form = new VBox(15);
        form.setMaxWidth(800);

        Label titleLabel = new Label("Reflection Title:");
        TextField titleField = new TextField(reflection.getTitle());

        Label typeLabel = new Label("Reflection Type:");
        TextField typeField = new TextField(reflection.getReflectionType());

        Label tagsLabel = new Label("Tags:");
        TextField tagsField = new TextField(reflection.getTags());

        Label contentLabel = new Label("Reflection Content:");
        TextArea contentArea = new TextArea(reflection.getContent());
        contentArea.setPrefRowCount(10);

        HBox buttonBox = new HBox(15);
        Button saveBtn = new Button("Save Changes");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            ReflectionService.getInstance().updateReflection(
                reflection.getReflectionID(),
                titleField.getText(),
                typeField.getText(),
                contentArea.getText(),
                tagsField.getText(),
                reflection.getAttachmentUrl()
            );
            showAlert("Success", "Reflection updated successfully!");
            showMyPortfolio();
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-button");
        cancelBtn.setOnAction(e -> showMyPortfolio());

        buttonBox.getChildren().addAll(saveBtn, cancelBtn);

        form.getChildren().addAll(
            titleLabel, titleField,
            typeLabel, typeField,
            tagsLabel, tagsField,
            contentLabel, contentArea,
            buttonBox
        );

        contentArea.getChildren().addAll(title, form);
    }

    private void deleteReflection(Reflection reflection) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Reflection");
        alert.setHeaderText("Are you sure you want to delete this reflection?");
        alert.setContentText("This action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                ReflectionService.getInstance().deleteReflection(reflection.getReflectionID());
                showAlert("Success", "Reflection deleted successfully!");
                showMyPortfolio();
            }
        });
    }

    private void showProfile() {
        contentArea.getChildren().clear();

        Text title = new Text("Profile Settings");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox profileInfo = new VBox(15);
        profileInfo.setMaxWidth(600);

        Label firstNameLabel = new Label("First Name:");
        Text firstNameText = new Text(currentStudent.getFirstName());

        Label lastNameLabel = new Label("Last Name:");
        Text lastNameText = new Text(currentStudent.getLastName());

        Label emailLabel = new Label("Email Address:");
        Text emailText = new Text(currentStudent.getEmailAddress());

        Label profileLabel = new Label("Profile Address:");
        Text profileText = new Text(currentStudent.getProfileAddress());

        Label accountTypeLabel = new Label("Account Type:");
        Text accountTypeText = new Text("Student");

        profileInfo.getChildren().addAll(
            firstNameLabel, firstNameText,
            lastNameLabel, lastNameText,
            emailLabel, emailText,
            profileLabel, profileText,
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
