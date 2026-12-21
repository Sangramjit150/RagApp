package com.sangramjit.RagApp.ai.chat.dto;

import com.sangramjit.RagApp.ai.context.Citation;

import java.util.List;

public record GroundedAnswer(
    String content,
    List<Citation>citations,
    boolean grounded,
    boolean truncated
) {
}
