package com.saren.sandbox.domain.otherrestservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value //Immutable
@Builder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
public class OtherRestServiceDTO {

    private String stringvalue1;
    @JsonProperty("string_value2")
    private String stringvalue2;
    private int numbervalue1;
    @JsonProperty("number_value2")
    private int numbervalue2;

}

/** Json Example
 * {
 *     "stringvalue1": "something"
 *     "string_value2": "something else"
 *     "numbervalue1": 1
 *     "number_value2": 2
 * }
 */
