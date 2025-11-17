package com.duke.homework_37;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.*;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServletTest {
    private OrderServlet servlet;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        servlet = new OrderServlet();
        mapper = new ObjectMapper();
    }

    private ServletInputStream createServletInputStream(byte[] data) {
        return new ServletInputStream() {
            private final ByteArrayInputStream bais = new ByteArrayInputStream(data);

            @Override
            public int read() throws IOException {
                return bais.read();
            }

            @Override
            public boolean isFinished() {
                return bais.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(jakarta.servlet.ReadListener readListener) {
            }
        };
    }

    @Test
    void testCreateOrder() throws Exception {
        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse resp = Mockito.mock(HttpServletResponse.class);

        Order order = new Order(1, new Date(), 100.0,
                List.of(new Product(1, "Laptop", 100.0)));

        byte[] jsonData = mapper.writeValueAsBytes(order);
        Mockito.when(req.getInputStream()).thenReturn(createServletInputStream(jsonData));

        StringWriter writer = new StringWriter();
        Mockito.when(resp.getWriter()).thenReturn(new PrintWriter(writer));

        servlet.doPost(req, resp);

        String result = writer.toString();
        assertTrue(result.contains("Laptop"));
    }

    @Test
    void testGetOrder() throws Exception {
        // Сначала создаём заказ
        Order order = new Order(2, new Date(), 200.0,
                List.of(new Product(2, "Phone", 200.0)));
        servlet.orders.put(order.getId(), order);

        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse resp = Mockito.mock(HttpServletResponse.class);

        Mockito.when(req.getPathInfo()).thenReturn("/2");

        StringWriter writer = new StringWriter();
        Mockito.when(resp.getWriter()).thenReturn(new PrintWriter(writer));

        servlet.doGet(req, resp);

        String result = writer.toString();
        assertTrue(result.contains("Phone"));
    }

    @Test
    void testUpdateOrder() throws Exception {
        // Сначала создаём заказ
        Order order = new Order(3, new Date(), 300.0,
                List.of(new Product(3, "Tablet", 300.0)));
        servlet.orders.put(order.getId(), order);

        // Обновляем заказ
        Order updatedOrder = new Order(3, new Date(), 350.0,
                List.of(new Product(3, "Tablet Pro", 350.0)));

        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse resp = Mockito.mock(HttpServletResponse.class);

        byte[] jsonData = mapper.writeValueAsBytes(updatedOrder);
        Mockito.when(req.getInputStream()).thenReturn(createServletInputStream(jsonData));

        StringWriter writer = new StringWriter();
        Mockito.when(resp.getWriter()).thenReturn(new PrintWriter(writer));

        servlet.doPut(req, resp);

        String result = writer.toString();
        assertTrue(result.contains("Tablet Pro"));
        assertEquals(350.0, servlet.orders.get(3).getCost());
    }

    @Test
    void testDeleteOrder() throws Exception {
        // Сначала создаём заказ
        Order order = new Order(4, new Date(), 400.0,
                List.of(new Product(4, "Monitor", 400.0)));
        servlet.orders.put(order.getId(), order);

        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse resp = Mockito.mock(HttpServletResponse.class);

        Mockito.when(req.getPathInfo()).thenReturn("/4");

        servlet.doDelete(req, resp);

        assertFalse(servlet.orders.containsKey(4));
        Mockito.verify(resp).setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}