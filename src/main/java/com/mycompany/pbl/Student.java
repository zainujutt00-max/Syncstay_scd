package com.mycompany.pbl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student {
    private static final double PAYMENT_EPSILON = 0.001;

    @Id
    @Column(name = "student_id", length = 64)
    private String studentId;
    private String name;
    private String email;
    private String phoneNumber;
    private int age;
    private String gender;
    private String department;
    private String password;
    @Column(length = 2000)
    private String skills;
    @Column(length = 2000)
    private String skillsToTeach;
    @Column(length = 2000)
    private String skillsToLearn;
    
    private String sleepSchedule;
    private int studyHoursPerDay;
    private int cleanlinessLevel;
    private int noiseTolerance;
    private String guestPolicy;
    private boolean smoker;
    private boolean drinker;
    private String culturalPreference;

    private double hostelFeeDue;
    private double hostelFeePaid;
    private String lastPaymentDate;
    private String paymentMethod;
    private boolean paymentLedgerNormalized;
    
    private String assignedRoomId;
    private String roommateId;
    
    private boolean profileCompleted;
    private boolean quizCompleted;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean paymentVerified;
    private String assignmentStatus = "none";
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isAccountBlocked;
    private String blockReason;
    private String blockedAt;
    private String lastLeftRoomId;

    private double budget = 10000.0;
    private String preferredLocation;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean requiresAC;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean requiresAttachedBath;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean requiresWifi;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean requiresFurnished;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean requiresKitchen;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean requiresLaundry;
    private String preferredSharing = "Any";
    
    public Student() {
        this.profileCompleted = false;
        this.quizCompleted = false;
        this.hostelFeeDue = 0.0;
        this.hostelFeePaid = 0.0;
        this.paymentLedgerNormalized = true;
    }
    
    public Student(String studentId, String name, String email) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.profileCompleted = false;
        this.quizCompleted = false;
        this.paymentLedgerNormalized = true;
    }

    public Student(String studentId, String password) {
        this.studentId = studentId;
        this.password = password;
        this.profileCompleted = false;
        this.quizCompleted = false;
        this.paymentLedgerNormalized = true;
    }
    
    public String getStudentId() {
        return studentId;
    }

    public String getUsername() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getSkills() {
        return skills;
    }
    
    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getSkillsToTeach() {
        return skillsToTeach;
    }

    public void setSkillsToTeach(String skillsToTeach) {
        this.skillsToTeach = skillsToTeach;
    }

    public String getSkillsToLearn() {
        return skillsToLearn;
    }

    public void setSkillsToLearn(String skillsToLearn) {
        this.skillsToLearn = skillsToLearn;
    }
    
    public String getSleepSchedule() {
        return sleepSchedule;
    }
    
    public void setSleepSchedule(String sleepSchedule) {
        this.sleepSchedule = sleepSchedule;
    }
    
    public int getStudyHoursPerDay() {
        return studyHoursPerDay;
    }
    
    public void setStudyHoursPerDay(int studyHoursPerDay) {
        this.studyHoursPerDay = studyHoursPerDay;
    }
    
    public int getCleanlinessLevel() {
        return cleanlinessLevel;
    }
    
    public void setCleanlinessLevel(int cleanlinessLevel) {
        this.cleanlinessLevel = cleanlinessLevel;
    }
    
    public int getNoiseTolerance() {
        return noiseTolerance;
    }
    
    public void setNoiseTolerance(int noiseTolerance) {
        this.noiseTolerance = noiseTolerance;
    }
    
    public String getGuestPolicy() {
        return guestPolicy;
    }
    
    public void setGuestPolicy(String guestPolicy) {
        this.guestPolicy = guestPolicy;
    }
    
    public boolean isSmoker() {
        return smoker;
    }
    
    public void setSmoker(boolean smoker) {
        this.smoker = smoker;
    }
    
    public boolean isDrinker() {
        return drinker;
    }
    
    public void setDrinker(boolean drinker) {
        this.drinker = drinker;
    }
    
    public String getCulturalPreference() {
        return culturalPreference;
    }
    
    public void setCulturalPreference(String culturalPreference) {
        this.culturalPreference = culturalPreference;
    }
    
    public String getAssignedRoomId() {
        return assignedRoomId;
    }
    
    public void setAssignedRoomId(String assignedRoomId) {
        this.assignedRoomId = assignedRoomId;
    }
    
    public String getRoommateId() {
        return roommateId;
    }
    
    public void setRoommateId(String roommateId) {
        this.roommateId = roommateId;
    }
    
    public boolean isProfileCompleted() {
        return profileCompleted;
    }
    
    public void setProfileCompleted(boolean profileCompleted) {
        this.profileCompleted = profileCompleted;
    }
    
    public boolean isQuizCompleted() {
        return quizCompleted;
    }
    
    public void setQuizCompleted(boolean quizCompleted) {
        this.quizCompleted = quizCompleted;
    }

    public boolean isPaymentVerified() { return paymentVerified; }
    public void setPaymentVerified(boolean paymentVerified) { this.paymentVerified = paymentVerified; }
    public String getAssignmentStatus() { return assignmentStatus; }
    public void setAssignmentStatus(String assignmentStatus) { this.assignmentStatus = assignmentStatus; }
    public boolean isAccountBlocked() { return isAccountBlocked; }
    public void setAccountBlocked(boolean accountBlocked) { isAccountBlocked = accountBlocked; }
    public String getBlockReason() { return blockReason; }
    public void setBlockReason(String blockReason) { this.blockReason = blockReason; }
    public String getBlockedAt() { return blockedAt; }
    public void setBlockedAt(String blockedAt) { this.blockedAt = blockedAt; }
    public String getLastLeftRoomId() { return lastLeftRoomId; }
    public void setLastLeftRoomId(String lastLeftRoomId) { this.lastLeftRoomId = lastLeftRoomId; }
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    public String getPreferredLocation() { return preferredLocation; }
    public void setPreferredLocation(String preferredLocation) { this.preferredLocation = preferredLocation; }
    public boolean isRequiresAC() { return requiresAC; }
    public void setRequiresAC(boolean requiresAC) { this.requiresAC = requiresAC; }
    public boolean isRequiresAttachedBath() { return requiresAttachedBath; }
    public void setRequiresAttachedBath(boolean requiresAttachedBath) { this.requiresAttachedBath = requiresAttachedBath; }
    public boolean isRequiresWifi() { return requiresWifi; }
    public void setRequiresWifi(boolean requiresWifi) { this.requiresWifi = requiresWifi; }
    public boolean isRequiresFurnished() { return requiresFurnished; }
    public void setRequiresFurnished(boolean requiresFurnished) { this.requiresFurnished = requiresFurnished; }
    public boolean isRequiresKitchen() { return requiresKitchen; }
    public void setRequiresKitchen(boolean requiresKitchen) { this.requiresKitchen = requiresKitchen; }
    public boolean isRequiresLaundry() { return requiresLaundry; }
    public void setRequiresLaundry(boolean requiresLaundry) { this.requiresLaundry = requiresLaundry; }
    public String getPreferredSharing() { return preferredSharing; }
    public void setPreferredSharing(String preferredSharing) { this.preferredSharing = preferredSharing; }

    public double getHostelFeeDue() {
        return hostelFeeDue;
    }

    public void setHostelFeeDue(double hostelFeeDue) {
        this.hostelFeeDue = roundCurrency(hostelFeeDue);
    }

    public double getHostelFeePaid() {
        return hostelFeePaid;
    }

    public void setHostelFeePaid(double hostelFeePaid) {
        this.hostelFeePaid = roundCurrency(hostelFeePaid);
    }

    public boolean isPaymentLedgerNormalized() {
        return paymentLedgerNormalized;
    }

    public void setPaymentLedgerNormalized(boolean paymentLedgerNormalized) {
        this.paymentLedgerNormalized = paymentLedgerNormalized;
    }

    public void recordHostelPayment(double amount) {
        if (amount <= 0.0) {
            return;
        }

        hostelFeeDue = roundCurrency(Math.max(0.0, hostelFeeDue - amount));
        hostelFeePaid = roundCurrency(hostelFeePaid + amount);
        paymentLedgerNormalized = true;
    }

    public String getLastPaymentDate() {
        return lastPaymentDate;
    }

    public void setLastPaymentDate(String lastPaymentDate) {
        this.lastPaymentDate = lastPaymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void copyFrom(Student other) {
        if (other == null) {
            return;
        }

        this.studentId = other.studentId;
        this.name = other.name;
        this.email = other.email;
        this.phoneNumber = other.phoneNumber;
        this.age = other.age;
        this.gender = other.gender;
        this.department = other.department;
        this.password = other.password;
        this.skills = other.skills;
        this.sleepSchedule = other.sleepSchedule;
        this.studyHoursPerDay = other.studyHoursPerDay;
        this.cleanlinessLevel = other.cleanlinessLevel;
        this.noiseTolerance = other.noiseTolerance;
        this.guestPolicy = other.guestPolicy;
        this.smoker = other.smoker;
        this.drinker = other.drinker;
        this.culturalPreference = other.culturalPreference;
        this.hostelFeeDue = other.hostelFeeDue;
        this.hostelFeePaid = other.hostelFeePaid;
        this.lastPaymentDate = other.lastPaymentDate;
        this.paymentMethod = other.paymentMethod;
        this.paymentLedgerNormalized = other.paymentLedgerNormalized;
        this.assignedRoomId = other.assignedRoomId;
        this.roommateId = other.roommateId;
        this.profileCompleted = other.profileCompleted;
        this.quizCompleted = other.quizCompleted;
    }

    public double getOutstandingBalance() {
        return roundCurrency(Math.max(0.0, hostelFeeDue));
    }

    public String getPaymentStatus() {
        if (hostelFeeDue <= PAYMENT_EPSILON && hostelFeePaid <= PAYMENT_EPSILON) {
            return "Not Set";
        }
        if (hostelFeeDue <= PAYMENT_EPSILON) {
            return "Paid";
        }
        if (hostelFeePaid <= PAYMENT_EPSILON) {
            return "Pending";
        }
        return "Partial";
    }

    private double roundCurrency(double value) {
        return Math.round(Math.max(value, 0.0) * 100.0) / 100.0;
    }

    public String getHostelSide() {
        if (gender == null) {
            return "General";
        }
        if ("female".equalsIgnoreCase(gender)) {
            return "Girls";
        }
        if ("male".equalsIgnoreCase(gender)) {
            return "Boys";
        }
        return "General";
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", department='" + department + '\'' +
                ", assignedRoomId='" + assignedRoomId + '\'' +
                '}';
    }
}