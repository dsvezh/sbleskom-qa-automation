package ru.sbleskom.web.helpers;

import io.restassured.filter.cookie.CookieFilter;
import org.openqa.selenium.Cookie;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;

public final class SessionHelper {
    private static final String SESSION_COOKIE = "ins_sbleskomru";

    private SessionHelper() {}

    public static void transferToBrowser(CookieFilter cookies) {
        var session = cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> SESSION_COOKIE.equals(cookie.getName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("В API-сессии нет cookie гостевой корзины"));

        // WebDriver устанавливает cookie только для открытого домена витрины.
        open("/robots.txt");
        getWebDriver().manage().addCookie(new Cookie.Builder(SESSION_COOKIE, session.getValue())
                .path("/")
                .isSecure(session.isSecure())
                .build());
    }
}
