package com.duoc.backend.service;

import com.duoc.backend.dto.request.CareRequest;
import com.duoc.backend.model.Care;

import java.util.List;

public interface CareService {
    List<Care> getAllCares();
    Care getCareById(Long id);
    Care saveCare(CareRequest request);
    void deleteCare(Long id);
}
