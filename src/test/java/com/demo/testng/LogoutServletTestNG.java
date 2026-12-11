package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LogoutServletTestNG extends ServletTestBase {

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_08: GET /logout co session -> invalidate, redirect /login")
    public void logoutWithSession() throws Exception {
        loggedIn();

        new LogoutServlet().doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: POST /logout khong co session -> van redirect /login")
    public void logoutPostWithoutSession() throws Exception {
        new LogoutServlet().doPost(req, resp);

        verify(session, never()).invalidate();
        verify(resp).sendRedirect("/login");
    }
}
