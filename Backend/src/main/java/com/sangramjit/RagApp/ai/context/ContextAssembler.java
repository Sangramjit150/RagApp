package com.sangramjit.RagApp.ai.context;

import com.sangramjit.RagApp.ai.retrieve.RetrievedChunk;
import com.sangramjit.RagApp.ai.token.TokenCounter;
import com.sangramjit.RagApp.common.ApiException;
import com.sangramjit.RagApp.common.ErrorCode;
import com.sangramjit.RagApp.config.ChatModelProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContextAssembler {

    private final ChatModelProperties chatModelProperties;
    private final TokenCounter tokenCounter;

    private static final int HEADER_TOKEN_ALLOWANCE = 16;

    public PromptContext assemble(String question, List<RetrievedChunk> chunkList,
                                  int historyTokens){
        int considerd= chunkList==null? 0: chunkList.size();
        if(considerd==0){
            return PromptContext.noEvidence(0);
        }
        List<RetrievedChunk>usable=chunkList.stream()
                .filter(c->c.score()>=chatModelProperties.minEvidenceScore())
                .sorted(Comparator.comparingDouble(RetrievedChunk::score).reversed())
                .toList();

        if(usable.isEmpty()){
            return PromptContext.noEvidence(considerd);
        }

        int budget=availableTokens(question,historyTokens);

        List<RetrievedChunk>admitted=admitChunk(usable,budget);

        if(admitted.isEmpty()){
            throw new ApiException(ErrorCode.CONTEXT_TOO_LARGE,"Take the conversation to the next window");
        }

        List<RetrievedChunk>ordered=admitted.stream()
                .sorted(Comparator.comparing(RetrievedChunk::documentId)
                        .thenComparingInt(RetrievedChunk::chunkIndex))
                .toList();

        return render(ordered,considerd-ordered.size());

    }

    private List<RetrievedChunk> admitChunk(List<RetrievedChunk> ranked, int budget) {
        List<RetrievedChunk>admit=new ArrayList<>();
        int spent=0;
        for(RetrievedChunk chunk:ranked){
            int cost=tokenCounter.count(chunk.content())+HEADER_TOKEN_ALLOWANCE;
            if(spent+cost>budget){
                continue;
            }
            spent+=cost;
            admit.add(chunk);
        }
        return admit;
    }

    private int availableTokens(String question, int historyTokens) {
        int budget= chatModelProperties.contextWindow()
                -chatModelProperties.maxOutputTokens()
                -chatModelProperties.systemPromptReserve()
                -tokenCounter.count(question)
                -Math.min(historyTokens, chatModelProperties.historyBudget());
        if(budget<=0){
            throw new ApiException(ErrorCode.CONTEXT_TOO_LARGE,"Take the conversation to the next window");
        }
        return budget;
    }
    private PromptContext render(List<RetrievedChunk>ordered,int omitted){

        List<Citation>citations=new ArrayList<>(ordered.size());
        StringBuilder text=new StringBuilder();
        for(int i=0;i<ordered.size();i++){
            RetrievedChunk chunk=ordered.get(i);
            int marker=i+1;
            if(i>0){
                text.append("\n\n");
            }
            text.append('[').append(marker).append("] (document ")
                    .append(shortId(chunk))
                    .append(chunk.pageNumber()!=null?", page "+chunk.pageNumber() :"")
                    .append(")\n")
                    .append(chunk.content());
            citations.add(Citation.of(marker,chunk));
        }
        String rendered= text.toString();
        int tokenUsed=tokenCounter.count(rendered);
        return new PromptContext(rendered,citations,tokenUsed, ordered.size() +omitted,
                omitted,true);
    }

    private String shortId(RetrievedChunk chunk) {
        return chunk.documentId().toString().substring(0,6);
    }
}
