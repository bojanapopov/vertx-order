package com.vert.order;

import com.vert.order.models.Item;
import com.vert.order.models.Order;
import com.vert.order.service.InventoryService;
import com.vert.order.service.OrderService;
import com.vert.order.service.PaymentService;
import com.vert.order.service.PriceService;
import io.vertx.core.Vertx;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(VertxExtension.class)
public class TestMainVerticle {

  @BeforeEach
  void deploy_verticle(Vertx vertx, VertxTestContext testContext) {
    vertx.deployVerticle(new MainVerticle()).onComplete(testContext.succeeding(id -> testContext.completeNow()));
  }

  @Test
  void verticle_deployed(Vertx vertx, VertxTestContext testContext) throws Throwable {
    testContext.completeNow();
  }

  @Test
  void get_price(Vertx vertx, VertxTestContext ctx) throws Throwable {
    PriceService priceService = new PriceService(vertx);
    priceService.getPrice("A1").onComplete(ar ->{
      ctx.verify(() -> {
        assertTrue(ar.succeeded());
        assertEquals(new BigDecimal("1.25"), ar.result());
      });
      ctx.completeNow();
    });
  }

  @Test
  void calcuclate_total(Vertx vertx, VertxTestContext ctx) throws Throwable {
    PriceService priceService = new PriceService(vertx);
    Item item1 = new Item("A1", BigDecimal.valueOf(2));
    Item item2 = new Item("A2", BigDecimal.valueOf(3));
    List<Item> items = new ArrayList<>();
    items.add(item1);
    items.add(item2);
    Order order = new Order("customer", items);
    priceService.calculateTotal(order).onComplete(ar ->{
      ctx.verify(() -> {
        assertTrue(ar.succeeded());
        assertEquals(new BigDecimal("9.25"), ar.result());
      });
      ctx.completeNow();
    });
  }

  @Test
  void create_order(Vertx vertx, VertxTestContext ctx) throws Throwable {
    PriceService priceService = new PriceService(vertx);
    InventoryService inventoryService = new InventoryService(vertx);
    PaymentService paymentService = new PaymentService(vertx);
    Item item1 = new Item("A1", BigDecimal.valueOf(2));
    Item item2 = new Item("A2", BigDecimal.valueOf(3));
    List<Item> items = new ArrayList<>();
    items.add(item1);
    items.add(item2);
    Order order = new Order("customer", items);
    OrderService orderService = new OrderService(priceService, inventoryService, paymentService, vertx);

    orderService.createOrder(order).onComplete(ar ->{
      ctx.verify(() -> {
        System.out.println(ar.result());
        assertTrue(ar.succeeded());

      });
      ctx.completeNow();
    });
  }


}
