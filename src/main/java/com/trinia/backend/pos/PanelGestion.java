/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.trinia.backend.pos;

/**
 *
 * @author Francisco José Tomé Cañada
 */

import org.springframework.stereotype.Component;

@Component
public class PanelGestion extends javax.swing.JFrame {

    /**
     * Creates new form PanelGestion
     */
    public PanelGestion() {
        setUndecorated(true);
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        configurarPanelGestion();
        cargarIconosGestion();
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setResizable(false);
    }
    
    private void configurarPanelGestion() {
        java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        int anchoPantalla = screen.width;
        int altoPantalla = screen.height;
        double escala = altoPantalla / 768.0;

        // 1. Calculamos el lado cuadrado L para que quepan 7 botones cómodamente en una sola fila
        int gap = (int) Math.round(24 * escala);
        int margenLateral = (int) Math.round(60 * escala);
        int ladoBoton = (anchoPantalla - (margenLateral * 2) - (gap * 6)) / 7;

        // Limitamos la altura máxima para que no se vean gigantes en monitores ultrapanorámicos
        int maxLado = (int) Math.round(135 * escala);
        if (ladoBoton > maxLado) ladoBoton = maxLado;

        int altoLabel = (int) Math.round(36 * escala);

        // 2. Definimos los textos reales de las 7 etiquetas
        jLabel1.setText("<html><center>CATEGORÍAS</center></html>");
        jLabel2.setText("<html><center>PRODUCTOS</center></html>");
        jLabel3.setText("<html><center>USUARIOS</center></html>");
        jLabel4.setText("<html><center>CIERRES DE CAJA</center></html>");
        jLabel5.setText("<html><center>CONSULTA DE<br>TICKETS</center></html>");
        jLabel6.setText("<html><center>GESTIÓN DE<br>EMPRESA</center></html>");
        jLabel7.setText("<html><center>CERRAR</center></html>");

        javax.swing.JButton[] botones = {bCategorias, bProductos, bUsuarios, bCierres, bTickets, bEmpresa, bSalir};
        javax.swing.JLabel[] etiquetas = {jLabel1, jLabel2, jLabel3, jLabel4, jLabel5, jLabel6, jLabel7};

        java.awt.Font fuenteLabel = new java.awt.Font("Arial", java.awt.Font.BOLD, Math.max(11, (int) Math.round(11 * escala)));

        // 3. Reconstruimos jPanel1 en 1 fila x 7 columnas de celdas cuadradas
        jPanel1.removeAll();
        jPanel1.setLayout(new java.awt.GridLayout(1, 7, gap, 0));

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
        bSalir = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new java.awt.GridLayout());

        bCategorias.setText("jButton1");
        jPanel1.add(bCategorias);

        bProductos.setText("jButton2");
        jPanel1.add(bProductos);

        bUsuarios.setText("jButton3");
        jPanel1.add(bUsuarios);

        bCierres.setText("jButton4");
        jPanel1.add(bCierres);

        bTickets.setText("jButton5");
        jPanel1.add(bTickets);

        bEmpresa.setText("jButton6");
        jPanel1.add(bEmpresa);

        bSalir.setText("jButton7");
        jPanel1.add(bSalir);

        jLabel1.setText("jLabel1");
        jPanel1.add(jLabel1);

        jLabel2.setText("jLabel2");
        jPanel1.add(jLabel2);

        jLabel3.setText("jLabel3");
        jPanel1.add(jLabel3);

        jLabel4.setText("jLabel4");
        jPanel1.add(jLabel4);

        jLabel5.setText("jLabel5");
        jPanel1.add(jLabel5);

        jLabel6.setText("jLabel6");
        jPanel1.add(jLabel6);

        jLabel7.setText("jLabel7");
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
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
