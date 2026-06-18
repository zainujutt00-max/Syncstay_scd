package com.mycompany.pbl;

import java.util.ArrayList;
import java.util.List;

public class RequestManager {
    private static final List<RoommateRequest> requests = new ArrayList<>();

    static {
    }

    private static void persist() {
    }

    public static void sendRequest(String senderId, String receiverId, String senderName, double score) {
        for (RoommateRequest r : requests) {
            if (r.getSenderId().equals(senderId) && r.getReceiverId().equals(receiverId)
                    && r.getStatus() == RoommateRequest.Status.PENDING) {
                return;
            }
        }
        requests.add(new RoommateRequest(senderId, receiverId, senderName, score));
        persist();
    }

    public static boolean hasPendingSentRequest(String senderId, String receiverId) {
        for (RoommateRequest r : requests) {
            if (r.getSenderId().equals(senderId) && r.getReceiverId().equals(receiverId)
                    && r.getStatus() == RoommateRequest.Status.PENDING) {
                return true;
            }
        }
        return false;
    }

    public static List<RoommateRequest> getIncomingRequests(String receiverId) {
        List<RoommateRequest> result = new ArrayList<>();
        for (RoommateRequest r : requests) {
            if (r.getReceiverId().equals(receiverId)) {
                result.add(r);
            }
        }
        return result;
    }

    public static List<RoommateRequest> getSentRequests(String senderId) {
        List<RoommateRequest> result = new ArrayList<>();
        for (RoommateRequest r : requests) {
            if (r.getSenderId().equals(senderId)) {
                result.add(r);
            }
        }
        return result;
    }

    public static List<RoommateRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public static void replaceAll(List<RoommateRequest> all) {
        requests.clear();
        if (all != null) {
            requests.addAll(all);
        }
    }

    public static int getPendingIncomingCount(String receiverId) {
        int count = 0;
        for (RoommateRequest r : requests) {
            if (r.getReceiverId().equals(receiverId) && r.getStatus() == RoommateRequest.Status.PENDING) {
                count++;
            }
        }
        return count;
    }

    public static void acceptRequest(RoommateRequest request) {
        request.setStatus(RoommateRequest.Status.ACCEPTED);
        persist();
    }

    public static void declineRequest(RoommateRequest request) {
        request.setStatus(RoommateRequest.Status.DECLINED);
        persist();
    }

    public static boolean cancelPendingSent(String senderId, String receiverId) {
        boolean removed = requests.removeIf(r -> r.getSenderId().equals(senderId)
                && r.getReceiverId().equals(receiverId)
                && r.getStatus() == RoommateRequest.Status.PENDING);
        if (removed) {
            persist();
        }
        return removed;
    }

    public static RoommateRequest findPendingBetween(String senderId, String receiverId) {
        for (RoommateRequest r : requests) {
            if (r.getSenderId().equals(senderId) && r.getReceiverId().equals(receiverId)
                    && r.getStatus() == RoommateRequest.Status.PENDING) {
                return r;
            }
        }
        return null;
    }
}
