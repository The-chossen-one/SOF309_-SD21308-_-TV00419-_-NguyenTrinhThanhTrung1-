package com.demo.testng;

import com.demo.model.Bike;
import com.demo.model.User;
import com.demo.service.BikeService;
import com.demo.servlet.BikeServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class BikeServletTestNG {
    static {
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    private BikeService bikeService;
    private BikeServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        bikeService = mock(BikeService.class);
        servlet = new BikeServlet(bikeService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher("/WEB-INF/views/bikes.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_05: BikeServlet.doGet khi da dang nhap")
    public void testBikeDoGetAuthenticatedForwardsBikesList() throws Exception {
        User admin = new User(1, "admin", "admin@evbike.vn", "Admin123", "ADMIN", true);
        List<Bike> bikes = List.of(new Bike(1, "BK-001", "VinFast Evo200 Lite", 45000, 92, "Trạm Cổng Chính"));
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("keyword")).thenReturn(null);
        when(bikeService.findAll()).thenReturn(bikes);

        servlet.doGet(req, resp);

        verify(req).setAttribute("bikes", bikes);
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: BikeServlet.doGet khi chua dang nhap phai chuyen ve /login")
    public void testBikeDoGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(bikeService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_07: BikeServlet.doPost them xe khi da dang nhap")
    public void testBikeDoPostCreateAuthenticatedSuccess() throws Exception {
        User admin = new User(1, "admin", "admin@evbike.vn", "Admin123", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("BK-010");
        when(req.getParameter("name")).thenReturn("VinFast Klara");
        when(req.getParameter("hourlyRate")).thenReturn("50000");
        when(req.getParameter("batteryLevel")).thenReturn("90");
        when(req.getParameter("station")).thenReturn("Trạm Cổng Chính");

        servlet.doPost(req, resp);

        verify(bikeService).create("BK-010", "VinFast Klara", 50000.0, 90, "Trạm Cổng Chính");
        verify(req).setAttribute("success", "Thêm xe mới thành công");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_08: BikeServlet.doPost khi chua dang nhap phai chuyen ve /login (Bat Bug #2)")
    public void testBikeDoPostUnauthenticatedMustRedirectToLogin() throws Exception {
        // Theo BR-BIKE-01: Moi thao tac POST tren /bikes khi chua dang nhap phai redirect /login
        // va tuyet doi khong duoc goi bikeService.delete(...)
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/login");
        verify(bikeService, never()).delete(anyInt());
    }
}
