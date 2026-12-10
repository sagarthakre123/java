package com.epam.jmp.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

final class JsonTestSupport {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonTestSupport() {
    }

    static long readId(String json) throws Exception {
        return read(json).get("id").asLong();
    }

    static String readString(String json, String field) throws Exception {
        return read(json).get(field).asText();
    }

    private static JsonNode read(String json) throws Exception {
        return OBJECT_MAPPER.readTree(json);
    }
}
