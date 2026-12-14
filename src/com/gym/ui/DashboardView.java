package com.gym.ui;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;
import com.gym.service.MemberStorageService;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**
 * Modern Dashboard View displaying key metrics, plan distribution, and recent members.
 */
public class DashboardView extends VBox {

    private final MemberStorageService storageService;
    private final Consumer<String> navigationHandler;

    private Label lblTotalMembers;
    private Label lblActiveMembers;
    private Label lblExpiredMembers;
    private Label lblTotalRevenue;

    private Label lblBasicCount;
    private Label lblStandardCount;
    private Label lblPremiumCount;
    private Label lblPtCount;

    private TableView<Member> recentTable;

    public DashboardView(MemberStorageService storageService, Consumer<String> navigationHandler) {
        this.storageService = storageService;
        this.navigationHandler = navigationHandler;

        setSpacing(24);
        setPadding(new Insets(24));
        getStyleClass().add("dashboard-view");

        initUI();
        refresh();
    }

    private void initUI() {
        // Welcome and Quick Banner
        HBox banner = createWelcomeBanner();

        // 4 KPI Metric Cards
        GridPane metricsGrid = createMetricsGrid();

        // Lower Section: Left = Plan Distribution Cards, Right = Quick Actions
        HBox middleSection = createMiddleSection();

        // Recent Members Table
        VBox recentSection = createRecentMembersSection();

        getChildren().addAll(banner, metricsGrid, middleSection, recentSection);
    }

    private HBox createWelcomeBanner() {
        HBox banner = new HBox(16);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().addAll("card");
        banner.setStyle("-fx-background-color: linear-gradient(to right, #162444, #101F3C); -fx-border-color: #00FF87; -fx-border-width: 1px;");

        VBox textFlow = new VBox(4);
        Label title = new Label("Welcome to IronPulse Operations Center");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");

        Label desc = new Label("Real-time telemetry on member subscriptions, renewals, revenue, and active floor capacity.");
        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #94A3B8;");

        textFlow.getChildren().addAll(title, desc);
        HBox.setHgrow(textFlow, Priority.ALWAYS);

        Button btnQuickRegister = new Button("+ Register Member");
        btnQuickRegister.getStyleClass().add("btn-primary");
        btnQuickRegister.setOnAction(e -> navigationHandler.accept("REGISTER"));
        setupHover(btnQuickRegister);

        banner.getChildren().addAll(textFlow, btnQuickRegister);
        return banner;
    }

    private GridPane createMetricsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        lblTotalMembers = new Label("0");
        lblActiveMembers = new Label("0");
        lblExpiredMembers = new Label("0");
        lblTotalRevenue = new Label("₹0");

        VBox cardTotal = createMetricCard("👥 TOTAL MEMBERS", lblTotalMembers, "Registered", "#38BDF8");
        VBox cardActive = createMetricCard("⚡ ACTIVE MEMBERS", lblActiveMembers, "Live Passes", "#00FF87");
        VBox cardExpired = createMetricCard("⏳ EXPIRED PASSES", lblExpiredMembers, "Renewal Pending", "#F87171");
        VBox cardRevenue = createMetricCard("💰 TOTAL REVENUE", lblTotalRevenue, "Gross Fees", "#FBBF24");

        grid.add(cardTotal, 0, 0);
        grid.add(cardActive, 1, 0);
        grid.add(cardExpired, 2, 0);
        grid.add(cardRevenue, 3, 0);

        for (int i = 0; i < 4; i++) {
            GridPane.setHgrow(grid.getChildren().get(i), Priority.ALWAYS);
        }

        return grid;
    }

    private VBox createMetricCard(String title, Label valueLabel, String tag, String accentColor) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("card", "card-hoverable");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 20, 18, 20));

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("metric-title");

        HBox.setHgrow(lblTitle, Priority.ALWAYS);

        Label lblTag = new Label(tag);
        lblTag.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-text-fill: " + accentColor +
                "; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2px 8px; -fx-background-radius: 10px;");

        header.getChildren().addAll(lblTitle, lblTag);

        valueLabel.getStyleClass().add("metric-value");
        valueLabel.setStyle("-fx-text-fill: " + accentColor + ";");

        card.getChildren().addAll(header, valueLabel);
        setupCardHover(card);
        return card;
    }

    private HBox createMiddleSection() {
        HBox box = new HBox(16);

        // Plan distribution summary
        VBox distributionCard = new VBox(12);
        distributionCard.getStyleClass().addAll("card");
        HBox.setHgrow(distributionCard, Priority.ALWAYS);

        Label distTitle = new Label("📊 MEMBERSHIP PLAN BREAKDOWN");
        distTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #CBD5E1;");

        HBox plansHBox = new HBox(12);
        plansHBox.setAlignment(Pos.CENTER);

        lblBasicCount = new Label("0");
        lblStandardCount = new Label("0");
        lblPremiumCount = new Label("0");
        lblPtCount = new Label("0");

        VBox boxBasic = createMiniBadgeCard("Basic Tier", lblBasicCount, "badge-plan-basic");
        VBox boxStandard = createMiniBadgeCard("Standard Tier", lblStandardCount, "badge-plan-standard");
        VBox boxPremium = createMiniBadgeCard("Premium Tier", lblPremiumCount, "badge-plan-premium");
        VBox boxPT = createMiniBadgeCard("Personal Training", lblPtCount, "badge-active");

        plansHBox.getChildren().addAll(boxBasic, boxStandard, boxPremium, boxPT);
        distributionCard.getChildren().addAll(distTitle, plansHBox);

        // Quick Navigation Buttons
        VBox actionsCard = new VBox(12);
        actionsCard.getStyleClass().addAll("card");
        actionsCard.setMinWidth(260);

        Label actTitle = new Label("⚡ QUICK SHORTCUTS");
        actTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #CBD5E1;");

        Button btnDirectory = new Button("👥 View Full Directory");
        btnDirectory.getStyleClass().add("btn-secondary");
        btnDirectory.setMaxWidth(Double.MAX_VALUE);
        btnDirectory.setOnAction(e -> navigationHandler.accept("DIRECTORY"));
        setupHover(btnDirectory);

        Button btnCalculator = new Button("🧮 Interactive Fee Calculator");
        btnCalculator.getStyleClass().add("btn-outline");
        btnCalculator.setMaxWidth(Double.MAX_VALUE);
        btnCalculator.setOnAction(e -> navigationHandler.accept("CALCULATOR"));
        setupHover(btnCalculator);

        actionsCard.getChildren().addAll(actTitle, btnDirectory, btnCalculator);

        box.getChildren().addAll(distributionCard, actionsCard);
        return box;
    }

    private VBox createMiniBadgeCard(String labelText, Label countLabel, String badgeClass) {
        VBox item = new VBox(6);
        item.setAlignment(Pos.CENTER);
        item.setPadding(new Insets(10));
        item.setStyle("-fx-background-color: #0B1329; -fx-background-radius: 8px; -fx-border-color: #2A3756; -fx-border-radius: 8px;");
        HBox.setHgrow(item, Priority.ALWAYS);

        Label title = new Label(labelText);
        title.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

        countLabel.getStyleClass().addAll(badgeClass);
        countLabel.setStyle(countLabel.getStyle() + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        item.getChildren().addAll(title, countLabel);
        return item;
    }

    private VBox createRecentMembersSection() {
        VBox section = new VBox(12);
        section.getStyleClass().addAll("card");
        VBox.setVgrow(section, Priority.ALWAYS);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("🕒 RECENT MEMBER REGISTRATIONS");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");
        HBox.setHgrow(title, Priority.ALWAYS);

        Button btnViewAll = new Button("Manage All →");
        btnViewAll.getStyleClass().add("btn-outline");
        btnViewAll.setOnAction(e -> navigationHandler.accept("DIRECTORY"));
        setupHover(btnViewAll);

        header.getChildren().addAll(title, btnViewAll);

        recentTable = new TableView<>();
        recentTable.setPrefHeight(220);
        recentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Member, String> colId = new TableColumn<>("MEMBER ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        colId.setPrefWidth(90);

        TableColumn<Member, String> colName = new TableColumn<>("NAME");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(150);

        TableColumn<Member, String> colPlan = new TableColumn<>("PLAN");
        colPlan.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPlan().getDisplayName()));
        colPlan.setPrefWidth(90);

        TableColumn<Member, String> colDuration = new TableColumn<>("DURATION");
        colDuration.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDurationText()));
        colDuration.setPrefWidth(90);

        TableColumn<Member, String> colExpiry = new TableColumn<>("EXPIRY DATE");
        colExpiry.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getExpiryDate() != null ? cellData.getValue().getExpiryDate().toString() : "-"));
        colExpiry.setPrefWidth(100);

        TableColumn<Member, String> colStatus = new TableColumn<>("STATUS");
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));
        colStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item);
                    if ("ACTIVE".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("badge-active");
                    } else {
                        badge.getStyleClass().add("badge-expired");
                    }
                    setGraphic(badge);
                    setText(null);
                    setAlignment(Pos.CENTER);
                }
            }
        });
        colStatus.setPrefWidth(100);

        TableColumn<Member, String> colFee = new TableColumn<>("TOTAL FEE");
        colFee.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedFee()));
        colFee.setPrefWidth(100);

        recentTable.getColumns().addAll(colId, colName, colPlan, colDuration, colExpiry, colStatus, colFee);

        section.getChildren().addAll(header, recentTable);
        return section;
    }

    public void refresh() {
        int total = storageService.getTotalMembersCount();
        int active = storageService.getActiveMembersCount();
        int expired = storageService.getExpiredMembersCount();
        double revenue = storageService.getTotalRevenue();

        lblTotalMembers.setText(String.valueOf(total));
        lblActiveMembers.setText(String.valueOf(active));
        lblExpiredMembers.setText(String.valueOf(expired));
        lblTotalRevenue.setText("₹" + String.format("%,.0f", revenue));

        lblBasicCount.setText(String.valueOf(storageService.getPlanCount(MembershipPlan.BASIC)));
        lblStandardCount.setText(String.valueOf(storageService.getPlanCount(MembershipPlan.STANDARD)));
        lblPremiumCount.setText(String.valueOf(storageService.getPlanCount(MembershipPlan.PREMIUM)));
        lblPtCount.setText(String.valueOf(storageService.getPersonalTrainingCount()));

        List<Member> all = storageService.getAllMembers();
        recentTable.getItems().clear();
        int count = Math.min(6, all.size());
        for (int i = all.size() - 1; i >= all.size() - count; i--) {
            recentTable.getItems().add(all.get(i));
        }
    }

    private void setupHover(Button btn) {
        btn.setOnMouseEntered(e -> btn.setScaleX(1.03));
        btn.setOnMouseExited(e -> btn.setScaleX(1.0));
    }

    private void setupCardHover(VBox card) {
        card.setOnMouseEntered(e -> {
            card.setTranslateY(-3);
            card.setStyle(card.getStyle() + "; -fx-border-color: #00FF87;");
        });
        card.setOnMouseExited(e -> {
            card.setTranslateY(0);
            card.setStyle(card.getStyle().replace("; -fx-border-color: #00FF87;", ""));
        });
    }
}
