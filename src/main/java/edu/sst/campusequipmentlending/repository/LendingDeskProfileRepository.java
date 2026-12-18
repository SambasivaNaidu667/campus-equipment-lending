package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {

    Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);

    @Query("""
            select distinct e from LendingDeskProfile e
            join e.supportedCategories tag
            where lower(tag) = lower(:tag)
            """)
    List<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag);
}
