package com.campus.labmanager.equipment;

import com.campus.labmanager.api.ApiDtos.EquipmentRequest;
import com.campus.labmanager.api.ApiDtos.EquipmentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class EquipmentService {
    private final EquipmentRepository repository;
    public EquipmentService(EquipmentRepository repository) { this.repository = repository; }

    public List<EquipmentResponse> listEquipment() {
        return repository.findAllByOrderByNameAsc().stream().map(EquipmentResponse::from).toList();
    }

    public EquipmentResponse addEquipment(EquipmentRequest request) {
        if (request.name() == null || request.name().isBlank()
                || request.category() == null || request.category().isBlank()
                || request.location() == null || request.location().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, category, and location are required.");
        }
        if (request.quantity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1.");
        }
        Equipment saved = repository.save(new Equipment(request.name().trim(), request.category().trim(),
                request.location().trim(), request.quantity()));
        return EquipmentResponse.from(saved);
    }
}
