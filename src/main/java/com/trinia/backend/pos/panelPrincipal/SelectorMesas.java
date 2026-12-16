package com.trinia.backend.pos.panelPrincipal;
import org.springframework.stereotype.Component;
/**
 *
 * @author Francisco José Tomé Cañada
 */

@Component
public class SelectorMesas extends javax.swing.JDialog {

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.MesaRepository mesaRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ComandaRepository comandaRepository;

    private com.trinia.backend.model.Mesa mesaElegida = null;

    @org.springframework.beans.factory.annotation.Autowired
    public SelectorMesas() {
        super((java.awt.Frame) null, true); // Modal sobre TriniaPOS
        setUndecorated(true);
        initComponents();
        configurarSelector();
    }

    public SelectorMesas(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    private void configurarSelector() {
        ((javax.swing.JPanel) getContentPane()).setBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(120, 120, 120), 2)
        );
        pestanasZonas.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
        btnCerrar.setPreferredSize(new java.awt.Dimension(0, 50));
        btnCerrar.addActionListener(e -> {
            mesaElegida = null;
            dispose();
        });
    }

    public com.trinia.backend.model.Mesa abrirYSeleccionar(java.awt.Component parent, String zonaActiva) {
        mesaElegida = null;
        cargarSalonesYTerraza(zonaActiva);
        setSize(850, 520);
        setLocationRelativeTo(parent);
        setVisible(true);
        return mesaElegida;
    }

    private void cargarSalonesYTerraza(String zonaActiva) {
        pestanasZonas.removeAll();
        if (mesaRepository == null) return;

        // Solo mostramos Salón y Terraza (ignorando por completo Barra)
        String[] zonas = {"Salón", "Terraza"};
        int tabInicial = "Terraza".equalsIgnoreCase(zonaActiva) ? 1 : 0;

        for (String zona : zonas) {
            java.util.List<com.trinia.backend.model.Mesa> mesas = mesaRepository.findByZonaOrderByIdMesaAsc(zona);

            javax.swing.JPanel gridMesas = new javax.swing.JPanel(new java.awt.GridLayout(0, 4, 15, 15));
            gridMesas.setBackground(java.awt.Color.decode("#F8F4E9"));
            gridMesas.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));

            for (com.trinia.backend.model.Mesa m : mesas) {
                boolean ocupada = comandaRepository != null
                        && comandaRepository.findByMesaIdMesaAndEstado(m.getIdMesa(), "ABIERTA").isPresent();

                javax.swing.JButton btnMesa = new javax.swing.JButton(
                        "<html><center>" + m.getNombre().toUpperCase()
                        + "<br><small>" + (ocupada ? "OCUPADA" : "LIBRE") + "</small></center></html>"
                );
                btnMesa.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
                btnMesa.setFocusPainted(false);
                btnMesa.setPreferredSize(new java.awt.Dimension(150, 90));
                btnMesa.setBackground(ocupada ? new java.awt.Color(255, 183, 77) : new java.awt.Color(200, 230, 201));

                btnMesa.addActionListener(e -> {
                    mesaElegida = m;
                    dispose();
                });

                gridMesas.add(btnMesa);
            }

            javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(gridMesas);
            scroll.setBorder(null);
            pestanasZonas.addTab("  " + zona.toUpperCase() + "  ", scroll);
        }

        pestanasZonas.setSelectedIndex(tabInicial);
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pestanasZonas = new javax.swing.JTabbedPane();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        btnCerrar.setText("Cerrar");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 316, Short.MAX_VALUE)
                        .addComponent(btnCerrar))
                    .addComponent(pestanasZonas))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pestanasZonas, javax.swing.GroupLayout.DEFAULT_SIZE, 259, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCerrar)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JTabbedPane pestanasZonas;
    // End of variables declaration//GEN-END:variables
}
