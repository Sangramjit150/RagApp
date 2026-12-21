package com.sangramjit.RagApp.ai.chat;

import com.sangramjit.RagApp.ai.chat.dto.GroundedAnswer;
import com.sangramjit.RagApp.ai.context.ContextAssembler;
import com.sangramjit.RagApp.ai.context.PromptContext;
import com.sangramjit.RagApp.ai.retrieve.ChunkRetrievalService;
import com.sangramjit.RagApp.ai.retrieve.RetrievedChunk;
import com.sangramjit.RagApp.ai.token.TokenCounter;
import com.sangramjit.RagApp.chat.Chat;
import com.sangramjit.RagApp.chat.ChatDocument;
import com.sangramjit.RagApp.chat.ChatDocumentRepository;
import com.sangramjit.RagApp.config.ChatModelProperties;
import com.sangramjit.RagApp.message.Message;
import com.sangramjit.RagApp.message.MessageRole;
import com.sangramjit.RagApp.message.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AbstractMessage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RagAnswerService {

    private final ChatDocumentRepository chatDocumentRepository;
    private final ChunkRetrievalService chunkRetrievalService;
    private final MessageService messageService;
    private final ChatModelProperties chatModelProperties;
    private final TokenCounter tokenCounter;
    private static final int HISTORY_MESSAGES=20;
    private final ContextAssembler contextAssembler;
    private final AnswerGenerator answerGenerator;

    private static final String NO_EVIDENCE_REPLY =
            "I couldn't find anything in this workspace's documents that answers that. "
                    + "Try rephrasing the question, or check that the relevant document "
                    + "has finished processing.";
    public GroundedAnswer generate(Chat chat, Message userMessage){
        //Actual question the user wants to ask
        String question= userMessage.getContent();
        UUID workSpaceId=chat.getWorkSpace().getId();

        List<UUID>scope=retrievalScope(chat.getId());
        List<RetrievedChunk>retrievedChunks=chunkRetrievalService.
                retrieve(workSpaceId,question,scope,null);
        List<org.springframework.ai.chat.messages.Message>history=trimmedHistory(chat.getId(),
                userMessage.getSeq());

        int historyTokens=history.stream().mapToInt(m->tokenCounter.count(m.getText()))
                .sum();

        PromptContext context=contextAssembler.assemble(question,retrievedChunks,historyTokens);
        if(!context.grounded()){
            return new GroundedAnswer(NO_EVIDENCE_REPLY,List.of(),false,false);
        }

        String content=answerGenerator.generate(question,context,history);

        return new GroundedAnswer(content,context.citations(),true,context.truncated());

    }

    private List<org.springframework.ai.chat.messages.Message>trimmedHistory(UUID chatId,Long beforeSeq){
        List<Message>historyMessages=messageService.historyBefore(chatId,beforeSeq,HISTORY_MESSAGES);

        List<org.springframework.ai.chat.messages.Message>kept=new ArrayList<>();
        int spent=0;
        for(int i= historyMessages.size()-1;i>=0;i--){
            Message message=historyMessages.get(i);
            int cost=tokenCounter.count(message.getContent());
            if(cost+spent>chatModelProperties.historyBudget()){
                break;
            }
            spent+=cost;
            kept.add(toSpringAiMessage(message));
        }
        Collections.reverse(kept);
        return kept;
    }

    private List<UUID> retrievalScope(UUID chatId) {
        return chatDocumentRepository.findAllById_ChatId(chatId).stream()
                .map(ChatDocument::getId)
                .map(id->id.getDocumentId())
                .toList();
    }

    private org.springframework.ai.chat.messages.Message toSpringAiMessage(Message message){
        return message.getRole()== MessageRole.ASSISTANT?new AssistantMessage(message.getContent())
                :new UserMessage(message.getContent());

    }
}
