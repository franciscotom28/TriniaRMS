package com.trinia.backend.pos.panelGestiones;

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
        jTextFieldImagen.setEditable(false);

        tablaProductos.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Producto", "Categoría", "Precio (€)", "Disp.", "Imagen"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaProductos.setRowHeight(34);

        btnLimipar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnCerrar.addActionListener(e -> dispose());

        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaProductos.getSelectedRow() != -1) {
                int fila = tablaProductos.getSelectedRow();
                idProductoSeleccionado = (Integer) tablaProductos.getValueAt(fila, 0);
                jTextFieldNombre.setText(tablaProductos.getValueAt(fila, 1).toString());

                String nombreCat = tablaProductos.getValueAt(fila, 2).toString();
                for (int i = 0; i < jComboBox1.getItemCount(); i++) {
                    if (jComboBox1.getItemAt(i).equals(nombreCat)) {
                        jComboBox1.setSelectedIndex(i);
                        break;
                    }
                }

                jTextFieldPrecio.setText(tablaProductos.getValueAt(fila, 3).toString());
                jCheckBox1.setSelected("Sí".equals(tablaProductos.getValueAt(fila, 4).toString()));

                Object img = tablaProductos.getValueAt(fila, 5);
                jTextFieldImagen.setText(img != null ? img.toString() : "");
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

        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tablaProductos.getModel();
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
        jTextFieldNombre.setText("");
        jTextFieldPrecio.setText("");
        jTextFieldImagen.setText("");
        jCheckBox1.setSelected(true);
        if (jComboBox1.getItemCount() > 0) jComboBox1.setSelectedIndex(0);
        tablaProductos.clearSelection();
        jTextFieldNombre.requestFocus();
    }

    private void guardarProducto() {
        String nombreProd = jTextFieldNombre.getText().trim();
        String precioStr = jTextFieldPrecio.getText().trim().replace(",", ".");
        String rutaImg = jTextFieldImagen.getText().trim();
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

        String rutaAnterior = p.getRutaImg();
        String nuevaRuta = rutaImg.isEmpty() ? null : rutaImg;

        if (rutaAnterior != null && !rutaAnterior.equals(nuevaRuta)) {
            borrarImagenSiExiste(rutaAnterior);
        }

        p.setNombreProd(nombreProd);
        p.setPrecio(precio);
        p.setCategoria(catSeleccionada);
        p.setDisponible(jCheckBox1.isSelected());
        p.setRutaImg(nuevaRuta);
        productoRepository.save(p);

        cargarProductosDesdeBD();
        javax.swing.JOptionPane.showMessageDialog(this, "Producto guardado correctamente.");
    }

    private void eliminarProducto() {
        if (idProductoSeleccionado == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero un producto de la tabla.");
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "¿Eliminar el producto '" + jTextFieldNombre.getText() + "'?", "Confirmar", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                String rutaAEliminar = productoRepository.findById(idProductoSeleccionado)
                        .map(com.trinia.backend.model.Producto::getRutaImg)
                        .orElse(null);

                productoRepository.deleteById(idProductoSeleccionado);
                borrarImagenSiExiste(rutaAEliminar);
                cargarProductosDesdeBD();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se puede eliminar porque este producto ya aparece en comandas.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void borrarImagenSiExiste(String ruta) {
        if (ruta != null && !ruta.trim().isEmpty()) {
            try {
                java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(ruta));
            } catch (java.io.IOException ignored) {
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        panelCentro = new javax.swing.JPanel();
        Listado = new javax.swing.JScrollPane();
        tablaProductos = new javax.swing.JTable();
        Formulario = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextFieldNombre = new javax.swing.JTextField();
        jTextFieldImagen = new javax.swing.JTextField();
        btnExaminar = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jTextFieldPrecio = new javax.swing.JTextField();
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

        tablaProductos.setModel(new javax.swing.table.DefaultTableModel(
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
        Listado.setViewportView(tablaProductos);

        panelCentro.add(Listado);

        jLabel1.setText("Nombre de productos:");

        jLabel2.setText("Imagen:");

        jTextFieldImagen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextFieldImagenActionPerformed(evt);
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
                    .addComponent(jTextFieldPrecio)
                    .addComponent(jTextFieldNombre)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addComponent(jTextFieldImagen, javax.swing.GroupLayout.DEFAULT_SIZE, 958, Short.MAX_VALUE)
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
                .addComponent(jTextFieldNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextFieldImagen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExaminar))
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFieldPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

                jTextFieldImagen.setText(destino.getPath());
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se pudo copiar la imagen: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnExaminarActionPerformed

    private void jTextFieldImagenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextFieldImagenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextFieldImagenActionPerformed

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
    private javax.swing.JTextField jTextFieldImagen;
    private javax.swing.JTextField jTextFieldNombre;
    private javax.swing.JTextField jTextFieldPrecio;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel panelCentro;
    private javax.swing.JPanel panelSur;
    private javax.swing.JTable tablaProductos;
    // End of variables declaration//GEN-END:variables
}
