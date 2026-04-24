package com.example.test.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.test.common.exception.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * UserQueryController integration test: end-to-end via random port + TestRestTemplate.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class UserQueryControllerIntegrationTest {

    private static final String NAME_ZHANGSAN = "\u5f20\u4e09";
    private static final String NAME_PREFIX_ZHANG = "\u5f20";
    private static final String NAME_NOT_EXIST = "\u4e0d\u5b58\u5728\u7684\u540d\u5b57";

    @Autowired
    private TestRestTemplate restTemplate;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    @DisplayName("getUserById returns unified structure on success")
    void getUserById_success() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/users/1", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        JsonNode body = jsonMapper.readTree(response.getBody());
        assertEquals(0, body.get("code").asInt());
        assertEquals(1L, body.get("data").get("id").asLong());
        assertEquals(NAME_ZHANGSAN, body.get("data").get("name").asString());
    }

    @Test
    @DisplayName("getUserById returns data-not-found error when missing")
    void getUserById_notFound() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/users/9999", String.class);
        JsonNode body = jsonMapper.readTree(response.getBody());
        assertEquals(ErrorCode.DATA_NOT_FOUND.getCode(), body.get("code").asInt());
    }

    @Test
    @DisplayName("getUserById returns param-invalid error for illegal id")
    void getUserById_invalidParam() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/users/0", String.class);
        JsonNode body = jsonMapper.readTree(response.getBody());
        assertEquals(ErrorCode.PARAM_INVALID.getCode(), body.get("code").asInt());
    }

    @Test
    @DisplayName("queryUsers returns paged structure")
    void queryUsers_pageStructure() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/users?name={name}&pageNo={pageNo}&pageSize={pageSize}", String.class,
                NAME_PREFIX_ZHANG, 1, 10);
        JsonNode body = jsonMapper.readTree(response.getBody());
        assertEquals(0, body.get("code").asInt());
        JsonNode data = body.get("data");
        assertNotNull(data);
        assertEquals(1, data.get("pageNo").asInt());
        assertEquals(10, data.get("pageSize").asInt());
        assertTrue(data.get("total").asLong() >= 1);
        assertTrue(data.get("records").size() >= 1);
    }

    @Test
    @DisplayName("queryUsers returns empty result when no name matches")
    void queryUsers_emptyResult() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/users?name={name}", String.class, NAME_NOT_EXIST);
        JsonNode body = jsonMapper.readTree(response.getBody());
        assertEquals(0, body.get("code").asInt());
        assertEquals(0, body.get("data").get("total").asLong());
        assertEquals(0, body.get("data").get("records").size());
    }

    @Test
    @DisplayName("queryUsers returns param-invalid for illegal pageNo")
    void queryUsers_invalidPageNo() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/users?pageNo={pageNo}", String.class, 0);
        JsonNode body = jsonMapper.readTree(response.getBody());
        assertEquals(ErrorCode.PARAM_INVALID.getCode(), body.get("code").asInt());
    }

    @Test
    @DisplayName("test controller ping returns pong")
    void testController_ping() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity("/test/users/ping", String.class);
        JsonNode body = jsonMapper.readTree(response.getBody());
        assertEquals(0, body.get("code").asInt());
        assertEquals("pong", body.get("data").asString());
    }
}
