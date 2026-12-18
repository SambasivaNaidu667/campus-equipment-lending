package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record EquipmentItemPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 150) String assetName,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String description,
        @Size(min = 1) Set<@NotBlank @Size(max = 80) String> categories,
        @Positive Long ownerId) {
}
