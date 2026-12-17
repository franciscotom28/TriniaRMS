package com.trinia.backend.pos.panelGestiones;

/**
 *
 * @author Francisco José Tomé Cañada
 */
@org.springframework.stereotype.Component
public class GestionUsuarios extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.UsuarioRepository usuarioRepository;

    private Integer idUsuarioSeleccionado = null;

    public GestionUsuarios() {
        super((java.awt.Dialog) null, true); // Modal a nivel de toda la aplicación (bloquea PanelGestion y TriniaPOS)
        setUndecorated(true);
        initComponents();
        configurarTablaYEventos();
    }

    private void configurarTablaYEventos() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        getContentPane().setBackground(java.awt.Color.decode("#EAE3D2"));

        escalarIconoBoton(btnLimpiar, 74, 74);
        escalarIconoBoton(btnGuardar, 74, 74);
        escalarIconoBoton(btnEliminar, 74, 74);
        escalarIconoBoton(btnCerrar, 74, 74);

        // 1. Poner las columnas reales de la tabla sin tocar initComponents()
        tablaUsuarios.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "DNI", "Nombre", "Rol"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablaUsuarios.setRowHeight(34);

        Listado.getViewport().setBackground(java.awt.Color.WHITE);
        Listado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 188, 175), 1));
        tablaUsuarios.getTableHeader().setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        tablaUsuarios.getTableHeader().setBackground(new java.awt.Color(235, 228, 215));

        // 2. Conectar los 4 botones directamente por código
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardarUsuario());
        btnEliminar.addActionListener(e -> eliminarUsuario());
        btnCerrar.addActionListener(e -> dispose());

        // 3. Cargar datos al hacer clic en una fila de la tabla
        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaUsuarios.getSelectedRow() != -1) {
                int fila = tablaUsuarios.getSelectedRow();
                idUsuarioSeleccionado = (Integer) tablaUsuarios.getValueAt(fila, 0);
                jTextFieldDNI.setText(tablaUsuarios.getValueAt(fila, 1).toString());
                jTextFieldNombre.setText(tablaUsuarios.getValueAt(fila, 2).toString());
                jComboBox1.setSelectedItem(tablaUsuarios.getValueAt(fila, 3).toString());

                boolean esAdmin = "admin".equalsIgnoreCase(jTextFieldNombre.getText().trim());
                jTextFieldNombre.setEnabled(!esAdmin);
                jComboBox1.setEnabled(!esAdmin);
            }
        });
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

    public void cargarUsuariosDesdeBD() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tablaUsuarios.getModel();
        modelo.setRowCount(0);
        if (usuarioRepository == null) return;

        for (com.trinia.backend.model.Usuario u : usuarioRepository.findAll()) {
            modelo.addRow(new Object[]{u.getIdUser(), u.getDni(), u.getNombre(), u.getRol()});
        }
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        idUsuarioSeleccionado = null;
        jTextFieldDNI.setText("");
        jTextFieldNombre.setText("");
        jTextFieldNombre.setEnabled(true);
        jComboBox1.setSelectedIndex(0);
        jComboBox1.setEnabled(true);
        tablaUsuarios.clearSelection();
        jTextFieldDNI.requestFocus();
    }

    private void guardarUsuario() {
        String dni = jTextFieldDNI.getText().trim().toUpperCase();
        String nombre = jTextFieldNombre.getText().trim();
        String rol = (String) jComboBox1.getSelectedItem();

        if (dni.isEmpty() || nombre.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Debes rellenar el DNI y el nombre.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Evitar DNI duplicado en otro usuario
        java.util.Optional<com.trinia.backend.model.Usuario> existente = usuarioRepository.findByDni(dni);
        if (existente.isPresent() && (idUsuarioSeleccionado == null || !existente.get().getIdUser().equals(idUsuarioSeleccionado))) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ya existe un usuario registrado con ese DNI.", "DNI duplicado", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        com.trinia.backend.model.Usuario u = (idUsuarioSeleccionado != null)
                ? usuarioRepository.findById(idUsuarioSeleccionado).orElse(new com.trinia.backend.model.Usuario())
                : new com.trinia.backend.model.Usuario();

        u.setDni(dni);
        u.setNombre(nombre);
        u.setRol(rol);
        usuarioRepository.save(u);

        cargarUsuariosDesdeBD();
        javax.swing.JOptionPane.showMessageDialog(this, "Usuario guardado correctamente.");
    }

    private void eliminarUsuario() {
        if (idUsuarioSeleccionado == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero un usuario de la tabla.");
            return;
        }
        if ("admin".equalsIgnoreCase(jTextFieldNombre.getText().trim())) {
            javax.swing.JOptionPane.showMessageDialog(this, "El usuario principal 'admin' no se puede eliminar.", "Operación protegida", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "¿Eliminar al usuario " + jTextFieldNombre.getText() + "?", "Confirmar", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                usuarioRepository.deleteById(idUsuarioSeleccionado);
                cargarUsuariosDesdeBD();
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se puede eliminar porque tiene comandas asociadas.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        panelCentro = new javax.swing.JPanel();
        Listado = new javax.swing.JScrollPane();
        tablaUsuarios = new javax.swing.JTable();
        panelDerecho = new javax.swing.JPanel();
        Formulario = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextFieldDNI = new javax.swing.JTextField();
        jTextFieldNombre = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        panelSur = new javax.swing.JPanel();
        btnLimpiar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(234, 227, 210));
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.BorderLayout(15, 15));

        lblTitulo.setBackground(new java.awt.Color(234, 227, 210));
        lblTitulo.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("Gestión de usuarios");
        lblTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 10, 10, 10));
        lblTitulo.setOpaque(true);
        getContentPane().add(lblTitulo, java.awt.BorderLayout.NORTH);

        panelCentro.setBackground(new java.awt.Color(234, 227, 210));
        panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelCentro.setLayout(new java.awt.BorderLayout());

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

        panelCentro.add(Listado, java.awt.BorderLayout.CENTER);

        getContentPane().add(panelCentro, java.awt.BorderLayout.CENTER);

        panelDerecho.setBackground(new java.awt.Color(234, 227, 210));
        panelDerecho.setPreferredSize(new java.awt.Dimension(420, 400));
        panelDerecho.setLayout(new java.awt.BorderLayout());

        Formulario.setBackground(new java.awt.Color(234, 227, 210));

        jLabel1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel1.setText("DNI:");
        jLabel1.setPreferredSize(new java.awt.Dimension(0, 32));

        jLabel2.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel2.setText("Nombre:");
        jLabel2.setPreferredSize(new java.awt.Dimension(0, 32));

        jLabel3.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel3.setText("Rol:");
        jLabel3.setPreferredSize(new java.awt.Dimension(0, 32));

        jTextFieldDNI.setPreferredSize(new java.awt.Dimension(64, 32));

        jTextFieldNombre.setPreferredSize(new java.awt.Dimension(64, 32));

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Gerente", "Camarero" }));
        jComboBox1.setPreferredSize(new java.awt.Dimension(160, 32));

        javax.swing.GroupLayout FormularioLayout = new javax.swing.GroupLayout(Formulario);
        Formulario.setLayout(FormularioLayout);
        FormularioLayout.setHorizontalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextFieldDNI, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextFieldNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 248, Short.MAX_VALUE))
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        FormularioLayout.setVerticalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFieldDNI, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFieldNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

        getContentPane().add(panelDerecho, java.awt.BorderLayout.EAST);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Formulario;
    private javax.swing.JScrollPane Listado;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JTextField jTextFieldDNI;
    private javax.swing.JTextField jTextFieldNombre;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel panelCentro;
    private javax.swing.JPanel panelDerecho;
    private javax.swing.JPanel panelSur;
    private javax.swing.JTable tablaUsuarios;
    // End of variables declaration//GEN-END:variables
}
