package com.trinia.backend.pos.panelGestiones;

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
    private com.trinia.backend.service.TicketService ticketService;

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
        java.awt.Color fondoArena = java.awt.Color.decode("#EAE3D2");
        java.awt.Color colorCrema = java.awt.Color.decode("#F8F4E9");

        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2),
                        javax.swing.BorderFactory.createEmptyBorder(15, 15, 10, 15)
                )
        );
        getContentPane().setBackground(fondoArena);
        ((java.awt.BorderLayout) getContentPane().getLayout()).setHgap(15);

        // Ensanchar ligeramente el panel del ticket (410 px) para que quepan las 42 columnas sin scroll horizontal
        jScrollPane2.setPreferredSize(new java.awt.Dimension(410, 100));
        jScrollPane2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 188, 175), 1));
        txtVistaTicket.setEditable(false);
        txtVistaTicket.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        txtVistaTicket.setBackground(colorCrema);
        txtVistaTicket.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // Estilizar tabla y cabecera
        tablaTickets.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Nº Ticket", "Fecha Cobro", "Mesa", "Atendido por", "Total (€)"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaTickets.setRowHeight(34);
        tablaTickets.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 13));
        tablaTickets.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.getViewport().setBackground(java.awt.Color.WHITE);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 188, 175), 1));
        tablaTickets.getTableHeader().setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        tablaTickets.getTableHeader().setBackground(new java.awt.Color(235, 228, 215));

        // Estilizar panel inferior y botones
        jPanel2.setBackground(fondoArena);
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 4, 0));

        estilizarBoton(btnReimprimir, new java.awt.Dimension(190, 44));
        estilizarBoton(btnCerrar, new java.awt.Dimension(130, 44));

        tablaTickets.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaTickets.getSelectedRow() != -1) {
                mostrarVistaPreviaTicket(tablaTickets.getSelectedRow());
            }
        });

        btnReimprimir.addActionListener(e -> reimprimirCopiaTicket());
        btnCerrar.addActionListener(e -> dispose());
    }

    private void estilizarBoton(javax.swing.JButton boton, java.awt.Dimension tamano) {
        boton.setPreferredSize(tamano);
        boton.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        boton.setBackground(java.awt.Color.decode("#F8F4E9"));
        boton.setFocusPainted(false);
        boton.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(150, 150, 150), 1, true));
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
        txtVistaTicket.setText(ticketService.obtenerCopiaFactura(com));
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
