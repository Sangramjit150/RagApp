package com.sangramjit.RagApp.chat;

import com.sangramjit.RagApp.chat.dto.ChatBuildRequest;
import com.sangramjit.RagApp.chat.dto.UpdateChatRequest;
import com.sangramjit.RagApp.common.ApiException;
import com.sangramjit.RagApp.common.ErrorCode;
import com.sangramjit.RagApp.document.Document;
import com.sangramjit.RagApp.document.DocumentRepository;
import com.sangramjit.RagApp.workspace.WorkSpace;
import com.sangramjit.RagApp.workspace.WorkSpaceRepository;
import com.sangramjit.RagApp.workspace.WorkSpcaeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;
    private final WorkSpaceRepository workSpaceRepository;
    private final WorkSpcaeService workSpcaeService;
    private final DocumentRepository documentRepository;
    private final ChatDocumentRepository chatDocumentRepository;

    @Transactional
    public Chat createChat(UUID workspaceId, UUID ownerId, ChatBuildRequest chatBuildRequest) throws Exception {
        WorkSpace workSpace=workSpcaeService.getByIdAndOwnerId(workspaceId,ownerId);
        Chat chat=Chat.create(workSpace,ownerId,chatBuildRequest.title());
        chat=chatRepository.save(chat);
        workSpcaeService.adjustChatCounters(workspaceId,1);

        return chat;
    }

    @Transactional(readOnly = true)
    public Chat getById(UUID chatId,UUID ownerId){
        return chatRepository.findByIdAndWorkSpace_OwnerIdAndDeletedAtIsNull(chatId, ownerId)
                .orElseThrow(()-> ApiException.notFound("Chat not found"));
    }

    @Transactional(readOnly = true)
    public List<Chat>getChatList(UUID workspaceId,UUID ownerId){
        return chatRepository.findAllByWorkSpace_IdAndWorkSpace_OwnerIdAndDeletedAtIsNullOrderByLastMessageAtDescCreatedAtDesc
                (workspaceId, ownerId);
    }

    @Transactional
    public Chat renameChat(UUID chatId, UUID ownerId, UpdateChatRequest chatRequest){
        Chat chat=getById(chatId, ownerId);
        chat.setTitle(chatRequest.title().trim());
        return chatRepository.save(chat);
    }

    @Transactional
    public void deleteChat(UUID chatId,UUID ownerId){
    Chat chat=getById(chatId, ownerId);
    chat.softDelete();
    chatRepository.save(chat);
    workSpcaeService.adjustChatCounters(chat.getWorkSpace().getId(),-1);
    }


    @Transactional
    public void attachDocuments(UUID chatId,UUID ownerId,List<UUID>docIds){
        Chat chat=getById(chatId,ownerId);
        attach(chat,chat.getWorkSpace().getId(),ownerId,docIds);
    }

    @Transactional(readOnly = true)
    public List<Document>listAttachedDocuments(UUID chatId,UUID ownerId){
        Chat chat=getById(chatId,ownerId);
        List<UUID>documentIds=chatDocumentRepository.findAllById_ChatId(chat.getId()
        ).stream().map(cd->cd.getId().getDocumentId()).toList();
        return documentRepository.findAllById(documentIds);
    }

    @Transactional
    public void detachDocuments(UUID chatId,UUID ownerId,UUID docId){
        Chat chat=getById(chatId, ownerId);
        chatDocumentRepository.deleteByChatIdAndDocumentId(chat.getId(),docId);
    }

    private void attach(Chat chat, UUID workspaceId, UUID attachedBy, List<UUID> docIds) {
        for(UUID docId:docIds){
            documentRepository.findByIdAndWorkSpace_IdAndDeletedAtIsNull(docId,workspaceId)
                    .orElseThrow(()->new ApiException(ErrorCode.CROSS_WORKSPACE,
                            "Document"+docId+"doesnot belong to this workspace"));

            if(!chatDocumentRepository.existsById_ChatIdAndId_DocumentId(chat.getId(),docId)){
                chatDocumentRepository.save(ChatDocument.attach(chat.getId(),docId,attachedBy));
            }
        }
    }

}
