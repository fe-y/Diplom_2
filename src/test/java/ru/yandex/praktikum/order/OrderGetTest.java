package ru.yandex.praktikum.order;

import java.util.List;
import org.junit.Test;
import org.junit.Before;
import io.qameta.allure.Epic;
import io.qameta.allure.junit4.DisplayName;
import ru.yandex.praktikum.entity.Order;
import ru.yandex.praktikum.api.OrderClient;
import io.restassured.response.ValidatableResponse;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import io.qameta.allure.Description;

@Epic("Get order and ingredients")
public class OrderGetTest {
    private ValidatableResponse response;
    private Order order;
    private OrderClient orderClient;

    @Before
    public void setUp() {
        order = new Order();
        orderClient = new OrderClient();
        fillListIngredients();
    }

    @Test
    @DisplayName("Get all ingredients")
    @Description("Получение всех ингредиентов. Проверяется, что запрос успешен и success=true.")
    public void getAllIngredients() {
        response = orderClient.getAllIngredients();
        int statusCode = response.extract().statusCode();
        boolean isGet = response.extract().path("success");

        assertThat("Code not equal", statusCode, equalTo(SC_OK));
        assertThat("Ingredients is get incorrect", isGet, equalTo(true));
    }

    @Test
    @DisplayName("Get all orders")
    @Description("Получение всех заказов. Проверяется, что запрос успешен и success=true.")
    public void getAllOrders() {
        response = orderClient.createOrderWithoutAuthorization(order);
        response = orderClient.getAllOrders();
        int statusCode = response.extract().statusCode();
        boolean isGet = response.extract().path("success");

        assertThat("Code not equal", statusCode, equalTo(SC_OK));
        assertThat("Orders is get incorrect", isGet, equalTo(true));
    }

    private void fillListIngredients() {
        response = orderClient.getAllIngredients();
        List<String> list = response.extract().path("data._id");
        List<String> ingredients = order.getIngredients();
        ingredients.add(list.get(0));
        ingredients.add(list.get(5));
        ingredients.add(list.get(0));
    }
}