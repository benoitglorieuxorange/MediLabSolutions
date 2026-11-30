package com.bgl.medilabosolutions.backcase.services;


import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import com.bgl.medilabosolutions.backcase.dto.CaseRequestDto;
import com.bgl.medilabosolutions.backcase.dto.CaseResponseDto;
import com.bgl.medilabosolutions.backcase.enums.Status;
import com.bgl.medilabosolutions.backcase.mappers.CaseMapper;
import com.bgl.medilabosolutions.backcase.repositories.CaseRepository;

@Service
public class CaseService {

    private final CaseRepository caseRepository;
    private final CaseMapper caseMapper;

    public CaseService(CaseRepository caseRepository, CaseMapper caseMapper) {
        this.caseRepository = caseRepository;
        this.caseMapper = caseMapper;
    }

    // Create a new case
    @Transactional
    public CaseResponseDto createCase(CaseRequestDto caseRequestDto) {
        var caseEntity = caseMapper.toEntity(caseRequestDto);
        caseRepository.save(caseEntity);
        return caseMapper.toDto(caseEntity);
    }


    // Get all cases
    public List<CaseResponseDto> getAllCases() {
        return caseRepository.findAll()
                .stream()
                .map(caseMapper::toDto)
                .toList();
    }

    // Get all active cases
    public List<CaseResponseDto> getAllActiveCases() {
        return caseRepository.findByStatus(Status.ACTIVE)
                .stream()
                .map(caseMapper::toDto)
                .toList();
    }

    // Get all archived cases
    public List<CaseResponseDto> getAllArchivedCases() {
        return caseRepository.findByStatus(Status.ARCHIVED)
                .stream()
                .map(caseMapper::toDto)
                .toList();
    }

    // Update an existing case
    @Transactional
    public CaseResponseDto updateCase(Long id, CaseRequestDto caseRequestDto) {
        var caseEntity = caseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Case not found"));
        caseMapper.updateEntityFromDto(caseRequestDto, caseEntity);
        caseRepository.save(caseEntity);
        return caseMapper.toDto(caseEntity);
    }
}
