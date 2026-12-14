package com.gym.test;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;
import com.gym.service.FeeCalculator;
import com.gym.service.FeeCalculator.FeeBreakdown;
import com.gym.service.MemberStorageService;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Automated test verification suite for Fee Calculations, CSV Storage,
 * ID generation, and Member Model behavior.
 */
public class GymSystemTest {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  RUNNING IRONPULSE SYSTEM TEST SUITE     ");
        System.out.println("==========================================");

        int passed = 0;
        int total = 0;

        // Test 1: Fee Calculation - Basic 1 Month without PT
        total++;
        FeeBreakdown f1 = FeeCalculator.calculate(MembershipPlan.BASIC, 1, false);
        if (f1.getFinalTotal() == 500.0 && f1.getDiscountPercent() == 0) {
            System.out.println("✔ Test 1 Passed: Basic 1 Mo = ₹500 (0% discount)");
            passed++;
        } else {
            System.err.println("✘ Test 1 Failed: expected 500, got " + f1.getFinalTotal());
        }

        // Test 2: Fee Calculation - Standard 3 Months without PT (5% discount)
        total++;
        FeeBreakdown f2 = FeeCalculator.calculate(MembershipPlan.STANDARD, 3, false);
        // (1000 * 3) - 5% = 3000 - 150 = 2850
        if (f2.getFinalTotal() == 2850.0 && f2.getDiscountPercent() == 5) {
            System.out.println("✔ Test 2 Passed: Standard 3 Mo = ₹2,850 (5% discount)");
            passed++;
        } else {
            System.err.println("✘ Test 2 Failed: expected 2850, got " + f2.getFinalTotal());
        }

        // Test 3: Fee Calculation - Premium 6 Months with PT (+500/mo, 10% discount)
        total++;
        FeeBreakdown f3 = FeeCalculator.calculate(MembershipPlan.PREMIUM, 6, true);
        // (1500 + 500) * 6 - 10% = 12000 - 1200 = 10800
        if (f3.getFinalTotal() == 10800.0 && f3.getDiscountPercent() == 10) {
            System.out.println("✔ Test 3 Passed: Premium 6 Mo + PT = ₹10,800 (10% discount)");
            passed++;
        } else {
            System.err.println("✘ Test 3 Failed: expected 10800, got " + f3.getFinalTotal());
        }

        // Test 4: Fee Calculation - Premium 12 Months with PT (20% discount)
        total++;
        FeeBreakdown f4 = FeeCalculator.calculate(MembershipPlan.PREMIUM, 12, true);
        // (1500 + 500) * 12 - 20% = 24000 - 4800 = 19200
        if (f4.getFinalTotal() == 19200.0 && f4.getDiscountPercent() == 20) {
            System.out.println("✔ Test 4 Passed: Premium 12 Mo + PT = ₹19,200 (20% discount)");
            passed++;
        } else {
            System.err.println("✘ Test 4 Failed: expected 19200, got " + f4.getFinalTotal());
        }

        // Test 5: Storage Service Initial Data Population
        total++;
        MemberStorageService service = MemberStorageService.getInstance();
        List<Member> initialList = service.getAllMembers();
        if (initialList.size() >= 8) {
            System.out.println("✔ Test 5 Passed: Initial sample members loaded (count: " + initialList.size() + ")");
            passed++;
        } else {
            System.err.println("✘ Test 5 Failed: sample members count is " + initialList.size());
        }

        // Test 6: Auto ID Generation
        total++;
        String nextId = service.generateNextMemberId();
        if (nextId != null && nextId.startsWith("GYM-")) {
            System.out.println("✔ Test 6 Passed: Auto ID generated successfully: " + nextId);
            passed++;
        } else {
            System.err.println("✘ Test 6 Failed: invalid next ID: " + nextId);
        }

        // Test 7: Add Member & Persistence
        total++;
        int countBefore = service.getTotalMembersCount();
        String testId = "GYM-9999";
        Member testMember = new Member(testId, "Test Candidate", 25, "Female", "9999988888",
                "test@ironpulse.com", MembershipPlan.STANDARD, 3, false,
                LocalDate.now(), LocalDate.now().plusMonths(3), 2850.0);

        service.addMember(testMember);
        int countAfter = service.getTotalMembersCount();
        if (countAfter == countBefore + 1 && service.findById(testId).isPresent()) {
            System.out.println("✔ Test 7 Passed: Member added and retrieved successfully");
            passed++;
        } else {
            System.err.println("✘ Test 7 Failed: Member add unsuccessful");
        }

        // Test 8: Search and Filter
        total++;
        List<Member> searchResult = service.searchMembers("Candidate", "ALL", null);
        if (!searchResult.isEmpty() && searchResult.get(0).getMemberId().equals(testId)) {
            System.out.println("✔ Test 8 Passed: Member search found query match");
            passed++;
        } else {
            System.err.println("✘ Test 8 Failed: Search did not find test member");
        }

        // Test 9: Update Member
        total++;
        testMember.setFullName("Updated Candidate Name");
        service.updateMember(testMember);
        Member updated = service.findById(testId).orElse(null);
        if (updated != null && "Updated Candidate Name".equals(updated.getFullName())) {
            System.out.println("✔ Test 9 Passed: Member updated successfully");
            passed++;
        } else {
            System.err.println("✘ Test 9 Failed: Member update unsuccessful");
        }

        // Test 10: Delete Member & Cleanup
        total++;
        boolean deleted = service.deleteMember(testId);
        if (deleted && service.findById(testId).isEmpty()) {
            System.out.println("✔ Test 10 Passed: Member deleted successfully");
            passed++;
        } else {
            System.err.println("✘ Test 10 Failed: Member deletion unsuccessful");
        }

        System.out.println("==========================================");
        System.out.println("RESULT: " + passed + " / " + total + " TESTS PASSED!");
        System.out.println("==========================================");

        if (passed != total) {
            System.exit(1);
        }
    }
}
