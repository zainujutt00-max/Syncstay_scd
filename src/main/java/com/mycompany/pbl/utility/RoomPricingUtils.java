package com.mycompany.pbl.utility;

import com.mycompany.pbl.Room;

public final class RoomPricingUtils {
    public static final double BASE_PRICE = 6000.0;
    public static final double AC_ADDON = 2500.0;
    public static final double ATTACHED_BATH_ADDON = 2000.0;
    public static final double WIFI_ADDON = 500.0;
    public static final double FURNISHED_ADDON = 1500.0;
    public static final double KITCHEN_ADDON = 800.0;
    public static final double LAUNDRY_ADDON = 700.0;

    private RoomPricingUtils() {}

    public static double calculateMonthlyPricePerBed(Room room) {
        if (room == null) {
            return 0.0;
        }
        double price = BASE_PRICE;
        if (room.isHasAC()) {
            price += AC_ADDON;
        }
        if (room.isHasAttachedBathroom()) {
            price += ATTACHED_BATH_ADDON;
        }
        if (room.isHasWifi()) {
            price += WIFI_ADDON;
        }
        if (room.isHasFurnished()) {
            price += FURNISHED_ADDON;
        }
        if (room.isHasKitchen()) {
            price += KITCHEN_ADDON;
        }
        if (room.isHasLaundry()) {
            price += LAUNDRY_ADDON;
        }
        String roomType = room.getRoomType();
        if (roomType != null) {
            if ("deluxe".equalsIgnoreCase(roomType.trim())) {
                price *= 1.15;
            } else if ("suite".equalsIgnoreCase(roomType.trim())) {
                price *= 1.25;
            }
        }
        return Math.round(price / 100.0) * 100.0;
    }

    public static void applyPriceFromAmenities(Room room) {
        if (room != null) {
            room.setMonthlyPricePerBed(calculateMonthlyPricePerBed(room));
        }
    }
}
