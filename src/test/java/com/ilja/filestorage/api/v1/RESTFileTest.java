package com.ilja.filestorage.api.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ilja.filestorage.dto.FileDTO;
import com.ilja.filestorage.service.FileService;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RESTFileTest {

    private RESTFile servlet;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private FileService fileService;

    @Mock
    private HttpServletResponse response;

    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new RESTFile();
        Field field = RESTFile.class.getDeclaredField("fileService");
        field.setAccessible(true);
        field.set(servlet, fileService);

        responseWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(responseWriter);
        lenient().when(response.getWriter()).thenReturn(writer);
    }

    @Test
    void doGet_shouldReturnAllFiles() throws Exception {
        List<FileDTO> files = List.of(
                new FileDTO(1, "doc.pdf", "/path/doc.pdf"),
                new FileDTO(2, "image.png", "/path/image.png")
        );
        when(fileService.findAll()).thenReturn(files);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/");
        servlet.doGet(request, response);

        String json = responseWriter.toString();
        assertTrue(json.contains("doc.pdf"));
        assertTrue(json.contains("image.png"));
    }

    @Test
    void doGet_shouldReturnFileById_whenExists() throws Exception {
        FileDTO file = new FileDTO(1, "doc.pdf", "/path/doc.pdf");
        when(fileService.findById(1)).thenReturn(file);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/1");
        servlet.doGet(request, response);

        assertTrue(responseWriter.toString().contains("\"id\":1"));
        assertTrue(responseWriter.toString().contains("doc.pdf"));
    }

    @Test
    void doGet_shouldReturn404_whenFileNotFound() throws Exception {
        when(fileService.findById(99)).thenReturn(null);

        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/99");
        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        assertTrue(responseWriter.toString().contains("File not found"));
    }

    @Test
    void doGet_shouldReturn400_whenInvalidId() throws Exception {
        HttpServletRequest request = RequestTestUtils.createRequestWithoutBody("/abc");
        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("Invalid file ID"));
    }

    @Test
    void doPost_shouldCreateFile() throws Exception {
        FileDTO input = new FileDTO(null, "new.txt", "/tmp/new.txt");
        String json = objectMapper.writeValueAsString(input);

        FileDTO saved = new FileDTO(10, "new.txt", "/tmp/new.txt");
        when(fileService.save(any(FileDTO.class))).thenReturn(saved);

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/");
        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_CREATED);
        assertTrue(responseWriter.toString().contains("\"id\":10"));
        assertTrue(responseWriter.toString().contains("new.txt"));
    }

    @Test
    void doPost_shouldReturn400_whenValidationFails() throws Exception {
        FileDTO input = new FileDTO(null, "", "");
        String json = objectMapper.writeValueAsString(input);

        when(fileService.save(any(FileDTO.class)))
                .thenThrow(new IllegalArgumentException("Имя файла не может быть пустым"));

        HttpServletRequest request = RequestTestUtils.createRequestWithBody(json, "/");
        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(responseWriter.toString().contains("Имя файла не может быть пустым"));
    }

}