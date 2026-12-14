/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.trinia.backend.pos;

/**
 *
 * @author Francisco José Tomé Cañada
 */
@org.springframework.context.annotation.Lazy
@org.springframework.stereotype.Component
public class ConsultaTickets extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ComandaRepository comandaRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ListaComandaRepository listaComandaRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CobroRepository cobroRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.config.EmpresaConfigService empresaConfigService;

    private java.util.List<com.trinia.backend.model.Comanda> ticketsCobrados = new java.util.ArrayList<>();

    @org.springframework.beans.factory.annotation.Autowired
    public ConsultaTickets() {
        super((java.awt.Dialog) null, true); // Modal sobre PanelGestion
        setUndecorated(true);
        initComponents();
        configurarVentana();
    }

    public ConsultaTickets(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarVentana() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        getContentPane().setBackground(java.awt.Color.decode("#F8F4E9"));

        txtVistaTicket.setEditable(false);
        txtVistaTicket.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));

        tablaTickets.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Nº Ticket", "Fecha Cobro", "Mesa", "Atendido por", "Total (€)"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaTickets.setRowHeight(32);
        tablaTickets.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tablaTickets.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaTickets.getSelectedRow() != -1) {
                mostrarVistaPreviaTicket(tablaTickets.getSelectedRow());
            }
        });

        btnReimprimir.addActionListener(e -> reimprimirCopiaTicket());
        btnCerrar.addActionListener(e -> dispose());
    }

    public void cargarTicketsDesdeBD() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tablaTickets.getModel();
        modelo.setRowCount(0);
        txtVistaTicket.setText("");

        if (comandaRepository == null || listaComandaRepository == null) return;

        ticketsCobrados = comandaRepository.findByEstadoOrderByFechaCobroDesc("COBRADA");
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (com.trinia.backend.model.Comanda com : ticketsCobrados) {
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            for (com.trinia.backend.model.ListaComanda l : listaComandaRepository.findByComandaIdComOrderByIdDetalleAsc(com.getIdCom())) {
                total = total.add(l.getPrecioUnitario().multiply(l.getCantidad()));
            }

            String fechaStr = (com.getFechaCobro() != null) ? com.getFechaCobro().format(fmt) : "-";
            String mesaStr = (com.getMesa() != null) ? com.getMesa().getZona() + " - " + com.getMesa().getNombre() : "Barra";
            String userStr = (com.getUsuario() != null) ? com.getUsuario().getNombre() : "-";

            modelo.addRow(new Object[]{
                com.getIdCom(),
                fechaStr,
                mesaStr,
                userStr,
                String.format("%.2f €", total)
            });
        }

        if (!ticketsCobrados.isEmpty()) {
            tablaTickets.setRowSelectionInterval(0, 0);
        }
    }

    private void mostrarVistaPreviaTicket(int fila) {
        if (fila < 0 || fila >= ticketsCobrados.size()) return;

        com.trinia.backend.model.Comanda com = ticketsCobrados.get(fila);
        java.util.List<com.trinia.backend.model.ListaComanda> lineas = listaComandaRepository.findByComandaIdComOrderByIdDetalleAsc(com.getIdCom());
        java.util.List<com.trinia.backend.model.Cobro> cobros = cobroRepository.findByComandaIdCom(com.getIdCom());

        java.util.Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new java.util.Properties();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        if (!emp.getProperty("empresa.razonSocial", "").isEmpty()) sb.append("  ").append(emp.getProperty("empresa.razonSocial")).append("\n");
        if (!emp.getProperty("empresa.cif", "").isEmpty()) sb.append("  NIF/CIF: ").append(emp.getProperty("empresa.cif")).append("\n");
        if (!emp.getProperty("empresa.direccion", "").isEmpty()) sb.append("  ").append(emp.getProperty("empresa.direccion")).append("\n");
        String cpPob = (emp.getProperty("empresa.cp", "") + " " + emp.getProperty("empresa.poblacion", "")).trim();
        if (!cpPob.isEmpty()) sb.append("  ").append(cpPob).append("\n");
        if (!emp.getProperty("empresa.telefono", "").isEmpty()) sb.append("  Tel: ").append(emp.getProperty("empresa.telefono")).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("COPIA FACTURA SIMPLIFICADA Nº: ").append(com.getIdCom()).append("\n");
        if (com.getFechaCobro() != null) sb.append("Fecha: ").append(com.getFechaCobro().format(fmt)).append("\n");
        if (com.getMesa() != null) sb.append("Mesa: ").append(com.getMesa().getZona()).append(" - ").append(com.getMesa().getNombre()).append("\n");
        if (com.getUsuario() != null) sb.append("Ha sido atendido por: ").append(com.getUsuario().getNombre()).append("\n");
        sb.append("----------------------------------------\n");

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (com.trinia.backend.model.ListaComanda l : lineas) {
            java.math.BigDecimal sub = l.getPrecioUnitario().multiply(l.getCantidad());
            total = total.add(sub);
            sb.append(String.format("%-4s %-22s %8.2f €\n",
                    l.getCantidad().stripTrailingZeros().toPlainString() + "x",
                    l.getProducto().getNombreProd(),
                    sub));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL IVA INCLUIDO:         %8.2f €\n", total));
        for (com.trinia.backend.model.Cobro c : cobros) {
            sb.append(String.format("  Pago %-15s      %8.2f €\n", c.getMetodo() + ":", c.getImporte()));
        }
        sb.append("----------------------------------------\n");
        sb.append("  ").append(emp.getProperty("empresa.pieTicket", "¡Gracias por su visita!")).append("\n");
        sb.append("========================================\n");

        txtVistaTicket.setText(sb.toString());
        txtVistaTicket.setCaretPosition(0);
    }

    private void reimprimirCopiaTicket() {
        if (txtVistaTicket.getText().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero un ticket de la lista.");
            return;
        }
        javax.swing.JOptionPane.showMessageDialog(this, "Copia de factura simplificada enviada a impresión.", "Reimpresión", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tablaTickets = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtVistaTicket = new javax.swing.JTextArea();
        jPanel2 = new javax.swing.JPanel();
        btnReimprimir = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        tablaTickets.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tablaTickets);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jScrollPane2.setPreferredSize(new java.awt.Dimension(380, 100));

        txtVistaTicket.setEditable(false);
        txtVistaTicket.setColumns(20);
        txtVistaTicket.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        txtVistaTicket.setRows(5);
        jScrollPane2.setViewportView(txtVistaTicket);

        getContentPane().add(jScrollPane2, java.awt.BorderLayout.EAST);

        btnReimprimir.setText("Imprimir Copia");
        jPanel2.add(btnReimprimir);

        btnCerrar.setText("Cerrar");
        jPanel2.add(btnCerrar);

        getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ConsultaTickets.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ConsultaTickets.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ConsultaTickets.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ConsultaTickets.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                ConsultaTickets dialog = new ConsultaTickets(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnReimprimir;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tablaTickets;
    private javax.swing.JTextArea txtVistaTicket;
    // End of variables declaration//GEN-END:variables
}
