package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record EquipmentItemResponse(
        Long id,
        String assetName,
        String description,
        Set<String> categories,
        Long ownerId) {
}
