package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class BookPage extends BasePage {
    private final By welcome = By.id("welcome-user");
    private final By tableRows = By.cssSelector("#book-table tbody tr");

    public BookPage(WebDriver driver) {
        super(driver);
    }

    public BookPage open() {
        driver.get(BASE_URL + "/books");
        return this;
    }

    public BookPage waitLoaded() {
        visible(welcome);
        return this;
    }

    public String welcomeText() {
        return visible(welcome).getText();
    }

    /** Dien #book-form va bam #btn-save (them moi khi #book-id rong, cap nhat khi da bam Sua). */
    public void fillAndSave(String code, String title, String price, String copies, String category) {
        type(By.id("code"), code);
        type(By.id("title"), title);
        type(By.id("price"), price);
        type(By.id("copies"), copies);
        type(By.id("category"), category);
        clickAndWaitReload(By.id("btn-save"));
    }

    public void search(String keyword) {
        type(By.id("search-input"), keyword);
        clickAndWaitReload(By.id("btn-search"));
    }

    private By row(String code) {
        return By.cssSelector("#book-table tr[data-book-code='" + code + "']");
    }

    public boolean hasBook(String code) {
        return !driver.findElements(row(code)).isEmpty();
    }

    /** Cot "Ten sach" cua dong co ma = code. */
    public String bookTitle(String code) {
        List<WebElement> cells = driver.findElement(row(code)).findElements(By.tagName("td"));
        return cells.get(2).getText();
    }

    public int rowCount() {
        return driver.findElements(tableRows).size();
    }

    public List<String> allCodes() {
        return driver.findElements(tableRows).stream().map(r -> r.getAttribute("data-book-code")).toList();
    }

    /** Bam #btn-edit-{id}: chi nap du lieu len form bang JavaScript, khong tai lai trang. */
    public void clickEdit(String code) {
        driver.findElement(row(code)).findElement(By.cssSelector("[id^='btn-edit-']")).click();
        wait.until(d -> !d.findElement(By.id("book-id")).getAttribute("value").isEmpty());
    }

    public void clickDelete(String code) {
        clickAndWaitReload(driver.findElement(row(code)).findElement(By.cssSelector("[id^='btn-delete-']")));
    }

    public void logout() {
        clickAndWaitReload(By.id("btn-logout"));
    }
}
