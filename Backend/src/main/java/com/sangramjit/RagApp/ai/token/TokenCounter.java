package com.sangramjit.RagApp.ai.token;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.sangramjit.RagApp.config.ChatModelProperties;
import org.springframework.stereotype.Component;

@Component
public class TokenCounter {

    private final Encoding encoding;

    public TokenCounter(ChatModelProperties chatModelProperties) {
        this.encoding = Encodings.newDefaultEncodingRegistry()
                .getEncoding(chatModelProperties.encoding());
    }

    public int count(String text) {
        return text == null || text.isEmpty() ? 0
                : encoding.countTokens(text);
    }
}
