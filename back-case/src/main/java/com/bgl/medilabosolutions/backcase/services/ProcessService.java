package com.bgl.medilabosolutions.backcase.services;

import com.bgl.medilabosolutions.backcase.dto.ProcessRequestDto;
import com.bgl.medilabosolutions.backcase.repositories.CaseRepository;
import org.springframework.stereotype.Service;


@Service
public class ProcessService {


    private final CaseRepository caseRepository;

    public ProcessService(CaseRepository caseRepository) {
        this.caseRepository = caseRepository;
    }

    // GetCaseByID
    public ProcessRequestDto getCaseById(Long id) {
        var caseEntity = caseRepository.findById(id).orElseThrow(() -> new RuntimeException("Case not found"));
        return new ProcessRequestDto(
                caseEntity.getSexe(),
                caseEntity.getDateNaissance()
        );
    }

}


