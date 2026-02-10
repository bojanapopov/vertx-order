package com.vert.order.service;

import io.vertx.core.*;
import io.vertx.core.json.JsonObject;

import static com.vert.order.service.OrderService.CONFIRM_EVENT;
import static com.vert.order.service.OrderService.PROCESS_EVENT;

public class EmailService extends AbstractVerticle {

  @Override
  public void start() {
    vertx.eventBus().consumer(CONFIRM_EVENT, msg -> {
      JsonObject body = (JsonObject) msg.body();

      String customer = body.getString("customer");
      String order = body.getString("order");

      System.out.println("Dear " + customer + " order " + order + " is confirmed.");
    });

    vertx.eventBus().consumer(PROCESS_EVENT, msg -> {
      JsonObject body = (JsonObject) msg.body();

      String customer = body.getString("customer");
      String order = body.getString("order");

      System.out.println("Dear " + customer + " order " + order + " is processed.");
    });
  }

}
