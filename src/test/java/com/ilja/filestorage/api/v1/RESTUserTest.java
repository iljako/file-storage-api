package com.ilja.filestorage.api.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ilja.filestorage.dto.UserDTO;
import com.ilja.filestorage.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RESTUserTest {

    private RESTUser servlet;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserService userService;

    @Mock
    private HttpServletResponse response;

    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new RESTUser();
        Field field = RESTUser.class.getDeclaredField("userService");
        field.setAccessible(true);
        field.set(servlet, userService);

        responseWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(responseWriter);
        lenient().when(response.getWriter()).thenReturn(writer);
    }

    @Test
    void doGet_shouldReturnAllUsers() throws Exception {
        List<UserDTO> users = List.of(
                new UserDTO(1, "Alice"),
                new UserDTO(2, "Bob")
        );
        when(userService.findAll()).thenReturn(users);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/");
        servlet.doGet(request, response);

        String json = responseWriter.toString();
        assertTrue(json.contains("Alice"));
        assertTrue(json.contains("Bob"));
    }

    @Test
    void doGet_shouldReturnUserById_whenExists() throws Exception {
        UserDTO user = new UserDTO(1, "Alice");
        when(userService.findById(1)).thenReturn(user);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/1");
        servlet.doGet(request, response);

        assertTrue(responseWriter.toString().contains("\"id\":1"));
        assertTrue(responseWriter.toString().contains("Alice"));
    }

    @Test
    void doGet_shouldReturn404_whenUserNotFound() throws Exception {
        when(userService.findById(99)).thenReturn(null);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/99");
        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        assertTrue(responseWriter.toString().contains("User not found"));
    }

    @Test
    void doGet_shouldReturn400_whenInvalidId() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/abc");
        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("Invalid user ID"));
    }

    @Test
    void doPost_shouldCreateUser() throws Exception {
        UserDTO input = new UserDTO(null, "Charlie");
        String json = objectMapper.writeValueAsString(input);

        UserDTO saved = new UserDTO(3, "Charlie");
        when(userService.save(any(UserDTO.class))).thenReturn(saved);

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/");
        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_CREATED);
        assertTrue(responseWriter.toString().contains("\"id\":3"));
        assertTrue(responseWriter.toString().contains("Charlie"));
    }

    @Test
    void doPost_shouldReturn400_whenInvalidData() throws Exception {
        UserDTO input = new UserDTO(null, "");
        String json = objectMapper.writeValueAsString(input);

        when(userService.save(any(UserDTO.class)))
                .thenThrow(new IllegalArgumentException("Имя пользователя не может быть пустым"));

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/");
        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("Имя пользователя не может быть пустым"));
    }

    @Test
    void doPut_shouldUpdateUser() throws Exception {
        UserDTO input = new UserDTO(null, "UpdatedName");
        String json = objectMapper.writeValueAsString(input);

        UserDTO updated = new UserDTO(1, "UpdatedName");
        when(userService.save(any(UserDTO.class))).thenReturn(updated);

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/1");
        servlet.doPut(request, response);

        assertTrue(responseWriter.toString().contains("\"id\":1"));
        assertTrue(responseWriter.toString().contains("UpdatedName"));
    }

    @Test
    void doPut_shouldReturn400_whenIdMissing() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody(null);
        servlet.doPut(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("User ID is required"));
    }

    @Test
    void doDelete_shouldDeleteUser() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/5");
        servlet.doDelete(request, response);

        verify(userService).delete(5);
        verify(response).setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @Test
    void doDelete_shouldReturn400_whenIdMissing() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody(null);
        servlet.doDelete(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(userService, never()).delete(anyInt());
    }
}