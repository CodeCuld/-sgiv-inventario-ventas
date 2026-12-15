package com.sgiv.view;
import com.sgiv.model.*;
import com.sgiv.service.InventarioService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public class VentasPanel extends JPanel {
 private final InventarioService s; private final Runnable cambio;
 private final JComboBox<String> productos=new JComboBox<>(); private final JTextField cantidad=new JTextField("1",5);
 private final Map<String,Integer> carrito=new LinkedHashMap<>();
 private final DefaultTableModel cm=new DefaultTableModel(new Object[]{"SKU","Producto","Cantidad","Precio","Subtotal"},0),vm=new DefaultTableModel(new Object[]{"ID","Fecha","Líneas","Total"},0);
 private final JTable ct=new JTable(cm),vt=new JTable(vm);
 public VentasPanel(InventarioService s,Runnable c){this.s=s;cambio=c;construir();refrescar();}
 private void construir(){
  setLayout(new BorderLayout(12,14));setBorder(new EmptyBorder(16,18,16,18));setBackground(Theme.BACKGROUND);
  JPanel top=Theme.surface(new FlowLayout(FlowLayout.LEFT,10,2));JLabel a=new JLabel("Producto"),b=new JLabel("Cantidad");a.setForeground(Theme.MUTED);b.setForeground(Theme.MUTED);
  productos.setFont(new Font("Segoe UI",Font.PLAIN,13));productos.setForeground(Theme.TEXT);productos.setBackground(Color.WHITE);productos.setPreferredSize(new Dimension(210,36));cantidad.setFont(new Font("Segoe UI",Font.PLAIN,13));cantidad.setForeground(Theme.TEXT);cantidad.setBackground(Color.WHITE);cantidad.setCaretColor(Theme.TEXT);cantidad.setPreferredSize(new Dimension(80,36));
  JButton add=Theme.button("Agregar al carrito",true),remove=Theme.button("Quitar línea",false),confirm=Theme.button("Confirmar venta",true);add.addActionListener(e->agregar());remove.addActionListener(e->quitar());confirm.addActionListener(e->confirmar());
  top.add(a);top.add(productos);top.add(b);top.add(cantidad);top.add(add);top.add(remove);top.add(confirm);Theme.table(ct);Theme.table(vt);ct.setAutoCreateRowSorter(true);vt.setAutoCreateRowSorter(true);
  JPanel cart=section("Carrito actual",ct),history=section("Ventas recientes",vt);cart.setMinimumSize(new Dimension(320,180));history.setMinimumSize(new Dimension(320,180));
  JSplitPane center=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,cart,history);center.setContinuousLayout(true);center.setResizeWeight(0.5);center.setDividerSize(8);center.setBorder(BorderFactory.createEmptyBorder());
  SwingUtilities.invokeLater(()->center.setDividerLocation(0.5));add(top,BorderLayout.NORTH);add(center,BorderLayout.CENTER);
 }
 private JPanel section(String title,JTable table){JPanel p=Theme.surface(new BorderLayout(0,9));JLabel l=new JLabel(title);l.setFont(new Font("Segoe UI",Font.BOLD,15));l.setForeground(Theme.TEXT);p.add(l,BorderLayout.NORTH);p.add(Theme.tableView(table),BorderLayout.CENTER);return p;}
 private void agregar(){try{String sku=(String)productos.getSelectedItem();if(sku==null)throw new IllegalArgumentException("No hay productos disponibles.");int n=Integer.parseInt(cantidad.getText());if(n<=0)throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");Producto p=s.buscar(sku).orElseThrow();int nuevo=carrito.getOrDefault(sku,0)+n;if(nuevo>p.stock())throw new IllegalArgumentException("Stock insuficiente.");carrito.put(sku,nuevo);refrescarCarrito();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"No se pudo agregar",JOptionPane.WARNING_MESSAGE);}}
 private void quitar(){int r=ct.getSelectedRow();if(r>=0){int mr=ct.convertRowIndexToModel(r);carrito.remove(cm.getValueAt(mr,0).toString());refrescarCarrito();}}
 private void refrescarCarrito(){cm.setRowCount(0);carrito.forEach((sku,n)->s.buscar(sku).ifPresent(p->cm.addRow(new Object[]{sku,p.nombre(),n,p.precio(),p.precio().multiply(java.math.BigDecimal.valueOf(n))})));}
 private void confirmar(){if(carrito.isEmpty()){JOptionPane.showMessageDialog(this,"Agrega al menos un producto al carrito.");return;}try{Venta v=s.vender(carrito);carrito.clear();refrescar();cambio.run();JOptionPane.showMessageDialog(this,"Venta registrada. Total: "+v.total());}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"No se pudo confirmar",JOptionPane.WARNING_MESSAGE);}}
 public void refrescar(){String selected=(String)productos.getSelectedItem();productos.removeAllItems();s.productos().forEach(p->productos.addItem(p.sku()));if(selected!=null)productos.setSelectedItem(selected);refrescarCarrito();vm.setRowCount(0);s.ventas().stream().sorted(Comparator.comparing(Venta::fecha).reversed()).forEach(v->vm.addRow(new Object[]{v.id().substring(0,8),v.fecha(),v.lineas().size(),v.total()}));}
}
