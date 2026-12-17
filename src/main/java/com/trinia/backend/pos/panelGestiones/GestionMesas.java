package com.trinia.backend.pos.panelGestiones;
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
        panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelDerecho.setBackground(fondoArena);
        Formulario.setBackground(fondoArena);
        panelSur1.setBackground(fondoArena);

        jLabel1.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        jLabel2.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        jTextFieldNombre.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
        jComboBox1.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
        jComboBox1.setEditable(false); // Solo permite elegir entre Salón y Terraza

        escalarIconoBoton(btnLimpiar, 68, 68);
        escalarIconoBoton(btnGuardar, 68, 68);
        escalarIconoBoton(btnEliminar, 68, 68);
        escalarIconoBoton(btnCerrar, 68, 68);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Zona / Salón", "Mesa"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tabla.setRowHeight(34);
        tablaMesas.getViewport().setBackground(java.awt.Color.WHITE);
        tablaMesas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 188, 175), 1));
        tabla.getTableHeader().setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        tabla.getTableHeader().setBackground(new java.awt.Color(235, 228, 215));

        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardarMesa());
        btnEliminar.addActionListener(e -> eliminarMesa());
        btnCerrar.addActionListener(e -> dispose());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                int fila = tabla.getSelectedRow();
                idMesaSeleccionada = (Integer) tabla.getValueAt(fila, 0);
                String zona = tabla.getValueAt(fila, 1).toString();
                String nombre = tabla.getValueAt(fila, 2).toString();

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

    public void cargarMesasDesdeBD() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tabla.getModel();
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
        tabla.clearSelection();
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
        tabla = new javax.swing.JTable();
        panelDerecho = new javax.swing.JPanel();
        Formulario = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextFieldNombre = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        panelSur1 = new javax.swing.JPanel();
        btnLimpiar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        lblTitulo.setText("Gestión de mesas y zonas");
        getContentPane().add(lblTitulo, java.awt.BorderLayout.NORTH);

        panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 5, 15));
        panelCentro.setLayout(new java.awt.GridLayout(1, 2));

        tabla.setModel(new javax.swing.table.DefaultTableModel(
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
        tablaMesas.setViewportView(tabla);

        panelCentro.add(tablaMesas);

        getContentPane().add(panelCentro, java.awt.BorderLayout.CENTER);

        panelDerecho.setPreferredSize(new java.awt.Dimension(420, 400));
        panelDerecho.setLayout(new java.awt.BorderLayout());

        jLabel1.setText("Nombre de mesa:");

        jLabel2.setText("Zona:");

        jTextFieldNombre.setPreferredSize(new java.awt.Dimension(64, 32));

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Salon", "Terraza" }));
        jComboBox1.setPreferredSize(new java.awt.Dimension(72, 32));

        javax.swing.GroupLayout FormularioLayout = new javax.swing.GroupLayout(Formulario);
        Formulario.setLayout(FormularioLayout);
        FormularioLayout.setHorizontalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextFieldNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2))
                        .addGap(0, 313, Short.MAX_VALUE)))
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
                .addContainerGap(1014, Short.MAX_VALUE))
        );

        panelDerecho.add(Formulario, java.awt.BorderLayout.CENTER);

        panelSur1.setBackground(new java.awt.Color(234, 227, 210));
        panelSur1.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 15, 15, 15));
        panelSur1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 5));

        btnLimpiar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/bLimpiar.jpg"))); // NOI18N
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur1.add(btnLimpiar);

        btnGuardar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/bGuardar.jpg"))); // NOI18N
        btnGuardar.setFocusPainted(false);
        btnGuardar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur1.add(btnGuardar);

        btnEliminar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/bEliminar.jpg"))); // NOI18N
        btnEliminar.setFocusPainted(false);
        btnEliminar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur1.add(btnEliminar);

        btnCerrar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnCerrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconos/salir.jpg"))); // NOI18N
        btnCerrar.setFocusPainted(false);
        btnCerrar.setPreferredSize(new java.awt.Dimension(100, 48));
        panelSur1.add(btnCerrar);

        panelDerecho.add(panelSur1, java.awt.BorderLayout.SOUTH);

        getContentPane().add(panelDerecho, java.awt.BorderLayout.LINE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Formulario;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JTextField jTextFieldNombre;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel panelCentro;
    private javax.swing.JPanel panelDerecho;
    private javax.swing.JPanel panelSur1;
    private javax.swing.JTable tabla;
    private javax.swing.JScrollPane tablaMesas;
    // End of variables declaration//GEN-END:variables
}
