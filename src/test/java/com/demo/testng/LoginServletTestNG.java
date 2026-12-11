package com.demo.testng;

import com.demo.model.User;
import com.demo.servlet.LoginServlet;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG extends ServletTestBase {

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: GET /login chua dang nhap -> forward login.jsp")
    public void getLoginWithoutSession() throws Exception {
        new LoginServlet().doGet(req, resp);

        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: GET /login da dang nhap -> redirect /books")
    public void getLoginWithSessionRedirects() throws Exception {
        loggedIn();

        new LoginServlet().doGet(req, resp);

        verify(resp).sendRedirect("/books");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_03: POST /login hop le -> luu currentUser, redirect /books")
    public void postLoginValid() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");

        new LoginServlet().doPost(req, resp);

        verify(session).setAttribute(eq("currentUser"), any(User.class));
        verify(resp).sendRedirect("/books");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: POST /login sai mat khau -> error, forward login.jsp")
    public void postLoginWrongPassword() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Sai123");

        new LoginServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: POST /login tai khoan bi khoa -> error 'Tai khoan da bi khoa'")
    public void postLoginLocked() throws Exception {
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");

        new LoginServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(session, never()).setAttribute(eq("currentUser"), any());
    }
}
