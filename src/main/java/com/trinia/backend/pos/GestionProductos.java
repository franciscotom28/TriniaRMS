/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.trinia.backend.pos;

/**
 *
 * @author Francisco José Tomé Cañada
 */
@org.springframework.stereotype.Component
public class GestionProductos extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ProductoRepository productoRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CategoriaRepository categoriaRepository;

    private Integer idProductoSeleccionado = null;
    private java.util.List<com.trinia.backend.model.Categoria> categoriasDisponibles = new java.util.ArrayList<>();

    @org.springframework.beans.factory.annotation.Autowired
    public GestionProductos() {
        super((java.awt.Dialog) null, true); // Modal sobre PanelGestion
        setUndecorated(true);
        initComponents();
        configurarFormulario();
    }

    public GestionProductos(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarFormulario() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        Formulario.setBackground(java.awt.Color.decode("#F8F4E9"));
        jTextFieldNombre.setEditable(false);

        tablaUsuarios.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Producto", "Categoría", "Precio (€)", "Disp.", "Imagen"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaUsuarios.setRowHeight(34);

        btnLimipar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnCerrar.addActionListener(e -> dispose());

        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaUsuarios.getSelectedRow() != -1) {
                int fila = tablaUsuarios.getSelectedRow();
                idProductoSeleccionado = (Integer) tablaUsuarios.getValueAt(fila, 0);
                jTextFieldDNI.setText(tablaUsuarios.getValueAt(fila, 1).toString());

                String nombreCat = tablaUsuarios.getValueAt(fila, 2).toString();
                for (int i = 0; i < jComboBox1.getItemCount(); i++) {
                    if (jComboBox1.getItemAt(i).equals(nombreCat)) {
                        jComboBox1.setSelectedIndex(i);
                        break;
                    }
                }

                jTextField1.setText(tablaUsuarios.getValueAt(fila, 3).toString());
                jCheckBox1.setSelected("Sí".equals(tablaUsuarios.getValueAt(fila, 4).toString()));

                Object img = tablaUsuarios.getValueAt(fila, 5);
                jTextFieldNombre.setText(img != null ? img.toString() : "");
            }
        });
    }

    public void cargarProductosDesdeBD() {
        jComboBox1.removeAllItems();
        if (categoriaRepository != null) {
            categoriasDisponibles = categoriaRepository.findAll();
            for (com.trinia.backend.model.Categoria c : categoriasDisponibles) {
                jComboBox1.addItem(c.getNombreCat());
            }
        }

        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tablaUsuarios.getModel();
        modelo.setRowCount(0);
        if (productoRepository == null) return;

        for (com.trinia.backend.model.Producto p : productoRepository.findAll()) {
            modelo.addRow(new Object[]{
                p.getIdProd(),
                p.getNombreProd(),
                p.getCategoria() != null ? p.getCategoria().getNombreCat() : "",
                p.getPrecio().toPlainString(),
                p.isDisponible() ? "Sí" : "No",
                p.getRutaImg() != null ? p.getRutaImg() : ""
            });
        }
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        idProductoSeleccionado = null;
        jTextFieldDNI.setText("");
        jTextField1.setText("");
        jTextFieldNombre.setText("");
        jCheckBox1.setSelected(true);
        if (jComboBox1.getItemCount() > 0) jComboBox1.setSelectedIndex(0);
        tablaUsuarios.clearSelection();
        jTextFieldDNI.requestFocus();
    }

    private void guardarProducto() {
        String nombreProd = jTextFieldDNI.getText().trim();
        String precioStr = jTextField1.getText().trim().replace(",", ".");
        String rutaImg = jTextFieldNombre.getText().trim();
        int idxCat = jComboBox1.getSelectedIndex();

        if (nombreProd.isEmpty() || precioStr.isEmpty() || idxCat < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Rellena el nombre, el precio y selecciona una categoría.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.math.BigDecimal precio;
        try {
            precio = new java.math.BigDecimal(precioStr);
            if (precio.compareTo(java.math.BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Introduce un precio numérico válido (ej: 2.50).", "Precio inválido", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        com.trinia.backend.model.Categoria catSeleccionada = categoriasDisponibles.get(idxCat);

        com.trinia.backend.model.Producto p = (idProductoSeleccionado != null)
                ? productoRepository.findById(idProductoSeleccionado).orElse(new com.trinia.backend.model.Producto())
                : new com.trinia.backend.model.Producto();

        p.setNombreProd(nombreProd);
        p.setPrecio(precio);
        p.setCategoria(catSeleccionada);
        p.setDisponible(jCheckBox1.isSelected());
        p.setRutaImg(rutaImg.isEmpty() ? null : rutaImg);
        productoRepository.save(p);

        cargarProductosDesdeBD();
        javax.swing.JOptionPane.showMessageDialog(this, "Producto guardado correctamente.");
    }

    private void eliminarProducto() {
        if (idProductoSeleccionado == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero un producto de la tabla.");
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "¿Eliminar el producto '" + jTextFieldDNI.getText() + "'?", "Confirmar", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                productoRepository.deleteById(idProductoSeleccionado);
                cargarProductosDesdeBD();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se puede eliminar porque este producto ya aparece en comandas.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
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

        lblTitulo = new javax.swing.JLabel();
        panelCentro = new javax.swing.JPanel();
        Listado = new javax.swing.JScrollPane();
        tablaUsuarios = new javax.swing.JTable();
        Formulario = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextFieldDNI = new javax.swing.JTextField();
        jTextFieldNombre = new javax.swing.JTextField();
        btnExaminar = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jCheckBox1 = new javax.swing.JCheckBox();
        panelSur = new javax.swing.JPanel();
        btnLimipar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        lblTitulo.setText("Gestión de productos");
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
        Listado.setViewportView(tablaUsuarios);

        panelCentro.add(Listado);

        jLabel1.setText("Nombre de productos:");

        jLabel2.setText("Imagen:");

        jTextFieldNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextFieldNombreActionPerformed(evt);
            }
        });

        btnExaminar.setText("Examinar imagen...");
        btnExaminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExaminarActionPerformed(evt);
            }
        });

        jLabel3.setText("Precio:");

        jLabel4.setText("Categorias:");

        jCheckBox1.setText("Disponible");

        javax.swing.GroupLayout FormularioLayout = new javax.swing.GroupLayout(Formulario);
        Formulario.setLayout(FormularioLayout);
        FormularioLayout.setHorizontalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField1)
                    .addComponent(jTextFieldDNI)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addComponent(jTextFieldNombre, javax.swing.GroupLayout.DEFAULT_SIZE, 958, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExaminar))
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jCheckBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        FormularioLayout.setVerticalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFieldDNI, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextFieldNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExaminar))
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jCheckBox1)
                .addContainerGap(109, Short.MAX_VALUE))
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

    private void btnExaminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExaminarActionPerformed
        javax.swing.JFileChooser selector = new javax.swing.JFileChooser();
        selector.setDialogTitle("Seleccionar icono para la categoría");
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imágenes (JPG, PNG, WEBP)", "jpg", "jpeg", "png", "webp"));

        if (selector.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File origen = selector.getSelectedFile();
            try {
                // Copia la imagen a una carpeta local del TPV para que no se pierda nunca
                java.io.File carpetaDestino = new java.io.File("imagenes_tpv/productos");
                if (!carpetaDestino.exists()) {
                    carpetaDestino.mkdirs();
                }

                String nombreLimpio = System.currentTimeMillis() + "_" + origen.getName();
                java.io.File destino = new java.io.File(carpetaDestino, nombreLimpio);
                java.nio.file.Files.copy(origen.toPath(), destino.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                jTextFieldNombre.setText(destino.getPath());
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se pudo copiar la imagen: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnExaminarActionPerformed

    private void jTextFieldNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextFieldNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextFieldNombreActionPerformed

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
            java.util.logging.Logger.getLogger(GestionProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionProductos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                GestionProductos dialog = new GestionProductos(new javax.swing.JFrame(), true);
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
    private javax.swing.JScrollPane Listado;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnExaminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimipar;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextFieldDNI;
    private javax.swing.JTextField jTextFieldNombre;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel panelCentro;
    private javax.swing.JPanel panelSur;
    private javax.swing.JTable tablaUsuarios;
    // End of variables declaration//GEN-END:variables
}
