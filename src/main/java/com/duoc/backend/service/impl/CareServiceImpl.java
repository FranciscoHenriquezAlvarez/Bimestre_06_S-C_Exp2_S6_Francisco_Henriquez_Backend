package com.duoc.backend.service.impl;

import com.duoc.backend.dto.request.CareRequest;
import com.duoc.backend.exception.ResourceNotFoundException;
import com.duoc.backend.model.Care;
import com.duoc.backend.repository.CareRepository;
import com.duoc.backend.service.CareService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CareServiceImpl implements CareService {

    private final CareRepository careRepository;

    public CareServiceImpl(CareRepository careRepository) {
        this.careRepository = careRepository;
    }

    @Override
    public List<Care> getAllCares() {
        return careRepository.findAll();
    }

    @Override
    public Care getCareById(Long id) {
        return careRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado con id " + id));
    }

    @Override
    public Care saveCare(CareRequest request) {
        Care care = request.toEntity();
        return careRepository.save(care);
    }

    @Override
    public void deleteCare(Long id) {
        if (!careRepository.existsById(id)) {
            throw new ResourceNotFoundException("Servicio no encontrado con id " + id);
        }
        careRepository.deleteById(id);
    }
}
