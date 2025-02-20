package com.saren.sandbox.domain.otherrestservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value //Immutable
@Builder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommentDTO {

    private String postId;
    private String id;
    private String name;
    private String email;
    private String body;

}

/** Json Example
 * [
 *   {
 *     "postId": 1,
 *     "id": 1,
 *     "name": "id labore ex et quam laborum",
 *     "email": "Eliseo@gardner.biz",
 *     "body": "laudantium enim quasi est quidem magnam voluptate ipsam eos\ntempora quo necessitatibus\ndolor quam autem quasi\nreiciendis et nam sapiente accusantium"
 *   },
 *   {
 *     "postId": 1,
 *     "id": 2,
 *     "name": "quo vero reiciendis velit similique earum",
 *     "email": "Jayne_Kuhic@sydney.com",
 *     "body": "est natus enim nihil est dolore omnis voluptatem numquam\net omnis occaecati quod ullam at\nvoluptatem error expedita pariatur\nnihil sint nostrum voluptatem reiciendis et"
 *   }
 * ]
 */
