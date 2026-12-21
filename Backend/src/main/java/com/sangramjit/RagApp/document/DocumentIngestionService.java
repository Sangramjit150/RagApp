package com.sangramjit.RagApp.document;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentIngestionService {

    private final DocumentIngestionStep step;

   @Async("applicationTaskExecutor")
   public void ingest(UUID documentId,UUID workspaceId){
       //Extract the text
       try {
           boolean isExtracted= step.extract(documentId,workspaceId);
           if(!isExtracted)
               return;
       } catch (Exception e) {
           step.markFailed(
                   documentId,e,"EXTRACTION FAILED","Text Extraction Failed"
           );
           return;
       }
       //Create chunks for the extracted text

       try {
            step.chunk(documentId);
       } catch (Exception e) {
           step.markFailed(documentId,e,"CHUNKING FAILED","Failed to create " +
                   "chunks for the extracted text");
           return;
       }

       try {
           if(!step.embed(documentId, workspaceId)){
               return;
           }
       } catch (Exception e) {
           step.markFailed(documentId,e,"EMBEDDING FAILED","The Embedding" +
                   "Failed for this chunk");
           return;
       }
       step.markReady(documentId);
   }


}
