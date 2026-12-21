package com.sangramjit.RagApp.workspace;

import com.sangramjit.RagApp.common.ApiResponse;
import com.sangramjit.RagApp.security.CurrentUser;
import com.sangramjit.RagApp.workspace.dto.CreateWorkSpaceRequest;
import com.sangramjit.RagApp.workspace.dto.UpdateWorkSpaceRequest;
import com.sangramjit.RagApp.workspace.dto.WorkSpaceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workspace")
@RequiredArgsConstructor
public class WorkSpaceController {
    private final WorkSpcaeService service;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkSpaceResponse>createWorkSpace(@CurrentUser UUID userId,
                                                         @Valid @RequestBody CreateWorkSpaceRequest
                                                         request){
        WorkSpace ws=service.create(userId,request);
        return ApiResponse.ok(WorkSpaceResponse.response(ws));
    }

    @GetMapping("/myLists")
    public ApiResponse<List<WorkSpaceResponse>>getMyWorkSpaces(@CurrentUser UUID id){
        List<WorkSpaceResponse>myWorkSpaces=service.listForOwner(id).stream()
                .map(WorkSpaceResponse::response).toList();
        return ApiResponse.ok(myWorkSpaces);
    }

    @GetMapping("/ws/{workSpaceId}")
    public ApiResponse<WorkSpaceResponse>getWorkSpace(@PathVariable UUID workSpaceId,
                                                      @CurrentUser UUID userId) throws Exception {
        WorkSpace workSpace=service.getByIdAndOwnerId(workSpaceId,userId);
        WorkSpaceResponse convert2response=WorkSpaceResponse.response(workSpace);
        return ApiResponse.ok(convert2response);
    }

    @PatchMapping("/update/{workSpaceId}")
    public ApiResponse<WorkSpaceResponse>updateWorkSpace(@PathVariable UUID workSpaceId,
                                                         @CurrentUser UUID userId,
                                                         @Valid  @RequestBody UpdateWorkSpaceRequest
                                                                     request) throws Exception {

        return ApiResponse.ok(WorkSpaceResponse.response
                (service.updateWorkSpace(workSpaceId, userId, request)));
    }

    @DeleteMapping("/delete/{workSpaceId}")
    public ApiResponse<String>delete(@PathVariable UUID workSpaceId,@CurrentUser UUID userId) throws Exception {
        service.delete(workSpaceId, userId);
        return ApiResponse.ok("WorkSpace is deleted succeessfully");
    }
}
