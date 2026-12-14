package com.gym.service;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing CSV persistence and in-memory operations for Gym Members.
 */
public class MemberStorageService {

    private static final String CSV_FILE_PATH = "data/members.csv";
    private static final String CSV_HEADER = "memberId,fullName,age,gender,phone,email,plan,durationMonths,personalTraining,startDate,expiryDate,totalFee";

    private final List<Member> members = new ArrayList<>();
    private static MemberStorageService instance;

    public static synchronized MemberStorageService getInstance() {
        if (instance == null) {
            instance = new MemberStorageService();
        }
        return instance;
    }

    public MemberStorageService() {
        loadFromFile();
    }

    /**
     * Loads members from CSV file. If file does not exist, populates with realistic sample members.
     */
    public synchronized void loadFromFile() {
        members.clear();
        File file = new File(CSV_FILE_PATH);

        if (!file.exists() || file.length() == 0) {
            populateInitialSampleData();
            saveToFile();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Read header
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Member member = parseCsvLine(line);
                if (member != null) {
                    members.add(member);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading members file: " + e.getMessage());
        }

        if (members.isEmpty()) {
            populateInitialSampleData();
            saveToFile();
        }
    }

    /**
     * Writes all members to CSV file.
     */
    public synchronized void saveToFile() {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE_PATH))) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Member m : members) {
                writer.write(toCsvLine(m));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving members file: " + e.getMessage());
        }
    }

    private String toCsvLine(Member m) {
        return String.format("%s,%s,%d,%s,%s,%s,%s,%d,%b,%s,%s,%.2f",
                escapeCsv(m.getMemberId()),
                escapeCsv(m.getFullName()),
                m.getAge(),
                escapeCsv(m.getGender()),
                escapeCsv(m.getPhone()),
                escapeCsv(m.getEmail()),
                m.getPlan().name(),
                m.getDurationMonths(),
                m.isPersonalTraining(),
                m.getStartDate() != null ? m.getStartDate().toString() : "",
                m.getExpiryDate() != null ? m.getExpiryDate().toString() : "",
                m.getTotalFee()
        );
    }

    private Member parseCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 12) return null;

        try {
            String id = unescapeCsv(parts[0]);
            String name = unescapeCsv(parts[1]);
            int age = Integer.parseInt(parts[2].trim());
            String gender = unescapeCsv(parts[3]);
            String phone = unescapeCsv(parts[4]);
            String email = unescapeCsv(parts[5]);
            MembershipPlan plan = MembershipPlan.fromString(parts[6].trim());
            int durationMonths = Integer.parseInt(parts[7].trim());
            boolean personalTraining = Boolean.parseBoolean(parts[8].trim());
            LocalDate startDate = parts[9].isEmpty() ? LocalDate.now() : LocalDate.parse(parts[9].trim());
            LocalDate expiryDate = parts[10].isEmpty() ? startDate.plusMonths(durationMonths) : LocalDate.parse(parts[10].trim());
            double totalFee = Double.parseDouble(parts[11].trim());

            return new Member(id, name, age, gender, phone, email, plan, durationMonths,
                    personalTraining, startDate, expiryDate, totalFee);
        } catch (Exception e) {
            System.err.println("Skipping malformed CSV line: " + line + " (" + e.getMessage() + ")");
            return null;
        }
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    private String unescapeCsv(String val) {
        if (val == null) return "";
        val = val.trim();
        if (val.startsWith("\"") && val.endsWith("\"") && val.length() >= 2) {
            val = val.substring(1, val.length() - 1).replace("\"\"", "\"");
        }
        return val;
    }

    /**
     * Seeds initial diverse data for demo and evaluation purposes.
     */
    private void populateInitialSampleData() {
        LocalDate today = LocalDate.now();

        // 1. Active Premium Member
        members.add(new Member("GYM-1001", "Aarav Sharma", 28, "Male", "9876543210",
                "aarav.sharma@example.com", MembershipPlan.PREMIUM, 12, true,
                today.minusMonths(2), today.minusMonths(2).plusMonths(12), 19200.0));

        // 2. Active Standard Member
        members.add(new Member("GYM-1002", "Priya Patel", 24, "Female", "9823456781",
                "priya.patel@example.com", MembershipPlan.STANDARD, 6, false,
                today.minusMonths(1), today.minusMonths(1).plusMonths(6), 5400.0));

        // 3. Active Basic Member
        members.add(new Member("GYM-1003", "Rohan Verma", 22, "Male", "9712345678",
                "rohan.verma@example.com", MembershipPlan.BASIC, 3, false,
                today.minusDays(15), today.minusDays(15).plusMonths(3), 1425.0));

        // 4. Expired Basic Member (for testing status filter and alert)
        members.add(new Member("GYM-1004", "Sneha Kulkarni", 26, "Female", "9988776655",
                "sneha.k@example.com", MembershipPlan.BASIC, 1, false,
                today.minusMonths(2), today.minusMonths(1), 500.0));

        // 5. Active Premium Member with Personal Training
        members.add(new Member("GYM-1005", "Vikram Singh", 34, "Male", "9123456789",
                "vikram.singh@example.com", MembershipPlan.PREMIUM, 6, true,
                today.minusMonths(3), today.minusMonths(3).plusMonths(6), 10800.0));

        // 6. Expired Standard Member
        members.add(new Member("GYM-1006", "Ananya Roy", 29, "Female", "9345678901",
                "ananya.roy@example.com", MembershipPlan.STANDARD, 3, true,
                today.minusMonths(5), today.minusMonths(2), 4275.0));

        // 7. Active Standard Member
        members.add(new Member("GYM-1007", "Kavya Iyer", 21, "Female", "9456789012",
                "kavya.iyer@example.com", MembershipPlan.STANDARD, 12, false,
                today.minusDays(10), today.minusDays(10).plusMonths(12), 9600.0));

        // 8. Active Basic Member
        members.add(new Member("GYM-1008", "Devendra Joshi", 45, "Male", "9567890123",
                "devendra.j@example.com", MembershipPlan.BASIC, 6, true,
                today.minusMonths(1), today.minusMonths(1).plusMonths(6), 5400.0));
    }

    /**
     * Generates next sequential member ID (GYM-1001, GYM-1002, ...).
     */
    public synchronized String generateNextMemberId() {
        int maxId = 1000;
        for (Member m : members) {
            String idStr = m.getMemberId();
            if (idStr != null && idStr.startsWith("GYM-")) {
                try {
                    int num = Integer.parseInt(idStr.substring(4));
                    if (num > maxId) {
                        maxId = num;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        return "GYM-" + (maxId + 1);
    }

    // CRUD Operations

    public synchronized List<Member> getAllMembers() {
        return new ArrayList<>(members);
    }

    public synchronized Optional<Member> findById(String id) {
        return members.stream()
                .filter(m -> m.getMemberId().equalsIgnoreCase(id))
                .findFirst();
    }

    public synchronized void addMember(Member member) {
        members.add(member);
        saveToFile();
    }

    public synchronized boolean updateMember(Member updated) {
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getMemberId().equalsIgnoreCase(updated.getMemberId())) {
                members.set(i, updated);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteMember(String memberId) {
        boolean removed = members.removeIf(m -> m.getMemberId().equalsIgnoreCase(memberId));
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    // Search and Filter

    public synchronized List<Member> searchMembers(String query, String statusFilter, MembershipPlan planFilter) {
        String q = (query == null) ? "" : query.trim().toLowerCase();

        return members.stream()
                .filter(m -> {
                    // Search query match
                    boolean matchesQuery = q.isEmpty() ||
                            m.getFullName().toLowerCase().contains(q) ||
                            m.getMemberId().toLowerCase().contains(q) ||
                            m.getPhone().contains(q) ||
                            m.getEmail().toLowerCase().contains(q);

                    // Status filter match
                    boolean matchesStatus = true;
                    if ("ACTIVE".equalsIgnoreCase(statusFilter)) {
                        matchesStatus = m.isActive();
                    } else if ("EXPIRED".equalsIgnoreCase(statusFilter)) {
                        matchesStatus = !m.isActive();
                    }

                    // Plan filter match
                    boolean matchesPlan = (planFilter == null) || (m.getPlan() == planFilter);

                    return matchesQuery && matchesStatus && matchesPlan;
                })
                .collect(Collectors.toList());
    }

    // Statistics for Dashboard

    public synchronized int getTotalMembersCount() {
        return members.size();
    }

    public synchronized int getActiveMembersCount() {
        return (int) members.stream().filter(Member::isActive).count();
    }

    public synchronized int getExpiredMembersCount() {
        return (int) members.stream().filter(m -> !m.isActive()).count();
    }

    public synchronized double getTotalRevenue() {
        return members.stream().mapToDouble(Member::getTotalFee).sum();
    }

    public synchronized int getPlanCount(MembershipPlan plan) {
        return (int) members.stream().filter(m -> m.getPlan() == plan).count();
    }

    public synchronized int getPersonalTrainingCount() {
        return (int) members.stream().filter(Member::isPersonalTraining).count();
    }
}
