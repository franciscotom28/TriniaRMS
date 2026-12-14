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
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );

        contenedorBotones = new javax.swing.JPanel(new java.awt.GridLayout(0, 3, 16, 16));
        contenedorBotones.setBackground(java.awt.Color.decode("#F8F4E9"));
        contenedorBotones.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelGridUsuarios.setViewportView(contenedorBotones);

        btnCerrar.setPreferredSize(new java.awt.Dimension(0, 50));
        btnCerrar.addActionListener(e -> {
            usuarioElegido = null;
            dispose();
        });
    }

    public com.trinia.backend.model.Usuario abrirYSeleccionar(java.awt.Component parent) {
        usuarioElegido = null;
        cargarBotonesUsuarios();
        setSize(720, 440);
        setLocationRelativeTo(parent);
        setVisible(true);
        return usuarioElegido;
    }

    private void cargarBotonesUsuarios() {
        contenedorBotones.removeAll();
        if (usuarioRepository == null) return;

        for (com.trinia.backend.model.Usuario u : usuarioRepository.findAll()) {
            javax.swing.JButton btn = new javax.swing.JButton(
                    "<html><center>" + u.getNombre().toUpperCase()
                    + "<br><small>" + u.getRol() + "</small></center></html>"
            );
            btn.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 17));
            btn.setFocusPainted(false);
            btn.setPreferredSize(new java.awt.Dimension(180, 90));
            btn.setBackground(java.awt.Color.WHITE);

            btn.addActionListener(e -> {
                usuarioElegido = u;
                dispose();
            });

            contenedorBotones.add(btn);
        }

        contenedorBotones.revalidate();
        contenedorBotones.repaint();
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        panelGridUsuarios = new javax.swing.JScrollPane();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(248, 244, 233));
        setUndecorated(true);

        jLabel1.setText("Selección de usuario.");
        jLabel1.setVerifyInputWhenFocusTarget(false);
        jLabel1.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        getContentPane().add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        jPanel1.setForeground(new java.awt.Color(248, 244, 233));
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.add(panelGridUsuarios, java.awt.BorderLayout.CENTER);

        btnCerrar.setText("Cerrar");
        jPanel1.add(btnCerrar, java.awt.BorderLayout.SOUTH);

        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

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
            java.util.logging.Logger.getLogger(SelectorUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SelectorUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SelectorUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SelectorUsuarios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                SelectorUsuarios dialog = new SelectorUsuarios(new javax.swing.JFrame(), true);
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
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane panelGridUsuarios;
    // End of variables declaration//GEN-END:variables
}
