package com.trinia.backend.pos.panelPrincipal;

import com.trinia.backend.service.CajaService;

/**
 *
 * @author Francisco José Tomé Cañada
 */
@org.springframework.context.annotation.Lazy
@org.springframework.stereotype.Component
public class VentanaCierreCaja extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private CajaService cajaService;

    private CajaService.ResumenTurno resumenActual;

    @org.springframework.beans.factory.annotation.Autowired
    public VentanaCierreCaja() {
        super((java.awt.Frame) null, true);
        setUndecorated(true);
        initComponents();
        configurarVentana();
    }

    public VentanaCierreCaja(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarVentana() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        getContentPane().setBackground(java.awt.Color.decode("#F8F4E9"));

        // Recalcular descuadre en tiempo real mientras se escribe el efectivo contado
        txtEfectivoContado.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { actualizarDescuadre(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { actualizarDescuadre(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { actualizarDescuadre(); }
        });

        jButtonCierreCaja.addActionListener(e -> ejecutarCierreZ());
        jButtonCancelar.addActionListener(e -> dispose());
    }

    public void abrirCierreTurnoActual(java.awt.Component parent) {
        // 1. Comprobar si quedan comandas abiertas antes de cerrar caja
        long mesasAbiertas = cajaService.contarMesasAbiertas();
        if (mesasAbiertas > 0) {
            int resp = javax.swing.JOptionPane.showConfirmDialog(
                    parent,
                    "Atención: Hay " + mesasAbiertas + " mesa(s) con comanda abierta sin cobrar.\n¿Deseas continuar con el cierre de caja igualmente?",
                    "Mesas abiertas",
                    javax.swing.JOptionPane.YES_NO_OPTION,
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            if (resp != javax.swing.JOptionPane.YES_OPTION) return;
        }

        // 2. Obtener resumen calculado desde CajaService
        resumenActual = cajaService.calcularResumenTurnoActual();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        String textoDesde = resumenActual.tieneCierrePrevio()
                ? resumenActual.fechaInicio().format(fmt)
                : "Inicio de actividad";
        lblPeriodo.setText("Cierre de Caja   |   Desde: " + textoDesde + "   Hasta: " + resumenActual.fechaFin().format(fmt));

        lblEfectivo.setText(String.format("%.2f €", resumenActual.efectivo()));
        lblTarjeta.setText(String.format("%.2f €", resumenActual.tarjeta()));
        lblBizum.setText(String.format("%.2f €", resumenActual.bizum()));
        lblTotalRecaudado.setText(String.format("%.2f €", resumenActual.totalRecaudado()));

        txtEfectivoContado.setText(resumenActual.efectivo().toPlainString());
        actualizarDescuadre();

        setSize(680, 440);
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void actualizarDescuadre() {
        if (resumenActual == null) return;
        String texto = txtEfectivoContado.getText().trim().replace(",", ".");
        try {
            java.math.BigDecimal contado = texto.isEmpty() ? java.math.BigDecimal.ZERO : new java.math.BigDecimal(texto);
            java.math.BigDecimal descuadre = contado.subtract(resumenActual.efectivo());
            lblDescuadre.setText(String.format("%+.2f €", descuadre));
            lblDescuadre.setForeground(descuadre.compareTo(java.math.BigDecimal.ZERO) < 0
                    ? new java.awt.Color(198, 40, 40)
                    : new java.awt.Color(46, 125, 50));
        } catch (NumberFormatException ex) {
            lblDescuadre.setText("Importe inválido");
            lblDescuadre.setForeground(new java.awt.Color(198, 40, 40));
        }
    }

    private void ejecutarCierreZ() {
        java.math.BigDecimal contado;
        try {
            contado = new java.math.BigDecimal(txtEfectivoContado.getText().trim().replace(",", "."));
            if (contado.compareTo(java.math.BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Introduce un importe contado válido en el cajón.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        String informeZ = cajaService.registrarCierreZ(resumenActual, contado);

        javax.swing.JTextArea area = new javax.swing.JTextArea(informeZ);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area), "Cierre Z Completado", javax.swing.JOptionPane.INFORMATION_MESSAGE);

        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblPeriodo = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblEfectivo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        lblTarjeta = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblBizum = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblTotalRecaudado = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtEfectivoContado = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        lblDescuadre = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jButtonCierreCaja = new javax.swing.JButton();
        jButtonCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblPeriodo.setText("lblPeriodo");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(lblPeriodo)
                .addGap(0, 316, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(lblPeriodo)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.NORTH);

        jPanel2.setLayout(new java.awt.GridLayout(6, 2, 15, 12));

        jLabel1.setText("Total Efectivo (Sistema):");
        jPanel2.add(jLabel1);

        lblEfectivo.setText("Efectivo");
        jPanel2.add(lblEfectivo);

        jLabel2.setText("Total Tarjeta:");
        jPanel2.add(jLabel2);

        lblTarjeta.setText("Tarjeta");
        jPanel2.add(lblTarjeta);

        jLabel3.setText("Total Bizum:");
        jPanel2.add(jLabel3);

        lblBizum.setText("Bizum");
        jPanel2.add(lblBizum);

        jLabel4.setText("TOTAL RECAUDADO:");
        jPanel2.add(jLabel4);

        lblTotalRecaudado.setText("Total Recaudado");
        jPanel2.add(lblTotalRecaudado);

        jLabel5.setText("Efectivo contado en cajón (€):");
        jPanel2.add(jLabel5);
        jPanel2.add(txtEfectivoContado);

        jLabel6.setText("Descuadre:");
        jPanel2.add(jLabel6);

        lblDescuadre.setText("Descuadre");
        jPanel2.add(lblDescuadre);

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        jPanel3.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 25, 15));

        jButtonCierreCaja.setText("Cierre de Caja Z");
        jPanel3.add(jButtonCierreCaja);

        jButtonCancelar.setText("Cancelar y salir");
        jPanel3.add(jButtonCancelar);

        getContentPane().add(jPanel3, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButtonCancelar;
    private javax.swing.JButton jButtonCierreCaja;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblBizum;
    private javax.swing.JLabel lblDescuadre;
    private javax.swing.JLabel lblEfectivo;
    private javax.swing.JLabel lblPeriodo;
    private javax.swing.JLabel lblTarjeta;
    private javax.swing.JLabel lblTotalRecaudado;
    private javax.swing.JTextField txtEfectivoContado;
    // End of variables declaration//GEN-END:variables
}
