package com.gym.ui;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;
import com.gym.service.FeeCalculator;
import com.gym.service.FeeCalculator.FeeBreakdown;
import com.gym.service.MemberStorageService;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Member Management view offering live search, status filtering, details preview,
 * editing, and deletion with confirmation dialogs.
 */
public class MemberManagementView extends VBox {

    private final MemberStorageService storageService;
    private final Runnable onDataChangedCallback;

    private TableView<Member> table;
    private TextField txtSearch;
    private ComboBox<String> cbStatusFilter;
    private ComboBox<String> cbPlanFilter;

    // Selected member detail card
    private VBox detailCard;
    private Label lblDetailId;
    private Label lblDetailName;
    private Label lblDetailStatus;
    private Label lblDetailPlan;
    private Label lblDetailDuration;
    private Label lblDetailPhone;
    private Label lblDetailEmail;
    private Label lblDetailAgeGender;
    private Label lblDetailStart;
    private Label lblDetailExpiry;
    private Label lblDetailPt;
    private Label lblDetailFee;
    private Label lblDetailDays;

    public MemberManagementView(MemberStorageService storageService, Runnable onDataChangedCallback) {
        this.storageService = storageService;
        this.onDataChangedCallback = onDataChangedCallback;

        setSpacing(18);
        setPadding(new Insets(24));
        getStyleClass().add("management-view");

        initUI();
        refreshTable();
    }

    private void initUI() {
        // Top Header
        VBox titleBox = new VBox(4);
        Label title = new Label("Member Directory & Records Management");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");
        Label subtitle = new Label("Search, filter, view comprehensive profiles, modify subscriptions, or remove accounts.");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        titleBox.getChildren().addAll(title, subtitle);

        // Filter / Search Toolbar
        HBox filterBar = createFilterBar();

        // Main Horizontal Split: Left Table, Right Profile Card
        HBox contentBox = new HBox(16);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        VBox tableBox = createTableBox();
        HBox.setHgrow(tableBox, Priority.ALWAYS);

        detailCard = createDetailCard();
        detailCard.setPrefWidth(320);
        detailCard.setMinWidth(300);

        contentBox.getChildren().addAll(tableBox, detailCard);

        getChildren().addAll(titleBox, filterBar, contentBox);
    }

    private HBox createFilterBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("card");
        bar.setPadding(new Insets(12, 16, 12, 16));

        // Search Input
        txtSearch = new TextField();
        txtSearch.setPromptText("🔍 Search by Name, Member ID, Phone, or Email...");
        txtSearch.setPrefWidth(300);
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> refreshTable());
        HBox.setHgrow(txtSearch, Priority.ALWAYS);

        // Status Filter
        cbStatusFilter = new ComboBox<>();
        cbStatusFilter.getItems().addAll("All Statuses", "Active Only", "Expired Only");
        cbStatusFilter.setValue("All Statuses");
        cbStatusFilter.valueProperty().addListener((obs, oldVal, newVal) -> refreshTable());

        // Plan Filter
        cbPlanFilter = new ComboBox<>();
        cbPlanFilter.getItems().addAll("All Plans", "Basic", "Standard", "Premium");
        cbPlanFilter.setValue("All Plans");
        cbPlanFilter.valueProperty().addListener((obs, oldVal, newVal) -> refreshTable());

        // Reset Filter button
        Button btnResetFilter = new Button("Clear Filters");
        btnResetFilter.getStyleClass().add("btn-secondary");
        btnResetFilter.setOnAction(e -> {
            txtSearch.clear();
            cbStatusFilter.setValue("All Statuses");
            cbPlanFilter.setValue("All Plans");
            refreshTable();
        });
        setupHover(btnResetFilter);

        bar.getChildren().addAll(txtSearch, cbStatusFilter, cbPlanFilter, btnResetFilter);
        return bar;
    }

    private VBox createTableBox() {
        VBox box = new VBox(12);
        VBox.setVgrow(box, Priority.ALWAYS);

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Member, String> colId = new TableColumn<>("MEMBER ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        colId.setPrefWidth(90);

        TableColumn<Member, String> colName = new TableColumn<>("FULL NAME");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(140);

        TableColumn<Member, String> colPlan = new TableColumn<>("PLAN");
        colPlan.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPlan().getDisplayName()));
        colPlan.setPrefWidth(85);

        TableColumn<Member, String> colDuration = new TableColumn<>("DURATION");
        colDuration.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDurationText()));
        colDuration.setPrefWidth(90);

        TableColumn<Member, String> colPhone = new TableColumn<>("PHONE");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPhone.setPrefWidth(100);

        TableColumn<Member, String> colExpiry = new TableColumn<>("EXPIRY DATE");
        colExpiry.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getExpiryDate() != null ? cellData.getValue().getExpiryDate().toString() : "-"));
        colExpiry.setPrefWidth(95);

        TableColumn<Member, String> colStatus = new TableColumn<>("STATUS");
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));
        colStatus.setCellFactory(col -> new TableCell<>() {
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
        colStatus.setPrefWidth(90);

        TableColumn<Member, String> colFee = new TableColumn<>("TOTAL FEE");
        colFee.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFormattedFee()));
        colFee.setPrefWidth(90);

        table.getColumns().addAll(colId, colName, colPlan, colDuration, colPhone, colExpiry, colStatus, colFee);

        // Row Selection listener -> Updates details card
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selectedMember) -> {
            updateDetailCard(selectedMember);
        });

        // Bottom Action Button bar
        HBox actionsBar = new HBox(12);
        actionsBar.setAlignment(Pos.CENTER_LEFT);

        Button btnEdit = new Button("✏️ Edit Selected");
        btnEdit.getStyleClass().add("btn-secondary");
        btnEdit.setOnAction(e -> handleEditSelected());
        setupHover(btnEdit);

        Button btnDelete = new Button("🗑 Delete Member");
        btnDelete.getStyleClass().add("btn-danger");
        btnDelete.setOnAction(e -> handleDeleteSelected());
        setupHover(btnDelete);

        Button btnRefresh = new Button("🔄 Refresh List");
        btnRefresh.getStyleClass().add("btn-outline");
        btnRefresh.setOnAction(e -> refreshTable());
        setupHover(btnRefresh);

        actionsBar.getChildren().addAll(btnEdit, btnDelete, btnRefresh);

        box.getChildren().addAll(table, actionsBar);
        return box;
    }

    private VBox createDetailCard() {
        VBox card = new VBox(12);
        card.getStyleClass().addAll("card");

        Label heading = new Label("👤 MEMBER PROFILE SUMMARY");
        heading.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");

        lblDetailId = new Label("No Member Selected");
        lblDetailId.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

        lblDetailName = new Label("Select a member row");
        lblDetailName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

        lblDetailStatus = new Label("STATUS: -");

        VBox infoBox = new VBox(8);
        infoBox.getStyleClass().add("receipt-box");

        lblDetailAgeGender = new Label("-");
        lblDetailPhone = new Label("-");
        lblDetailEmail = new Label("-");
        lblDetailPlan = new Label("-");
        lblDetailDuration = new Label("-");
        lblDetailPt = new Label("-");
        lblDetailStart = new Label("-");
        lblDetailExpiry = new Label("-");
        lblDetailDays = new Label("-");
        lblDetailFee = new Label("-");

        infoBox.getChildren().addAll(
                createProfileRow("Demographics:", lblDetailAgeGender),
                createProfileRow("Phone:", lblDetailPhone),
                createProfileRow("Email:", lblDetailEmail),
                createProfileRow("Plan Tier:", lblDetailPlan),
                createProfileRow("Duration:", lblDetailDuration),
                createProfileRow("Trainer Add-on:", lblDetailPt),
                createProfileRow("Start Date:", lblDetailStart),
                createProfileRow("Expiry Date:", lblDetailExpiry),
                createProfileRow("Pass Balance:", lblDetailDays),
                new Label("─────────────────────────") {{
                    setStyle("-fx-text-fill: #334155; -fx-font-size: 10px;");
                }},
                createProfileRow("Total Paid:", lblDetailFee)
        );

        card.getChildren().addAll(heading, lblDetailId, lblDetailName, lblDetailStatus, infoBox);
        return card;
    }

    private HBox createProfileRow(String label, Label valueLabel) {
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");
        HBox.setHgrow(lbl, Priority.ALWAYS);

        valueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        row.getChildren().addAll(lbl, valueLabel);
        return row;
    }

    private void updateDetailCard(Member m) {
        if (m == null) {
            lblDetailId.setText("No Member Selected");
            lblDetailName.setText("Select a row in the table");
            lblDetailStatus.setText("STATUS: -");
            lblDetailAgeGender.setText("-");
            lblDetailPhone.setText("-");
            lblDetailEmail.setText("-");
            lblDetailPlan.setText("-");
            lblDetailDuration.setText("-");
            lblDetailPt.setText("-");
            lblDetailStart.setText("-");
            lblDetailExpiry.setText("-");
            lblDetailDays.setText("-");
            lblDetailFee.setText("-");
            return;
        }

        lblDetailId.setText("ID: " + m.getMemberId());
        lblDetailName.setText(m.getFullName());

        if (m.isActive()) {
            lblDetailStatus.setText("● ACTIVE MEMBERSHIP");
            lblDetailStatus.setStyle("-fx-text-fill: #00FF87; -fx-font-weight: bold; -fx-font-size: 12px;");
        } else {
            lblDetailStatus.setText("● EXPIRED MEMBERSHIP");
            lblDetailStatus.setStyle("-fx-text-fill: #F87171; -fx-font-weight: bold; -fx-font-size: 12px;");
        }

        lblDetailAgeGender.setText(m.getAge() + " yrs / " + m.getGender());
        lblDetailPhone.setText(m.getPhone());
        lblDetailEmail.setText(m.getEmail());
        lblDetailPlan.setText(m.getPlan().getDisplayName());
        lblDetailDuration.setText(m.getDurationText());
        lblDetailPt.setText(m.getPersonalTrainingText());
        lblDetailStart.setText(m.getStartDate() != null ? m.getStartDate().toString() : "N/A");
        lblDetailExpiry.setText(m.getExpiryDate() != null ? m.getExpiryDate().toString() : "N/A");

        if (m.isActive()) {
            lblDetailDays.setText(m.getDaysRemaining() + " days remaining");
            lblDetailDays.setStyle("-fx-text-fill: #38BDF8; -fx-font-weight: bold;");
        } else {
            lblDetailDays.setText("Expired");
            lblDetailDays.setStyle("-fx-text-fill: #F87171; -fx-font-weight: bold;");
        }

        lblDetailFee.setText(m.getFormattedFee());
        lblDetailFee.setStyle("-fx-text-fill: #00FF87; -fx-font-size: 15px; -fx-font-weight: bold;");
    }

    public void refreshTable() {
        String query = txtSearch.getText();
        String statusFilter = cbStatusFilter.getValue();
        if ("Active Only".equals(statusFilter)) statusFilter = "ACTIVE";
        else if ("Expired Only".equals(statusFilter)) statusFilter = "EXPIRED";
        else statusFilter = "ALL";

        String planVal = cbPlanFilter.getValue();
        MembershipPlan planFilter = null;
        if ("Basic".equalsIgnoreCase(planVal)) planFilter = MembershipPlan.BASIC;
        else if ("Standard".equalsIgnoreCase(planVal)) planFilter = MembershipPlan.STANDARD;
        else if ("Premium".equalsIgnoreCase(planVal)) planFilter = MembershipPlan.PREMIUM;

        List<Member> results = storageService.searchMembers(query, statusFilter, planFilter);
        table.getItems().setAll(results);

        if (!table.getItems().isEmpty()) {
            if (table.getSelectionModel().getSelectedItem() == null) {
                table.getSelectionModel().selectFirst();
            }
        } else {
            updateDetailCard(null);
        }
    }

    private void handleDeleteSelected() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Member Selected", "Please select a member to delete",
                    "Click on a row in the table, then click Delete.");
            return;
        }

        boolean confirmed = AlertUtil.showConfirmation(
                "Confirm Deletion",
                "Delete Member: " + selected.getFullName() + " (" + selected.getMemberId() + ")",
                "Are you sure you want to permanently delete this member record? This action cannot be undone."
        );

        if (confirmed) {
            storageService.deleteMember(selected.getMemberId());
            refreshTable();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            AlertUtil.showInfo("Member Deleted", "Success", "Member " + selected.getFullName() + " has been removed.");
        }
    }

    private void handleEditSelected() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("No Member Selected", "Please select a member to edit",
                    "Click on a row in the table, then click Edit.");
            return;
        }

        // Show Edit Dialog
        showEditDialog(selected);
    }

    private void showEditDialog(Member member) {
        Dialog<Member> dialog = new Dialog<>();
        dialog.setTitle("Edit Member Profile");
        dialog.setHeaderText("Modifying Member: " + member.getMemberId());

        // Styling dialog
        dialog.getDialogPane().setStyle("-fx-background-color: #161F36; -fx-border-color: #2A3756; -fx-border-radius: 8px;");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField txtName = new TextField(member.getFullName());
        TextField txtAge = new TextField(String.valueOf(member.getAge()));
        ComboBox<String> cbGender = new ComboBox<>();
        cbGender.getItems().addAll("Male", "Female", "Other");
        cbGender.setValue(member.getGender());

        TextField txtPhone = new TextField(member.getPhone());
        TextField txtEmail = new TextField(member.getEmail());

        ComboBox<MembershipPlan> cbPlan = new ComboBox<>();
        cbPlan.getItems().addAll(MembershipPlan.values());
        cbPlan.setValue(member.getPlan());

        ComboBox<String> cbDuration = new ComboBox<>();
        cbDuration.getItems().addAll("1 Month", "3 Months", "6 Months", "12 Months");
        cbDuration.setValue(member.getDurationMonths() + (member.getDurationMonths() == 1 ? " Month" : " Months"));

        CheckBox chkPt = new CheckBox("Personal Training Add-on (+₹500/mo)");
        chkPt.setSelected(member.isPersonalTraining());

        DatePicker dpStart = new DatePicker(member.getStartDate() != null ? member.getStartDate() : LocalDate.now());
        Label lblFee = new Label("Recalculated Fee: " + member.getFormattedFee());
        lblFee.setStyle("-fx-text-fill: #00FF87; -fx-font-weight: bold;");

        // Helper to update recalculated fee live in dialog
        Runnable updateDialogFee = () -> {
            int dur = 1;
            String dStr = cbDuration.getValue();
            if (dStr != null) {
                if (dStr.startsWith("12")) dur = 12;
                else if (dStr.startsWith("6")) dur = 6;
                else if (dStr.startsWith("3")) dur = 3;
            }
            FeeBreakdown breakdown = FeeCalculator.calculate(cbPlan.getValue(), dur, chkPt.isSelected());
            lblFee.setText("Recalculated Fee: " + breakdown.getFormattedFinalTotal());
        };

        cbPlan.setOnAction(e -> updateDialogFee.run());
        cbDuration.setOnAction(e -> updateDialogFee.run());
        chkPt.setOnAction(e -> updateDialogFee.run());

        grid.add(new Label("Full Name:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 0);
        grid.add(txtName, 1, 0);

        grid.add(new Label("Age:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 1);
        grid.add(txtAge, 1, 1);

        grid.add(new Label("Gender:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 2);
        grid.add(cbGender, 1, 2);

        grid.add(new Label("Phone:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 3);
        grid.add(txtPhone, 1, 3);

        grid.add(new Label("Email:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 4);
        grid.add(txtEmail, 1, 4);

        grid.add(new Label("Plan:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 5);
        grid.add(cbPlan, 1, 5);

        grid.add(new Label("Duration:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 6);
        grid.add(cbDuration, 1, 6);

        grid.add(new Label("Start Date:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 7);
        grid.add(dpStart, 1, 7);

        grid.add(new Label("Add-ons:") {{ setStyle("-fx-text-fill: #CBD5E1;"); }}, 0, 8);
        grid.add(chkPt, 1, 8);

        grid.add(lblFee, 1, 9);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    String name = txtName.getText().trim();
                    if (name.isEmpty()) throw new IllegalArgumentException("Name cannot be empty");

                    int age = Integer.parseInt(txtAge.getText().trim());
                    if (age < 12 || age > 100) throw new IllegalArgumentException("Age must be 12-100");

                    String phone = txtPhone.getText().trim();
                    if (!phone.matches("^\\d{10}$")) throw new IllegalArgumentException("Phone must be 10 digits");

                    String email = txtEmail.getText().trim();
                    if (!email.contains("@")) throw new IllegalArgumentException("Invalid email format");

                    int dur = 1;
                    String dStr = cbDuration.getValue();
                    if (dStr != null) {
                        if (dStr.startsWith("12")) dur = 12;
                        else if (dStr.startsWith("6")) dur = 6;
                        else if (dStr.startsWith("3")) dur = 3;
                    }

                    boolean pt = chkPt.isSelected();
                    LocalDate start = (dpStart.getValue() != null) ? dpStart.getValue() : LocalDate.now();
                    LocalDate expiry = start.plusMonths(dur);
                    FeeBreakdown breakdown = FeeCalculator.calculate(cbPlan.getValue(), dur, pt);

                    member.setFullName(name);
                    member.setAge(age);
                    member.setGender(cbGender.getValue());
                    member.setPhone(phone);
                    member.setEmail(email);
                    member.setPlan(cbPlan.getValue());
                    member.setDurationMonths(dur);
                    member.setPersonalTraining(pt);
                    member.setStartDate(start);
                    member.setExpiryDate(expiry);
                    member.setTotalFee(breakdown.getFinalTotal());

                    return member;
                } catch (Exception ex) {
                    AlertUtil.showError("Validation Error", "Invalid Edit Inputs", ex.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Member> result = dialog.showAndWait();
        result.ifPresent(updated -> {
            storageService.updateMember(updated);
            refreshTable();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            AlertUtil.showInfo("Update Successful", "Member Record Updated",
                    "Changes for " + updated.getFullName() + " have been saved.");
        });
    }

    private void setupHover(Button btn) {
        btn.setOnMouseEntered(e -> btn.setScaleX(1.03));
        btn.setOnMouseExited(e -> btn.setScaleX(1.0));
    }
}
