package com.vert.order.service;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

public class PaymentService {

  private final Vertx vertx;

  public PaymentService(Vertx vertx) {
    this.vertx = vertx;
  }

  public Future<Boolean> pay(String sku){
    Promise<Boolean> promise = Promise.promise();
    System.out.println("Order paid: " + sku);
    vertx.setTimer(1000, id -> {
      promise.complete(true);
    });

    return promise.future();
  }
}
