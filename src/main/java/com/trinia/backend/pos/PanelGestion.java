/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.trinia.backend.pos;

/**
 *
 * @author Francisco José Tomé Cañada
 */


@org.springframework.stereotype.Component
public class PanelGestion extends javax.swing.JDialog {
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private GestionUsuarios gestionUsuarios;
    
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private GestionCategorias gestionCategorias;

    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private GestionProductos gestionProductos;
    
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private GestionEmpresa gestionEmpresa;
    
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private GestionMesas gestionMesas;
    
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private ConsultaCierresCaja consultaCierresCaja;

    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private ConsultaTickets consultaTickets;

    /**
     * Creates new form PanelGestion
     */
    @org.springframework.beans.factory.annotation.Autowired
    public PanelGestion() {
        super((java.awt.Frame) null, true); // Modal a nivel de toda la aplicación (bloquea TriniaPOS)
        setUndecorated(true);
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        configurarPanelGestion();
        cargarIconosGestion();
    }
    
    @Override
    public void setDefaultCloseOperation(int operation) {
        if (operation == javax.swing.WindowConstants.EXIT_ON_CLOSE) {
            operation = javax.swing.WindowConstants.DISPOSE_ON_CLOSE;
        }
        super.setDefaultCloseOperation(operation);
    }
    
    private void configurarPanelGestion() {
        java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        int anchoPantalla = screen.width;
        int altoPantalla = screen.height;
        double escala = altoPantalla / 768.0;

        // 1. Calculamos el lado cuadrado L para que quepan 8 botones cómodamente en una sola fila
        int gap = (int) Math.round(24 * escala);
        int margenLateral = (int) Math.round(60 * escala);
        int ladoBoton = (anchoPantalla - (margenLateral * 2) - (gap * 7)) / 8;

        int maxLado = (int) Math.round(135 * escala);
        if (ladoBoton > maxLado) ladoBoton = maxLado;

        int altoLabel = (int) Math.round(36 * escala);

        // 2. Definimos los textos reales de las 8 etiquetas
        jLabel1.setText("<html><center>CATEGORÍAS</center></html>");
        jLabel2.setText("<html><center>PRODUCTOS</center></html>");
        jLabel3.setText("<html><center>USUARIOS</center></html>");
        jLabel4.setText("<html><center>CIERRES DE CAJA</center></html>");
        jLabel5.setText("<html><center>CONSULTA DE<br>TICKETS</center></html>");
        jLabel6.setText("<html><center>GESTIÓN DE<br>EMPRESA</center></html>");
        jLabel8.setText("<html><center>MESAS Y<br>ZONAS</center></html>");
        jLabel7.setText("<html><center>CERRAR</center></html>");

        javax.swing.JButton[] botones = {bCategorias, bProductos, bUsuarios, bCierres, bTickets, bEmpresa, bMesas, bSalir};
        javax.swing.JLabel[] etiquetas = {jLabel1, jLabel2, jLabel3, jLabel4, jLabel5, jLabel6, jLabel8, jLabel7};

        java.awt.Font fuenteLabel = new java.awt.Font("Arial", java.awt.Font.BOLD, Math.max(11, (int) Math.round(11 * escala)));

        // 3. Reconstruimos jPanel1 en 1 fila x 8 columnas de celdas cuadradas
        jPanel1.removeAll();
        jPanel1.setLayout(new java.awt.GridLayout(1, 8, gap, 0));
        
        for (int i = 0; i < botones.length; i++) {
            javax.swing.JPanel celda = new javax.swing.JPanel(new java.awt.BorderLayout(0, 6));
            celda.setOpaque(false);

            botones[i].setPreferredSize(new java.awt.Dimension(ladoBoton, ladoBoton));
            celda.add(botones[i], java.awt.BorderLayout.CENTER);

            etiquetas[i].putClientProperty(javax.swing.JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
            etiquetas[i].setFont(fuenteLabel);
            etiquetas[i].setPreferredSize(new java.awt.Dimension(ladoBoton, altoLabel));
            etiquetas[i].setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            etiquetas[i].setVerticalAlignment(javax.swing.SwingConstants.TOP);
            celda.add(etiquetas[i], java.awt.BorderLayout.SOUTH);

            jPanel1.add(celda);
        }

        // 4. Centramos toda la fila en el medio de la pantalla (GridBagLayout)
        getContentPane().removeAll();
        getContentPane().setLayout(new java.awt.GridBagLayout());
        getContentPane().add(jPanel1, new java.awt.GridBagConstraints());

        // Acción del botón Cerrar para volver al TPV
        bSalir.addActionListener(e -> dispose());

        revalidate();
        repaint();
    }

    private void cargarIconosGestion() {
        asignarIconoRedondeado(bCategorias, "/iconos/bGestCat.jpg");
        asignarIconoRedondeado(bProductos, "/iconos/bGestProd.jpg");
        asignarIconoRedondeado(bUsuarios, "/iconos/bGestUsu.jpg");
        asignarIconoRedondeado(bCierres, "/iconos/bGestCierres.jpg");
        asignarIconoRedondeado(bTickets, "/iconos/bGestTickets.jpg");
        asignarIconoRedondeado(bEmpresa, "/iconos/bGestEmp.jpg");
        asignarIconoRedondeado(bMesas, "/iconos/mesas.jpg");
        asignarIconoRedondeado(bSalir, "/iconos/salir.jpg");
    }

    private void asignarIconoRedondeado(javax.swing.JButton boton, String rutaRecurso) {
        java.net.URL url = getClass().getResource(rutaRecurso);
        if (url != null) {
            javax.swing.ImageIcon iconoOriginal = new javax.swing.ImageIcon(url);
            int ancho = boton.getPreferredSize().width;
            int alto = boton.getPreferredSize().height;
            if (ancho <= 0) ancho = 110;
            if (alto <= 0) alto = 110;
            int radio = 18;

            java.awt.image.BufferedImage imgRedondeada = new java.awt.image.BufferedImage(
                    ancho, alto, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2 = imgRedondeada.createGraphics();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            java.awt.geom.RoundRectangle2D forma = new java.awt.geom.RoundRectangle2D.Float(0, 0, ancho, alto, radio, radio);
            g2.setClip(forma);
            g2.setColor(java.awt.Color.decode("#F8F4E9"));
            g2.fill(forma);
            g2.drawImage(iconoOriginal.getImage(), 0, 0, ancho, alto, null);
            g2.dispose();

            boton.setIcon(new javax.swing.ImageIcon(imgRedondeada));
            boton.setText("");
            boton.setMargin(new java.awt.Insets(0, 0, 0, 0));
            boton.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(160, 160, 160), 1, true));
            boton.setContentAreaFilled(false);
            boton.setFocusPainted(false);
        } else {
            System.err.println("No se encontró el icono: " + rutaRecurso);
        }
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        bCategorias = new javax.swing.JButton();
        bProductos = new javax.swing.JButton();
        bUsuarios = new javax.swing.JButton();
        bCierres = new javax.swing.JButton();
        bTickets = new javax.swing.JButton();
        bEmpresa = new javax.swing.JButton();
        bMesas = new javax.swing.JButton();
        bSalir = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new java.awt.GridLayout());

        bCategorias.setText("Categorias");
        bCategorias.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bCategoriasActionPerformed(evt);
            }
        });
        jPanel1.add(bCategorias);

        bProductos.setText("Productos");
        bProductos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bProductosActionPerformed(evt);
            }
        });
        jPanel1.add(bProductos);

        bUsuarios.setText("Usuarios");
        bUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bUsuariosActionPerformed(evt);
            }
        });
        jPanel1.add(bUsuarios);

        bCierres.setText("Cierres");
        bCierres.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bCierresActionPerformed(evt);
            }
        });
        jPanel1.add(bCierres);

        bTickets.setText("Tickets");
        bTickets.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bTicketsActionPerformed(evt);
            }
        });
        jPanel1.add(bTickets);

        bEmpresa.setText("Empresa");
        bEmpresa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bEmpresaActionPerformed(evt);
            }
        });
        jPanel1.add(bEmpresa);

        bMesas.setText("Mesas");
        bMesas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bMesasActionPerformed(evt);
            }
        });
        jPanel1.add(bMesas);

        bSalir.setText("Salir");
        jPanel1.add(bSalir);

        jLabel1.setText("Categorias");
        jPanel1.add(jLabel1);

        jLabel2.setText("Productos");
        jPanel1.add(jLabel2);

        jLabel3.setText("Usuarios");
        jPanel1.add(jLabel3);

        jLabel4.setText("Cierres");
        jPanel1.add(jLabel4);

        jLabel5.setText("Tiquets");
        jPanel1.add(jLabel5);

        jLabel6.setText("Empresa");
        jPanel1.add(jLabel6);

        jLabel8.setText("Mesas");
        jPanel1.add(jLabel8);

        jLabel7.setText("Salir");
        jPanel1.add(jLabel7);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bUsuariosActionPerformed
        if (gestionUsuarios != null) {
            gestionUsuarios.cargarUsuariosDesdeBD();
            gestionUsuarios.setSize(850, 520);
            gestionUsuarios.setLocationRelativeTo(this);
            gestionUsuarios.setVisible(true);
        }
    }//GEN-LAST:event_bUsuariosActionPerformed

    private void bCategoriasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bCategoriasActionPerformed
        if (gestionCategorias != null) {
            gestionCategorias.cargarCategoriasDesdeBD();
            gestionCategorias.setSize(850, 520);
            gestionCategorias.setLocationRelativeTo(this);
            gestionCategorias.setVisible(true);
        }
    }//GEN-LAST:event_bCategoriasActionPerformed

    private void bProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bProductosActionPerformed
        if (gestionProductos != null) {
            gestionProductos.cargarProductosDesdeBD();
            gestionProductos.setSize(950, 540);
            gestionProductos.setLocationRelativeTo(this);
            gestionProductos.setVisible(true);
        }
    }//GEN-LAST:event_bProductosActionPerformed

    private void bEmpresaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bEmpresaActionPerformed
        if (gestionEmpresa != null) {
            gestionEmpresa.cargarDatosEmpresa();
            gestionEmpresa.setSize(650, 560);
            gestionEmpresa.setLocationRelativeTo(this);
            gestionEmpresa.setVisible(true);
        }
    }//GEN-LAST:event_bEmpresaActionPerformed

    private void bMesasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bMesasActionPerformed
        if (gestionMesas != null) {
            gestionMesas.cargarMesasDesdeBD();
            gestionMesas.setSize(850, 520);
            gestionMesas.setLocationRelativeTo(this);
            gestionMesas.setVisible(true);
        }
    }//GEN-LAST:event_bMesasActionPerformed

    private void bCierresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bCierresActionPerformed
        if (consultaCierresCaja != null) {
            consultaCierresCaja.cargarCierresDesdeBD();
            consultaCierresCaja.setSize(920, 520);
            consultaCierresCaja.setLocationRelativeTo(this);
            consultaCierresCaja.setVisible(true);
        }
    }//GEN-LAST:event_bCierresActionPerformed

    private void bTicketsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTicketsActionPerformed
        if (consultaTickets != null) {
            consultaTickets.cargarTicketsDesdeBD();
            consultaTickets.setSize(960, 540);
            consultaTickets.setLocationRelativeTo(this);
            consultaTickets.setVisible(true);
        }
    }//GEN-LAST:event_bTicketsActionPerformed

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
            java.util.logging.Logger.getLogger(PanelGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PanelGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PanelGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PanelGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PanelGestion().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bCategorias;
    private javax.swing.JButton bCierres;
    private javax.swing.JButton bEmpresa;
    private javax.swing.JButton bMesas;
    private javax.swing.JButton bProductos;
    private javax.swing.JButton bSalir;
    private javax.swing.JButton bTickets;
    private javax.swing.JButton bUsuarios;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
