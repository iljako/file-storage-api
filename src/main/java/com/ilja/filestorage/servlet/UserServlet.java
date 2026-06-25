package com.ilja.filestorage.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ilja.filestorage.dao.UserDAO;
import com.ilja.filestorage.model.User;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/users/*")
public class UserServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        if (pathInfo == null || pathInfo.equals("/")) {
            List<User> users = userDAO.findAll();
            objectMapper.writeValue(resp.getWriter(), users);
        } else {
            Integer id = Integer.parseInt(pathInfo.substring(1));
            User user = userDAO.findById(id);
            if (user != null) {
                objectMapper.writeValue(resp.getWriter(), user);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = objectMapper.readValue(req.getReader(), User.class);
        userDAO.save(user);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), user);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo != null && !pathInfo.equals("/")) {
            Integer id = Integer.parseInt(pathInfo.substring(1));
            User updatedUser = objectMapper.readValue(req.getReader(), User.class);
            updatedUser.setId(id);
            userDAO.save(updatedUser);
            objectMapper.writeValue(resp.getWriter(), updatedUser);
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        String pathInfo = req.getPathInfo();
        if (pathInfo != null && !pathInfo.equals("/")) {
            Integer id = Integer.parseInt(pathInfo.substring(1));
            userDAO.delete(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
