package com.sgiv.model;
import java.math.BigDecimal;import java.time.LocalDateTime;import java.util.*;
public record Venta(String id,LocalDateTime fecha,List<LineaVenta> lineas,BigDecimal total){public Venta{if(id==null)id=UUID.randomUUID().toString();if(fecha==null)fecha=LocalDateTime.now();lineas=List.copyOf(lineas);if(lineas.isEmpty())throw new IllegalArgumentException("Venta vacía");if(total==null)total=lineas.stream().map(LineaVenta::subtotal).reduce(BigDecimal.ZERO,BigDecimal::add);}}
