package ru.yandex.praktikum.order;

import java.util.List;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import io.qameta.allure.Epic;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import ru.yandex.praktikum.entity.User;
import ru.yandex.praktikum.entity.Order;
import ru.yandex.praktikum.api.UserClient;
import ru.yandex.praktikum.api.OrderClient;
import ru.yandex.praktikum.utils.GenerateUser;
import org.apache.commons.lang3.StringUtils;
import io.restassured.response.ValidatableResponse;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Epic("Create order")
public class OrderCreateTest {

    private static final String MESSAGE_BAD_REQUEST = "Ingredient ids must be provided";

    private ValidatableResponse response;
    private User user;
    private String accessToken;
    private Order order;
    private UserClient userClient;
    private OrderClient orderClient;

    @Before
    public void setUp() {
        user = GenerateUser.getRandomUser();
        order = new Order();
        userClient = new UserClient();
        orderClient = new OrderClient();
        // создаём пользователя и сохраняем токен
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
    @DisplayName("Create order by authorization")
    @Description("Создание заказа с авторизацией пользователя. Проверяется, что заказ успешно создан, получен номер и id заказа.")
    public void orderCreateByAuthorization() {
        fillListIngredients();
        response = orderClient.createOrderByAuthorization(order, accessToken);
        int statusCode = response.extract().statusCode();
        boolean isCreate = response.extract().path("success");
        int orderNumber = response.extract().path("order.number");
        String orderId = response.extract().path("order._id");

        assertThat("Code not equal", statusCode, equalTo(SC_OK));
        assertThat("Order is create incorrect", isCreate, equalTo(true));
        assertThat("Order number is null", orderNumber, notNullValue());
        assertThat("Order id is null", orderId, notNullValue());
    }

    @Test
    @DisplayName("Create order without authorization")
    @Description("Создание заказа без авторизации пользователя. Проверяется, что заказ успешно создан и получен номер заказа.")
    public void orderCreateWithoutAuthorization() {
        fillListIngredients();
        response = orderClient.createOrderWithoutAuthorization(order);
        int statusCode = response.extract().statusCode();
        boolean isCreate = response.extract().path("success");
        int orderNumber = response.extract().path("order.number");

        assertThat("Code not equal", statusCode, equalTo(SC_OK));
        assertThat("Order is create incorrect", isCreate, equalTo(true));
        assertThat("Order number is null", orderNumber, notNullValue());
    }

    @Test
    @DisplayName("Create order with authorization but without ingredients")
    @Description("Создание заказа с авторизацией, но без указания ингредиентов. Ожидается ошибка Bad Request и success=false.")
    public void orderCreateWithAuthorizationAndWithoutIngredients() {
        order.getIngredients().clear();
        response = orderClient.createOrderByAuthorization(order, accessToken);
        int statusCode = response.extract().statusCode();
        String message = response.extract().path("message");
        boolean isCreate = response.extract().path("success");

        assertThat("Code not equal", statusCode, equalTo(SC_BAD_REQUEST));
        assertThat("Message not equal", message, equalTo(MESSAGE_BAD_REQUEST));
        assertThat("Order is create correct", isCreate, equalTo(false));
    }

    @Test
    @DisplayName("Create order with authorization and change hash ingredient")
    @Description("Создание заказа с авторизацией и изменённым идентификатором ингредиента. Ожидается ошибка Internal Server Error.")
    public void orderCreateWithAuthorizationAndChangeHashIngredient() {
        response = orderClient.getAllIngredients();
        List<String> list = response.extract().path("data._id");
        List<String> ingredients = order.getIngredients();
        ingredients.add(list.get(0));
        ingredients.add(list.get(5).replaceAll("a", "l"));
        ingredients.add(list.get(0));

        response = orderClient.createOrderByAuthorization(order, accessToken);
        int statusCode = response.extract().statusCode();

        assertThat("Code not equal", statusCode, equalTo(SC_INTERNAL_SERVER_ERROR));
    }

    private void fillListIngredients() {
        response = orderClient.getAllIngredients();
        List<String> list = response.extract().path("data._id");
        List<String> ingredients = order.getIngredients();
        ingredients.clear();
        ingredients.add(list.get(0));
        ingredients.add(list.get(5));
        ingredients.add(list.get(0));
    }
}