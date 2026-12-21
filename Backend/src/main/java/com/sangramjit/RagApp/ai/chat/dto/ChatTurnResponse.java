package com.sangramjit.RagApp.ai.chat.dto;

import com.sangramjit.RagApp.ai.context.Citation;
import com.sangramjit.RagApp.message.Message;
import com.sangramjit.RagApp.message.dto.MessageResponse;

import java.util.List;

public record ChatTurnResponse(
        MessageResponse userMessage,
        MessageResponse assistantMessage,
        List<CitationResponse> citations,
        boolean grounded,
        boolean truncated
) {

}
