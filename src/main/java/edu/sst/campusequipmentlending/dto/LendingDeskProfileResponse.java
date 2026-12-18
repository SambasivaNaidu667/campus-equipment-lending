package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record LendingDeskProfileResponse(
        Long id,
        String deskName,
        String email,
        String equipmentSummary,
        Set<String> supportedCategories) {
}
