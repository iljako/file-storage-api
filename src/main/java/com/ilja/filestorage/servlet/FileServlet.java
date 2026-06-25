package com.ilja.filestorage.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ilja.filestorage.dao.FileDAO;
import com.ilja.filestorage.model.File;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/files/*")
public class FileServlet extends HttpServlet {

    private final FileDAO fileDAO = new FileDAO();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            objectMapper.writeValue(resp.getWriter(), fileDAO.findAll());
        } else {
            try {
                int id = Integer.parseInt(pathInfo.substring(1));
                File file = fileDAO.findById(id);
                if (file != null) {
                    objectMapper.writeValue(resp.getWriter(), file);
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\":\"File not found\"}");
                }
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid file ID\"}");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        File file = objectMapper.readValue(req.getInputStream(), File.class);
        fileDAO.save(file);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), file);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"File ID is required\"}");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            File existingFile = fileDAO.findById(id);
            if (existingFile == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"File not found\"}");
                return;
            }

            File updatedFile = objectMapper.readValue(req.getInputStream(), File.class);
            updatedFile.setId(id);
            fileDAO.save(updatedFile);

            objectMapper.writeValue(resp.getWriter(), updatedFile);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid file ID\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"File ID is required\"}");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            File file = fileDAO.findById(id);
            if (file == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"File not found\"}");
                return;
            }

            fileDAO.delete(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid file ID\"}");
        }
    }
}
