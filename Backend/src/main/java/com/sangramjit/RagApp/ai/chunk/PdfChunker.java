package com.sangramjit.RagApp.ai.chunk;

import com.sangramjit.RagApp.ai.token.TokenCounter;
import com.sangramjit.RagApp.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Component;

import javax.print.Doc;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PdfChunker implements Chunker{
    private static final int TARGET_CHUNK_TOKENS=500;
    private static final int MIN_CHUNK_SIZE=200;
    private final TokenCounter tokenCounter;
    private final TokenTextSplitter splitter= TokenTextSplitter.builder()
            .withChunkSize(TARGET_CHUNK_TOKENS)
            .withMinChunkSizeChars(MIN_CHUNK_SIZE)
            .build();
    @Override
    public List<Chunk> chunkList(String extractedText) {
       String pages[]=extractedText.split("/f",-1);
       List<Chunk>chunkList=new ArrayList<>();
       int pageOffset=0;
       int chunkIdx=0;
       for(int p=0;p<pages.length;p++){
           String text=pages[p];
           chunkIdx=chunkPage(text,pageOffset,p+1,chunkIdx,chunkList);
           pageOffset+=text.length()+1;
       }
       return chunkList;
    }
    private int chunkPage(String text,int offset,int pageNo,int chunkIdx,List<Chunk>chunks){
        if(text.isBlank()){
            return chunkIdx;
        }
        int cursor=0;
        Document document=new Document(text);
        List<Document>newChunks=splitter.split(document);
        for(Document docs:newChunks){
            String content= docs.getText();
            int start=text.indexOf(content,cursor);
            if(start<0){
                throw new IllegalStateException("TokenTextSplitter returned text that isn't a substring of its source page — "
                        + "can't compute a trustworthy charStart/charEnd for it");
            }
            int end=start+content.length();
            chunks.add(new Chunk(chunkIdx++,content,tokenCounter.count(content),offset+start,
                    offset+end,pageNo));
            cursor=end;
        }
    return chunkIdx;
    }
}
