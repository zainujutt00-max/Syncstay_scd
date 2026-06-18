package com.mycompany.pbl;

import java.util.ArrayList;
import java.util.List;

public class SkillRequestManager {
    private static final List<SkillRequest> requests = new ArrayList<>();

    private static void persist() {
    }

    private static Student findStudentById(String id) {
        if (id == null) {
            return null;
        }
        return null;
    }

    private static boolean sameHostelSide(Student a, Student b) {
        if (a == null || b == null) {
            return false;
        }
        String sideA = com.mycompany.pbl.utility.HostelUtils.hostelSideForGender(a.getGender());
        String sideB = com.mycompany.pbl.utility.HostelUtils.hostelSideForGender(b.getGender());
        return sideA != null && sideA.equalsIgnoreCase(sideB);
    }

    public static void sendRequest(String senderId, String receiverId, String senderName, String skillName, SkillRequest.Mode mode) {
        Student sender = findStudentById(senderId);
        Student receiver = findStudentById(receiverId);

        if (sender != null && receiver != null && !sameHostelSide(sender, receiver)) {
            return;
        }

        for (SkillRequest r : requests) {
            if (r.getSenderId().equals(senderId)
                    && r.getReceiverId().equals(receiverId)
                    && r.getSkillName().equalsIgnoreCase(skillName)
                    && r.getMode() == mode
                    && r.getStatus() == SkillRequest.Status.PENDING) {
                return;
            }
        }
        requests.add(new SkillRequest(senderId, receiverId, senderName, skillName, mode));
        persist();
    }

    public static List<SkillRequest> getIncomingRequests(String receiverId) {
        Student receiver = findStudentById(receiverId);
        List<SkillRequest> result = new ArrayList<>();
        for (SkillRequest r : requests) {
            if (r.getReceiverId().equals(receiverId)) {
                Student sender = findStudentById(r.getSenderId());
                if (receiver == null || sender == null || sameHostelSide(sender, receiver)) {
                    result.add(r);
                }
            }
        }
        return result;
    }

    public static List<SkillRequest> getSentRequests(String senderId) {
        Student sender = findStudentById(senderId);
        List<SkillRequest> result = new ArrayList<>();
        for (SkillRequest r : requests) {
            if (r.getSenderId().equals(senderId)) {
                Student receiver = findStudentById(r.getReceiverId());
                if (sender == null || receiver == null || sameHostelSide(sender, receiver)) {
                    result.add(r);
                }
            }
        }
        return result;
    }

    public static int getPendingIncomingCount(String receiverId) {
        Student receiver = findStudentById(receiverId);
        int count = 0;
        for (SkillRequest r : requests) {
            if (r.getReceiverId().equals(receiverId) && r.getStatus() == SkillRequest.Status.PENDING) {
                Student sender = findStudentById(r.getSenderId());
                if (receiver == null || sender == null || sameHostelSide(sender, receiver)) {
                    count++;
                }
            }
        }
        return count;
    }

    public static void acceptRequest(SkillRequest request) {
        request.setStatus(SkillRequest.Status.ACCEPTED);
        persist();
    }

    public static void declineRequest(SkillRequest request) {
        request.setStatus(SkillRequest.Status.DECLINED);
        persist();
    }

    public static List<SkillRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public static void replaceAll(List<SkillRequest> all) {
        requests.clear();
        if (all != null) {
            requests.addAll(all);
        }
    }

    public static boolean cancelPendingRequest(SkillRequest request) {
        if (request == null || request.getStatus() != SkillRequest.Status.PENDING) {
            return false;
        }
        boolean removed = requests.removeIf(r -> request.getRequestId() != null && request.getRequestId().equals(r.getRequestId()));
        if (removed) {
            persist();
        }
        return removed;
    }
}
