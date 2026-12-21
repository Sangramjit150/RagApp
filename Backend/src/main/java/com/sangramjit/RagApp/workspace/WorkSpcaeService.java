package com.sangramjit.RagApp.workspace;

import com.sangramjit.RagApp.common.ApiException;
import com.sangramjit.RagApp.common.ErrorCode;
import com.sangramjit.RagApp.workspace.dto.CreateWorkSpaceRequest;
import com.sangramjit.RagApp.workspace.dto.UpdateWorkSpaceRequest;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkSpcaeService {
    private final WorkSpaceRepository workSpaceRepository;

    @Transactional
    public WorkSpace create(UUID ownerId, CreateWorkSpaceRequest request){
        if(workSpaceRepository.existsByOwnerAndName(ownerId, request.name().trim())>0){
            throw new ApiException(ErrorCode.ALREADY_EXISTS,"A workspace already exists");
        }
        WorkSpace ws=WorkSpace.create(ownerId, request.name().trim(), request.description() );
        if(request.color()!=null){
            ws.setColor(request.color());
        }
       return workSpaceRepository.save(ws);
        
    }

    @Transactional
    public List<WorkSpace>listForOwner(UUID ownerId){
        return workSpaceRepository.findAllByOwnerIdAndDeletedAtIsNullOrderByCreatedAtDesc(ownerId);
    }

    @Transactional
    public WorkSpace getByIdAndOwnerId(UUID id,UUID ownerId) throws Exception{

        Optional<WorkSpace> result =
                workSpaceRepository.findByIdAndOwnerIdAndDeletedAtIsNull(
                        id, ownerId
                );

        return workSpaceRepository.findByIdAndOwnerIdAndDeletedAtIsNull(id, ownerId)
                .orElseThrow(()->new ApiException(ErrorCode.NOT_FOUND,
                        "The workspace doesnot exists"));

    }

    @Transactional
    public WorkSpace updateWorkSpace(UUID workSpaceId, UUID ownerId, UpdateWorkSpaceRequest request)
            throws Exception {
        WorkSpace ws = getByIdAndOwnerId(workSpaceId, ownerId);
        if (request.name() != null &&
                !request.name().isBlank()
                && !request.name().equals(ws.getName())) {
            if (workSpaceRepository.existsByOwnerAndName(ownerId, request.name().trim())>0) {
                throw new ApiException(ErrorCode.ALREADY_EXISTS, "A workspace with this name already exists");
            }
        }
        if (request.description() != null) {
            ws.setDescription(request.description());
        }
        if (request.color() != null) {

        }
        return workSpaceRepository.save(ws);
    }

    @Transactional
    public String delete(UUID workSpaceId,UUID ownerId) throws Exception {
        WorkSpace ws=getByIdAndOwnerId(workSpaceId,ownerId);
        ws.softDelete();
        workSpaceRepository.save(ws);

        return "WorkSpace Deleted Successfully";
    }

    @Transactional
    public void adjustCounters(UUID workspaceId, int docDelta, long bytesDelta) {
        WorkSpace ws = workSpaceRepository.findById(workspaceId).orElseThrow(() -> ApiException.notFound("Workspace"));
        ws.setDocCount(Math.max(0, ws.getDocCount() + docDelta));
        ws.setBytesUsed(Math.max(0, ws.getBytesUsed() + bytesDelta));
        workSpaceRepository.save(ws);
    }

    @Transactional
    public void adjustChatCounters(UUID workspaceId,int delta){
        WorkSpace workSpace=workSpaceRepository.findById(workspaceId).
                orElseThrow(()->ApiException.notFound("WorkSpace"));
        workSpace.setChatCount(Math.max(0, workSpace.getChatCount())+delta);
        workSpaceRepository.save(workSpace);
    }


}
