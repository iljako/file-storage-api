package com.ilja.filestorage.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ilja.filestorage.dao.EventDAO;
import com.ilja.filestorage.dao.FileDAO;
import com.ilja.filestorage.dao.UserDAO;
import com.ilja.filestorage.model.Event;
import com.ilja.filestorage.model.File;
import com.ilja.filestorage.model.User;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/events/*")
public class EventServlet extends HttpServlet {

    private final EventDAO eventDAO = new EventDAO();
    private final UserDAO userDAO = new UserDAO();
    private final FileDAO fileDAO = new FileDAO();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            objectMapper.writeValue(resp.getWriter(), eventDAO.findAll());
        } else {
            try {
                int id = Integer.parseInt(pathInfo.substring(1));
                Event event = eventDAO.findById(id);
                if (event != null) {
                    objectMapper.writeValue(resp.getWriter(), event);
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\":\"Event not found\"}");
                }
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Invalid event ID\"}");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Map<String, Integer> requestMap = objectMapper.readValue(req.getInputStream(), Map.class);
        Integer userId = requestMap.get("userId");
        Integer fileId = requestMap.get("fileId");

        if (userId == null || fileId == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"userId and fileId are required\"}");
            return;
        }

        User user = userDAO.findById(userId);
        File file = fileDAO.findById(fileId);

        if (user == null || file == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"User or File not found\"}");
            return;
        }

        Event event = new Event();
        event.setUser(user);
        event.setFile(file);

        eventDAO.save(event);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), event);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Event ID is required\"}");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            Event existingEvent = eventDAO.findById(id);
            if (existingEvent == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Event not found\"}");
                return;
            }

            Map<String, Integer> requestMap = objectMapper.readValue(req.getInputStream(), Map.class);
            Integer newUserId = requestMap.get("userId");
            Integer newFileId = requestMap.get("fileId");

            if (newUserId != null) {
                User user = userDAO.findById(newUserId);
                if (user == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"error\":\"User not found\"}");
                    return;
                }
                existingEvent.setUser(user);
            }

            if (newFileId != null) {
                File file = fileDAO.findById(newFileId);
                if (file == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"error\":\"File not found\"}");
                    return;
                }
                existingEvent.setFile(file);
            }

            eventDAO.save(existingEvent);
            objectMapper.writeValue(resp.getWriter(), existingEvent);

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid event ID\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Event ID is required\"}");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            Event event = eventDAO.findById(id);
            if (event == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Event not found\"}");
                return;
            }

            eventDAO.delete(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid event ID\"}");
        }
    }
}