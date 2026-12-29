package com.campus.labmanager.checkout;

import com.campus.labmanager.api.ApiDtos.CheckoutRequest;
import com.campus.labmanager.api.ApiDtos.CheckoutResponse;
import com.campus.labmanager.equipment.Equipment;
import com.campus.labmanager.equipment.EquipmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@Service
public class CheckoutService {
    private final CheckoutRepository checkoutRepository;
    private final EquipmentRepository equipmentRepository;

    public CheckoutService(CheckoutRepository checkoutRepository, EquipmentRepository equipmentRepository) {
        this.checkoutRepository = checkoutRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Transactional(readOnly = true)
    public List<CheckoutResponse> listCheckouts() {
        return checkoutRepository.findAllByOrderByCheckedOutOnDesc()
                .stream().map(CheckoutResponse::from).toList();
    }

    @Transactional
    public CheckoutResponse checkOut(CheckoutRequest request) {
        if (request.equipmentId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an equipment item.");
        }
        if (request.borrowerName() == null || request.borrowerName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Borrower name is required.");
        }
        if (request.dueDate() == null || request.dueDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Due date must be today or later.");
        }
        Equipment item = equipmentRepository.findById(request.equipmentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found."));
        if (item.getAvailableQuantity() < 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No copies are available right now.");
        }
        item.checkOutOne();
        equipmentRepository.save(item);
        Checkout saved = checkoutRepository.save(
                new Checkout(item, request.borrowerName().trim(), request.dueDate()));
        return CheckoutResponse.from(saved);
    }

    @Transactional
    public CheckoutResponse checkIn(Long checkoutId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Checkout not found."));
        if (checkout.isReturned()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This item has already been returned.");
        }
        checkout.markReturned();
        checkout.getEquipment().checkInOne();
        checkoutRepository.save(checkout);
        equipmentRepository.save(checkout.getEquipment());
        return CheckoutResponse.from(checkout);
    }
}
