package com.vert.order.models;

import java.io.Serializable;
import java.math.BigDecimal;

public class Item implements Serializable {

  String sku;
  BigDecimal gty;

  public Item(String sku, BigDecimal gty) {
    this.sku = sku;
    this.gty = gty;
  }

  public Item() {
  }

  public String getSku() {
    return sku;
  }

  public void setSku(String sku) {
    this.sku = sku;
  }

  public BigDecimal getGty() {
    return gty;
  }

  public void setGty(BigDecimal gty) {
    this.gty = gty;
  }
}
