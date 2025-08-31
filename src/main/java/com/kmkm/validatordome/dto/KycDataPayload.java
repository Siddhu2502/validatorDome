package com.kmkm.validatordome.dto;

public record KycDataPayload(
    String aadhaarData,
    String panData,
    String marksheetData
) {}