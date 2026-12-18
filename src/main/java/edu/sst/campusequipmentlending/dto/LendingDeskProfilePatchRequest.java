package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record LendingDeskProfilePatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 150) String deskName,
        @Email @Size(min = 1, max = 254) String email,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String equipmentSummary,
        @Size(min = 1) Set<@NotBlank @Size(max = 80) String> supportedCategories) {
}
