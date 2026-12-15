package com.sgiv.service;
import com.sgiv.model.Pedido;import java.util.*;
public class ColaPedidos{private final ArrayDeque<Pedido> cola=new ArrayDeque<>();public void agregar(Pedido p){cola.offerLast(p);}public Pedido siguiente(){return cola.peekFirst();}public Pedido despachar(){return cola.pollFirst();}public boolean vacia(){return cola.isEmpty();}public List<Pedido> listar(){return List.copyOf(cola);}public void cargar(List<Pedido> p){cola.clear();cola.addAll(p);}}
