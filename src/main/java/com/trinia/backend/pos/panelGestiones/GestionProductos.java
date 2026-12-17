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
        java.awt.Color fondoArena = java.awt.Color.decode("#EAE3D2");
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        getContentPane().setBackground(fondoArena);
        lblTitulo.setBackground(fondoArena);
        lblTitulo.setOpaque(true);
        lblTitulo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 10, 5, 10));

        panelCentro.setBackground(fondoArena);
        panelDerecho.setBackground(fondoArena);
        Formulario.setBackground(fondoArena);
        panelSur.setBackground(fondoArena);
        jCheckBox1.setBackground(fondoArena);
        jTextFieldImagen.setEditable(false);

        escalarIconoBoton(btnLimpiar, 68, 68);
        escalarIconoBoton(btnGuardar, 68, 68);
        escalarIconoBoton(btnEliminar, 68, 68);
        escalarIconoBoton(btnCerrar, 68, 68);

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
        Listado.getViewport().setBackground(java.awt.Color.WHITE);
        Listado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 188, 175), 1));
        tablaProductos.getTableHeader().setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        tablaProductos.getTableHeader().setBackground(new java.awt.Color(235, 228, 215));
            btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnCerrar.addActionListener(e -> dispose());

        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaProductos.getSelectedRow() != -1) {
                int fila = tablaProductos.getSelectedRow();
                idProductoSeleccionado = (Integer) tablaProductos.getValueAt(fila, 0);
                jTextFieldNombre.setText(tablaProductos.getValueAt(fila, 1).toString());
                jComboBox1.setSelectedItem(tablaProductos.getValueAt(fila, 2).toString());
                jTextFieldPrecio.setText(tablaProductos.getValueAt(fila, 3).toString());
                jCheckBox1.setSelected("Sí".equals(tablaProductos.getValueAt(fila, 4).toString()));
                jTextFieldImagen.setText(tablaProductos.getValueAt(fila, 5).toString());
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
    
    private void escalarIconoBoton(javax.swing.JButton boton, int ancho, int alto) {
        if (boton.getIcon() instanceof javax.swing.ImageIcon iconoOriginal) {
            int radio = 14;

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
            boton.setIconTextGap(0);
            boton.setPreferredSize(new java.awt.Dimension(ancho + 2, alto + 2));
            boton.setFocusPainted(false);
            boton.setContentAreaFilled(false);

            javax.swing.border.Border bordeNormal = javax.swing.BorderFactory.createLineBorder(new java.awt.Color(150, 150, 150), 1, true);
            javax.swing.border.Border bordePulsado = javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(60, 120, 210), 2, true),
                    javax.swing.BorderFactory.createEmptyBorder(2, 2, 0, 0)
            );

            boton.setBorder(bordeNormal);
            boton.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (!boton.isEnabled()) return;
                    boton.setBorder(bordePulsado);
                }

                @Override
                public void mouseReleased(java.awt.event.MouseEvent e) {
                    if (!boton.isEnabled()) return;
                    boton.setBorder(bordeNormal);
                }
            });
        }
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        panelCentro = new javax.swing.JPanel();
        Listado = new javax.swing.JScrollPane();
        tablaProductos = new javax.swing.JTable();
        panelDerecho = new javax.swing.JPanel();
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
        btnLimpiar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        lblTitulo.setText("Gestión de productos");
        getContentPane().add(lblTitulo, java.awt.BorderLayout.NORTH);

        panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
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

        getContentPane().add(panelCentro, java.awt.BorderLayout.CENTER);

        panelDerecho.setPreferredSize(new java.awt.Dimension(420, 400));
        panelDerecho.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel1.setText("Nombre de productos:");

        jLabel2.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel2.setText("Imagen:");

        jTextFieldNombre.setPreferredSize(new java.awt.Dimension(0, 32));

        jTextFieldImagen.setPreferredSize(new java.awt.Dimension(0, 32));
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

        jLabel3.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel3.setText("Precio:");

        jTextFieldPrecio.setPreferredSize(new java.awt.Dimension(0, 32));

        jLabel4.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel4.setText("Categorias:");

        jComboBox1.setPreferredSize(new java.awt.Dimension(0, 32));

        jCheckBox1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jCheckBox1.setText("Disponible");

        javax.swing.GroupLayout FormularioLayout = new javax.swing.GroupLayout(Formulario);
        Formulario.setLayout(FormularioLayout);
        FormularioLayout.setHorizontalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextFieldPrecio, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextFieldNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addComponent(jTextFieldImagen, javax.swing.GroupLayout.DEFAULT_SIZE, 274, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExaminar))
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jCheckBox1)
                            .addComponent(jLabel4)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                .addContainerGap(784, Short.MAX_VALUE))
        );

        panelDerecho.add(Formulario, java.awt.BorderLayout.CENTER);

        panelSur.setBackground(new java.awt.Color(234, 227, 210));
        panelSur.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 15, 15, 15));
        panelSur.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 5));

        btnLimpiar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/bLimpiar.jpg"))); // NOI18N
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur.add(btnLimpiar);

        btnGuardar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/bGuardar.jpg"))); // NOI18N
        btnGuardar.setFocusPainted(false);
        btnGuardar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur.add(btnGuardar);

        btnEliminar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/bEliminar.jpg"))); // NOI18N
        btnEliminar.setFocusPainted(false);
        btnEliminar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur.add(btnEliminar);

        btnCerrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCerrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/salir.jpg"))); // NOI18N
        btnCerrar.setFocusPainted(false);
        btnCerrar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur.add(btnCerrar);

        panelDerecho.add(panelSur, java.awt.BorderLayout.SOUTH);

        getContentPane().add(panelDerecho, java.awt.BorderLayout.LINE_END);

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
    private javax.swing.JButton btnLimpiar;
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
    private javax.swing.JPanel panelDerecho;
    private javax.swing.JPanel panelSur;
    private javax.swing.JTable tablaProductos;
    // End of variables declaration//GEN-END:variables
}
