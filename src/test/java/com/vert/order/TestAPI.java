package com.vert.order;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(VertxExtension.class)
public class TestAPI {

  private int port;
  private WebClient client;

  @BeforeEach
  void deploy(Vertx vertx, VertxTestContext tc) {
    port = 8888;
    client = WebClient.create(vertx);

    DeploymentOptions opts = new DeploymentOptions()
      .setConfig(new JsonObject().put("http.port", port));

    vertx.deployVerticle(new MainVerticle(), opts)
      .onSuccess(id -> tc.completeNow())
      .onFailure(tc::failNow);
  }

  @Test
  void list_orders(Vertx vertx, VertxTestContext ctx){
    JsonObject body = new JsonObject()
      .put("customerId", "c-123")
      .put("items", new JsonArray()
        .add(new JsonObject().put("sku", "A1").put("gty", 2)));

    client.post(port, "localhost", "/order")
      .putHeader("Content-Type", "application/json")
      .sendJsonObject(body)
      .compose(res -> {
        assertEquals(201, res.statusCode());
        return client.get(port, "localhost", "/order?customerId=c-123").send();
      })
      .onSuccess(listRes -> ctx.verify(() -> {
        System.out.println("List retrieved: " + listRes.bodyAsString());
        assertEquals(200, listRes.statusCode());
        ctx.completeNow();
      }))
      .onFailure(ctx::failNow);

  }
}
