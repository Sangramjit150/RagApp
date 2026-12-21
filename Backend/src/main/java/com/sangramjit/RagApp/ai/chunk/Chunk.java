package com.sangramjit.RagApp.ai.chunk;
/**
 * One piece of a document, sized to be a unit of retrieval — small enough
 * that several fit in a prompt alongside a question, large enough to
 * still contain a complete thought. Nothing in this record decides how
 * the splitting happens; a {@code Chunker} produces these, this type
 * just describes what one chunk carries once it exists.
 *
 * @param chunkIndex  0-based position within the document, in reading order
 * @param content     the chunk's actual text
 * @param tokenCount  how many tokens {@code content} is, per the model's
 *                    own tokenizer — never a character-count estimate
 * @param charStart   offset of this chunk's first character in the
 *                    document's full extracted text
 * @param charEnd     offset one past this chunk's last character —
 *                    together with charStart this lets the UI highlight
 *                    the exact source passage later
 * @param pageNumber  1-indexed PDF page this chunk came from, or
 *                    {@code null} if it couldn't be determined
 */
public record Chunk(
        int chunkIndex,
        String content,
        int tokenCount,
        int charStart,
        int charEnd,
        Integer pageNumber
) {
}
