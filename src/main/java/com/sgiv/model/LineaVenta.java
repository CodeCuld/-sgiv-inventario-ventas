package com.sgiv.model;
import java.math.BigDecimal;
public record LineaVenta(String sku,String nombre,int cantidad,BigDecimal precioUnitario){public LineaVenta{if(cantidad<=0)throw new IllegalArgumentException("Cantidad inválida");} public BigDecimal subtotal(){return precioUnitario.multiply(BigDecimal.valueOf(cantidad));}}
