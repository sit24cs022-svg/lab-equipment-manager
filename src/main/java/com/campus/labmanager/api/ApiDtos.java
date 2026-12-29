package com.campus.labmanager.api;

import com.campus.labmanager.checkout.Checkout;
import com.campus.labmanager.equipment.Equipment;
import java.time.LocalDate;

public final class ApiDtos {
    private ApiDtos() {}
    public record EquipmentRequest(String name, String category, String location, int quantity) {}
    public record EquipmentResponse(Long id, String name, String category, String location,
                                    int totalQuantity, int availableQuantity) {
        public static EquipmentResponse from(Equipment item) {
            return new EquipmentResponse(item.getId(), item.getName(), item.getCategory(),
                    item.getLocation(), item.getTotalQuantity(), item.getAvailableQuantity());
        }
    }
    public record CheckoutRequest(Long equipmentId, String borrowerName, LocalDate dueDate) {}
    public record CheckoutResponse(Long id, Long equipmentId, String equipmentName,
                                   String borrowerName, LocalDate checkedOutOn,
                                   LocalDate dueDate, LocalDate returnedOn) {
        public static CheckoutResponse from(Checkout checkout) {
            return new CheckoutResponse(checkout.getId(), checkout.getEquipment().getId(),
                    checkout.getEquipment().getName(), checkout.getBorrowerName(),
                    checkout.getCheckedOutOn(), checkout.getDueDate(), checkout.getReturnedOn());
        }
    }
}
