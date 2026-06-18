package com.mycompany.pbl.utility;

import com.mycompany.pbl.Room;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomPricingUtilsTest {

    @Test
    void basePriceWithNoAmenities() {
        Room room = new Room("R1", "B1", 1, "101", 2);
        assertEquals(6000.0, RoomPricingUtils.calculateMonthlyPricePerBed(room));
    }

    @Test
    void priceIncreasesWithAmenities() {
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHasAC(true);
        room.setHasWifi(true);
        // 6000 + 2500 + 500 = 9000
        assertEquals(9000.0, RoomPricingUtils.calculateMonthlyPricePerBed(room));
    }

    @Test
    void fullAmenitiesStack() {
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHasAC(true);
        room.setHasAttachedBathroom(true);
        room.setHasWifi(true);
        room.setHasFurnished(true);
        room.setHasKitchen(true);
        room.setHasLaundry(true);
        // 6000 + 2500 + 2000 + 500 + 1500 + 800 + 700 = 14000
        assertEquals(14000.0, RoomPricingUtils.calculateMonthlyPricePerBed(room));
    }

    @Test
    void applyPriceFromAmenitiesUpdatesRoom() {
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHasAC(true);
        RoomPricingUtils.applyPriceFromAmenities(room);
        assertEquals(8500.0, room.getMonthlyPricePerBed());
    }

    @Test
    void nullRoomReturnsZero() {
        assertEquals(0.0, RoomPricingUtils.calculateMonthlyPricePerBed(null));
        RoomPricingUtils.applyPriceFromAmenities(null);
    }

    @Test
    void deluxeAndSuiteMultipliers() {
        Room deluxe = new Room("R1", "B1", 1, "101", 2);
        deluxe.setRoomType("deluxe");
        assertEquals(6900.0, RoomPricingUtils.calculateMonthlyPricePerBed(deluxe));

        Room suite = new Room("R2", "B1", 1, "102", 2);
        suite.setRoomType("suite");
        assertEquals(7500.0, RoomPricingUtils.calculateMonthlyPricePerBed(suite));
    }
}
