package com.demo.servlet;

import com.demo.model.Bike;
import com.demo.service.BikeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class BikeServlet extends HttpServlet {
    private final BikeService bikeService;

    public BikeServlet() {
        this(new BikeService());
    }

    public BikeServlet(BikeService bikeService) {
        this.bikeService = bikeService;
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String keyword = req.getParameter("keyword");
        List<Bike> bikes = (keyword == null || keyword.trim().isEmpty())
                ? bikeService.findAll()
                : bikeService.search(keyword);
        req.setAttribute("bikes", bikes);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/bikes.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Seeded Bug #2: Thiếu kiểm tra isAuthenticated(req) trong doPost()
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                bikeService.delete(id);
                req.setAttribute("success", "Đã xóa xe thành công");
            } else {
                String idParam = req.getParameter("id");
                String code = req.getParameter("code");
                String name = req.getParameter("name");
                String station = req.getParameter("station");

                double hourlyRate;
                int batteryLevel;
                try {
                    hourlyRate = Double.parseDouble(req.getParameter("hourlyRate"));
                    batteryLevel = Integer.parseInt(req.getParameter("batteryLevel"));
                } catch (NumberFormatException | NullPointerException e) {
                    throw new IllegalArgumentException("Giá thuê và mức pin phải là số hợp lệ");
                }

                if (idParam == null || idParam.trim().isEmpty()) {
                    bikeService.create(code, name, hourlyRate, batteryLevel, station);
                    req.setAttribute("success", "Thêm xe mới thành công");
                } else {
                    int id = Integer.parseInt(idParam.trim());
                    bikeService.update(id, code, name, hourlyRate, batteryLevel, station);
                    req.setAttribute("success", "Cập nhật xe thành công");
                }
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("bikes", bikeService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/bikes.jsp").forward(req, resp);
    }
}
