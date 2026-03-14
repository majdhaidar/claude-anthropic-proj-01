package org.example.anthropic;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.JsonObject;
import com.anthropic.core.JsonValue;
import com.anthropic.errors.BadRequestException;
import com.anthropic.models.messages.ContentBlock;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;
import java.util.Map;

public class AnthropicJava {
    private AnthropicClient client;

    public AnthropicJava() {
        this.client = AnthropicOkHttpClient.fromEnv();
    }

    public void setClient(AnthropicClient client) {
        this.client = client;
    }

    public AnthropicClient getClient() {
        return client;
    }

    public List<ContentBlock> sendMessage(String message) throws JsonProcessingException {
        try {
            MessageCreateParams params = MessageCreateParams.builder()
                    .model("claude-opus-4-6")
                    .maxTokens(1000)
                    .addUserMessage(message)
                    .build();
            Message response = client.messages().create(params);
            return response.content();
        }
        catch (BadRequestException e) {
            if (e.statusCode() == 400 && null != e.body()) {
                Map<String, JsonValue> values = ((JsonObject) e.body()).values();
                throw new RuntimeException("Anthropic API Error: " + values.get("error").toString());
            }
        }
        catch (Exception e) {
            throw new RuntimeException("Anthropic API Error: " + e.getMessage());
        }
        return null;
    }
}
