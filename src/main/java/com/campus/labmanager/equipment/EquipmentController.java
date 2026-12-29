package com.campus.labmanager.equipment;

import com.campus.labmanager.api.ApiDtos.EquipmentRequest;
import com.campus.labmanager.api.ApiDtos.EquipmentResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {
    private final EquipmentService service;
    public EquipmentController(EquipmentService service) { this.service = service; }

    @GetMapping
    public List<EquipmentResponse> listEquipment() { return service.listEquipment(); }

    @PostMapping
    public EquipmentResponse addEquipment(@RequestBody EquipmentRequest request) {
        return service.addEquipment(request);
    }
}
