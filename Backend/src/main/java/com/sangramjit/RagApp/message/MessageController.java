package com.sangramjit.RagApp.message;

import com.sangramjit.RagApp.ai.chat.ChatTurnService;
import com.sangramjit.RagApp.ai.chat.dto.ChatTurnResponse;
import com.sangramjit.RagApp.ai.chat.dto.CitationResponse;
import com.sangramjit.RagApp.common.ApiResponse;
import com.sangramjit.RagApp.common.CursorPage;
import com.sangramjit.RagApp.message.dto.CreateMessageRequest;
import com.sangramjit.RagApp.message.dto.MessageResponse;
import com.sangramjit.RagApp.security.CurrentUser;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;
    private final ChatTurnService chatTurnService;
    @PostMapping("/create/{chatId}/message")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ChatTurnResponse>create(@CurrentUser UUID userId, @PathVariable UUID chatId,
                                               @Valid @RequestBody CreateMessageRequest request){

        ChatTurnService.Turn turn=chatTurnService.ask(chatId,userId,request.content());

        ChatTurnResponse response=(new ChatTurnResponse(
                MessageResponse.from(turn.userMessage()),
                MessageResponse.from(turn.assistantMessage()),
                turn.answer().citations().stream().map(CitationResponse::from).toList(),
                turn.answer().grounded(),
                turn.answer().truncated()));

        return ApiResponse.ok(response);
    }

    @GetMapping("/get/{chatId}")
    public ApiResponse<CursorPage<MessageResponse>> list(
            @CurrentUser UUID userId, @PathVariable UUID chatId,
            @RequestParam(required = false) Long beforeSeq,
            @RequestParam(defaultValue = "50") int limit) {
        CursorPage<Message> page = messageService.list(chatId,
                userId, beforeSeq, limit);
        var items = page.items().stream().map(MessageResponse::from).toList();
        return ApiResponse.ok(new CursorPage<>(items,
                page.nextCursor(), page.hasMore()));
    }
}
