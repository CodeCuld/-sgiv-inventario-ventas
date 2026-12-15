package com.sgiv.model;
import java.time.LocalDateTime;import java.util.UUID;
public record Pedido(String id,String descripcion,LocalDateTime fecha){public Pedido{if(id==null)id=UUID.randomUUID().toString();if(descripcion==null||descripcion.isBlank())throw new IllegalArgumentException("Descripción obligatoria");if(fecha==null)fecha=LocalDateTime.now();}public String toString(){return id.substring(0,8)+" — "+descripcion;}}
