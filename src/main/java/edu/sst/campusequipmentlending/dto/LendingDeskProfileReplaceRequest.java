package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @Size(max = 150) String deskName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 2000) String equipmentSummary,
        @NotEmpty Set<@NotBlank @Size(max = 80) String> supportedCategories) {
}
