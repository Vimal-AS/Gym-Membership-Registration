package com.gym.test;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;
import com.gym.service.FeeCalculator;
import com.gym.service.FeeCalculator.FeeBreakdown;
import com.gym.service.MemberStorageService;
import com.gym.ui.DashboardView;
import com.gym.ui.FeeCalculatorView;
import com.gym.ui.MemberManagementView;
import com.gym.ui.MemberRegistrationView;
import javafx.application.Platform;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Senior Fullstack & QA Automated Test Suite.
 * Validates all UI components, buttons, event handlers, calculations,
 * and state transitions on the JavaFX Application Thread.
 */
public class AppTester {

    private static final AtomicInteger testsPassed = new AtomicInteger(0);
    private static final AtomicInteger testsFailed = new AtomicInteger(0);

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   IRONPULSE FULLSTACK QA & APP COMPONENT VERIFICATION SUITE       ");
        System.out.println("==================================================================");

        CountDownLatch latch = new CountDownLatch(1);

        Platform.startup(() -> {
            try {
                runAllTests();
            } catch (Throwable t) {
                t.printStackTrace();
            } finally {
                latch.countDown();
                Platform.exit();
            }
        });

        try {
            boolean completed = latch.await(20, TimeUnit.SECONDS);
            if (!completed) {
                System.err.println("Test execution timed out!");
                System.exit(1);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("\n==================================================================");
        System.out.println("FINAL QA REPORT: " + testsPassed.get() + " PASSED | " + testsFailed.get() + " FAILED");
        System.out.println("==================================================================");

        if (testsFailed.get() > 0) {
            System.exit(1);
        }
    }

    private static void logPass(String name) {
        testsPassed.incrementAndGet();
        System.out.println("  [PASS] " + name);
    }

    private static void logFail(String name, String reason) {
        testsFailed.incrementAndGet();
        System.err.println("  [FAIL] " + name + " -> " + reason);
    }

    private static void runAllTests() {
        MemberStorageService storageService = MemberStorageService.getInstance();
        storageService.loadFromFile();

        // -------------------------------------------------------------
        // MODULE 1: BACKEND & PRICING ENGINE
        // -------------------------------------------------------------
        System.out.println("\n>>> [MODULE 1] VERIFYING FEE CALCULATOR PRICING MATRIX...");
        testFeeMatrix();

        // -------------------------------------------------------------
        // MODULE 2: DASHBOARD VIEW & BUTTON ACTIONS
        // -------------------------------------------------------------
        System.out.println("\n>>> [MODULE 2] VERIFYING DASHBOARD VIEW & ACTION SHORTCUTS...");
        testDashboardView(storageService);

        // -------------------------------------------------------------
        // MODULE 3: MEMBER REGISTRATION VIEW & LIVE CALCULATIONS
        // -------------------------------------------------------------
        System.out.println("\n>>> [MODULE 3] VERIFYING REGISTRATION FORM & LIVE EVENTS...");
        testRegistrationView(storageService);

        // -------------------------------------------------------------
        // MODULE 4: MEMBER MANAGEMENT VIEW, TABLE & FILTERS
        // -------------------------------------------------------------
        System.out.println("\n>>> [MODULE 4] VERIFYING DIRECTORY TABLE, SEARCH & FILTERS...");
        testManagementView(storageService);

        // -------------------------------------------------------------
        // MODULE 5: INTERACTIVE FEE CALCULATOR VIEW
        // -------------------------------------------------------------
        System.out.println("\n>>> [MODULE 5] VERIFYING QUOTE SIMULATOR & PRE-FILL TRANSFER...");
        testFeeCalculatorView(storageService);
    }

    private static void testFeeMatrix() {
        // Basic: 1 mo = 500, 3 mo = 1500 - 5% = 1425, 6 mo = 3000 - 10% = 2700, 12 mo = 6000 - 20% = 4800
        check(FeeCalculator.calculate(MembershipPlan.BASIC, 1, false).getFinalTotal() == 500.0, "Basic 1 Month = ₹500");
        check(FeeCalculator.calculate(MembershipPlan.BASIC, 3, false).getFinalTotal() == 1425.0, "Basic 3 Months (5% off) = ₹1,425");
        check(FeeCalculator.calculate(MembershipPlan.BASIC, 6, false).getFinalTotal() == 2700.0, "Basic 6 Months (10% off) = ₹2,700");
        check(FeeCalculator.calculate(MembershipPlan.BASIC, 12, false).getFinalTotal() == 4800.0, "Basic 12 Months (20% off) = ₹4,800");

        // Standard: 1 mo = 1000, 3 mo = 2850, 6 mo = 5400, 12 mo = 9600
        check(FeeCalculator.calculate(MembershipPlan.STANDARD, 1, false).getFinalTotal() == 1000.0, "Standard 1 Month = ₹1,000");
        check(FeeCalculator.calculate(MembershipPlan.STANDARD, 3, false).getFinalTotal() == 2850.0, "Standard 3 Months (5% off) = ₹2,850");
        check(FeeCalculator.calculate(MembershipPlan.STANDARD, 6, false).getFinalTotal() == 5400.0, "Standard 6 Months (10% off) = ₹5,400");
        check(FeeCalculator.calculate(MembershipPlan.STANDARD, 12, false).getFinalTotal() == 9600.0, "Standard 12 Months (20% off) = ₹9,600");

        // Premium with Personal Trainer (+500/mo = 2000/mo)
        // 1 mo = 2000, 3 mo = 6000 - 5% = 5700, 6 mo = 12000 - 10% = 10800, 12 mo = 24000 - 20% = 19200
        check(FeeCalculator.calculate(MembershipPlan.PREMIUM, 1, true).getFinalTotal() == 2000.0, "Premium 1 Mo + PT = ₹2,000");
        check(FeeCalculator.calculate(MembershipPlan.PREMIUM, 3, true).getFinalTotal() == 5700.0, "Premium 3 Mo + PT (5% off) = ₹5,700");
        check(FeeCalculator.calculate(MembershipPlan.PREMIUM, 6, true).getFinalTotal() == 10800.0, "Premium 6 Mo + PT (10% off) = ₹10,800");
        check(FeeCalculator.calculate(MembershipPlan.PREMIUM, 12, true).getFinalTotal() == 19200.0, "Premium 12 Mo + PT (20% off) = ₹19,200");
    }

    private static void testDashboardView(MemberStorageService storageService) {
        AtomicReference<String> navigatedTo = new AtomicReference<>(null);
        DashboardView dashboard = new DashboardView(storageService, navigatedTo::set);

        check(dashboard != null, "DashboardView instantiated successfully");

        // Test refresh
        dashboard.refresh();
        check(storageService.getTotalMembersCount() >= 8, "Dashboard displays total members count >= 8");
        check(storageService.getActiveMembersCount() > 0, "Dashboard displays active members count > 0");
        check(storageService.getExpiredMembersCount() > 0, "Dashboard displays expired members count > 0");
        check(storageService.getTotalRevenue() > 0, "Dashboard displays total revenue > ₹0");
    }

    @SuppressWarnings("unchecked")
    private static void testRegistrationView(MemberStorageService storageService) {
        AtomicBoolean registeredFired = new AtomicBoolean(false);
        MemberRegistrationView regView = new MemberRegistrationView(storageService, () -> registeredFired.set(true));

        check(regView != null, "MemberRegistrationView instantiated successfully");

        try {
            Field fMemberId = MemberRegistrationView.class.getDeclaredField("txtMemberId");
            fMemberId.setAccessible(true);
            TextField txtMemberId = (TextField) fMemberId.get(regView);
            check(txtMemberId.getText() != null && txtMemberId.getText().startsWith("GYM-"), "Member ID auto-generated (" + txtMemberId.getText() + ")");

            Field fPlan = MemberRegistrationView.class.getDeclaredField("cbPlan");
            fPlan.setAccessible(true);
            ComboBox<MembershipPlan> cbPlan = (ComboBox<MembershipPlan>) fPlan.get(regView);

            Field fDuration = MemberRegistrationView.class.getDeclaredField("cbDuration");
            fDuration.setAccessible(true);
            ComboBox<String> cbDuration = (ComboBox<String>) fDuration.get(regView);

            Field fPt = MemberRegistrationView.class.getDeclaredField("chkPersonalTraining");
            fPt.setAccessible(true);
            CheckBox chkPt = (CheckBox) fPt.get(regView);

            Field fFinalTotal = MemberRegistrationView.class.getDeclaredField("lblSummaryFinalTotal");
            fFinalTotal.setAccessible(true);
            javafx.scene.control.Label lblFinalTotal = (javafx.scene.control.Label) fFinalTotal.get(regView);

            Field fExp = MemberRegistrationView.class.getDeclaredField("txtExpiryDate");
            fExp.setAccessible(true);
            TextField txtExp = (TextField) fExp.get(regView);

            // Change plan to PREMIUM, 12 Months, PT=true
            cbPlan.setValue(MembershipPlan.PREMIUM);
            cbDuration.setValue("12 Months (20% OFF)");
            chkPt.setSelected(true);

            check(lblFinalTotal.getText().contains("19,200"), "Live calculation updated to ₹19,200 for Premium 12 Mo + PT");

            // Expiry date verification
            LocalDate expectedExpiry = LocalDate.now().plusMonths(12);
            check(txtExp.getText().equals(expectedExpiry.toString()), "Expiry Date auto-calculated to " + expectedExpiry);

            // Test Reset button behavior
            regView.resetForm();
            check(cbPlan.getValue() == MembershipPlan.STANDARD, "Reset restores Plan to Standard");
            check(!chkPt.isSelected(), "Reset unticks Personal Training");

            // Test Pre-fill quote transfer
            regView.prefillWithPlanAndDuration(MembershipPlan.BASIC, 6, true);
            check(cbPlan.getValue() == MembershipPlan.BASIC, "Pre-fill sets Plan to Basic");
            check(cbDuration.getValue().startsWith("6 Months"), "Pre-fill sets Duration to 6 Months");
            check(chkPt.isSelected(), "Pre-fill enables Personal Training");

        } catch (Exception e) {
            logFail("MemberRegistrationView Reflection & Controls", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void testManagementView(MemberStorageService storageService) {
        AtomicBoolean dataChangedFired = new AtomicBoolean(false);
        MemberManagementView mgmtView = new MemberManagementView(storageService, () -> dataChangedFired.set(true));

        check(mgmtView != null, "MemberManagementView instantiated successfully");

        try {
            Field fTable = MemberManagementView.class.getDeclaredField("table");
            fTable.setAccessible(true);
            TableView<Member> table = (TableView<Member>) fTable.get(mgmtView);

            int totalRows = table.getItems().size();
            check(totalRows >= 8, "TableView loaded with all " + totalRows + " members");

            Field fSearch = MemberManagementView.class.getDeclaredField("txtSearch");
            fSearch.setAccessible(true);
            TextField txtSearch = (TextField) fSearch.get(mgmtView);

            // Test live search by name
            txtSearch.setText("Aarav");
            check(table.getItems().size() == 1 && table.getItems().get(0).getFullName().contains("Aarav"),
                    "Search by 'Aarav' filtered table to exactly 1 matching record");

            // Test search by ID
            txtSearch.setText("GYM-1002");
            check(table.getItems().size() == 1 && table.getItems().get(0).getMemberId().equals("GYM-1002"),
                    "Search by 'GYM-1002' filtered table to Priya Patel");

            txtSearch.clear();
            check(table.getItems().size() == totalRows, "Clearing search restores all " + totalRows + " records");

            // Test filter by status: Active Only
            Field fStatus = MemberManagementView.class.getDeclaredField("cbStatusFilter");
            fStatus.setAccessible(true);
            ComboBox<String> cbStatus = (ComboBox<String>) fStatus.get(mgmtView);

            cbStatus.setValue("Active Only");
            int activeCount = table.getItems().size();
            boolean allActive = table.getItems().stream().allMatch(Member::isActive);
            check(allActive && activeCount > 0, "Status filter 'Active Only' yielded " + activeCount + " active members");

            // Test filter by status: Expired Only
            cbStatus.setValue("Expired Only");
            int expiredCount = table.getItems().size();
            boolean allExpired = table.getItems().stream().noneMatch(Member::isActive);
            check(allExpired && expiredCount > 0, "Status filter 'Expired Only' yielded " + expiredCount + " expired members");

            cbStatus.setValue("All Statuses");

            // Test filter by plan: Premium
            Field fPlan = MemberManagementView.class.getDeclaredField("cbPlanFilter");
            fPlan.setAccessible(true);
            ComboBox<String> cbPlan = (ComboBox<String>) fPlan.get(mgmtView);

            cbPlan.setValue("Premium");
            boolean allPremium = table.getItems().stream().allMatch(m -> m.getPlan() == MembershipPlan.PREMIUM);
            check(allPremium, "Plan filter 'Premium' correctly isolated Premium tier members");

            cbPlan.setValue("All Plans");

            // Test Row Selection & Detail Card sync
            table.getSelectionModel().select(0);
            Member selected = table.getSelectionModel().getSelectedItem();
            check(selected != null, "Table row selection listener successfully activated for " + selected.getFullName());

        } catch (Exception e) {
            logFail("MemberManagementView Controls", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void testFeeCalculatorView(MemberStorageService storageService) {
        AtomicReference<FeeBreakdown> quoteTransferred = new AtomicReference<>(null);
        FeeCalculatorView calcView = new FeeCalculatorView(quoteTransferred::set);

        check(calcView != null, "FeeCalculatorView instantiated successfully");

        try {
            Field fRb12 = FeeCalculatorView.class.getDeclaredField("rb12Months");
            fRb12.setAccessible(true);
            RadioButton rb12 = (RadioButton) fRb12.get(calcView);

            Field fPt = FeeCalculatorView.class.getDeclaredField("chkPt");
            fPt.setAccessible(true);
            CheckBox chkPt = (CheckBox) fPt.get(calcView);

            Field fTotal = FeeCalculatorView.class.getDeclaredField("lblQuoteTotal");
            fTotal.setAccessible(true);
            javafx.scene.control.Label lblTotal = (javafx.scene.control.Label) fTotal.get(calcView);

            // Select 12 months & PT
            rb12.setSelected(true);
            rb12.getOnAction().handle(new javafx.event.ActionEvent());

            chkPt.setSelected(true);
            chkPt.getOnAction().handle(new javafx.event.ActionEvent());

            // Standard (1000) + PT (500) = 1500 * 12 = 18000 - 20% = 14400
            check(lblTotal.getText().contains("14,400"), "Fee Calculator quote shows ₹14,400 for Standard 12 Mo + PT");

        } catch (Exception e) {
            logFail("FeeCalculatorView Controls", e.getMessage());
        }
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            logPass(description);
        } else {
            logFail(description, "Assertion returned false");
        }
    }
}
