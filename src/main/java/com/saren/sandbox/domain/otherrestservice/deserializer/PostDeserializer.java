package com.saren.sandbox.domain.otherrestservice.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.saren.sandbox.domain.otherrestservice.PostDTO;

import java.io.IOException;

public class PostDeserializer extends StdDeserializer {

    public PostDeserializer() {
        this(null);
    }

    public PostDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public PostDTO deserialize(JsonParser jp, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        JsonNode node = jp.getCodec().readTree(jp);
        String userId = node.get("userId").asText();
        String id = node.get("id").asText();
        String title = node.get("title").asText();
        String body = node.get("body").asText();
        return PostDTO.builder()
                .userId(userId)
                .id(id)
                .title(title)
                .body(body)
                .build();
    }
}
