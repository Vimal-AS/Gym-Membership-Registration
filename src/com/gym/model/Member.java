package com.gym.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Model class representing a registered Gym Member.
 */
public class Member {
    private String memberId;
    private String fullName;
    private int age;
    private String gender;
    private String phone;
    private String email;
    private MembershipPlan plan;
    private int durationMonths;
    private boolean personalTraining;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private double totalFee;

    public Member() {
    }

    public Member(String memberId, String fullName, int age, String gender, String phone,
                  String email, MembershipPlan plan, int durationMonths,
                  boolean personalTraining, LocalDate startDate, LocalDate expiryDate, double totalFee) {
        this.memberId = memberId;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.plan = plan;
        this.durationMonths = durationMonths;
        this.personalTraining = personalTraining;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.totalFee = totalFee;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public MembershipPlan getPlan() {
        return plan;
    }

    public void setPlan(MembershipPlan plan) {
        this.plan = plan;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public boolean isPersonalTraining() {
        return personalTraining;
    }

    public void setPersonalTraining(boolean personalTraining) {
        this.personalTraining = personalTraining;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(double totalFee) {
        this.totalFee = totalFee;
    }

    // Helper methods for UI and status checks
    public boolean isActive() {
        if (expiryDate == null) return false;
        return !expiryDate.isBefore(LocalDate.now());
    }

    public String getStatus() {
        return isActive() ? "ACTIVE" : "EXPIRED";
    }

    public long getDaysRemaining() {
        if (expiryDate == null) return 0;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        return Math.max(0, days);
    }

    public String getFormattedFee() {
        return "₹" + String.format("%,.0f", totalFee);
    }

    public String getDurationText() {
        return durationMonths + (durationMonths == 1 ? " Month" : " Months");
    }

    public String getPersonalTrainingText() {
        return personalTraining ? "Yes (Active)" : "No";
    }

    @Override
    public String toString() {
        return "Member{" +
                "id='" + memberId + '\'' +
                ", name='" + fullName + '\'' +
                ", plan=" + plan +
                ", duration=" + durationMonths +
                ", status=" + getStatus() +
                '}';
    }
}
