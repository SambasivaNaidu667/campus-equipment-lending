package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class EquipmentItemService {

    private final EquipmentItemRepository items;
    private final LendingDeskProfileRepository profiles;

    public EquipmentItemService(EquipmentItemRepository items, LendingDeskProfileRepository profiles) {
        this.items = items;
        this.profiles = profiles;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        EquipmentItem item = new EquipmentItem();
        item.setOwner(requireOwner(request.ownerId()));
        item.setAssetName(request.assetName());
        item.setDescription(request.description());
        item.setCategories(request.categories());
        return toResponse(items.save(item));
    }

    public List<EquipmentItemResponse> findAll() {
        return items.findAll().stream().map(this::toResponse).toList();
    }

    public EquipmentItemResponse findById(Long id) {
        return toResponse(requireItem(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = requireItem(id);
        item.setOwner(requireOwner(request.ownerId()));
        item.setAssetName(request.assetName());
        item.setDescription(request.description());
        item.setCategories(request.categories());
        return toResponse(item);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = requireItem(id);
        if (request.ownerId() != null) {
            item.setOwner(requireOwner(request.ownerId()));
        }
        if (request.assetName() != null) {
            item.setAssetName(request.assetName());
        }
        if (request.description() != null) {
            item.setDescription(request.description());
        }
        if (request.categories() != null) {
            item.setCategories(request.categories());
        }
        return toResponse(item);
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        return items.findDistinctByTag(tag.strip()).stream().map(this::toResponse).toList();
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        return items.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private EquipmentItem requireItem(Long id) {
        return items.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    private LendingDeskProfile requireOwner(Long ownerId) {
        return profiles.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        return new EquipmentItemResponse(item.getId(), item.getAssetName(), item.getDescription(),
                Set.copyOf(item.getCategories()), item.getOwner().getId());
    }
}
