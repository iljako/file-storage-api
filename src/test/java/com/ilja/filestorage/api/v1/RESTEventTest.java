package com.ilja.filestorage.api.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ilja.filestorage.dto.EventDTO;
import com.ilja.filestorage.service.EventService;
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RESTEventTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private RESTEvent servlet;
    @Mock
    private EventService eventService;

    @Mock
    private HttpServletResponse response;

    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new RESTEvent();
        Field field = RESTEvent.class.getDeclaredField("eventService");
        field.setAccessible(true);
        field.set(servlet, eventService);

        responseWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(responseWriter);
        lenient().when(response.getWriter()).thenReturn(writer);
    }

    @Test
    void doGet_shouldReturnAllEvents() throws Exception {
        List<EventDTO> events = List.of(
                new EventDTO(1, 10, 20),
                new EventDTO(2, 11, 21)
        );
        when(eventService.findAll()).thenReturn(events);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/");
        servlet.doGet(request, response);

        String json = responseWriter.toString();
        assertTrue(json.contains("\"userId\":10"));
        assertTrue(json.contains("\"fileId\":20"));
    }

    @Test
    void doGet_shouldReturnEventById_whenExists() throws Exception {
        EventDTO event = new EventDTO(5, 1, 2);
        when(eventService.findById(5)).thenReturn(event);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/5");
        servlet.doGet(request, response);

        assertTrue(responseWriter.toString().contains("\"id\":5"));
        assertTrue(responseWriter.toString().contains("\"userId\":1"));
        assertTrue(responseWriter.toString().contains("\"fileId\":2"));
    }

    @Test
    void doGet_shouldReturn404_whenEventNotFound() throws Exception {
        when(eventService.findById(99)).thenReturn(null);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/99");
        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        assertTrue(responseWriter.toString().contains("Event not found"));
    }

    @Test
    void doGet_shouldReturn400_whenInvalidId() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/abc");
        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("Invalid event ID"));
    }

    @Test
    void doPost_shouldCreateEvent() throws Exception {
        EventDTO input = new EventDTO(null, 1, 2);
        String json = objectMapper.writeValueAsString(input);

        EventDTO saved = new EventDTO(100, 1, 2);
        when(eventService.save(any(EventDTO.class))).thenReturn(saved);

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/");
        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_CREATED);
        assertTrue(responseWriter.toString().contains("\"id\":100"));
        assertTrue(responseWriter.toString().contains("\"userId\":1"));
        assertTrue(responseWriter.toString().contains("\"fileId\":2"));
    }

    @Test
    void doPost_shouldReturn400_whenUserIdMissing() throws Exception {
        EventDTO input = new EventDTO(null, null, 2);
        String json = objectMapper.writeValueAsString(input);

        when(eventService.save(any(EventDTO.class)))
                .thenThrow(new IllegalArgumentException("userId обязателен"));

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/");
        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("userId обязателен"));
    }

    @Test
    void doPost_shouldReturn400_whenFileIdMissing() throws Exception {
        EventDTO input = new EventDTO(null, 1, null);
        String json = objectMapper.writeValueAsString(input);

        when(eventService.save(any(EventDTO.class)))
                .thenThrow(new IllegalArgumentException("fileId обязателен"));

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/");
        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("fileId обязателен"));
    }

    @Test
    void doPut_shouldUpdateEvent() throws Exception {
        EventDTO input = new EventDTO(null, 5, 6);
        String json = objectMapper.writeValueAsString(input);

        EventDTO updated = new EventDTO(3, 5, 6);
        when(eventService.update(anyInt(), any(EventDTO.class))).thenReturn(updated);

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/3");
        servlet.doPut(request, response);

        assertTrue(responseWriter.toString().contains("\"id\":3"));
        assertTrue(responseWriter.toString().contains("\"userId\":5"));
        assertTrue(responseWriter.toString().contains("\"fileId\":6"));
    }

    @Test
    void doPut_shouldReturn400_whenIdMissing() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody(null);
        servlet.doPut(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("Event ID is required"));
    }

    @Test
    void doPut_shouldReturn400_whenUserNotFound() throws Exception {
        EventDTO input = new EventDTO(null, 999, 1);
        String json = objectMapper.writeValueAsString(input);

        when(eventService.update(anyInt(), any(EventDTO.class)))
                .thenThrow(new IllegalArgumentException("Пользователь с id=999 не найден"));

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/1");
        servlet.doPut(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("Пользователь с id=999 не найден"));
    }

    @Test
    void doDelete_shouldDeleteEvent() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/8");
        servlet.doDelete(request, response);

        verify(eventService).delete(8);
        verify(response).setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @Test
    void doDelete_shouldReturn400_whenIdMissing() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody(null);
        servlet.doDelete(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(eventService, never()).delete(anyInt());
    }
}