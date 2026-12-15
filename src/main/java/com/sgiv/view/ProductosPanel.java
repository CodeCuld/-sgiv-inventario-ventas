package com.sgiv.view;

import com.sgiv.model.Producto;
import com.sgiv.service.InventarioService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class ProductosPanel extends JPanel {
    private final InventarioService s; private final Runnable cambio;
    private final DefaultTableModel m=new DefaultTableModel(new Object[]{"SKU","Producto","Categoría","Precio","Stock","Mínimo"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable tabla=new JTable(m);
    private final JTextField sku=new JTextField(),nombre=new JTextField(),cat=new JTextField(),precio=new JTextField(),stock=new JTextField(),min=new JTextField(),buscar=new JTextField(18);
    public ProductosPanel(InventarioService s,Runnable c){this.s=s;cambio=c;construir();refrescar("");}
    private void construir(){
        setLayout(new BorderLayout(12,14));setBorder(new EmptyBorder(16,18,16,18));setBackground(Theme.BACKGROUND);
        JPanel form=Theme.surface(new GridLayout(2,3,14,10));String[] labels={"SKU","Nombre del producto","Categoría","Precio","Stock disponible","Stock mínimo"};JTextField[] fs={sku,nombre,cat,precio,stock,min};
        for(int i=0;i<fs.length;i++){JPanel cell=new JPanel(new BorderLayout(0,5));cell.setOpaque(false);JLabel l=new JLabel(labels[i]);l.setFont(new Font("Segoe UI",Font.BOLD,12));l.setForeground(Theme.MUTED);fs[i].setFont(new Font("Segoe UI",Font.PLAIN,13));fs[i].setForeground(Theme.TEXT);fs[i].setBackground(Color.WHITE);fs[i].setCaretColor(Theme.TEXT);fs[i].setPreferredSize(new Dimension(100,34));cell.add(l,BorderLayout.NORTH);cell.add(fs[i],BorderLayout.CENTER);form.add(cell);}
        JButton guardar=Theme.button("Guardar producto",true),eliminar=Theme.button("Eliminar",false),limpiar=Theme.button("Limpiar",false);
        guardar.addActionListener(e->guardar());eliminar.addActionListener(e->eliminar());limpiar.addActionListener(e->limpiar());
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));actions.setOpaque(false);actions.add(guardar);actions.add(eliminar);actions.add(limpiar);
        JPanel top=new JPanel(new BorderLayout(0,10));top.setOpaque(false);top.add(form,BorderLayout.CENTER);top.add(actions,BorderLayout.SOUTH);
        JButton buscarBtn=Theme.button("Buscar",true),todos=Theme.button("Mostrar todos",false);buscar.setFont(new Font("Segoe UI",Font.PLAIN,13));buscar.setForeground(Theme.TEXT);buscar.setBackground(Color.WHITE);buscar.setCaretColor(Theme.TEXT);buscar.setPreferredSize(new Dimension(230,36));
        buscarBtn.addActionListener(e->refrescar(buscar.getText()));buscar.addActionListener(e->refrescar(buscar.getText()));todos.addActionListener(e->{buscar.setText("");refrescar("");});
        JPanel filter=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));filter.setOpaque(false);JLabel q=new JLabel("Buscar productos");q.setForeground(Theme.MUTED);filter.add(q);filter.add(buscar);filter.add(buscarBtn);filter.add(todos);
        JPanel north=new JPanel(new BorderLayout(0,10));north.setOpaque(false);north.add(top,BorderLayout.NORTH);north.add(filter,BorderLayout.SOUTH);
        Theme.table(tabla);tabla.setAutoCreateRowSorter(true);tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarSeleccion();});
        JPanel table=Theme.tableView(tabla);table.setMinimumSize(new Dimension(300,170));
        JScrollPane formScroll=new JScrollPane(north);formScroll.setBorder(BorderFactory.createEmptyBorder());formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);formScroll.getVerticalScrollBar().setUnitIncrement(16);
        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,formScroll,table);split.setContinuousLayout(true);split.setResizeWeight(0.48);split.setDividerSize(8);split.setBorder(BorderFactory.createEmptyBorder());
        SwingUtilities.invokeLater(()->split.setDividerLocation(0.48));
        add(split,BorderLayout.CENTER);
    }
    private void guardar(){try{Producto p=new Producto(sku.getText(),nombre.getText(),cat.getText(),new BigDecimal(precio.getText()),Integer.parseInt(stock.getText()),Integer.parseInt(min.getText()));if(s.buscar(p.sku()).isPresent())s.actualizar(p);else s.agregar(p);refrescar("");limpiar();cambio.run();JOptionPane.showMessageDialog(this,"Producto guardado.");}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Revisa los datos",JOptionPane.WARNING_MESSAGE);}}
    private void eliminar(){int r=tabla.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Selecciona un producto para eliminar.");return;}int modelRow=tabla.convertRowIndexToModel(r);try{s.eliminar(m.getValueAt(modelRow,0).toString());refrescar("");limpiar();cambio.run();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"No se pudo eliminar",JOptionPane.WARNING_MESSAGE);}}
    private void cargarSeleccion(){int r=tabla.convertRowIndexToModel(tabla.getSelectedRow());sku.setText(m.getValueAt(r,0).toString());sku.setEditable(false);nombre.setText(m.getValueAt(r,1).toString());cat.setText(m.getValueAt(r,2).toString());precio.setText(m.getValueAt(r,3).toString());stock.setText(m.getValueAt(r,4).toString());min.setText(m.getValueAt(r,5).toString());}
    private void limpiar(){sku.setEditable(true);sku.setText("");nombre.setText("");cat.setText("");precio.setText("");stock.setText("");min.setText("");tabla.clearSelection();}
    public void refrescar(String q){m.setRowCount(0);s.buscar(q,true).forEach(p->m.addRow(new Object[]{p.sku(),p.nombre(),p.categoria(),p.precio(),p.stock(),p.stockMinimo()}));}
}
