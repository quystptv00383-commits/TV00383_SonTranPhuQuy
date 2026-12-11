package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class RegisterServletTestNG extends ServletTestBase {

    private void form(String username, String email, String password, String confirm) {
        when(req.getParameter("username")).thenReturn(username);
        when(req.getParameter("email")).thenReturn(email);
        when(req.getParameter("password")).thenReturn(password);
        when(req.getParameter("confirmPassword")).thenReturn(confirm);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_06: POST /register hop le -> success, forward login.jsp")
    public void registerValid() throws Exception {
        form("tester01", "tester01@mail.com", "Test123", "Test123");

        new RegisterServlet().doPost(req, resp);

        verify(req).setAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        Assert.assertNotNull(DataStore.getInstance().findUserByUsername("tester01"));
    }

    @Test(groups = {"regression"}, description = "TC_NG_07: POST /register username trung -> error, giu username/email, forward register.jsp")
    public void registerDuplicate() throws Exception {
        form("student", "khac@mail.com", "Test123", "Test123");

        new RegisterServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(req).setAttribute("username", "student");
        verify(req).setAttribute("email", "khac@mail.com");
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
    }
}
