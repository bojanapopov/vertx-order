package com.vert.order.service;

import com.vert.order.models.Order;
import com.vert.order.models.OrderDto;
import com.vert.order.models.Status;
import com.vert.order.repository.OrderRepository;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;

import java.util.List;

public class OrderService {

  private final PriceService priceService;
  private final InventoryService inventoryService;
  private final PaymentService paymentService;
  private final Vertx vertx;

  public static final String CONFIRM_EVENT = "order.confirmed";
  public static final String PROCESS_EVENT = "order.processed";

  public OrderService(PriceService priceService, InventoryService inventoryService, PaymentService paymentService, Vertx vertx) {
    this.priceService = priceService;
    this.inventoryService = inventoryService;
    this.paymentService = paymentService;
    this.vertx = vertx;
  }

  public Future<OrderDto> createOrder(Order req){
    Order order = new Order(req.getCustomerId(), req.getItems());
    return priceService.calculateTotal(order).compose(total -> {
      order.setTotal(total);
      OrderRepository.orders.put(order.getId(), order);
      return Future.succeededFuture(save(order));
    })
      .onSuccess(saved -> System.out.println("Order saved: "+ order.getId()))
      .onFailure(err -> System.err.println("Failed to create order: " + err.getMessage()));
  }

  public OrderDto getOrder(String id){
    Order order = OrderRepository.orders.get(id);
    if(order == null) return null;
    return new OrderDto(order);
  }

  public OrderDto confirmOrder(String id){
    Order order = OrderRepository.orders.get(id);
    if(order == null) return null;
    if(order.getStatus().equals(Status.CREATED)) {
      order.setStatus(Status.CONFIRMED);
      OrderRepository.orders.put(id, order);

      JsonObject message = new JsonObject()
        .put("customer", order.getCustomerId())
        .put("order", order.getId());
      vertx.eventBus().publish(CONFIRM_EVENT, message);

      return new OrderDto(order);
    }
    return new OrderDto();
  }

  public OrderDto processOrder(String id){
    Order order = OrderRepository.orders.get(id);
    if(order == null) return null;
    if(order.getStatus().equals(Status.CONFIRMED)) {
      order.setStatus(Status.PROCESSED);
      OrderRepository.orders.put(id, order);

      Future inventory =  inventoryService.reserve(order.getId());
      Future payment = paymentService.pay(order.getId());

      Future.join(inventory, payment).onComplete(compositeFutureAsyncResult -> {
        JsonObject message = new JsonObject()
          .put("customer", order.getCustomerId())
          .put("order", order.getId());

        vertx.eventBus().publish(PROCESS_EVENT, message);
      });

      return new OrderDto(order);
    } else if(order.getStatus().equals(Status.PROCESSED)){
      return new OrderDto(order);
    }
    return new OrderDto();
  }

  public List<OrderDto> getOrders(){
    return OrderRepository.orders.values().stream().map(OrderDto::new).toList();
  }

  private OrderDto save(Order order){
    return new OrderDto(order);
  }

}
