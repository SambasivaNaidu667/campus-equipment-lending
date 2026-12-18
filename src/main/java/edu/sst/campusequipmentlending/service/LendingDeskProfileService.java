package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profiles;

    public LendingDeskProfileService(LendingDeskProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setEmail(uniqueEmail(request.email(), profile.getId()));
        profile.setDeskName(request.deskName());
        profile.setEquipmentSummary(request.equipmentSummary());
        profile.setSupportedCategories(request.supportedCategories());
        return toResponse(profiles.save(profile));
    }

    public List<LendingDeskProfileResponse> findAll() {
        return profiles.findAll().stream().map(this::toResponse).toList();
    }

    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(requireProfile(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = requireProfile(id);
        profile.setEmail(uniqueEmail(request.email(), profile.getId()));
        profile.setDeskName(request.deskName());
        profile.setEquipmentSummary(request.equipmentSummary());
        profile.setSupportedCategories(request.supportedCategories());
        return toResponse(profile);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = requireProfile(id);
        if (request.email() != null) {
            profile.setEmail(uniqueEmail(request.email(), profile.getId()));
        }
        if (request.deskName() != null) {
            profile.setDeskName(request.deskName());
        }
        if (request.equipmentSummary() != null) {
            profile.setEquipmentSummary(request.equipmentSummary());
        }
        if (request.supportedCategories() != null) {
            profile.setSupportedCategories(request.supportedCategories());
        }
        return toResponse(profile);
    }

    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        return profiles.findDistinctByTag(tag.strip()).stream().map(this::toResponse).toList();
    }

    private LendingDeskProfile requireProfile(Long id) {
        return profiles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Desk not found"));
    }

    private String uniqueEmail(String email, Long profileId) {
        String normalized = email.toLowerCase(Locale.ROOT);
        if (profiles.findByEmailIgnoreCase(normalized)
                .filter(existing -> !existing.getId().equals(profileId)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
        return normalized;
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(profile.getId(), profile.getDeskName(), profile.getEmail(),
                profile.getEquipmentSummary(), Set.copyOf(profile.getSupportedCategories()));
    }
}
