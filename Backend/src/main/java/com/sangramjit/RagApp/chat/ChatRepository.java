package com.sangramjit.RagApp.chat;

import com.sangramjit.RagApp.workspace.WorkSpace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat,UUID> {
    Optional<Chat> findByIdAndWorkSpace_OwnerIdAndDeletedAtIsNull(
            UUID id,
            UUID ownerId
    );

    List<Chat> findAllByWorkSpace_IdAndWorkSpace_OwnerIdAndDeletedAtIsNullOrderByLastMessageAtDescCreatedAtDesc(
            UUID workSpaceId,
            UUID ownerId
    );
}
