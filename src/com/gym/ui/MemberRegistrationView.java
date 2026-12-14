package com.gym.ui;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;
import com.gym.service.FeeCalculator;
import com.gym.service.FeeCalculator.FeeBreakdown;
import com.gym.service.MemberStorageService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Registration form with real-time fee calculation, validation, and confirmation receipt.
 */
public class MemberRegistrationView extends VBox {

    private final MemberStorageService storageService;
    private final Runnable onMemberRegisteredCallback;

    // Form inputs
    private TextField txtMemberId;
    private TextField txtFullName;
    private TextField txtAge;
    private ComboBox<String> cbGender;
    private TextField txtPhone;
    private TextField txtEmail;
    private ComboBox<MembershipPlan> cbPlan;
    private ComboBox<String> cbDuration;
    private DatePicker dpStartDate;
    private TextField txtExpiryDate;
    private CheckBox chkPersonalTraining;

    // Live Fee Summary labels
    private Label lblSummaryPlan;
    private Label lblSummaryMonthlyRate;
    private Label lblSummaryDuration;
    private Label lblSummaryGross;
    private Label lblSummaryPt;
    private Label lblSummaryDiscount;
    private Label lblSummaryFinalTotal;
    private Label lblPlanFeatureDescription;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public MemberRegistrationView(MemberStorageService storageService, Runnable onMemberRegisteredCallback) {
        this.storageService = storageService;
        this.onMemberRegisteredCallback = onMemberRegisteredCallback;

        setSpacing(20);
        setPadding(new Insets(24));
        getStyleClass().add("registration-view");

        initUI();
        resetForm();
    }

    private void initUI() {
        // Top Title Card
        VBox titleBox = new VBox(4);
        Label title = new Label("Member Enrollment & Onboarding");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");
        Label subtitle = new Label("Fill in candidate details. Fees and expiration are computed automatically.");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        titleBox.getChildren().addAll(title, subtitle);

        // Main Layout: Left Form (Grid), Right Live Pricing Calculator Card
        HBox mainSplit = new HBox(20);
        mainSplit.setAlignment(Pos.TOP_LEFT);

        VBox formCard = createFormCard();
        HBox.setHgrow(formCard, Priority.ALWAYS);

        VBox summaryCard = createFeeSummaryCard();
        summaryCard.setPrefWidth(340);
        summaryCard.setMinWidth(320);

        mainSplit.getChildren().addAll(formCard, summaryCard);

        getChildren().addAll(titleBox, mainSplit);
    }

    private VBox createFormCard() {
        VBox card = new VBox(16);
        card.getStyleClass().add("card");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(14);

        // Auto Member ID
        Label lblId = new Label("Member ID (Auto):");
        lblId.getStyleClass().add("form-label");
        txtMemberId = new TextField();
        txtMemberId.setEditable(false);
        txtMemberId.setStyle("-fx-text-fill: #00FF87; -fx-font-weight: bold;");

        // Full Name
        Label lblName = new Label("Full Name *:");
        lblName.getStyleClass().add("form-label");
        txtFullName = new TextField();
        txtFullName.setPromptText("e.g. Rahul Sharma");

        // Age
        Label lblAge = new Label("Age *:");
        lblAge.getStyleClass().add("form-label");
        txtAge = new TextField();
        txtAge.setPromptText("12 - 100");

        // Gender
        Label lblGender = new Label("Gender *:");
        lblGender.getStyleClass().add("form-label");
        cbGender = new ComboBox<>();
        cbGender.getItems().addAll("Male", "Female", "Other");
        cbGender.setValue("Male");
        cbGender.setMaxWidth(Double.MAX_VALUE);

        // Phone Number
        Label lblPhone = new Label("Phone Number (10 Digits) *:");
        lblPhone.getStyleClass().add("form-label");
        txtPhone = new TextField();
        txtPhone.setPromptText("e.g. 9876543210");

        // Email Address
        Label lblEmail = new Label("Email Address *:");
        lblEmail.getStyleClass().add("form-label");
        txtEmail = new TextField();
        txtEmail.setPromptText("e.g. rahul@example.com");

        // Plan Selection
        Label lblPlan = new Label("Membership Plan *:");
        lblPlan.getStyleClass().add("form-label");
        cbPlan = new ComboBox<>();
        cbPlan.getItems().addAll(MembershipPlan.values());
        cbPlan.setValue(MembershipPlan.STANDARD);
        cbPlan.setMaxWidth(Double.MAX_VALUE);
        cbPlan.valueProperty().addListener((obs, oldVal, newVal) -> updateCalculations());

        // Plan description preview
        lblPlanFeatureDescription = new Label();
        lblPlanFeatureDescription.setWrapText(true);
        lblPlanFeatureDescription.setStyle("-fx-font-size: 11px; -fx-text-fill: #38BDF8; -fx-padding: 4px 0 0 0;");

        // Duration Selection
        Label lblDur = new Label("Membership Duration *:");
        lblDur.getStyleClass().add("form-label");
        cbDuration = new ComboBox<>();
        cbDuration.getItems().addAll("1 Month", "3 Months (5% OFF)", "6 Months (10% OFF)", "12 Months (20% OFF)");
        cbDuration.setValue("3 Months (5% OFF)");
        cbDuration.setMaxWidth(Double.MAX_VALUE);
        cbDuration.valueProperty().addListener((obs, oldVal, newVal) -> updateCalculations());

        // Start Date
        Label lblStart = new Label("Start Date *:");
        lblStart.getStyleClass().add("form-label");
        dpStartDate = new DatePicker(LocalDate.now());
        dpStartDate.setMaxWidth(Double.MAX_VALUE);
        dpStartDate.valueProperty().addListener((obs, oldVal, newVal) -> updateCalculations());

        // Expiry Date (Auto-calculated)
        Label lblExp = new Label("Calculated Expiry Date:");
        lblExp.getStyleClass().add("form-label");
        txtExpiryDate = new TextField();
        txtExpiryDate.setEditable(false);
        txtExpiryDate.setStyle("-fx-text-fill: #FBBF24; -fx-font-weight: bold;");

        // Personal Trainer Add-On
        Label lblPt = new Label("Add-ons:");
        lblPt.getStyleClass().add("form-label");
        chkPersonalTraining = new CheckBox("Personal Training Add-on (+₹500 / month)");
        chkPersonalTraining.getStyleClass().add("check-box");
        chkPersonalTraining.selectedProperty().addListener((obs, oldVal, newVal) -> updateCalculations());

        // Layout into grid
        grid.add(lblId, 0, 0);
        grid.add(txtMemberId, 1, 0);

        grid.add(lblName, 0, 1);
        grid.add(txtFullName, 1, 1);

        grid.add(lblAge, 0, 2);
        grid.add(txtAge, 1, 2);

        grid.add(lblGender, 0, 3);
        grid.add(cbGender, 1, 3);

        grid.add(lblPhone, 0, 4);
        grid.add(txtPhone, 1, 4);

        grid.add(lblEmail, 0, 5);
        grid.add(txtEmail, 1, 5);

        grid.add(lblPlan, 0, 6);
        VBox planBox = new VBox(4, cbPlan, lblPlanFeatureDescription);
        grid.add(planBox, 1, 6);

        grid.add(lblDur, 0, 7);
        grid.add(cbDuration, 1, 7);

        grid.add(lblStart, 0, 8);
        grid.add(dpStartDate, 1, 8);

        grid.add(lblExp, 0, 9);
        grid.add(txtExpiryDate, 1, 9);

        grid.add(lblPt, 0, 10);
        grid.add(chkPersonalTraining, 1, 10);

        GridPane.setHgrow(txtMemberId, Priority.ALWAYS);
        GridPane.setHgrow(txtFullName, Priority.ALWAYS);
        GridPane.setHgrow(planBox, Priority.ALWAYS);

        // Action Buttons Row
        HBox buttonBar = new HBox(14);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        buttonBar.setPadding(new Insets(10, 0, 0, 0));

        Button btnClear = new Button("Clear / Reset");
        btnClear.getStyleClass().add("btn-secondary");
        btnClear.setOnAction(e -> resetForm());
        setupHover(btnClear);

        Button btnRegister = new Button("✓ Complete Registration");
        btnRegister.getStyleClass().add("btn-primary");
        btnRegister.setOnAction(e -> handleRegistration());
        setupHover(btnRegister);

        buttonBar.getChildren().addAll(btnClear, btnRegister);

        card.getChildren().addAll(grid, buttonBar);
        return card;
    }

    private VBox createFeeSummaryCard() {
        VBox card = new VBox(14);
        card.getStyleClass().addAll("card");
        card.setStyle(card.getStyle() + "; -fx-border-color: #00FF87;");

        Label heading = new Label("🧾 REAL-TIME FEE CALCULATOR");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");

        Label note = new Label("Fee updates automatically as plan, duration, and add-on selections change.");
        note.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");
        note.setWrapText(true);

        VBox breakdownBox = new VBox(10);
        breakdownBox.getStyleClass().add("receipt-box");

        lblSummaryPlan = new Label("Standard");
        lblSummaryMonthlyRate = new Label("₹1,000 / month");
        lblSummaryDuration = new Label("3 Months");
        lblSummaryGross = new Label("₹3,000");
        lblSummaryPt = new Label("₹0");
        lblSummaryDiscount = new Label("5% (-₹150)");
        lblSummaryFinalTotal = new Label("₹2,850");
        lblSummaryFinalTotal.getStyleClass().add("receipt-total");

        breakdownBox.getChildren().addAll(
                createReceiptRow("Selected Plan:", lblSummaryPlan),
                createReceiptRow("Monthly Rate:", lblSummaryMonthlyRate),
                createReceiptRow("Duration:", lblSummaryDuration),
                createReceiptRow("Personal Training:", lblSummaryPt),
                createReceiptRow("Gross Subtotal:", lblSummaryGross),
                createReceiptRow("Duration Discount:", lblSummaryDiscount),
                new Label("─────────────────────────") {{
                    setStyle("-fx-text-fill: #334155; -fx-font-size: 11px;");
                }},
                createReceiptRow("FINAL PAYABLE:", lblSummaryFinalTotal)
        );

        // Security / Money-back reassurance badge
        VBox footerNote = new VBox(6);
        footerNote.setStyle("-fx-background-color: #0B1329; -fx-padding: 10px; -fx-background-radius: 6px;");
        Label perk1 = new Label("✔ Instant membership card activation");
        perk1.setStyle("-fx-font-size: 11px; -fx-text-fill: #34D399;");
        Label perk2 = new Label("✔ Inclusive of all gym facilities & taxes");
        perk2.setStyle("-fx-font-size: 11px; -fx-text-fill: #34D399;");
        footerNote.getChildren().addAll(perk1, perk2);

        card.getChildren().addAll(heading, note, breakdownBox, footerNote);
        return card;
    }

    private HBox createReceiptRow(String labelText, Label valueLabel) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        HBox.setHgrow(lbl, Priority.ALWAYS);

        valueLabel.setStyle(valueLabel.getStyle() + "; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        row.getChildren().addAll(lbl, valueLabel);
        return row;
    }

    private int getSelectedDurationMonths() {
        String durText = cbDuration.getValue();
        if (durText == null) return 1;
        if (durText.startsWith("12")) return 12;
        if (durText.startsWith("6")) return 6;
        if (durText.startsWith("3")) return 3;
        return 1;
    }

    private void updateCalculations() {
        MembershipPlan plan = cbPlan.getValue() != null ? cbPlan.getValue() : MembershipPlan.BASIC;
        int durationMonths = getSelectedDurationMonths();
        boolean pt = chkPersonalTraining.isSelected();

        // Update plan feature hint
        lblPlanFeatureDescription.setText(plan.getDescription());

        // Update expiry date
        LocalDate start = (dpStartDate.getValue() != null) ? dpStartDate.getValue() : LocalDate.now();
        LocalDate expiry = start.plusMonths(durationMonths);
        txtExpiryDate.setText(expiry.toString());

        // Calculate fees
        FeeBreakdown fee = FeeCalculator.calculate(plan, durationMonths, pt);

        lblSummaryPlan.setText(plan.getDisplayName());
        lblSummaryMonthlyRate.setText("₹" + String.format("%,.0f", plan.getMonthlyPrice()) + " / mo");
        lblSummaryDuration.setText(durationMonths + (durationMonths == 1 ? " Month" : " Months"));
        lblSummaryPt.setText(pt ? ("+₹" + String.format("%,.0f", fee.getPtSubtotal())) : "₹0 (None)");
        lblSummaryGross.setText(fee.getFormattedGrossSubtotal());
        lblSummaryDiscount.setText(fee.getFormattedDiscount());
        lblSummaryFinalTotal.setText(fee.getFormattedFinalTotal());
    }

    private void handleRegistration() {
        // 1. Validation
        String name = txtFullName.getText().trim();
        if (name.isEmpty()) {
            AlertUtil.showError("Validation Error", "Missing Member Name", "Please enter the member's full name.");
            txtFullName.requestFocus();
            return;
        }

        String ageStr = txtAge.getText().trim();
        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 12 || age > 100) {
                AlertUtil.showError("Validation Error", "Invalid Age", "Member age must be between 12 and 100 years.");
                txtAge.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Validation Error", "Invalid Age Format", "Please enter a valid numeric age.");
            txtAge.requestFocus();
            return;
        }

        String gender = cbGender.getValue();
        if (gender == null || gender.isEmpty()) {
            gender = "Male";
        }

        String phone = txtPhone.getText().trim();
        if (!phone.matches("^\\d{10}$")) {
            AlertUtil.showError("Validation Error", "Invalid Phone Number", "Phone number must be exactly 10 digits (e.g. 9876543210).");
            txtPhone.requestFocus();
            return;
        }

        String email = txtEmail.getText().trim();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            AlertUtil.showError("Validation Error", "Invalid Email Address", "Please provide a valid email format (e.g. member@example.com).");
            txtEmail.requestFocus();
            return;
        }

        MembershipPlan plan = cbPlan.getValue();
        int duration = getSelectedDurationMonths();
        boolean pt = chkPersonalTraining.isSelected();
        LocalDate startDate = (dpStartDate.getValue() != null) ? dpStartDate.getValue() : LocalDate.now();
        LocalDate expiryDate = startDate.plusMonths(duration);

        FeeBreakdown fee = FeeCalculator.calculate(plan, duration, pt);
        String memberId = txtMemberId.getText();

        // 2. Create Member
        Member member = new Member(
                memberId,
                name,
                age,
                gender,
                phone,
                email,
                plan,
                duration,
                pt,
                startDate,
                expiryDate,
                fee.getFinalTotal()
        );

        // 3. Save to storage
        storageService.addMember(member);

        // 4. Formatted Registration Confirmation Receipt
        String receipt = String.format(
                "=========================================\n" +
                "       IRONPULSE GYM OFFICIAL PASS       \n" +
                "=========================================\n" +
                "Member ID       : %s\n" +
                "Full Name       : %s\n" +
                "Age / Gender    : %d / %s\n" +
                "Contact         : %s | %s\n" +
                "Membership Plan : %s (₹%,.0f/mo)\n" +
                "Duration        : %d Month(s)\n" +
                "Personal Trainer: %s\n" +
                "Valid From      : %s\n" +
                "Valid Until     : %s\n" +
                "Gross Total     : %s\n" +
                "Duration Discount: %s\n" +
                "-----------------------------------------\n" +
                "TOTAL AMOUNT PAID: %s\n" +
                "=========================================\n" +
                "Registration successful and persisted to storage!",
                memberId, name, age, gender, phone, email,
                plan.getDisplayName(), plan.getMonthlyPrice(),
                duration, (pt ? "Enrolled (+₹500/mo)" : "None"),
                startDate, expiryDate,
                fee.getFormattedGrossSubtotal(), fee.getFormattedDiscount(),
                fee.getFormattedFinalTotal()
        );

        AlertUtil.showInfo("Registration Successful", "Member Successfully Enrolled!", receipt);

        if (onMemberRegisteredCallback != null) {
            onMemberRegisteredCallback.run();
        }

        resetForm();
    }

    public void resetForm() {
        txtMemberId.setText(storageService.generateNextMemberId());
        txtFullName.clear();
        txtAge.clear();
        cbGender.setValue("Male");
        txtPhone.clear();
        txtEmail.clear();
        cbPlan.setValue(MembershipPlan.STANDARD);
        cbDuration.setValue("3 Months (5% OFF)");
        dpStartDate.setValue(LocalDate.now());
        chkPersonalTraining.setSelected(false);

        updateCalculations();
    }

    public void prefillWithPlanAndDuration(MembershipPlan plan, int durationMonths, boolean pt) {
        cbPlan.setValue(plan);
        if (durationMonths == 1) cbDuration.setValue("1 Month");
        else if (durationMonths == 3) cbDuration.setValue("3 Months (5% OFF)");
        else if (durationMonths == 6) cbDuration.setValue("6 Months (10% OFF)");
        else if (durationMonths == 12) cbDuration.setValue("12 Months (20% OFF)");
        chkPersonalTraining.setSelected(pt);
        updateCalculations();
    }

    private void setupHover(Button btn) {
        btn.setOnMouseEntered(e -> btn.setScaleX(1.03));
        btn.setOnMouseExited(e -> btn.setScaleX(1.0));
    }
}
