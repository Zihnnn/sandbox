package com.saren.sandbox.domain.otherrestservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.saren.sandbox.domain.otherrestservice.deserializer.PostDeserializer;
import lombok.Builder;
import lombok.Value;

@Value //Immutable
@Builder
//@Jacksonized // Default
@JsonDeserialize(using = PostDeserializer.class) // Custom
@JsonIgnoreProperties(ignoreUnknown = true)
public class PostDTO {

    private String userId;
    private String id;
    private String title;
    private String body;

}

/** Json Example
 * {
 *   "userId": 1,
 *   "id": 1,
 *   "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
 *   "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
 * }
 */
