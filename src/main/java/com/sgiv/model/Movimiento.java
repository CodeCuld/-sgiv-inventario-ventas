package com.sgiv.model;
import java.time.LocalDateTime;import java.util.UUID;
public record Movimiento(String id,String sku,String tipo,int cantidad,String detalle,LocalDateTime fecha){public Movimiento{if(id==null)id=UUID.randomUUID().toString();if(fecha==null)fecha=LocalDateTime.now();}}
