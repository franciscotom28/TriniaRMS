package com.trinia.backend.pos.panelPrincipal;
import org.springframework.stereotype.Component;
/**
 *
 * @author Francisco José Tomé Cañada
 */

@Component
public class SelectorMesas extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.MesaRepository mesaRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ComandaRepository comandaRepository;

    private com.trinia.backend.model.Mesa mesaElegida = null;

    @org.springframework.beans.factory.annotation.Autowired
    public SelectorMesas() {
        super((java.awt.Frame) null, true); // Modal sobre TriniaPOS
        setUndecorated(true);
        initComponents();
        configurarSelector();
    }

    public SelectorMesas(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarSelector() {
        getContentPane().setBackground(java.awt.Color.decode("#F8F4E9"));
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(150, 145, 135), 2)
        );
        pestanasZonas.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
        pestanasZonas.setBackground(java.awt.Color.decode("#F8F4E9"));

        // Mantener el botón SALIR cuadrado 80x80 con el icono bien escalado
        btnCerrar1.setText("");
        btnCerrar1.setPreferredSize(new java.awt.Dimension(80, 80));
        java.net.URL urlSalir = getClass().getResource("/iconos/salir.jpg");
        if (urlSalir != null) {
            java.awt.Image img = new javax.swing.ImageIcon(urlSalir).getImage().getScaledInstance(74, 74, java.awt.Image.SCALE_SMOOTH);
            btnCerrar1.setIcon(new javax.swing.ImageIcon(img));
        }

        btnCerrar1.addActionListener(e -> {
            mesaElegida = null;
            dispose();
        });
    }

    public com.trinia.backend.model.Mesa abrirYSeleccionar(java.awt.Component parent, String zonaActiva) {
        mesaElegida = null;
        cargarSalonesYTerraza(zonaActiva);
        setSize(850, 520);
        setLocationRelativeTo(parent);
        setVisible(true);
        return mesaElegida;
    }

    private void cargarSalonesYTerraza(String zonaActiva) {
        pestanasZonas.removeAll();
        if (mesaRepository == null) return;

        // Solo mostramos Salón y Terraza (ignorando por completo Barra)
        String[] zonas = {"Salón", "Terraza"};
        int tabInicial = "Terraza".equalsIgnoreCase(zonaActiva) ? 1 : 0;

        for (String zona : zonas) {
            java.util.List<com.trinia.backend.model.Mesa> mesas = mesaRepository.findByZonaOrderByIdMesaAsc(zona);

            // FlowLayout centrado para tarjetas cuadradas sin estirarse en vertical
            javax.swing.JPanel gridMesas = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 20, 20));
            gridMesas.setBackground(java.awt.Color.decode("#F8F4E9"));
            int filas = Math.max(1, (int) Math.ceil(mesas.size() / 4.0));
            gridMesas.setPreferredSize(new java.awt.Dimension(740, filas * 155 + 25));

            for (com.trinia.backend.model.Mesa m : mesas) {
                boolean ocupada = comandaRepository != null
                        && comandaRepository.findByMesaIdMesaAndEstado(m.getIdMesa(), "ABIERTA").isPresent();

                String colorTextoEstado = ocupada ? "#B85D19" : "#2E7D32";
                java.awt.Color colorFondo = ocupada ? new java.awt.Color(255, 224, 178) : new java.awt.Color(216, 240, 218);
                java.awt.Color colorBorde = ocupada ? new java.awt.Color(230, 145, 56) : new java.awt.Color(129, 199, 132);

                javax.swing.JButton btnMesa = new javax.swing.JButton(
                        "<html><center>"
                        + "<span style='font-size:15px; color:#222222;'><b>" + m.getNombre().toUpperCase() + "</b></span><br><br>"
                        + "<span style='font-size:11px; color:" + colorTextoEstado + ";'><b>" + (ocupada ? "OCUPADA" : "LIBRE") + "</b></span>"
                        + "</center></html>"
                ) {
                    @Override
                    protected void paintComponent(java.awt.Graphics g) {
                        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(getModel().isArmed() ? getBackground().darker() : getBackground());
                        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                        g2.setColor(colorBorde);
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };

                btnMesa.setContentAreaFilled(false);
                btnMesa.setBorderPainted(false);
                btnMesa.setFocusPainted(false);
                btnMesa.setOpaque(false);
                btnMesa.setBackground(colorFondo);
                btnMesa.setPreferredSize(new java.awt.Dimension(155, 135));

                btnMesa.addActionListener(e -> {
                    mesaElegida = m;
                    dispose();
                });

                gridMesas.add(btnMesa);
            }

            javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(gridMesas);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(java.awt.Color.decode("#F8F4E9"));
            pestanasZonas.addTab("  " + zona.toUpperCase() + "  ", scroll);
        }

        pestanasZonas.setSelectedIndex(tabInicial);
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        pestanasZonas = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        btnCerrar1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        jLabel1.setBackground(new java.awt.Color(248, 244, 233));
        jLabel1.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Selección de mesas.");
        jLabel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 10, 5, 10));
        jLabel1.setOpaque(true);
        jLabel1.setVerifyInputWhenFocusTarget(false);
        jLabel1.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        getContentPane().add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBackground(new java.awt.Color(248, 244, 233));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 20, 20));
        jPanel1.setForeground(new java.awt.Color(248, 244, 233));
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.add(pestanasZonas, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

        jPanel2.setBackground(new java.awt.Color(248, 244, 233));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 15, 20));
        jPanel2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnCerrar1.setBackground(new java.awt.Color(248, 244, 233));
        btnCerrar1.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnCerrar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/salir.jpg"))); // NOI18N
        btnCerrar1.setFocusPainted(false);
        btnCerrar1.setMaximumSize(new java.awt.Dimension(80, 80));
        btnCerrar1.setMinimumSize(new java.awt.Dimension(80, 80));
        btnCerrar1.setPreferredSize(new java.awt.Dimension(80, 80));
        jPanel2.add(btnCerrar1);

        getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTabbedPane pestanasZonas;
    // End of variables declaration//GEN-END:variables
}
