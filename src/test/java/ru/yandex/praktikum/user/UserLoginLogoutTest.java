package ru.yandex.praktikum.user;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import io.qameta.allure.Epic;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.Description;
import ru.yandex.praktikum.entity.User;
import ru.yandex.praktikum.api.UserClient;
import ru.yandex.praktikum.utils.GenerateUser;
import org.apache.commons.lang3.StringUtils;
import io.restassured.response.ValidatableResponse;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Login and logout user")
public class UserLoginLogoutTest {

    private static final String MESSAGE_LOGOUT = "Successful logout";
    private static final String MESSAGE_UNAUTHORIZED = "email or password are incorrect";

    private ValidatableResponse response;
    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = GenerateUser.getRandomUser();
        response = userClient.createUser(user);
        accessToken = response.extract().path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(StringUtils.substringAfter(accessToken, " "));
        }
    }

    @Test
    @DisplayName("User login by valid credentials")
    @Description("Вход пользователя с валидными email и password. Проверяется, что user успешно авторизован.")
    public void userLoginByValidCredentials() {
        response = userClient.loginUser(user, accessToken);
        int statusCode = response.extract().statusCode();
        boolean isLogin = response.extract().path("success");

        assertThat("Code not equal", statusCode, equalTo(SC_OK));
        assertThat("User is login incorrect", isLogin, equalTo(true));
    }

    @Test
    @DisplayName("User logout by valid credentials")
    @Description("Выход авторизованного пользователя. Проверяется, что logout успешен.")
    public void userLogoutByValidCredentials() {
        response = userClient.loginUser(user, accessToken);
        String refreshToken = response.extract().path("refreshToken");
        refreshToken = "{\"token\":\"" + refreshToken + "\"}";

        response = userClient.logoutUser(refreshToken);
        int statusCode = response.extract().statusCode();
        String message = response.extract().path("message");
        boolean isLogout = response.extract().path("success");

        assertThat("Token is null", refreshToken, notNullValue());
        assertThat("Code not equal", statusCode, equalTo(SC_OK));
        assertThat("Message not equal", message, equalTo(MESSAGE_LOGOUT));
        assertThat("User is logout incorrect", isLogout, equalTo(true));
    }

    @Test
    @DisplayName("User login is empty email")
    @Description("Вход пользователя с пустым email. Ожидается ошибка Unauthorized.")
    public void userLoginByEmptyEmail() {
        user.setEmail(null);
        response = userClient.loginUser(user, accessToken);
        int statusCode = response.extract().statusCode();
        String message = response.extract().path("message");
        boolean isLogin = response.extract().path("success");

        assertThat("Code not equal", statusCode, equalTo(SC_UNAUTHORIZED));
        assertThat("Message not equal", message, equalTo(MESSAGE_UNAUTHORIZED));
        assertThat("User is login correct", isLogin, equalTo(false));
    }

    @Test
    @DisplayName("User login is empty password")
    @Description("Вход пользователя с пустым паролем. Ожидается ошибка Unauthorized.")
    public void userLoginByEmptyPassword() {
        user.setPassword(null);
        response = userClient.loginUser(user, accessToken);
        int statusCode = response.extract().statusCode();
        String message = response.extract().path("message");
        boolean isLogin = response.extract().path("success");

        assertThat("Code not equal", statusCode, equalTo(SC_UNAUTHORIZED));
        assertThat("Message not equal", message, equalTo(MESSAGE_UNAUTHORIZED));
        assertThat("User is login correct", isLogin, equalTo(false));
    }
}