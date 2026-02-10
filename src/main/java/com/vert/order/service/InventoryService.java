package com.vert.order.service;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

public class InventoryService {

  private final Vertx vertx;

  public InventoryService(Vertx vertx) {
    this.vertx = vertx;
  }

  public Future<Boolean> reserve(String sku){
    Promise<Boolean> promise = Promise.promise();

    System.out.println("Order reserved: " + sku);
    vertx.setTimer(1000, id -> {
      promise.complete(true);
    });

    return promise.future();
  }
}
