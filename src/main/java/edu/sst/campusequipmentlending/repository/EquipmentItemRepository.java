package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {

    List<EquipmentItem> findByOwner_Id(Long ownerId);

    @Query("""
            select distinct e from EquipmentItem e
            join e.categories tag
            where lower(tag) = lower(:tag)
            """)
    List<EquipmentItem> findDistinctByTag(@Param("tag") String tag);
}
