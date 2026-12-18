package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AuthServletTestNG {
    static {
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    private AuthService authService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: LoginServlet.doGet khi chua dang nhap")
    public void testLoginDoGetWithoutSessionForwardsToLoginPage() throws Exception {
        LoginServlet servlet = new LoginServlet(authService);
        when(req.getSession(false)).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_02: LoginServlet.doPost dang nhap thanh cong")
    public void testLoginDoPostSuccessCreatesSessionAndRedirects() throws Exception {
        LoginServlet servlet = new LoginServlet(authService);
        User admin = new User(1, "admin", "admin@evbike.vn", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/bikes");
    }

    @Test(groups = {"regression"}, description = "TC_NG_03: RegisterServlet.doPost dang ky hop le")
    public void testRegisterDoPostSuccessRedirectsToLogin() throws Exception {
        RegisterServlet servlet = new RegisterServlet(authService);
        when(req.getParameter("username")).thenReturn("new_user");
        when(req.getParameter("email")).thenReturn("new_user@evbike.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");

        servlet.doPost(req, resp);

        verify(authService).register("new_user", "new_user@evbike.vn", "Pass123", "Pass123");
        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LogoutServlet.doGet huy session va chuyen huong")
    public void testLogoutDoGetInvalidatesSessionAndRedirects() throws Exception {
        LogoutServlet servlet = new LogoutServlet();
        when(req.getSession(false)).thenReturn(session);

        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }
}
