package com.trinia.backend.pos.panelPrincipal;

/**
 *
 * @author Francisco José Tomé Cañada
 */
@org.springframework.context.annotation.Lazy
@org.springframework.stereotype.Component
public class VentanaCobros extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.service.TicketService ticketService;

    private com.trinia.backend.model.Comanda comandaActual;
    private java.util.List<com.trinia.backend.model.ListaComanda> lineasActuales;
    private java.math.BigDecimal totalCuenta = java.math.BigDecimal.ZERO;
    private java.math.BigDecimal totalPagado = java.math.BigDecimal.ZERO;
    private java.math.BigDecimal cambioDevolver = java.math.BigDecimal.ZERO;
    private boolean cobroConfirmado = false;

    // Lista temporal de pagos parciales antes de confirmar
    private final java.util.List<Object[]> pagosTemporales = new java.util.ArrayList<>();

    @org.springframework.beans.factory.annotation.Autowired
    public VentanaCobros() {
        super((java.awt.Frame) null, true);
        setUndecorated(true);
        initComponents();
        configurarVentana();
    }

    public VentanaCobros(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarVentana() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        jPanel1.setBackground(java.awt.Color.decode("#F8F4E9"));
        jPanel2.setBackground(java.awt.Color.decode("#F8F4E9"));
        jPanel3.setBackground(java.awt.Color.decode("#F8F4E9"));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Método de Pago", "Importe (€)"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        jTable1.setRowHeight(32);

        btnEfectivo.addActionListener(e -> agregarPago("Efectivo"));
        btnTarjeta.addActionListener(e -> agregarPago("Tarjeta"));
        btnBizum.addActionListener(e -> agregarPago("Bizum"));
        btnCancelar.addActionListener(e -> {
            cobroConfirmado = false;
            dispose();
        });
    }

    public boolean abrirYProcesarCobro(java.awt.Component parent,
                                       com.trinia.backend.model.Comanda comanda,
                                       java.util.List<com.trinia.backend.model.ListaComanda> lineas) {
        this.comandaActual = comanda;
        this.lineasActuales = lineas;
        this.cobroConfirmado = false;
        this.pagosTemporales.clear();
        this.totalPagado = java.math.BigDecimal.ZERO;
        this.cambioDevolver = java.math.BigDecimal.ZERO;

        // Calcular total de la comanda
        this.totalCuenta = java.math.BigDecimal.ZERO;
        for (com.trinia.backend.model.ListaComanda l : lineas) {
            totalCuenta = totalCuenta.add(l.getPrecioUnitario().multiply(l.getCantidad()));
        }

        actualizarResumenEconomico();
        setSize(820, 520);
        setLocationRelativeTo(parent);
        setVisible(true);
        return cobroConfirmado;
    }

    private void agregarPago(String metodo) {
        java.math.BigDecimal pendiente = totalCuenta.subtract(totalPagado);
        if (pendiente.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "La cuenta ya está cubierta al 100 %. Pulsa 'Confirmar y cerrar Ticket'.");
            return;
        }

        String texto = txtImporte.getText().trim().replace(",", ".");
        if (texto.isEmpty()) return;

        java.math.BigDecimal importeIntroducido;
        try {
            importeIntroducido = new java.math.BigDecimal(texto);
            if (importeIntroducido.compareTo(java.math.BigDecimal.ZERO) <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Introduce un importe numérico válido.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        // En Tarjeta o Bizum no se puede cobrar más del pendiente; en Efectivo sí (genera cambio)
        if (!"Efectivo".equalsIgnoreCase(metodo) && importeIntroducido.compareTo(pendiente) > 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "En " + metodo + " el importe no puede superar el pendiente (" + String.format("%.2f €", pendiente) + ").");
            return;
        }

        java.math.BigDecimal importeAplicado = importeIntroducido;
        if (importeIntroducido.compareTo(pendiente) > 0) {
            cambioDevolver = cambioDevolver.add(importeIntroducido.subtract(pendiente));
            importeAplicado = pendiente; // Lo que realmente entra en caja de la venta
        }

        pagosTemporales.add(new Object[]{metodo, importeAplicado});
        totalPagado = totalPagado.add(importeAplicado);
        actualizarResumenEconomico();
    }

    private void actualizarResumenEconomico() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) jTable1.getModel();
        modelo.setRowCount(0);
        for (Object[] pago : pagosTemporales) {
            modelo.addRow(new Object[]{pago[0], String.format("%.2f €", (java.math.BigDecimal) pago[1])});
        }

        java.math.BigDecimal pendiente = totalCuenta.subtract(totalPagado);
        if (pendiente.compareTo(java.math.BigDecimal.ZERO) < 0) {
            pendiente = java.math.BigDecimal.ZERO;
        }

        lblTotalCuenta.setText("Total cuenta: " + String.format("%.2f €", totalCuenta));
        lblPendiente.setText("Pendiente: " + String.format("%.2f €", pendiente));
        lblCambio.setText("Cambio: " + String.format("%.2f €", cambioDevolver));

        // Pre-rellenar txtImporte con lo que falta por pagar
        txtImporte.setText(pendiente.compareTo(java.math.BigDecimal.ZERO) > 0 ? pendiente.toPlainString() : "");
        btnFinalizarCobro.setEnabled(pendiente.compareTo(java.math.BigDecimal.ZERO) == 0);
    }

    private void finalizarYCerrarTicket() {
        if (totalPagado.compareTo(totalCuenta) < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Aún queda importe pendiente de cobro.");
            return;
        }

        String textoTicket = ticketService.procesarCobroDetallado(
                comandaActual, lineasActuales, totalCuenta, pagosTemporales, cambioDevolver
        );

        javax.swing.JTextArea area = new javax.swing.JTextArea(textoTicket);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area), "Factura Simplificada", javax.swing.JOptionPane.INFORMATION_MESSAGE);

        cobroConfirmado = true;
        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        tablaPagos = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lblTotalCuenta = new javax.swing.JLabel();
        lblPendiente = new javax.swing.JLabel();
        lblCambio = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        txtImporte = new javax.swing.JTextField();
        btnEfectivo = new javax.swing.JButton();
        btnTarjeta = new javax.swing.JButton();
        btnBizum = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        btnFinalizarCobro = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        jPanel1.setLayout(new java.awt.BorderLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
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
        tablaPagos.setViewportView(jTable1);

        jPanel1.add(tablaPagos, java.awt.BorderLayout.CENTER);

        jPanel4.setLayout(new java.awt.GridLayout(3, 1));

        lblTotalCuenta.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblTotalCuenta.setText("lblTotalCuenta");
        jPanel4.add(lblTotalCuenta);

        lblPendiente.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblPendiente.setText("lblPendiente");
        jPanel4.add(lblPendiente);

        lblCambio.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblCambio.setText("lblCambio");
        jPanel4.add(lblCambio);

        jPanel1.add(jPanel4, java.awt.BorderLayout.SOUTH);

        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

        jPanel2.setLayout(new java.awt.GridLayout(4, 1));

        txtImporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtImporteActionPerformed(evt);
            }
        });
        jPanel2.add(txtImporte);

        btnEfectivo.setText("Efectivo");
        btnEfectivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEfectivoActionPerformed(evt);
            }
        });
        jPanel2.add(btnEfectivo);

        btnTarjeta.setText("Tarjeta");
        jPanel2.add(btnTarjeta);

        btnBizum.setText("Bizum");
        jPanel2.add(btnBizum);

        getContentPane().add(jPanel2, java.awt.BorderLayout.EAST);

        btnFinalizarCobro.setText("Confirmar y cerrar Ticket");
        btnFinalizarCobro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinalizarCobroActionPerformed(evt);
            }
        });
        jPanel3.add(btnFinalizarCobro);

        btnCancelar.setText("Cancelar");
        jPanel3.add(btnCancelar);

        getContentPane().add(jPanel3, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtImporteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtImporteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtImporteActionPerformed

    private void btnEfectivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEfectivoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEfectivoActionPerformed

    private void btnFinalizarCobroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarCobroActionPerformed
        finalizarYCerrarTicket();
    }//GEN-LAST:event_btnFinalizarCobroActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBizum;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnEfectivo;
    private javax.swing.JButton btnFinalizarCobro;
    private javax.swing.JButton btnTarjeta;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblCambio;
    private javax.swing.JLabel lblPendiente;
    private javax.swing.JLabel lblTotalCuenta;
    private javax.swing.JScrollPane tablaPagos;
    private javax.swing.JTextField txtImporte;
    // End of variables declaration//GEN-END:variables
}
