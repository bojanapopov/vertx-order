package com.vert.order;

import com.vert.order.models.Order;
import com.vert.order.models.OrderDto;
import com.vert.order.models.Status;
import com.vert.order.service.*;
import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;

import java.util.List;

public class MainVerticle extends VerticleBase {

  @Override
  public Future<?> start() {
    PriceService priceService = new PriceService(vertx);
    InventoryService inventoryService = new InventoryService(vertx);
    PaymentService paymentService = new PaymentService(vertx);
    OrderService orderService = new OrderService(priceService, inventoryService, paymentService, vertx);

    vertx.deployVerticle(new EmailService())
      .onSuccess(x->System.out.println("Deployed Email verticle"))
      .onFailure(x->System.out.println("Error deploying Email verticle" + x.getMessage()));

    Router router = Router.router(vertx);

    router.get("/order").handler(ctx -> {
      List<OrderDto> list = orderService.getOrders();
      JsonObject response = new JsonObject()
        .put("orders", list)
        .put("count", list.size());
      ctx.response()
        .putHeader("Content-Type", "application/json")
        .end(response.encode());
    });

    router.get("/order/:id").handler(ctx -> {
      String id = ctx.pathParam("id");
      OrderDto dto = orderService.getOrder(id);
      if(dto == null){
        ctx.response()
          .setStatusCode(404)
          .putHeader("Content-Type", "application/json")
          .end("Not Found");
      }else
      ctx.response()
        .putHeader("Content-Type", "application/json")
        .end(JsonObject.mapFrom(dto).encode());
    });

    router.post("/order").handler(BodyHandler.create()).handler(ctx -> {
      Order order = ctx.body().asJsonObject().mapTo(Order.class);

      Future<OrderDto> future = orderService.createOrder(order);

      future
        .onSuccess(result -> {
          ctx.response()
            .putHeader("Content-Type", "application/json")
            .setStatusCode(201)
            .end(JsonObject.mapFrom(result).encode());
        })
        .onFailure(err -> {
          ctx.response()
            .setStatusCode(500)
            .end(err.getMessage());
        });
      });

    router.post("/order/:id/confirm").handler(ctx -> {
      String id = ctx.pathParam("id");
      OrderDto dto = orderService.confirmOrder(id);
      if(dto == null){
        ctx.response()
          .setStatusCode(404)
          .putHeader("Content-Type", "application/json")
          .end("Not Found");
      }else if(Status.CONFIRMED.equals(dto.getStatus())) {
        ctx.response()
          .putHeader("Content-Type", "application/json")
          .end(JsonObject.mapFrom(dto).encode());
      } else {
        ctx.response()
          .setStatusCode(409)
          .putHeader("Content-Type", "application/json")
          .end("Already confirmed");
      }
    });

    router.post("/order/:id/process").handler(ctx -> {
      String id = ctx.pathParam("id");
      OrderDto dto = orderService.processOrder(id);
      if(dto == null){
        ctx.response()
          .setStatusCode(404)
          .putHeader("Content-Type", "application/json")
          .end("Not Found");
      }else if(Status.PROCESSED.equals(dto.getStatus())) {
        ctx.response()
          .putHeader("Content-Type", "application/json")
          .end(JsonObject.mapFrom(dto).encode());
      } else {
        ctx.response()
          .setStatusCode(409)
          .putHeader("Content-Type", "application/json")
          .end("Order not confirmed");
      }
    });

    return vertx.createHttpServer()
      .requestHandler(router)
      .listen(8888)
      .onSuccess(server -> {
        System.out.println("HTTP server new started on port " + server.actualPort());
      })
      .onFailure(throwable -> {
        throwable.printStackTrace();
      });
  }
}
