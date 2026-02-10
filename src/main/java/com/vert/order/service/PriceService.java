package com.vert.order.service;

import com.vert.order.models.Order;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PriceService {

  private final Vertx vertx;

  Map<String, BigDecimal> map = Map.of(
    "A1", new BigDecimal("1.25"),
    "A2", new BigDecimal("2.25"),
    "A3", new BigDecimal("3.25"),
    "B1", new BigDecimal("1.56"),
    "B2", new BigDecimal("2.45"),
    "B3", new BigDecimal("7.25"),
    "B4", new BigDecimal("10.65")
  );

  public PriceService(Vertx vertx) {
    this.vertx = vertx;
  }

  public Future<BigDecimal> getPrice(String sku){
    Promise<BigDecimal> promise = Promise.promise();

    vertx.setTimer(500, id -> {
      promise.complete(map.get(sku));
    });

    return promise.future();
  }

  public Future<BigDecimal> calculateTotal(Order order){
    List<Future<BigDecimal>> futures = order.getItems().stream()
      .map(item ->
        getPrice(item.getSku())
          .map(price ->
            price.multiply(item.getGty())
          )
      )
      .toList();

    return Future.all(new ArrayList<>(futures))
      .map(cf -> {
        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < futures.size(); i++) {
          BigDecimal itemTotal = cf.resultAt(i);
          total = total.add(itemTotal);
        }
        return total;
      });
  }

}
