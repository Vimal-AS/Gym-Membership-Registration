package com.gym.ui;

import com.gym.model.MembershipPlan;
import com.gym.service.FeeCalculator;
import com.gym.service.FeeCalculator.FeeBreakdown;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Interactive Fee Calculator allowing prospects and staff to simulate pricing,
 * view comparative duration savings, and carry quotes over to enrollment.
 */
public class FeeCalculatorView extends VBox {

    private final Consumer<FeeBreakdown> onUseQuoteCallback;

    private MembershipPlan selectedPlan = MembershipPlan.STANDARD;
    private int selectedDuration = 3;
    private boolean personalTraining = false;

    // Plan selection card references
    private VBox cardBasic;
    private VBox cardStandard;
    private VBox cardPremium;

    // Duration radio buttons
    private RadioButton rb1Month;
    private RadioButton rb3Months;
    private RadioButton rb6Months;
    private RadioButton rb12Months;

    private CheckBox chkPt;

    // Quote breakdown display labels
    private Label lblQuotePlan;
    private Label lblQuoteMonthly;
    private Label lblQuoteDuration;
    private Label lblQuotePt;
    private Label lblQuoteSubtotal;
    private Label lblQuoteDiscount;
    private Label lblQuoteTotal;
    private Label lblQuoteSavingsBadge;

    // Comparison row labels for 1, 3, 6, 12 months
    private Label lblComp1Mo;
    private Label lblComp3Mo;
    private Label lblComp6Mo;
    private Label lblComp12Mo;

    public FeeCalculatorView(Consumer<FeeBreakdown> onUseQuoteCallback) {
        this.onUseQuoteCallback = onUseQuoteCallback;

        setSpacing(22);
        setPadding(new Insets(24));
        getStyleClass().add("calculator-view");

        initUI();
        recalculate();
    }

    private void initUI() {
        // Title Header
        VBox titleBox = new VBox(4);
        Label title = new Label("Interactive Membership Fee Calculator");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");
        Label subtitle = new Label("Explore package rates, duration volume discounts, and personal trainer add-ons.");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        titleBox.getChildren().addAll(title, subtitle);

        // Step 1: Select Plan Tier (Interactive 3 Cards)
        Label lblStep1 = new Label("1. SELECT MEMBERSHIP TIER");
        lblStep1.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #CBD5E1;");

        HBox planCardsBox = new HBox(16);
        planCardsBox.setAlignment(Pos.CENTER);

        cardBasic = createPlanCard(MembershipPlan.BASIC, "badge-plan-basic");
        cardStandard = createPlanCard(MembershipPlan.STANDARD, "badge-plan-standard");
        cardPremium = createPlanCard(MembershipPlan.PREMIUM, "badge-plan-premium");

        HBox.setHgrow(cardBasic, Priority.ALWAYS);
        HBox.setHgrow(cardStandard, Priority.ALWAYS);
        HBox.setHgrow(cardPremium, Priority.ALWAYS);

        planCardsBox.getChildren().addAll(cardBasic, cardStandard, cardPremium);

        // Step 2 & Quote Card Row
        HBox bottomRow = new HBox(20);
        bottomRow.setAlignment(Pos.TOP_LEFT);

        VBox leftConfigBox = createDurationAndAddonConfig();
        HBox.setHgrow(leftConfigBox, Priority.ALWAYS);

        VBox rightQuoteBox = createQuoteDisplayCard();
        rightQuoteBox.setPrefWidth(360);
        rightQuoteBox.setMinWidth(340);

        bottomRow.getChildren().addAll(leftConfigBox, rightQuoteBox);

        getChildren().addAll(titleBox, lblStep1, planCardsBox, bottomRow);
    }

    private VBox createPlanCard(MembershipPlan plan, String badgeClass) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("card", "card-hoverable");
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-cursor: hand;");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(plan.getDisplayName().toUpperCase());
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        HBox.setHgrow(title, Priority.ALWAYS);

        Label badge = new Label("TIER");
        badge.getStyleClass().add(badgeClass);
        header.getChildren().addAll(title, badge);

        Label price = new Label("₹" + String.format("%,.0f", plan.getMonthlyPrice()) + " / mo");
        price.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");

        Label desc = new Label(plan.getDescription());
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        desc.setWrapText(true);
        desc.setMinHeight(42);

        card.getChildren().addAll(header, price, desc);

        card.setOnMouseClicked(e -> {
            selectedPlan = plan;
            updatePlanCardHighlights();
            recalculate();
        });

        setupCardHover(card);
        return card;
    }

    private void updatePlanCardHighlights() {
        highlightCard(cardBasic, selectedPlan == MembershipPlan.BASIC);
        highlightCard(cardStandard, selectedPlan == MembershipPlan.STANDARD);
        highlightCard(cardPremium, selectedPlan == MembershipPlan.PREMIUM);
    }

    private void highlightCard(VBox card, boolean isSelected) {
        if (isSelected) {
            card.setStyle("-fx-background-color: #1A284A; -fx-border-color: #00FF87; -fx-border-width: 2px; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-cursor: hand;");
        } else {
            card.setStyle("-fx-background-color: #161F36; -fx-border-color: #2A3756; -fx-border-width: 1px; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-cursor: hand;");
        }
    }

    private VBox createDurationAndAddonConfig() {
        VBox box = new VBox(18);

        // Duration selector
        VBox durCard = new VBox(12);
        durCard.getStyleClass().add("card");

        Label lblStep2 = new Label("2. SELECT MEMBERSHIP DURATION & COMMITMENT");
        lblStep2.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #CBD5E1;");

        ToggleGroup tg = new ToggleGroup();

        rb1Month = new RadioButton("1 Month (Standard Monthly Rate - 0% Discount)");
        rb3Months = new RadioButton("3 Months (Quarterly Pass - 5% Discount)");
        rb6Months = new RadioButton("6 Months (Half-Yearly Pass - 10% Discount)");
        rb12Months = new RadioButton("12 Months (Annual VIP Pass - 20% Discount - BEST VALUE)");

        rb1Month.setToggleGroup(tg);
        rb3Months.setToggleGroup(tg);
        rb6Months.setToggleGroup(tg);
        rb12Months.setToggleGroup(tg);

        rb3Months.setSelected(true);

        styleRadio(rb1Month, 1);
        styleRadio(rb3Months, 3);
        styleRadio(rb6Months, 6);
        styleRadio(rb12Months, 12);

        durCard.getChildren().addAll(lblStep2, rb1Month, rb3Months, rb6Months, rb12Months);

        // Add-ons Card
        VBox addonCard = new VBox(12);
        addonCard.getStyleClass().add("card");

        Label lblStep3 = new Label("3. OPTIONAL ADD-ONS");
        lblStep3.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #CBD5E1;");

        chkPt = new CheckBox("Personal Training Supervision (+₹500 / month flat add-on)");
        chkPt.getStyleClass().add("check-box");
        chkPt.setOnAction(e -> {
            personalTraining = chkPt.isSelected();
            recalculate();
        });

        Label ptDesc = new Label("Includes dedicated certified fitness coach, weekly posture evaluation, and custom training routine.");
        ptDesc.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");
        ptDesc.setWrapText(true);

        addonCard.getChildren().addAll(lblStep3, chkPt, ptDesc);

        // Multi-Duration Savings Comparison Matrix
        VBox compCard = createComparisonMatrix();

        box.getChildren().addAll(durCard, addonCard, compCard);
        return box;
    }

    private void styleRadio(RadioButton rb, int months) {
        rb.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 13px; -fx-cursor: hand;");
        rb.setOnAction(e -> {
            selectedDuration = months;
            recalculate();
        });
    }

    private VBox createComparisonMatrix() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("📊 DURATION PRICE & SAVINGS MATRIX (CURRENT SELECTION)");
        title.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #38BDF8;");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(8);

        grid.add(new Label("Duration") {{ setStyle("-fx-text-fill: #94A3B8; -fx-font-weight: bold; -fx-font-size: 11px;"); }}, 0, 0);
        grid.add(new Label("Discount") {{ setStyle("-fx-text-fill: #94A3B8; -fx-font-weight: bold; -fx-font-size: 11px;"); }}, 1, 0);
        grid.add(new Label("Total Cost") {{ setStyle("-fx-text-fill: #94A3B8; -fx-font-weight: bold; -fx-font-size: 11px;"); }}, 2, 0);

        lblComp1Mo = new Label();
        lblComp3Mo = new Label();
        lblComp6Mo = new Label();
        lblComp12Mo = new Label();

        grid.add(new Label("1 Month") {{ setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px;"); }}, 0, 1);
        grid.add(new Label("0%") {{ setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;"); }}, 1, 1);
        grid.add(lblComp1Mo, 2, 1);

        grid.add(new Label("3 Months") {{ setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px;"); }}, 0, 2);
        grid.add(new Label("5% OFF") {{ setStyle("-fx-text-fill: #34D399; -fx-font-size: 12px; -fx-font-weight: bold;"); }}, 1, 2);
        grid.add(lblComp3Mo, 2, 2);

        grid.add(new Label("6 Months") {{ setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px;"); }}, 0, 3);
        grid.add(new Label("10% OFF") {{ setStyle("-fx-text-fill: #34D399; -fx-font-size: 12px; -fx-font-weight: bold;"); }}, 1, 3);
        grid.add(lblComp6Mo, 2, 3);

        grid.add(new Label("12 Months") {{ setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px;"); }}, 0, 4);
        grid.add(new Label("20% OFF") {{ setStyle("-fx-text-fill: #00FF87; -fx-font-size: 12px; -fx-font-weight: bold;"); }}, 1, 4);
        grid.add(lblComp12Mo, 2, 4);

        card.getChildren().addAll(title, grid);
        return card;
    }

    private VBox createQuoteDisplayCard() {
        VBox card = new VBox(14);
        card.getStyleClass().addAll("card");
        card.setStyle(card.getStyle() + "; -fx-border-color: #00FF87;");

        Label heading = new Label("💰 QUOTATION BREAKDOWN");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #00FF87;");

        lblQuoteSavingsBadge = new Label("Save 5% on Quarterly");
        lblQuoteSavingsBadge.setStyle("-fx-background-color: rgba(0,255,135,0.15); -fx-text-fill: #00FF87; -fx-padding: 3px 8px; -fx-background-radius: 6px; -fx-font-weight: bold; -fx-font-size: 11px;");

        VBox receiptBox = new VBox(10);
        receiptBox.getStyleClass().add("receipt-box");

        lblQuotePlan = new Label("Standard");
        lblQuoteMonthly = new Label("₹1,000 / mo");
        lblQuoteDuration = new Label("3 Months");
        lblQuotePt = new Label("None");
        lblQuoteSubtotal = new Label("₹3,000");
        lblQuoteDiscount = new Label("5% (-₹150)");
        lblQuoteTotal = new Label("₹2,850");
        lblQuoteTotal.getStyleClass().add("receipt-total");

        receiptBox.getChildren().addAll(
                createRow("Plan Level:", lblQuotePlan),
                createRow("Base Monthly:", lblQuoteMonthly),
                createRow("Selected Duration:", lblQuoteDuration),
                createRow("Personal Trainer:", lblQuotePt),
                createRow("Gross Subtotal:", lblQuoteSubtotal),
                createRow("Volume Discount:", lblQuoteDiscount),
                new Label("─────────────────────────") {{
                    setStyle("-fx-text-fill: #334155; -fx-font-size: 11px;");
                }},
                createRow("FINAL PAYABLE:", lblQuoteTotal)
        );

        Button btnEnrollWithQuote = new Button("Enroll Member With This Quote →");
        btnEnrollWithQuote.getStyleClass().add("btn-primary");
        btnEnrollWithQuote.setMaxWidth(Double.MAX_VALUE);
        btnEnrollWithQuote.setOnAction(e -> {
            FeeBreakdown breakdown = FeeCalculator.calculate(selectedPlan, selectedDuration, personalTraining);
            if (onUseQuoteCallback != null) {
                onUseQuoteCallback.accept(breakdown);
            }
        });
        setupHover(btnEnrollWithQuote);

        card.getChildren().addAll(heading, lblQuoteSavingsBadge, receiptBox, btnEnrollWithQuote);
        return card;
    }

    private HBox createRow(String label, Label valueLabel) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        HBox.setHgrow(lbl, Priority.ALWAYS);

        valueLabel.setStyle(valueLabel.getStyle() + "; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");
        row.getChildren().addAll(lbl, valueLabel);
        return row;
    }

    public void recalculate() {
        updatePlanCardHighlights();

        FeeBreakdown current = FeeCalculator.calculate(selectedPlan, selectedDuration, personalTraining);

        lblQuotePlan.setText(selectedPlan.getDisplayName());
        lblQuoteMonthly.setText("₹" + String.format("%,.0f", selectedPlan.getMonthlyPrice()) + " / mo");
        lblQuoteDuration.setText(selectedDuration + (selectedDuration == 1 ? " Month" : " Months"));
        lblQuotePt.setText(personalTraining ? "+₹" + String.format("%,.0f", current.getPtSubtotal()) : "None");
        lblQuoteSubtotal.setText(current.getFormattedGrossSubtotal());
        lblQuoteDiscount.setText(current.getFormattedDiscount());
        lblQuoteTotal.setText(current.getFormattedFinalTotal());

        if (current.getDiscountPercent() > 0) {
            lblQuoteSavingsBadge.setText("🎉 You save " + current.getDiscountPercent() + "% (₹" +
                    String.format("%,.0f", current.getDiscountAmount()) + ") with this pass!");
            lblQuoteSavingsBadge.setVisible(true);
        } else {
            lblQuoteSavingsBadge.setText("💡 Tip: Select 3, 6, or 12 months to unlock up to 20% discount!");
        }

        // Update comparison table values
        FeeBreakdown b1 = FeeCalculator.calculate(selectedPlan, 1, personalTraining);
        FeeBreakdown b3 = FeeCalculator.calculate(selectedPlan, 3, personalTraining);
        FeeBreakdown b6 = FeeCalculator.calculate(selectedPlan, 6, personalTraining);
        FeeBreakdown b12 = FeeCalculator.calculate(selectedPlan, 12, personalTraining);

        lblComp1Mo.setText(b1.getFormattedFinalTotal());
        lblComp1Mo.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: bold;");

        lblComp3Mo.setText(b3.getFormattedFinalTotal());
        lblComp3Mo.setStyle("-fx-text-fill: #34D399; -fx-font-weight: bold;");

        lblComp6Mo.setText(b6.getFormattedFinalTotal());
        lblComp6Mo.setStyle("-fx-text-fill: #34D399; -fx-font-weight: bold;");

        lblComp12Mo.setText(b12.getFormattedFinalTotal());
        lblComp12Mo.setStyle("-fx-text-fill: #00FF87; -fx-font-weight: bold;");
    }

    private void setupHover(Button btn) {
        btn.setOnMouseEntered(e -> btn.setScaleX(1.03));
        btn.setOnMouseExited(e -> btn.setScaleX(1.0));
    }

    private void setupCardHover(VBox card) {
        card.setOnMouseEntered(e -> {
            if (card != cardBasic && card != cardStandard && card != cardPremium) {
                card.setTranslateY(-2);
            }
        });
        card.setOnMouseExited(e -> {
            if (card != cardBasic && card != cardStandard && card != cardPremium) {
                card.setTranslateY(0);
            }
        });
    }
}
