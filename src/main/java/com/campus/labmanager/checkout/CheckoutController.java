package com.campus.labmanager.checkout;

import com.campus.labmanager.api.ApiDtos.CheckoutRequest;
import com.campus.labmanager.api.ApiDtos.CheckoutResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/checkouts")
public class CheckoutController {
    private final CheckoutService service;
    public CheckoutController(CheckoutService service) { this.service = service; }

    @GetMapping
    public List<CheckoutResponse> listCheckouts() { return service.listCheckouts(); }

    @PostMapping
    public CheckoutResponse checkOut(@RequestBody CheckoutRequest request) {
        return service.checkOut(request);
    }

    @PutMapping("/{id}/return")
    public CheckoutResponse checkIn(@PathVariable Long id) { return service.checkIn(id); }
}
