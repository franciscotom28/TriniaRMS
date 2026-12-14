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
public class VentanaCierreCaja extends javax.swing.JDialog {
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CierreCajaRepository cierreCajaRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CobroRepository cobroRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ComandaRepository comandaRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.config.SesionService sesionService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.config.EmpresaConfigService empresaConfigService;

    private java.time.LocalDateTime fechaInicioTurno;
    private java.math.BigDecimal efectivoSistema = java.math.BigDecimal.ZERO;
    private java.math.BigDecimal totalTarjeta = java.math.BigDecimal.ZERO;
    private java.math.BigDecimal totalBizum = java.math.BigDecimal.ZERO;
    private java.math.BigDecimal totalRecaudado = java.math.BigDecimal.ZERO;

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
            public void insertUpdate(javax.swing.event.DocumentEvent e) { actualizarDescuadre(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { actualizarDescuadre(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { actualizarDescuadre(); }
        });

        jButtonCierreCaja.addActionListener(e -> ejecutarCierreZ());
        jButtonCancelar.addActionListener(e -> dispose());
    }

    public void abrirCierreTurnoActual(java.awt.Component parent) {
        // 1. Comprobar si quedan comandas abiertas antes de cerrar caja
        long mesasAbiertas = comandaRepository.findAll().stream()
                .filter(c -> "ABIERTA".equalsIgnoreCase(c.getEstado()))
                .count();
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

        // 2. Determinar desde qué fecha/hora calcular (último cierre o inicio de registros)
        java.util.Optional<com.trinia.backend.model.CierreCaja> ultimoCierre = cierreCajaRepository.findTopByOrderByFechaCierreDesc();
        fechaInicioTurno = ultimoCierre.map(com.trinia.backend.model.CierreCaja::getFechaCierre)
                .orElse(java.time.LocalDateTime.of(2000, 1, 1, 0, 0));

        java.time.LocalDateTime ahora = java.time.LocalDateTime.now();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        String textoDesde = ultimoCierre.isPresent() ? fechaInicioTurno.format(fmt) : "Inicio de actividad";
        lblPeriodo.setText("Cierre de Caja   |   Desde: " + textoDesde + "   Hasta: " + ahora.format(fmt));

        // 3. Calcular sumas por método de pago desde Cobros
        efectivoSistema = java.math.BigDecimal.ZERO;
        totalTarjeta = java.math.BigDecimal.ZERO;
        totalBizum = java.math.BigDecimal.ZERO;

        java.util.List<com.trinia.backend.model.Cobro> cobros = cobroRepository.findCobrosEntreFechas(fechaInicioTurno, ahora);
        for (com.trinia.backend.model.Cobro c : cobros) {
            if ("Efectivo".equalsIgnoreCase(c.getMetodo())) {
                efectivoSistema = efectivoSistema.add(c.getImporte());
            } else if ("Tarjeta".equalsIgnoreCase(c.getMetodo())) {
                totalTarjeta = totalTarjeta.add(c.getImporte());
            } else if ("Bizum".equalsIgnoreCase(c.getMetodo())) {
                totalBizum = totalBizum.add(c.getImporte());
            }
        }
        totalRecaudado = efectivoSistema.add(totalTarjeta).add(totalBizum);

        lblEfectivo.setText(String.format("%.2f €", efectivoSistema));
        lblTarjeta.setText(String.format("%.2f €", totalTarjeta));
        lblBizum.setText(String.format("%.2f €", totalBizum));
        lblTotalRecaudado.setText(String.format("%.2f €", totalRecaudado));

        txtEfectivoContado.setText(efectivoSistema.toPlainString());
        actualizarDescuadre();

        setSize(680, 440);
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void actualizarDescuadre() {
        String texto = txtEfectivoContado.getText().trim().replace(",", ".");
        try {
            java.math.BigDecimal contado = texto.isEmpty() ? java.math.BigDecimal.ZERO : new java.math.BigDecimal(texto);
            java.math.BigDecimal descuadre = contado.subtract(efectivoSistema);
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

        java.time.LocalDateTime ahora = java.time.LocalDateTime.now();
        com.trinia.backend.model.Usuario usuario = (sesionService != null) ? sesionService.getUsuarioActual() : null;

        // 1. Guardar marca de cierre en CierresCaja
        com.trinia.backend.model.CierreCaja cierre = new com.trinia.backend.model.CierreCaja();
        cierre.setUsuario(usuario);
        cierre.setFechaCierre(ahora);
        cierre.setEfectivoContado(contado);
        cierreCajaRepository.save(cierre);

        // 2. Mostrar informe impreso de Cierre Z
        java.math.BigDecimal descuadre = contado.subtract(efectivoSistema);
        java.util.Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new java.util.Properties();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        sb.append("            INFORME CIERRE Z\n");
        sb.append("========================================\n");
        sb.append("Fecha cierre: ").append(ahora.format(fmt)).append("\n");
        if (usuario != null) sb.append("Responsable:  ").append(usuario.getNombre()).append("\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("Efectivo (Sistema):         %8.2f €\n", efectivoSistema));
        sb.append(String.format("Tarjeta:                    %8.2f €\n", totalTarjeta));
        sb.append(String.format("Bizum:                      %8.2f €\n", totalBizum));
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL RECAUDADO:            %8.2f €\n", totalRecaudado));
        sb.append(String.format("Efectivo en cajón:          %8.2f €\n", contado));
        sb.append(String.format("Descuadre:                  %+8.2f €\n", descuadre));
        sb.append("========================================\n");

        javax.swing.JTextArea area = new javax.swing.JTextArea(sb.toString());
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
            java.util.logging.Logger.getLogger(VentanaCierreCaja.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaCierreCaja.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaCierreCaja.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaCierreCaja.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                VentanaCierreCaja dialog = new VentanaCierreCaja(new javax.swing.JFrame(), true);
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
