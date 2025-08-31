package com.kmkm.validatordome.controller;

import com.kmkm.validatordome.dto.KycDataPayload;
import com.kmkm.validatordome.service.ValidationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ValidationController {
    
    private final ValidationService validationService;

    public ValidationController(ValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/validate")
    @PreAuthorize("hasAuthority('SCOPE_kyc:validate')")
    public Map<String, Object> handleValidation(@RequestBody KycDataPayload payload) {
        System.out.println("==================== VALIDATOR DOME TRIGGERED ====================");
        System.out.println("Received Aadhaar Data: " + payload.aadhaarData());
        System.out.println("Received PAN Data: " + payload.panData());
        System.out.println("Received Marksheet Data: " + payload.marksheetData());

        Map<String, Object> result = validationService.performValidation(payload);

        System.out.println("Final Validation Result: " + result);
        System.out.println("==================================================================");

        return result;
    }
}