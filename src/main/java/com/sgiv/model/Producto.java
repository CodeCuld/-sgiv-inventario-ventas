package com.sgiv.model;
import java.math.BigDecimal;
public record Producto(String sku, String nombre, String categoria, BigDecimal precio, int stock, int stockMinimo) {
 public Producto { sku=sku==null?"":sku.trim().toUpperCase(); nombre=nombre==null?"":nombre.trim(); categoria=categoria==null?"General":categoria.trim(); if(sku.isBlank()||nombre.isBlank()) throw new IllegalArgumentException("SKU y nombre son obligatorios."); if(precio==null||precio.signum()<=0) throw new IllegalArgumentException("El precio debe ser mayor que cero."); if(stock<0||stockMinimo<0) throw new IllegalArgumentException("Stock no puede ser negativo."); }
 public Producto conStock(int n){return new Producto(sku,nombre,categoria,precio,n,stockMinimo);}
 public boolean bajoStock(){return stock<=stockMinimo;}
}
