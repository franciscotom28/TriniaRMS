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
        
        // Reutilizamos tus campos actuales (jTextFieldDNI = Nombre Categoría, jTextFieldNombre = Ruta Imagen)
        jLabel1.setText("Nombre de categoría:");
        jLabel2.setText("Ruta de imagen (opcional):");
        escalarIconoBoton(btnLimpiar, 74, 74);
        escalarIconoBoton(btnGuardar, 74, 74);
        escalarIconoBoton(btnEliminar, 74, 74);
        escalarIconoBoton(btnCerrar, 74, 74);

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
        
        Listado.getViewport().setBackground(java.awt.Color.WHITE);
        Listado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 188, 175), 1));
        tablaCategorias.getTableHeader().setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        tablaCategorias.getTableHeader().setBackground(new java.awt.Color(235, 228, 215));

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

    private void escalarIconoBoton(javax.swing.JButton boton, int ancho, int alto) {
        if (boton.getIcon() instanceof javax.swing.ImageIcon iconoOriginal) {
            int radio = 14;

            // Recortar la imagen con esquinas redondeadas para que encaje en el borde sin picos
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

            // Efecto relieve / pulsación idéntico a TriniaPOS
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
        tablaCategorias = new javax.swing.JTable();
        panelDerecho = new javax.swing.JPanel();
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

        lblTitulo.setBackground(new java.awt.Color(234, 227, 210));
        lblTitulo.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("Gestión de categorías");
        lblTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 10, 10, 10));
        lblTitulo.setOpaque(true);
        getContentPane().add(lblTitulo, java.awt.BorderLayout.NORTH);

        panelCentro.setBackground(new java.awt.Color(234, 227, 210));
        panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelCentro.setPreferredSize(new java.awt.Dimension(400, 400));
        panelCentro.setLayout(new java.awt.BorderLayout(20, 0));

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

        panelCentro.add(Listado, java.awt.BorderLayout.CENTER);

        getContentPane().add(panelCentro, java.awt.BorderLayout.CENTER);

        panelDerecho.setPreferredSize(new java.awt.Dimension(420, 400));
        panelDerecho.setLayout(new java.awt.BorderLayout());

        Formulario.setBackground(new java.awt.Color(234, 227, 210));

        jLabel1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel1.setText("Nombre de categoría:");
        jLabel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 6, 8));

        jLabel2.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel2.setText("Imagen:");
        jLabel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 6, 8));

        jTextFieldCategoria.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        jTextFieldCategoria.setPreferredSize(new java.awt.Dimension(0, 32));

        jTextFieldImagen.setFont(new java.awt.Font("Arial", 1, 13)); // NOI18N
        jTextFieldImagen.setPreferredSize(new java.awt.Dimension(0, 32));

        btnExaminar.setText("Examinar imagen...");
        btnExaminar.setPreferredSize(new java.awt.Dimension(150, 32));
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
                    .addComponent(jTextFieldCategoria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addComponent(jTextFieldImagen, javax.swing.GroupLayout.DEFAULT_SIZE, 252, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExaminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2))
                        .addGap(0, 0, Short.MAX_VALUE)))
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
                    .addComponent(btnExaminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(1543, Short.MAX_VALUE))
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
    private javax.swing.JPanel panelDerecho;
    private javax.swing.JPanel panelSur;
    private javax.swing.JTable tablaCategorias;
    // End of variables declaration//GEN-END:variables
}
