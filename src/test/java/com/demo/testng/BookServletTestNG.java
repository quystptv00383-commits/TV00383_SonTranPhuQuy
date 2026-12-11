package com.demo.testng;

import com.demo.model.Book;
import com.demo.repository.DataStore;
import com.demo.servlet.BookServlet;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class BookServletTestNG extends ServletTestBase {

    private void bookForm(String code, String title, String price, String copies, String category) {
        when(req.getParameter("code")).thenReturn(code);
        when(req.getParameter("title")).thenReturn(title);
        when(req.getParameter("price")).thenReturn(price);
        when(req.getParameter("copies")).thenReturn(copies);
        when(req.getParameter("category")).thenReturn(category);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_10: GET /books chua dang nhap -> redirect /login")
    public void getBooksWithoutLogin() throws Exception {
        new BookServlet().doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_11: GET /books?keyword=testing da dang nhap -> 1 sach, forward books.jsp")
    @SuppressWarnings("unchecked")
    public void searchBooksLoggedIn() throws Exception {
        loggedIn();
        when(req.getParameter("keyword")).thenReturn("testing");

        new BookServlet().doGet(req, resp);

        verify(req).setAttribute(eq("books"), argThat(l -> ((List<Book>) l).size() == 1));
        verify(req).getRequestDispatcher("/WEB-INF/views/books.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_12: POST /books them sach hop le -> success")
    public void createBookValid() throws Exception {
        loggedIn();
        bookForm("bk-100", "Domain-Driven Design", "25000", "4", "Architecture");

        new BookServlet().doPost(req, resp);

        verify(req).setAttribute("success", "Thêm sách mới thành công");
        Assert.assertNotNull(DataStore.getInstance().findBookByCode("BK-100"));
    }

    @Test(groups = {"regression"}, description = "TC_NG_13: POST /books gia khong phai so -> error")
    public void createBookInvalidPrice() throws Exception {
        loggedIn();
        bookForm("BK-101", "Sach loi", "abc", "1", "IT");

        new BookServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Giá mượn và số lượng phải là số hợp lệ");
    }

    @Test(groups = {"regression"}, description = "TC_NG_14: POST /books action=delete id=999 -> error khong tim thay")
    public void deleteMissingBook() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("999");

        new BookServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Không tìm thấy sách với ID: 999");
    }

    @Test(groups = {"regression"}, description = "TC_NG_15: POST /books chua dang nhap -> phai redirect /login, khong them sach (BR-BOOK-01)")
    public void postWithoutLoginMustRedirect() throws Exception {
        bookForm("BK-102", "Sach trai phep", "10000", "1", "IT");

        new BookServlet().doPost(req, resp);

        verify(resp).sendRedirect("/login");
        Assert.assertNull(DataStore.getInstance().findBookByCode("BK-102"),
                "Nguoi chua dang nhap khong duoc them sach");
    }

    @Test(groups = {"regression"}, description = "TC_NG_16: POST /books cap nhat voi field 'bookId' (ten field cua books.jsp) -> cap nhat BK-001")
    public void updateUsingJspFieldName() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("bookId")).thenReturn("1");
        bookForm("BK-001", "Clean Code 2nd", "17000", "12", "Software Engineering");

        new BookServlet().doPost(req, resp);

        verify(req).setAttribute("success", "Cập nhật sách thành công");
        Assert.assertEquals(DataStore.getInstance().findBookById(1).getTitle(), "Clean Code 2nd");
    }
}
