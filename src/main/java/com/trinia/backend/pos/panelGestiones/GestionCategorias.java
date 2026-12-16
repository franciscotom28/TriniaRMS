package com.trinia.backend.pos.panelGestiones;

/**
 *
 * @author Francisco José Tomé Cañada
 */
@org.springframework.stereotype.Component
public class GestionCategorias extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CategoriaRepository categoriaRepository;

    private Integer idCategoriaSeleccionada = null;

    @org.springframework.beans.factory.annotation.Autowired
    public GestionCategorias() {
        super((java.awt.Dialog) null, true); // Modal sobre PanelGestion
        setUndecorated(true);
        initComponents();
        configurarFormulario();
    }

    public GestionCategorias(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarFormulario() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        Formulario.setBackground(java.awt.Color.decode("#F8F4E9"));

        // Reutilizamos tus campos actuales (jTextFieldDNI = Nombre Categoría, jTextFieldNombre = Ruta Imagen)
        jLabel1.setText("Nombre de categoría:");
        jLabel2.setText("Ruta de imagen (opcional):");

        tablaCategorias.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Categoría", "Imagen"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaCategorias.setRowHeight(34);

        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardarCategoria());
        btnEliminar.addActionListener(e -> eliminarCategoria());
        btnCerrar.addActionListener(e -> dispose());

        tablaCategorias.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaCategorias.getSelectedRow() != -1) {
                int fila = tablaCategorias.getSelectedRow();
                idCategoriaSeleccionada = (Integer) tablaCategorias.getValueAt(fila, 0);
                jTextFieldCategoria.setText(tablaCategorias.getValueAt(fila, 1).toString());
                Object img = tablaCategorias.getValueAt(fila, 2);
                jTextFieldImagen.setText(img != null ? img.toString() : "");
            }
        });
    }

    public void cargarCategoriasDesdeBD() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tablaCategorias.getModel();
        modelo.setRowCount(0);
        if (categoriaRepository == null) return;

        for (com.trinia.backend.model.Categoria c : categoriaRepository.findAll()) {
            modelo.addRow(new Object[]{c.getIdCat(), c.getNombreCat(), c.getRutaImg() != null ? c.getRutaImg() : ""});
        }
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        idCategoriaSeleccionada = null;
        jTextFieldCategoria.setText("");
        jTextFieldImagen.setText("");
        tablaCategorias.clearSelection();
        jTextFieldCategoria.requestFocus();
    }

    private void guardarCategoria() {
        String nombreCat = jTextFieldCategoria.getText().trim();
        String rutaImg = jTextFieldImagen.getText().trim();

        if (nombreCat.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "El nombre de la categoría es obligatorio.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        com.trinia.backend.model.Categoria c = (idCategoriaSeleccionada != null)
                ? categoriaRepository.findById(idCategoriaSeleccionada).orElse(new com.trinia.backend.model.Categoria())
                : new com.trinia.backend.model.Categoria();

        String rutaAnterior = c.getRutaImg();
        String nuevaRuta = rutaImg.isEmpty() ? null : rutaImg;

        if (rutaAnterior != null && !rutaAnterior.equals(nuevaRuta)) {
            borrarImagenSiExiste(rutaAnterior);
        }

        c.setNombreCat(nombreCat);
        c.setRutaImg(nuevaRuta);
        categoriaRepository.save(c);

        cargarCategoriasDesdeBD();
        javax.swing.JOptionPane.showMessageDialog(this, "Categoría guardada correctamente.");
    }

    private void eliminarCategoria() {
        if (idCategoriaSeleccionada == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero una categoría de la tabla.");
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "¿Eliminar la categoría '" + jTextFieldCategoria.getText() + "'?", "Confirmar", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                String rutaAEliminar = categoriaRepository.findById(idCategoriaSeleccionada)
                        .map(com.trinia.backend.model.Categoria::getRutaImg)
                        .orElse(null);

                categoriaRepository.deleteById(idCategoriaSeleccionada);
                borrarImagenSiExiste(rutaAEliminar);
                cargarCategoriasDesdeBD();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se puede eliminar porque tiene productos asociados.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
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
        tablaCategorias = new javax.swing.JTable();
        Formulario = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextFieldCategoria = new javax.swing.JTextField();
        jTextFieldImagen = new javax.swing.JTextField();
        btnExaminar = new javax.swing.JButton();
        panelSur = new javax.swing.JPanel();
        btnLimpiar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        lblTitulo.setText("Gestión de categorías");
        getContentPane().add(lblTitulo, java.awt.BorderLayout.NORTH);

        panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 5, 15));
        panelCentro.setLayout(new java.awt.GridLayout(1, 2));

        tablaCategorias.setModel(new javax.swing.table.DefaultTableModel(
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
        Listado.setViewportView(tablaCategorias);

        panelCentro.add(Listado);

        jLabel1.setText("Nombre de categoría:");

        jLabel2.setText("Imagen:");

        btnExaminar.setText("Examinar imagen...");
        btnExaminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExaminarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout FormularioLayout = new javax.swing.GroupLayout(Formulario);
        Formulario.setLayout(FormularioLayout);
        FormularioLayout.setHorizontalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextFieldCategoria)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addComponent(jTextFieldImagen)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExaminar)))
                .addContainerGap())
        );
        FormularioLayout.setVerticalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFieldCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextFieldImagen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExaminar))
                .addContainerGap(314, Short.MAX_VALUE))
        );

        panelCentro.add(Formulario);

        getContentPane().add(panelCentro, java.awt.BorderLayout.CENTER);

        panelSur.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 15, 15, 15));
        panelSur.setLayout(new java.awt.GridLayout(1, 4, 15, 5));

        btnLimpiar.setText("Limpiar");
        panelSur.add(btnLimpiar);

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
                java.io.File carpetaDestino = new java.io.File("imagenes_tpv/categorias");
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Formulario;
    private javax.swing.JScrollPane Listado;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnExaminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JTextField jTextFieldCategoria;
    private javax.swing.JTextField jTextFieldImagen;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel panelCentro;
    private javax.swing.JPanel panelSur;
    private javax.swing.JTable tablaCategorias;
    // End of variables declaration//GEN-END:variables
}
