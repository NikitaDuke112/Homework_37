package com.duke.homework_37;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/orders/*")
public class OrderServlet extends HttpServlet {
    public final Map<Integer, Order> orders = new HashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Order order = mapper.readValue(req.getInputStream(), Order.class);
        orders.put(order.getId(), order);
        resp.setContentType("application/json");
        resp.getWriter().write(mapper.writeValueAsString(order));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        int id = Integer.parseInt(pathInfo.substring(1));
        Order order = orders.get(id);
        resp.setContentType("application/json");
        resp.getWriter().write(mapper.writeValueAsString(order));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Order order = mapper.readValue(req.getInputStream(), Order.class);
        orders.put(order.getId(), order);
        resp.setContentType("application/json");
        resp.getWriter().write(mapper.writeValueAsString(order));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        int id = Integer.parseInt(pathInfo.substring(1));
        orders.remove(id);
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
