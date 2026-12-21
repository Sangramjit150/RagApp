package com.sangramjit.RagApp.ai.chunk;

import java.util.List;

public interface Chunker {
    List<Chunk>chunkList(String extractedText);
}
