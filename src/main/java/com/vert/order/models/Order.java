package com.vert.order.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class Order implements Serializable {

  String id;
  String customerId;
  List<Item> items;
  Status status;
  BigDecimal total;

  public Order(String customerId, List<Item> items) {
    this.id = UUID.randomUUID().toString();
    this.status = Status.CREATED;
    this.customerId = customerId;
    this.items = items;
  }

  public Order() {
  }

  public String getId() {
    return id;
  }

  public String getCustomerId() {
    return customerId;
  }

  public void setCustomerId(String customerId) {
    this.customerId = customerId;
  }

  public List<Item> getItems() {
    return items;
  }

  public void setItems(List<Item> items) {
    this.items = items;
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    this.status = status;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public void setTotal(BigDecimal total) {
    this.total = total;
  }
}
