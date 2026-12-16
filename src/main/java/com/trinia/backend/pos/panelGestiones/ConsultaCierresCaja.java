package com.trinia.backend.pos.panelGestiones;

/**
 *
 * @author Francisco José Tomé Cañada
 */

@org.springframework.context.annotation.Lazy
@org.springframework.stereotype.Component
public class ConsultaCierresCaja extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CierreCajaRepository cierreCajaRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.service.CajaService cajaService;

    private java.util.List<com.trinia.backend.model.CierreCaja> listaCierres = new java.util.ArrayList<>();
    private String ultimoInformeZTexto = "";

    @org.springframework.beans.factory.annotation.Autowired
    public ConsultaCierresCaja() {
        super((java.awt.Dialog) null, true); // Modal sobre PanelGestion
        setUndecorated(true);
        initComponents();
        configurarVentana();
    }

    public ConsultaCierresCaja(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarVentana() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        getContentPane().setBackground(java.awt.Color.decode("#F8F4E9"));

        tablaCierres.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Nº Z", "Fecha y Hora Cierre", "Responsable", "Contado (€)"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaCierres.setRowHeight(32);
        tablaCierres.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tablaCierres.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaCierres.getSelectedRow() != -1) {
                mostrarDetalleCierre(tablaCierres.getSelectedRow());
            }
        });

        btnReimprimirZ.addActionListener(e -> reimprimirInformeZ());
        btnCerrar.addActionListener(e -> dispose());
    }

    public void cargarCierresDesdeBD() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tablaCierres.getModel();
        modelo.setRowCount(0);
        limpiarDetalle();

        if (cierreCajaRepository == null) return;

        // Ordenados cronológicamente (Ascendente) para calcular los tramos entre cierres
        listaCierres = cierreCajaRepository.findAllByOrderByFechaCierreAsc();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (com.trinia.backend.model.CierreCaja c : listaCierres) {
            String nombreUser = (c.getUsuario() != null) ? c.getUsuario().getNombre() : "Desconocido";
            modelo.addRow(new Object[]{
                c.getIdCierre(),
                c.getFechaCierre().format(fmt),
                nombreUser,
                String.format("%.2f €", c.getEfectivoContado())
            });
        }

        // Seleccionar el último cierre automáticamente si hay datos
        if (!listaCierres.isEmpty()) {
            int ultima = listaCierres.size() - 1;
            tablaCierres.setRowSelectionInterval(ultima, ultima);
        }
    }

    private void limpiarDetalle() {
        ultimoInformeZTexto = "";
        lblPeriodoDetalle.setText("Periodo: -");
        lblEfectivoDetalle.setText("Efectivo (Sistema): 0,00 €");
        lblTarjetaDetalle.setText("Tarjeta: 0,00 €");
        lblBizumDetalle.setText("Bizum: 0,00 €");
        lblTotalDetalle.setText("TOTAL RECAUDADO: 0,00 €");
        lblContadoDetalle.setText("Efectivo contado: 0,00 €");
        lblDescuadreDetalle.setText("Descuadre: 0,00 €");
    }

    private void mostrarDetalleCierre(int indice) {
        if (indice < 0 || indice >= listaCierres.size() || cajaService == null) return;

        com.trinia.backend.model.CierreCaja cierreSeleccionado = listaCierres.get(indice);

        java.time.LocalDateTime inicio = (indice > 0)
                ? listaCierres.get(indice - 1).getFechaCierre()
                : java.time.LocalDateTime.of(2000, 1, 1, 0, 0);
        java.time.LocalDateTime fin = cierreSeleccionado.getFechaCierre();

        com.trinia.backend.service.CajaService.ResumenTurno resumen =
                cajaService.calcularResumenEntreFechas(inicio, fin, indice > 0);

        java.math.BigDecimal contado = cierreSeleccionado.getEfectivoContado();
        java.math.BigDecimal descuadre = contado.subtract(resumen.efectivo());

        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String textoDesde = (indice > 0) ? inicio.format(fmt) : "Inicio";

        lblPeriodoDetalle.setText("<html><b>Periodo:</b> " + textoDesde + " -> " + fin.format(fmt) + "</html>");
        lblEfectivoDetalle.setText("Efectivo (Sistema):   " + String.format("%.2f €", resumen.efectivo()));
        lblTarjetaDetalle.setText("Tarjeta:   " + String.format("%.2f €", resumen.tarjeta()));
        lblBizumDetalle.setText("Bizum:   " + String.format("%.2f €", resumen.bizum()));
        lblTotalDetalle.setText("TOTAL RECAUDADO:   " + String.format("%.2f €", resumen.totalRecaudado()));
        lblContadoDetalle.setText("Efectivo contado:   " + String.format("%.2f €", contado));
        lblDescuadreDetalle.setText("Descuadre:   " + String.format("%+.2f €", descuadre));
        lblDescuadreDetalle.setForeground(descuadre.compareTo(java.math.BigDecimal.ZERO) < 0
                ? new java.awt.Color(198, 40, 40)
                : new java.awt.Color(46, 125, 50));

        ultimoInformeZTexto = cajaService.generarCopiaInformeZ(cierreSeleccionado, resumen);
    }


    private void reimprimirInformeZ() {
        if (ultimoInformeZTexto.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero un cierre de la tabla.");
            return;
        }
        javax.swing.JTextArea area = new javax.swing.JTextArea(ultimoInformeZTexto);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area), "Informe Cierre Z", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tablaCierres = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        lblPeriodoDetalle = new javax.swing.JLabel();
        lblEfectivoDetalle = new javax.swing.JLabel();
        lblTarjetaDetalle = new javax.swing.JLabel();
        lblBizumDetalle = new javax.swing.JLabel();
        lblTotalDetalle = new javax.swing.JLabel();
        lblContadoDetalle = new javax.swing.JLabel();
        lblDescuadreDetalle = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnReimprimirZ = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        tablaCierres.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tablaCierres);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        jPanel1.setLayout(new java.awt.GridLayout(7, 1));

        lblPeriodoDetalle.setText("jLabel1");
        jPanel1.add(lblPeriodoDetalle);

        lblEfectivoDetalle.setText("jLabel2");
        jPanel1.add(lblEfectivoDetalle);

        lblTarjetaDetalle.setText("jLabel3");
        jPanel1.add(lblTarjetaDetalle);

        lblBizumDetalle.setText("jLabel4");
        jPanel1.add(lblBizumDetalle);

        lblTotalDetalle.setText("jLabel5");
        jPanel1.add(lblTotalDetalle);

        lblContadoDetalle.setText("jLabel6");
        jPanel1.add(lblContadoDetalle);

        lblDescuadreDetalle.setText("jLabel7");
        jPanel1.add(lblDescuadreDetalle);

        getContentPane().add(jPanel1, java.awt.BorderLayout.EAST);

        btnReimprimirZ.setText("Ver / Imprimir Informe Z");
        jPanel2.add(btnReimprimirZ);

        btnCerrar.setText("Cerrar");
        jPanel2.add(btnCerrar);

        getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnReimprimirZ;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBizumDetalle;
    private javax.swing.JLabel lblContadoDetalle;
    private javax.swing.JLabel lblDescuadreDetalle;
    private javax.swing.JLabel lblEfectivoDetalle;
    private javax.swing.JLabel lblPeriodoDetalle;
    private javax.swing.JLabel lblTarjetaDetalle;
    private javax.swing.JLabel lblTotalDetalle;
    private javax.swing.JTable tablaCierres;
    // End of variables declaration//GEN-END:variables
}
