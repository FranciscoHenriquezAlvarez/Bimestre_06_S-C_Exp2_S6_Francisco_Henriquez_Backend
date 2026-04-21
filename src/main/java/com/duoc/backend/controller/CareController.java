package com.duoc.backend.controller;

import com.duoc.backend.dto.request.CareRequest;
import com.duoc.backend.dto.response.CareResponse;
import com.duoc.backend.model.Care;
import com.duoc.backend.service.CareService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/care")
public class CareController {

    private final CareService careService;

    public CareController(CareService careService) {
        this.careService = careService;
    }

    @GetMapping
    public List<CareResponse> getAllCares() {
        return careService.getAllCares().stream()
                .map(CareResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public CareResponse getCareById(@PathVariable Long id) {
        Care care = careService.getCareById(id);
        return CareResponse.fromEntity(care);
    }

    @PostMapping
    public CareResponse saveCare(@RequestBody CareRequest request) {
        Care care = careService.saveCare(request);
        return CareResponse.fromEntity(care);
    }

    @DeleteMapping("/{id}")
    public void deleteCare(@PathVariable Long id) {
        careService.deleteCare(id);
    }
}
