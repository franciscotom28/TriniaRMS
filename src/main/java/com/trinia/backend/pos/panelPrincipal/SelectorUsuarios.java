package com.trinia.backend.pos.panelPrincipal;

/**
 *
 * @author Francisco José Tomé Cañada
 */
@org.springframework.context.annotation.Lazy
@org.springframework.stereotype.Component
public class SelectorUsuarios extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.UsuarioRepository usuarioRepository;
    private com.trinia.backend.model.Usuario usuarioElegido = null;

    @org.springframework.beans.factory.annotation.Autowired
    public SelectorUsuarios() {
        super((java.awt.Frame) null, true);
        initComponents();
        configurarSelector();
    }

    public SelectorUsuarios(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private javax.swing.JPanel contenedorBotones;

    private void configurarSelector() {
        getContentPane().setBackground(java.awt.Color.decode("#F8F4E9"));
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(150, 145, 135), 2)
        );

        // FlowLayout centrado para que los botones sean tarjetas cuadradas y no rectángulos altos
        contenedorBotones = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 22, 22));
        contenedorBotones.setBackground(java.awt.Color.decode("#F8F4E9"));
        panelGridUsuarios.setViewportView(contenedorBotones);

        // Ajustar el icono /iconos/salir.jpg al botón cuadrado de 80x80
        btnCerrar.setText("");
        btnCerrar.setPreferredSize(new java.awt.Dimension(80, 80));
        java.net.URL urlSalir = getClass().getResource("/iconos/salir.jpg");
        if (urlSalir != null) {
            java.awt.Image img = new javax.swing.ImageIcon(urlSalir).getImage().getScaledInstance(74, 74, java.awt.Image.SCALE_SMOOTH);
            btnCerrar.setIcon(new javax.swing.ImageIcon(img));
        }

        btnCerrar.addActionListener(e -> {
            usuarioElegido = null;
            dispose();
        });
    }

    private void cargarBotonesUsuarios() {
        contenedorBotones.removeAll();
        if (usuarioRepository == null) return;

        for (com.trinia.backend.model.Usuario u : usuarioRepository.findAll()) {
            boolean esAdmin = "ADMINISTRADOR".equalsIgnoreCase(u.getRol()) || "ADMIN".equalsIgnoreCase(u.getRol());
            String colorRol = esAdmin ? "#B85D19" : "#2E7D32";

            javax.swing.JButton btn = new javax.swing.JButton(
                    "<html><center>"
                    + "<span style='font-size:15px; color:#222222;'><b>" + u.getNombre().toUpperCase() + "</b></span><br><br>"
                    + "<span style='font-size:11px; color:" + colorRol + ";'><b>" + u.getRol().toUpperCase() + "</b></span>"
                    + "</center></html>"
            ) {
                @Override
                protected void paintComponent(java.awt.Graphics g) {
                    java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                    g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getModel().isArmed() ? new java.awt.Color(235, 228, 215) : getBackground());
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                    g2.setColor(new java.awt.Color(195, 188, 175));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };

            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setOpaque(false);
            btn.setBackground(java.awt.Color.WHITE);
            btn.setPreferredSize(new java.awt.Dimension(155, 145));

            btn.addActionListener(e -> {
                usuarioElegido = u;
                dispose();
            });

            contenedorBotones.add(btn);
        }

        contenedorBotones.revalidate();
        contenedorBotones.repaint();
    }

    public com.trinia.backend.model.Usuario abrirYSeleccionar(java.awt.Component parent) {
        usuarioElegido = null;
        cargarBotonesUsuarios();
        setSize(720, 440);
        setLocationRelativeTo(parent);
        setVisible(true);
        return usuarioElegido;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        panelGridUsuarios = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(248, 244, 233));
        setUndecorated(true);

        jLabel1.setBackground(new java.awt.Color(248, 244, 233));
        jLabel1.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Selección de usuario.");
        jLabel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 10, 5, 10));
        jLabel1.setOpaque(true);
        jLabel1.setVerifyInputWhenFocusTarget(false);
        jLabel1.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        getContentPane().add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBackground(new java.awt.Color(248, 244, 233));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 20, 20));
        jPanel1.setForeground(new java.awt.Color(248, 244, 233));
        jPanel1.setLayout(new java.awt.BorderLayout());

        panelGridUsuarios.setBorder(null);
        jPanel1.add(panelGridUsuarios, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

        jPanel2.setBackground(new java.awt.Color(248, 244, 233));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 15, 20));
        jPanel2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnCerrar.setBackground(new java.awt.Color(248, 244, 233));
        btnCerrar.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        btnCerrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/salir.jpg"))); // NOI18N
        btnCerrar.setFocusPainted(false);
        btnCerrar.setMaximumSize(new java.awt.Dimension(80, 80));
        btnCerrar.setMinimumSize(new java.awt.Dimension(80, 80));
        btnCerrar.setPreferredSize(new java.awt.Dimension(80, 80));
        jPanel2.add(btnCerrar);

        getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane panelGridUsuarios;
    // End of variables declaration//GEN-END:variables
}
