package com.sangramjit.RagApp.chat;

import com.sangramjit.RagApp.chat.dto.AttachDocumentsRequest;
import com.sangramjit.RagApp.chat.dto.ChatBuildRequest;
import com.sangramjit.RagApp.chat.dto.ChatResponse;
import com.sangramjit.RagApp.chat.dto.UpdateChatRequest;
import com.sangramjit.RagApp.common.ApiResponse;
import com.sangramjit.RagApp.document.dto.DocumentResponse;
import com.sangramjit.RagApp.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.model.openai.autoconfigure.OpenAiChatProperties;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @PostMapping("/create/{wsId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ChatResponse>create(@CurrentUser UUID userId, @PathVariable UUID wsId,
                                           @Valid @RequestBody ChatBuildRequest request) throws Exception {
        return ApiResponse.ok(ChatResponse.from(chatService.createChat(wsId,userId,request)));
    }


    @GetMapping("/getChatList/{wsId}")
    public ApiResponse<List<ChatResponse>>getList(@CurrentUser UUID userId,@PathVariable UUID wsId){
        return ApiResponse.ok(chatService.getChatList(wsId,userId).
                stream().map(ChatResponse::from).toList());
    }


    @GetMapping("/getByChatId/{chatId}")
    public ApiResponse<ChatResponse>getChat(@CurrentUser UUID userId,@PathVariable UUID chatId){
        return ApiResponse.ok(ChatResponse.from(chatService.getById(chatId,userId)));
    }

    @PatchMapping("/rename/{chatId}")
    public ApiResponse<ChatResponse>rename(@CurrentUser UUID userId, @PathVariable UUID chatId,
                                           @Valid @RequestBody UpdateChatRequest request){
        return ApiResponse.ok(ChatResponse.from(chatService.renameChat(chatId,userId,request)));
    }

    @DeleteMapping("/delete/{chatId}")
    public ApiResponse<Void>delete(@CurrentUser UUID userId,@PathVariable UUID chatId){
       chatService.deleteChat(chatId,userId);
       return ApiResponse.ok(null);
    }

    @PostMapping("/attach/{chatId}")
    public ApiResponse<Void>attach(@CurrentUser UUID userId, @PathVariable UUID chatId,
                                   @Valid @RequestBody AttachDocumentsRequest request){
        chatService.attachDocuments(chatId,userId,request.docIds());
        return ApiResponse.ok(null);
    }

    @GetMapping("/getAttachList/{chatId}")
    public ApiResponse<List<DocumentResponse>>getAttachedList(@CurrentUser UUID userId,@PathVariable
                                                              UUID chatId){
        List<DocumentResponse>responseList=chatService.listAttachedDocuments(chatId,userId).stream()
                .map(DocumentResponse::getResponse).toList();
        return ApiResponse.ok(responseList);
    }

    @DeleteMapping("/detach/{chatId}/docs/{docId}")
    public ApiResponse<Void>detachDocs(@CurrentUser UUID userId,@PathVariable UUID chatId,@PathVariable
                                       UUID docId){
        chatService.detachDocuments(chatId,userId,docId);
        return ApiResponse.ok(null);
    }

}
