package com.sangramjit.RagApp.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    Optional<Document> findByIdAndWorkSpace_OwnerIdAndDeletedAtIsNull(
            UUID id,UUID ownerId);

    /** For system code (job handlers) that already resolved the document and isn't checking ownership. */
    Optional<Document> findByIdAndDeletedAtIsNull(UUID id);

    Optional<Document> findByWorkSpace_IdAndChecksumSha256AndDeletedAtIsNull(
            UUID workspaceId, String checksum);

    Optional<Document> findByIdAndWorkSpace_IdAndDeletedAtIsNull(
            UUID id, UUID workspaceId);

// :q must never be bound as an actual null. Hibernate/PgJDBC can't infer a
    // JDBC type for a null String parameter used inside concat()/lower(), and
    // default it to bytea — the query then fails with "function lower(bytea)
    // does not exist", even inside a "(:q is null or ...)" short-circuit guard,
    // since Postgres type-checks the whole expression at parse time regardless
    // of which branch runs (confirmed against spring-data-jpa#3928). The fix
    // lives on the caller (DocumentService.search): it normalizes a null q to
    // "" before this query ever sees it, so :q always binds as a real String
    // and the guard below is unnecessary — "" matches everything via LIKE '%%'.

    @Query("""
            select d from Document d
            where d.workSpace.id = :workspaceId and d.deletedAt is null
              and (:status is null or d.status = :status)
              and (:sourceType is null or d.sourceType = :sourceType)
              and lower(d.displayName) like lower(concat('%', :q, '%'))
            order by d.createdAt desc
            """)
    Page<Document> search(@Param("workspaceId") UUID workspaceId,
                          @Param("status") DocumentStatus status,
                          @Param("sourceType") SourceType sourceType,
                          @Param("q") String q,
                          Pageable pageable);

}
