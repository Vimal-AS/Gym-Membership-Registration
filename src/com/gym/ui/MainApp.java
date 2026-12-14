package com.gym.ui;

import com.gym.service.MemberStorageService;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Main JavaFX Application with dark navy and neon green theme, responsive sidebar layout,
 * and synchronized views.
 */
public class MainApp extends Application {

    private MemberStorageService storageService;

    private DashboardView dashboardView;
    private MemberRegistrationView registrationView;
    private MemberManagementView managementView;
    private FeeCalculatorView feeCalculatorView;

    private ScrollPane contentScrollPane;
    private Label lblHeaderTitle;
    private Label lblHeaderSubtitle;
    private Label lblClock;

    private Button btnNavDashboard;
    private Button btnNavRegister;
    private Button btnNavDirectory;
    private Button btnNavCalculator;

    private static final DateTimeFormatter CLOCK_FORMATTER = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  •  HH:mm:ss");

    @Override
    public void start(Stage primaryStage) {
        // Initialize backend service
        storageService = MemberStorageService.getInstance();

        // Initialize Views
        dashboardView = new DashboardView(storageService, this::navigateTo);
        registrationView = new MemberRegistrationView(storageService, this::onMemberRegistered);
        managementView = new MemberManagementView(storageService, this::onDataChanged);
        feeCalculatorView = new FeeCalculatorView(breakdown -> {
            registrationView.prefillWithPlanAndDuration(breakdown.getPlan(), breakdown.getDurationMonths(), breakdown.isPersonalTraining());
            navigateTo("REGISTER");
        });

        BorderPane root = new BorderPane();

        // Left Navigation Sidebar
        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        // Center Content Area (Wrapped in ScrollPane for responsiveness)
        VBox centerContainer = new VBox();
        HBox topHeader = createTopHeader();

        contentScrollPane = new ScrollPane();
        contentScrollPane.setFitToWidth(true);
        contentScrollPane.setFitToHeight(true);
        contentScrollPane.getStyleClass().add("scroll-pane");
        VBox.setVgrow(contentScrollPane, Priority.ALWAYS);

        centerContainer.getChildren().addAll(topHeader, contentScrollPane);
        root.setCenter(centerContainer);

        // Show default view
        navigateTo("DASHBOARD");

        // Scene setup
        Scene scene = new Scene(root, 1260, 800);
        try {
            scene.getStylesheets().add(getClass().getResource("/resources/styles.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load stylesheet from classpath: " + e.getMessage());
        }

        primaryStage.setTitle("IronPulse™ Gym Membership & Operations Management System");
        primaryStage.setMinWidth(1080);
        primaryStage.setMinHeight(680);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Start Clock Ticker
        startClock();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.setPrefWidth(240);
        sidebar.setMinWidth(220);
        sidebar.setMaxWidth(260);
        sidebar.setPadding(new Insets(24, 16, 24, 16));
        sidebar.getStyleClass().add("sidebar");

        // Brand Banner
        VBox brandBox = new VBox(2);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setPadding(new Insets(0, 8, 16, 8));

        HBox logoRow = new HBox(8);
        logoRow.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("⚡");
        icon.setStyle("-fx-font-size: 24px; -fx-text-fill: #00FF87;");

        Label brandTitle = new Label("IRONPULSE");
        brandTitle.getStyleClass().add("sidebar-title");
        logoRow.getChildren().addAll(icon, brandTitle);

        Label brandSub = new Label("ATHLETIC CLUB & FITNESS");
        brandSub.getStyleClass().add("sidebar-subtitle");

        brandBox.getChildren().addAll(logoRow, brandSub);

        // Navigation Items
        btnNavDashboard = createNavButton("📊  Dashboard", () -> navigateTo("DASHBOARD"));
        btnNavRegister = createNavButton("📝  Register Member", () -> navigateTo("REGISTER"));
        btnNavDirectory = createNavButton("👥  Member Directory", () -> navigateTo("DIRECTORY"));
        btnNavCalculator = createNavButton("🧮  Fee Calculator", () -> navigateTo("CALCULATOR"));

        VBox navItems = new VBox(6);
        navItems.getChildren().addAll(btnNavDashboard, btnNavRegister, btnNavDirectory, btnNavCalculator);
        VBox.setVgrow(navItems, Priority.ALWAYS);

        // Sidebar Footer Status Widget
        VBox footerBox = new VBox(6);
        footerBox.setPadding(new Insets(12));
        footerBox.setStyle("-fx-background-color: #0B1329; -fx-background-radius: 8px; -fx-border-color: #1E293B; -fx-border-radius: 8px;");

        HBox statusRow = new HBox(6);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        Label statusDot = new Label("●");
        statusDot.setStyle("-fx-text-fill: #00FF87; -fx-font-size: 10px;");
        Label statusText = new Label("STORAGE SYNCHRONIZED");
        statusText.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");
        statusRow.getChildren().addAll(statusDot, statusText);

        Label sysInfo = new Label("CSV Engine • Java 21");
        sysInfo.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748B;");

        footerBox.getChildren().addAll(statusRow, sysInfo);

        sidebar.getChildren().addAll(brandBox, navItems, footerBox);
        return sidebar;
    }

    private Button createNavButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> action.run());

        btn.setOnMouseEntered(e -> {
            if (!btn.getStyleClass().contains("nav-button-active")) {
                btn.setScaleX(1.02);
            }
        });
        btn.setOnMouseExited(e -> btn.setScaleX(1.0));

        return btn;
    }

    private HBox createTopHeader() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("top-header");

        VBox titleContainer = new VBox(2);
        lblHeaderTitle = new Label("Operations Dashboard");
        lblHeaderTitle.getStyleClass().add("header-title");

        lblHeaderSubtitle = new Label("High-level summary of facility memberships and revenue");
        lblHeaderSubtitle.getStyleClass().add("header-subtitle");

        titleContainer.getChildren().addAll(lblHeaderTitle, lblHeaderSubtitle);
        HBox.setHgrow(titleContainer, Priority.ALWAYS);

        // Digital Clock Pill
        HBox clockPill = new HBox(8);
        clockPill.setAlignment(Pos.CENTER);
        clockPill.setStyle("-fx-background-color: #161F36; -fx-padding: 6px 14px; -fx-background-radius: 20px; -fx-border-color: #2A3756; -fx-border-radius: 20px;");

        Label clockIcon = new Label("🕒");
        lblClock = new Label();
        lblClock.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");
        clockPill.getChildren().addAll(clockIcon, lblClock);

        header.getChildren().addAll(titleContainer, clockPill);
        return header;
    }

    public void navigateTo(String viewKey) {
        resetNavStyles();

        switch (viewKey.toUpperCase()) {
            case "REGISTER":
                contentScrollPane.setContent(registrationView);
                lblHeaderTitle.setText("Member Registration & Fee Calculation");
                lblHeaderSubtitle.setText("Enroll new members, select plans, calculate dues, and print pass");
                btnNavRegister.getStyleClass().add("nav-button-active");
                break;

            case "DIRECTORY":
                managementView.refreshTable();
                contentScrollPane.setContent(managementView);
                lblHeaderTitle.setText("Member Directory & Management");
                lblHeaderSubtitle.setText("Real-time searching, subscription status filtering, editing, and deletion");
                btnNavDirectory.getStyleClass().add("nav-button-active");
                break;

            case "CALCULATOR":
                feeCalculatorView.recalculate();
                contentScrollPane.setContent(feeCalculatorView);
                lblHeaderTitle.setText("Interactive Fee & Discount Calculator");
                lblHeaderSubtitle.setText("Simulate membership packages, compare duration savings, and generate quotes");
                btnNavCalculator.getStyleClass().add("nav-button-active");
                break;

            case "DASHBOARD":
            default:
                dashboardView.refresh();
                contentScrollPane.setContent(dashboardView);
                lblHeaderTitle.setText("Operations Dashboard");
                lblHeaderSubtitle.setText("High-level summary of facility memberships, active passes, and revenue");
                btnNavDashboard.getStyleClass().add("nav-button-active");
                break;
        }
    }

    private void resetNavStyles() {
        btnNavDashboard.getStyleClass().remove("nav-button-active");
        btnNavRegister.getStyleClass().remove("nav-button-active");
        btnNavDirectory.getStyleClass().remove("nav-button-active");
        btnNavCalculator.getStyleClass().remove("nav-button-active");
    }

    private void onMemberRegistered() {
        dashboardView.refresh();
        managementView.refreshTable();
    }

    private void onDataChanged() {
        dashboardView.refresh();
    }

    private void startClock() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            lblClock.setText(LocalDateTime.now().format(CLOCK_FORMATTER));
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
