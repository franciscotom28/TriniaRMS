/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.trinia.backend.pos;
@org.springframework.stereotype.Component
/**
 *
 * @author Francisco José Tomé Cañada
 */
public class GestionMesas extends javax.swing.JDialog {
        @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.MesaRepository mesaRepository;

    private Integer idMesaSeleccionada = null;

    @org.springframework.beans.factory.annotation.Autowired
    public GestionMesas() {
        super((java.awt.Dialog) null, true); // Modal sobre PanelGestion
        setUndecorated(true);
        initComponents();
        configurarFormulario();
    }

    public GestionMesas(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

        private void configurarFormulario() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        Formulario.setBackground(java.awt.Color.decode("#F8F4E9"));
        jComboBox1.setEditable(false); // Solo permite elegir entre Salón y Terraza

        tablaUsuarios.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Zona / Salón", "Mesa"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaUsuarios.setRowHeight(34);

        btnLimipar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardarMesa());
        btnEliminar.addActionListener(e -> eliminarMesa());
        btnCerrar.addActionListener(e -> dispose());

        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaUsuarios.getSelectedRow() != -1) {
                int fila = tablaUsuarios.getSelectedRow();
                idMesaSeleccionada = (Integer) tablaUsuarios.getValueAt(fila, 0);
                String zona = tablaUsuarios.getValueAt(fila, 1).toString();
                String nombre = tablaUsuarios.getValueAt(fila, 2).toString();

                jTextFieldNombre.setText(nombre);

                boolean esBarraBase = "Barra".equalsIgnoreCase(nombre.trim());
                if (esBarraBase) {
                    // Bloqueo total para la mesa 'Barra' por defecto
                    jTextFieldNombre.setEnabled(false);
                    jComboBox1.setEnabled(false);
                    btnGuardar.setEnabled(false);
                    btnEliminar.setEnabled(false);
                } else {
                    jComboBox1.setSelectedItem(zona);
                    jTextFieldNombre.setEnabled(true);
                    jComboBox1.setEnabled(true);
                    btnGuardar.setEnabled(true);
                    btnEliminar.setEnabled(true);
                }
            }
        });
    }

    public void cargarMesasDesdeBD() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tablaUsuarios.getModel();
        modelo.setRowCount(0);
        if (mesaRepository == null) return;

        // El desplegable solo ofrece Salón y Terraza para crear/editar mesas
        jComboBox1.removeAllItems();
        jComboBox1.addItem("Salón");
        jComboBox1.addItem("Terraza");

        for (com.trinia.backend.model.Mesa m : mesaRepository.findAll()) {
            modelo.addRow(new Object[]{m.getIdMesa(), m.getZona(), m.getNombre()});
        }
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        idMesaSeleccionada = null;
        if (jComboBox1.getItemCount() > 0) jComboBox1.setSelectedIndex(0);
        jTextFieldNombre.setText("");
        jTextFieldNombre.setEnabled(true);
        jComboBox1.setEnabled(true);
        btnGuardar.setEnabled(true);
        btnEliminar.setEnabled(true);
        tablaUsuarios.clearSelection();
        jTextFieldNombre.requestFocus();
    }

    private void guardarMesa() {
        String zona = (String) jComboBox1.getSelectedItem();
        String nombre = jTextFieldNombre.getText().trim();

        if (zona == null || nombre.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Indica el nombre de la mesa.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("Barra".equalsIgnoreCase(nombre)) {
            javax.swing.JOptionPane.showMessageDialog(this, "El nombre 'Barra' está reservado para la barra principal.", "Nombre reservado", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        com.trinia.backend.model.Mesa m = (idMesaSeleccionada != null)
                ? mesaRepository.findById(idMesaSeleccionada).orElse(new com.trinia.backend.model.Mesa())
                : new com.trinia.backend.model.Mesa();

        m.setZona(zona);
        m.setNombre(nombre);
        mesaRepository.save(m);

        cargarMesasDesdeBD();
        javax.swing.JOptionPane.showMessageDialog(this, "Mesa guardada correctamente.");
    }

    private void eliminarMesa() {
        if ("Barra".equalsIgnoreCase(jTextFieldNombre.getText().trim())) {
            javax.swing.JOptionPane.showMessageDialog(this, "La mesa principal 'Barra' no se puede eliminar.", "Operación protegida", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (idMesaSeleccionada == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero una mesa de la tabla.");
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "¿Eliminar la mesa '" + jTextFieldNombre.getText() + "'?", "Confirmar", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                mesaRepository.deleteById(idMesaSeleccionada);
                cargarMesasDesdeBD();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se puede eliminar porque tiene comandas asociadas.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        panelCentro = new javax.swing.JPanel();
        tablaMesas = new javax.swing.JScrollPane();
        tablaUsuarios = new javax.swing.JTable();
        Formulario = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextFieldNombre = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        panelSur = new javax.swing.JPanel();
        btnLimipar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        lblTitulo.setText("Gestión de mesas y zonas");
        getContentPane().add(lblTitulo, java.awt.BorderLayout.NORTH);

        panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 5, 15));
        panelCentro.setLayout(new java.awt.GridLayout(1, 2));

        tablaUsuarios.setModel(new javax.swing.table.DefaultTableModel(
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
        tablaMesas.setViewportView(tablaUsuarios);

        panelCentro.add(tablaMesas);

        jLabel1.setText("Nombre de mesa:");

        jLabel2.setText("Zona:");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Salon", "Terraza" }));

        javax.swing.GroupLayout FormularioLayout = new javax.swing.GroupLayout(Formulario);
        Formulario.setLayout(FormularioLayout);
        FormularioLayout.setHorizontalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextFieldNombre)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2))
                        .addGap(0, 997, Short.MAX_VALUE)))
                .addContainerGap())
        );
        FormularioLayout.setVerticalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFieldNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(213, Short.MAX_VALUE))
        );

        panelCentro.add(Formulario);

        getContentPane().add(panelCentro, java.awt.BorderLayout.CENTER);

        panelSur.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 15, 15, 15));
        panelSur.setLayout(new java.awt.GridLayout(1, 4, 15, 5));

        btnLimipar.setText("Limpiar");
        panelSur.add(btnLimipar);

        btnGuardar.setText("Guardar");
        panelSur.add(btnGuardar);

        btnEliminar.setText("Eliminar");
        panelSur.add(btnEliminar);

        btnCerrar.setText("Cerrar");
        panelSur.add(btnCerrar);

        getContentPane().add(panelSur, java.awt.BorderLayout.SOUTH);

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
            java.util.logging.Logger.getLogger(GestionMesas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionMesas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionMesas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionMesas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                GestionMesas dialog = new GestionMesas(new javax.swing.JFrame(), true);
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
    private javax.swing.JPanel Formulario;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimipar;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JTextField jTextFieldNombre;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel panelCentro;
    private javax.swing.JPanel panelSur;
    private javax.swing.JScrollPane tablaMesas;
    private javax.swing.JTable tablaUsuarios;
    // End of variables declaration//GEN-END:variables
}
