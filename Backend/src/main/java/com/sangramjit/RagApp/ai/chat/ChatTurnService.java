package com.sangramjit.RagApp.ai.chat;

import com.sangramjit.RagApp.ai.chat.dto.GroundedAnswer;
import com.sangramjit.RagApp.chat.Chat;
import com.sangramjit.RagApp.chat.ChatService;
import com.sangramjit.RagApp.message.Message;
import com.sangramjit.RagApp.message.MessageService;
import com.sangramjit.RagApp.message.MessageStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatTurnService {

    private static final String FAILURE_REPLY =
            "Something went wrong while answering. Your question was saved — please try again.";

    private final ChatService chatService;
    private final RagAnswerService ragAnswerService;
    private final MessageService messageService;
    public Turn ask(UUID chatId,UUID ownerId,String question){
        Chat chat=chatService.getById(chatId, ownerId);
        Message userMessage=messageService.create(chatId, ownerId, question);

        GroundedAnswer answer;
        try {
            answer=ragAnswerService.generate(chat,userMessage);
        } catch (Exception e) {
            log.error(
                    "RAG answer generation failed. ChatId: {}, UserId: {}",
                    chatId,
                    ownerId,
                    e
            );
        Message failed=messageService.appendAssistant(chatId,ownerId,FAILURE_REPLY, MessageStatus.FAILED);

        return new Turn(userMessage,failed,new GroundedAnswer(FAILURE_REPLY,
                List.of(),false,false));
        }
        Message assistantMessage=messageService.appendAssistant(chatId,ownerId,
                answer.content(),MessageStatus.COMPLETE);

        return new Turn(userMessage,assistantMessage,answer);

    }



    public record Turn(Message userMessage,
                       Message assistantMessage,
                       GroundedAnswer answer){

    }
}
