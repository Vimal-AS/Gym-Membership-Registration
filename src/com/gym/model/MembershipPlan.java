package com.gym.model;

/**
 * Represents gym membership plans with monthly pricing and description.
 */
public enum MembershipPlan {
    BASIC("Basic", 500.0, "General Gym Floor Access, Locker Room & Hydration"),
    STANDARD("Standard", 1000.0, "All Basic Features + Group Classes, Cardio Zone & Sauna"),
    PREMIUM("Premium", 1500.0, "All Standard Features + VIP Lounge, 24/7 Access & Diet Plan");

    private final String displayName;
    private final double monthlyPrice;
    private final String description;

    MembershipPlan(String displayName, double monthlyPrice, String description) {
        this.displayName = displayName;
        this.monthlyPrice = monthlyPrice;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getMonthlyPrice() {
        return monthlyPrice;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName + " (₹" + String.format("%,.0f", monthlyPrice) + "/mo)";
    }

    public static MembershipPlan fromString(String text) {
        if (text == null) return BASIC;
        String cleaned = text.trim();
        for (MembershipPlan plan : values()) {
            if (plan.name().equalsIgnoreCase(cleaned) || plan.displayName.equalsIgnoreCase(cleaned)) {
                return plan;
            }
        }
        return BASIC;
    }
}
