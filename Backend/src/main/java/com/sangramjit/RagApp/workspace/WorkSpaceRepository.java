package com.sangramjit.RagApp.workspace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkSpaceRepository extends JpaRepository<WorkSpace, UUID> {

   Optional<WorkSpace> findByIdAndOwnerIdAndDeletedAtIsNull(UUID id,UUID ownerId);

    List<WorkSpace>findAllByOwnerIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID ownerId);
    long countByOwnerIdAndDeletedAtIsNull(UUID id);

    @Query("""
    SELECT COUNT(w)
    FROM WorkSpace w
    WHERE w.ownerId = :ownerId
      AND LOWER(w.name) = LOWER(:name)
      AND w.deletedAt IS NULL
    """)
    long existsByOwnerAndName(@Param("ownerId")UUID ownerId,
                                 @Param("name")String name);

}
