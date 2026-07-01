package com.ilja.filestorage.api.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ilja.filestorage.dto.FileDTO;
import com.ilja.filestorage.service.FileService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 50 * 1024 * 1024
)
public class RESTFile extends HttpServlet {
    private final FileService fileService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RESTFile() {
        this.fileService = new FileService();
    }

    RESTFile(FileService fileService) {
        this.fileService = fileService;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {

        String pathInfo = req.getPathInfo();

        if (pathInfo != null && pathInfo.equals("/upload")) {
            handleUpload(req, resp);
            return;
        }

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            FileDTO fileDTO = objectMapper.readValue(req.getInputStream(), FileDTO.class);
            FileDTO createdFile = fileService.save(fileDTO);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            objectMapper.writeValue(resp.getWriter(), createdFile);
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeError(resp, e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo != null && pathInfo.endsWith("/download")) {
            handleDownload(pathInfo, req, resp);
            return;
        }

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                List<FileDTO> files = fileService.findAll();
                objectMapper.writeValue(resp.getWriter(), files);
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                FileDTO file = fileService.findById(id);
                if (file != null) {
                    objectMapper.writeValue(resp.getWriter(), file);
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    writeError(resp, "File not found");
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeError(resp, "Invalid file ID");
        }
    }

    private void handleUpload(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            Part filePart = req.getPart("file");
            if (filePart == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writeError(resp, "Параметр 'file' отсутствует в запросе");
                return;
            }

            String fileName = getSubmittedFileName(filePart);
            if (fileName == null || fileName.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writeError(resp, "Имя файла не определено");
                return;
            }

            try (InputStream inputStream = filePart.getInputStream()) {
                FileDTO createdFile = fileService.uploadFile(fileName, inputStream);
                resp.setStatus(HttpServletResponse.SC_CREATED);
                objectMapper.writeValue(resp.getWriter(), createdFile);
            }
        } catch (IllegalStateException e) {
            resp.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            writeError(resp, "Файл слишком большой: " + e.getMessage());
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeError(resp, "Ошибка загрузки файла: " + e.getMessage());
        }
    }

    private void handleDownload(String pathInfo, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String[] parts = pathInfo.split("/");
        if (parts.length < 3) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeError(resp, "Неверный формат URL");
            return;
        }

        try {
            int id = Integer.parseInt(parts[1]);
            String originalName = fileService.getOriginalFileName(id);
            Path filePath = fileService.getFilePath(id);

            resp.setContentType("application/octet-stream");
            resp.setHeader("Content-Disposition",
                    "attachment; filename=\"" + originalName + "\"");

            try (OutputStream out = resp.getOutputStream()) {
                Files.copy(filePath, out);
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeError(resp, "Неверный ID файла");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            writeError(resp, e.getMessage());
        } catch (IllegalStateException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            writeError(resp, e.getMessage());
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeError(resp, "Ошибка при скачивании файла");
        }
    }

    private String getSubmittedFileName(Part part) {
        String header = part.getHeader("content-disposition");
        if (header == null) return null;

        for (String token : header.split(";")) {
            token = token.trim();
            if (token.startsWith("filename")) {
                int eqIndex = token.indexOf('=');
                if (eqIndex != -1) {
                    String filename = token.substring(eqIndex + 1).trim();
                    return filename.replace("\"", "");
                }
            }
        }
        return null;
    }

    private void writeError(HttpServletResponse resp, String message) throws IOException {
        resp.getWriter().write("{\"error\":\"" + message.replace("\"", "'") + "\"}");
    }
}