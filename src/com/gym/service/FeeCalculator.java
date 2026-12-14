package com.gym.service;

import com.gym.model.MembershipPlan;

/**
 * Service to handle fee calculations, durations, add-ons, and progressive discounts.
 */
public class FeeCalculator {

    public static final double PT_MONTHLY_RATE = 500.0; // Personal training add-on per month

    /**
     * Immutable value object holding complete fee calculation breakdown.
     */
    public static class FeeBreakdown {
        private final MembershipPlan plan;
        private final int durationMonths;
        private final boolean personalTraining;
        private final double baseMonthlyRate;
        private final double ptMonthlyRate;
        private final double planSubtotal;
        private final double ptSubtotal;
        private final double grossSubtotal;
        private final int discountPercent;
        private final double discountAmount;
        private final double finalTotal;

        public FeeBreakdown(MembershipPlan plan, int durationMonths, boolean personalTraining,
                            double baseMonthlyRate, double ptMonthlyRate, double planSubtotal,
                            double ptSubtotal, double grossSubtotal, int discountPercent,
                            double discountAmount, double finalTotal) {
            this.plan = plan;
            this.durationMonths = durationMonths;
            this.personalTraining = personalTraining;
            this.baseMonthlyRate = baseMonthlyRate;
            this.ptMonthlyRate = ptMonthlyRate;
            this.planSubtotal = planSubtotal;
            this.ptSubtotal = ptSubtotal;
            this.grossSubtotal = grossSubtotal;
            this.discountPercent = discountPercent;
            this.discountAmount = discountAmount;
            this.finalTotal = finalTotal;
        }

        public MembershipPlan getPlan() {
            return plan;
        }

        public int getDurationMonths() {
            return durationMonths;
        }

        public boolean isPersonalTraining() {
            return personalTraining;
        }

        public double getBaseMonthlyRate() {
            return baseMonthlyRate;
        }

        public double getPtMonthlyRate() {
            return ptMonthlyRate;
        }

        public double getPlanSubtotal() {
            return planSubtotal;
        }

        public double getPtSubtotal() {
            return ptSubtotal;
        }

        public double getGrossSubtotal() {
            return grossSubtotal;
        }

        public int getDiscountPercent() {
            return discountPercent;
        }

        public double getDiscountAmount() {
            return discountAmount;
        }

        public double getFinalTotal() {
            return finalTotal;
        }

        public String getFormattedFinalTotal() {
            return "₹" + String.format("%,.0f", finalTotal);
        }

        public String getFormattedGrossSubtotal() {
            return "₹" + String.format("%,.0f", grossSubtotal);
        }

        public String getFormattedDiscount() {
            if (discountPercent == 0) return "0% (₹0)";
            return discountPercent + "% (-₹" + String.format("%,.0f", discountAmount) + ")";
        }
    }

    /**
     * Determines discount percentage based on membership duration.
     */
    public static int getDiscountPercent(int durationMonths) {
        if (durationMonths >= 12) {
            return 20; // 20% discount for 1 year commitment
        } else if (durationMonths >= 6) {
            return 10; // 10% discount for half-year
        } else if (durationMonths >= 3) {
            return 5;  // 5% discount for quarter
        }
        return 0;      // 0% for 1 month
    }

    /**
     * Calculates the complete fee breakdown.
     */
    public static FeeBreakdown calculate(MembershipPlan plan, int durationMonths, boolean personalTraining) {
        if (plan == null) {
            plan = MembershipPlan.BASIC;
        }
        if (durationMonths <= 0) {
            durationMonths = 1;
        }

        double baseMonthly = plan.getMonthlyPrice();
        double ptMonthly = personalTraining ? PT_MONTHLY_RATE : 0.0;

        double planSubtotal = baseMonthly * durationMonths;
        double ptSubtotal = ptMonthly * durationMonths;
        double grossSubtotal = planSubtotal + ptSubtotal;

        int discountPercent = getDiscountPercent(durationMonths);
        double discountAmount = grossSubtotal * (discountPercent / 100.0);
        double finalTotal = grossSubtotal - discountAmount;

        return new FeeBreakdown(
                plan,
                durationMonths,
                personalTraining,
                baseMonthly,
                ptMonthly,
                planSubtotal,
                ptSubtotal,
                grossSubtotal,
                discountPercent,
                discountAmount,
                finalTotal
        );
    }
}
