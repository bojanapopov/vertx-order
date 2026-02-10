package com.vert.order.models;

import java.io.Serializable;
import java.math.BigDecimal;

public class OrderDto implements Serializable {
  String id;
  Status status;
  BigDecimal total;

  public OrderDto(Order order) {
    this.id = order.getId();
    this.status = order.getStatus();
    this.total = order.getTotal();
  }

  public OrderDto() {
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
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

  @Override
  public String toString() {
    return "OrderDto{" +
      "id='" + id + '\'' +
      ", status=" + status +
      ", total=" + total +
      '}';
  }
}
