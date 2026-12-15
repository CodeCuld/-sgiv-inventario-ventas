package com.sgiv.view;

import com.sgiv.model.Pedido;
import com.sgiv.repository.ArchivoRepository;
import com.sgiv.service.InventarioService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;

public class MainWindow extends JFrame {
    private final InventarioService s = new InventarioService();
    private final ArchivoRepository repo = new ArchivoRepository(Path.of("data"));
    private final JLabel nProd = new JLabel(), nStock = new JLabel(), nVentas = new JLabel(), nBajo = new JLabel();
    private final DefaultListModel<Pedido> pedidosModel = new DefaultListModel<>();
    private ProductosPanel productos; private VentasPanel ventas;

    public MainWindow() {
        super("SGIV | Inventario y Ventas");
        Theme.install();
        try { repo.cargar(s); } catch (Exception e) { JOptionPane.showMessageDialog(this,"No se pudieron cargar los datos: "+e.getMessage()); }
        construir(); refrescar();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter(){ public void windowClosing(java.awt.event.WindowEvent e){ try{repo.guardar(s);dispose();}catch(Exception ex){JOptionPane.showMessageDialog(MainWindow.this,ex.getMessage());} } });
        setSize(1180,780); setMinimumSize(new Dimension(960,650)); setLocationRelativeTo(null);
    }

    private void construir() {
        JPanel root = new JPanel(new BorderLayout(0,16)); root.setBorder(new EmptyBorder(20,24,16,24)); root.setBackground(Theme.BACKGROUND); setContentPane(root);
        JPanel header = new JPanel(new BorderLayout()); header.setOpaque(false);
        JLabel title = new JLabel("Inventario y ventas"); title.setFont(new Font("Segoe UI",Font.BOLD,26)); title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Panel de control · Gestiona productos, ventas y movimientos"); subtitle.setFont(new Font("Segoe UI",Font.PLAIN,13)); subtitle.setForeground(Theme.MUTED);
        JPanel headings = new JPanel(new GridLayout(2,1,0,3)); headings.setOpaque(false); headings.add(title); headings.add(subtitle); header.add(headings,BorderLayout.WEST);
        JLabel badge = new JLabel("  SGIV  "); badge.setOpaque(true); badge.setBackground(Theme.NAVY); badge.setForeground(Color.WHITE); badge.setFont(new Font("Segoe UI",Font.BOLD,13)); badge.setBorder(new EmptyBorder(8,10,8,10)); header.add(badge,BorderLayout.EAST);
        JPanel summary = new JPanel(new GridLayout(1,4,12,0)); summary.setOpaque(false);
        summary.add(card("PRODUCTOS",nProd,new Color(38,105,190))); summary.add(card("UNIDADES EN STOCK",nStock,new Color(27,133,91))); summary.add(card("TOTAL VENDIDO",nVentas,new Color(126,86,183))); summary.add(card("BAJO STOCK",nBajo,new Color(208,127,42)));
        JPanel top = new JPanel(new BorderLayout(0,16)); top.setOpaque(false); top.add(header,BorderLayout.NORTH); top.add(summary,BorderLayout.SOUTH);
        productos = new ProductosPanel(s,this::refrescar); ventas = new VentasPanel(s,this::refrescar);
        JTabbedPane tabs = new JTabbedPane(); tabs.setFont(new Font("Segoe UI",Font.BOLD,13)); tabs.addTab("  Productos  ",productos); tabs.addTab("  Ventas  ",ventas); tabs.addTab("  Pedidos  ",panelPedidos()); tabs.addTab("  Movimientos  ",panelMovimientos());
        JPanel content = new JPanel(new BorderLayout()); content.setBackground(Theme.SURFACE); content.setBorder(BorderFactory.createLineBorder(Theme.BORDER)); content.add(tabs);
        root.add(top,BorderLayout.NORTH); root.add(content,BorderLayout.CENTER);
        JButton undo=Theme.button("Deshacer última operación",false), save=Theme.button("Guardar datos",true);
        undo.addActionListener(e->{var x=s.deshacer();JOptionPane.showMessageDialog(this,x.map(a->"Deshecho: "+a).orElse("No hay operaciones para deshacer."));refrescar();}); save.addActionListener(e->guardar());
        JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));foot.setOpaque(false);foot.add(undo);foot.add(save);root.add(foot,BorderLayout.SOUTH);
    }
    private JPanel card(String title,JLabel value,Color accent){
        JPanel p=Theme.surface(new BorderLayout(0,7)); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),new EmptyBorder(13,16,13,16)));
        JLabel label=new JLabel(title);label.setFont(new Font("Segoe UI",Font.BOLD,11));label.setForeground(Theme.MUTED);value.setFont(new Font("Segoe UI",Font.BOLD,25));value.setForeground(accent);p.add(label,BorderLayout.NORTH);p.add(value,BorderLayout.CENTER);return p;
    }
    private JPanel panelPedidos(){
        JPanel p=Theme.surface(new BorderLayout(10,12));JTextField desc=new JTextField(22);JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));controls.setOpaque(false);
        JButton add=Theme.button("Agregar pedido",true),dispatch=Theme.button("Despachar siguiente",false);controls.add(label("Descripción"));controls.add(desc);controls.add(add);controls.add(dispatch);
        JList<Pedido> list=new JList<>(pedidosModel);list.setFont(new Font("Segoe UI",Font.PLAIN,13));list.setFixedCellHeight(36);add.addActionListener(e->{try{s.agregarPedido(new Pedido(null,desc.getText(),null));desc.setText("");refrescar();}catch(Exception ex){error(ex);}});
        dispatch.addActionListener(e->{Pedido x=s.despachar();JOptionPane.showMessageDialog(this,x==null?"No hay pedidos pendientes.":"Despachado: "+x);refrescar();});
        p.add(controls,BorderLayout.NORTH);p.add(new JScrollPane(list),BorderLayout.CENTER);JLabel hint=label("Cola FIFO · El primer pedido en ingresar es el primero en despacharse.");p.add(hint,BorderLayout.SOUTH);return p;
    }
    private JPanel panelMovimientos(){
        javax.swing.table.DefaultTableModel model=new javax.swing.table.DefaultTableModel(new Object[]{"Fecha y hora","SKU","Tipo","Cantidad","Detalle"},0){public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);Theme.table(table);table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(155);table.getColumnModel().getColumn(1).setPreferredWidth(100);table.getColumnModel().getColumn(2).setPreferredWidth(110);table.getColumnModel().getColumn(3).setPreferredWidth(90);table.getColumnModel().getColumn(4).setPreferredWidth(360);
        table.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int row,int column){
                Component c=super.getTableCellRendererComponent(t,value,selected,focus,row,column);setHorizontalAlignment(SwingConstants.CENTER);setFont(new Font("Segoe UI",Font.BOLD,12));
                if(!selected){String tipo=String.valueOf(value);setForeground("ENTRADA".equalsIgnoreCase(tipo)?Theme.GREEN:Theme.BLUE);}
                return c;
            }
        });

        JTextField buscar=new JTextField(18);buscar.setFont(new Font("Segoe UI",Font.PLAIN,13));buscar.setForeground(Theme.TEXT);buscar.setBackground(Color.WHITE);buscar.setCaretColor(Theme.TEXT);buscar.setPreferredSize(new Dimension(220,36));
        JLabel count=new JLabel();count.setFont(new Font("Segoe UI",Font.BOLD,12));count.setForeground(Theme.MUTED);
        JButton reload=Theme.button("Actualizar",false),receive=Theme.button("Registrar recepción",true);
        JPanel title=new JPanel(new GridLayout(2,1,0,3));title.setOpaque(false);JLabel heading=new JLabel("Historial de movimientos");heading.setFont(new Font("Segoe UI",Font.BOLD,17));heading.setForeground(Theme.TEXT);JLabel hint=label("Entradas, ventas y ajustes de inventario");title.add(heading);title.add(hint);
        JPanel searchBox=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));searchBox.setOpaque(false);searchBox.add(label("Buscar"));searchBox.add(buscar);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));actions.setOpaque(false);actions.add(count);actions.add(reload);actions.add(receive);
        JPanel toolbar=new JPanel(new BorderLayout(8,8));toolbar.setOpaque(false);toolbar.add(title,BorderLayout.NORTH);toolbar.add(searchBox,BorderLayout.WEST);toolbar.add(actions,BorderLayout.EAST);
        Runnable fill=()->{model.setRowCount(0);s.movimientos().stream().sorted(java.util.Comparator.comparing(com.sgiv.model.Movimiento::fecha).reversed()).forEach(m->model.addRow(new Object[]{m.fecha().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),m.sku(),m.tipo(),m.cantidad(),m.detalle()}));count.setText(model.getRowCount()+" movimientos");};
        javax.swing.table.TableRowSorter<javax.swing.table.DefaultTableModel> sorter=new javax.swing.table.TableRowSorter<>(model);table.setRowSorter(sorter);
        buscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){private void filtrar(){String q=buscar.getText().trim();sorter.setRowFilter(q.isEmpty()?null:RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(q)));}public void insertUpdate(javax.swing.event.DocumentEvent e){filtrar();}public void removeUpdate(javax.swing.event.DocumentEvent e){filtrar();}public void changedUpdate(javax.swing.event.DocumentEvent e){filtrar();}});
        reload.addActionListener(e->fill.run());receive.addActionListener(e->{
            JComboBox<String> sku=new JComboBox<>();s.productos().forEach(p->sku.addItem(p.sku()));JTextField amount=new JTextField("1",8);
            Object[] fields={"Producto",sku,"Cantidad recibida",amount};
            if(JOptionPane.showConfirmDialog(this,fields,"Registrar recepción de stock",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)try{if(sku.getSelectedItem()==null)throw new IllegalArgumentException("Primero registra un producto.");s.recibir(sku.getSelectedItem().toString(),Integer.parseInt(amount.getText()));refrescar();fill.run();}catch(Exception ex){error(ex);}
        });
        JPanel p=new JPanel(new BorderLayout(12,14));p.setBorder(new EmptyBorder(16,18,16,18));p.setBackground(Theme.BACKGROUND);p.add(toolbar,BorderLayout.NORTH);p.add(Theme.tableView(table),BorderLayout.CENTER);fill.run();return p;
    }
    private JLabel label(String text){JLabel l=new JLabel(text);l.setForeground(Theme.MUTED);l.setFont(new Font("Segoe UI",Font.PLAIN,13));return l;}
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Aviso",JOptionPane.WARNING_MESSAGE);}
    private void refrescar(){nProd.setText(""+s.productos().size());nStock.setText(""+s.unidades());nVentas.setText(s.totalVentas().toPlainString());nBajo.setText(""+s.bajoStockCount());if(productos!=null)productos.refrescar("");if(ventas!=null)ventas.refrescar();pedidosModel.clear();s.pedidos().forEach(pedidosModel::addElement);try{repo.guardar(s);}catch(Exception e){JOptionPane.showMessageDialog(this,"Error al guardar: "+e.getMessage());}}
    private void guardar(){try{repo.guardar(s);JOptionPane.showMessageDialog(this,"Datos guardados correctamente.");}catch(Exception e){error(e);}}
}
