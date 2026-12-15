package com.sgiv.service;
import java.util.*;
public class DeshacerService{private final Deque<Operacion> pila=new ArrayDeque<>();public void push(Operacion o){pila.push(o);}public Optional<String> deshacer(){if(pila.isEmpty())return Optional.empty();Operacion o=pila.pop();o.deshacer();return Optional.of(o.descripcion());}public boolean puedeDeshacer(){return !pila.isEmpty();}}
