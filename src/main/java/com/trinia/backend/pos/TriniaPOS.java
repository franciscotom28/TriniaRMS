package com.trinia.backend.pos;
/**
 * 
 * @author Francisco José Tomé Cañada
 */
import org.springframework.stereotype.Component;
    @org.springframework.context.annotation.Lazy
    @Component
    public class TriniaPOS extends javax.swing.JFrame {
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private PanelGestion panelGestion;
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.config.SesionService sesionService;
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CategoriaRepository categoriaRepository;
    private java.util.List<com.trinia.backend.model.Categoria> listaCategorias = new java.util.ArrayList<>();
    private int paginaCategorias = 0;
    private com.trinia.backend.model.Categoria categoriaSeleccionada = null;
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ProductoRepository productoRepository;
    private java.util.List<com.trinia.backend.model.Producto> listaProductosCategoria = new java.util.ArrayList<>();
    private int paginaProductos = 0;
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.MesaRepository mesaRepository;
    private com.trinia.backend.model.Mesa mesaActual = null;
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private SelectorMesas selectorMesas;
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private SelectorUsuarios selectorUsuarios;
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private VentanaCobros ventanaCobros;
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ComandaRepository comandaRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.ListaComandaRepository listaComandaRepository;
    private com.trinia.backend.model.Comanda comandaActual = null;
    private java.util.List<com.trinia.backend.model.ListaComanda> lineasActuales = new java.util.ArrayList<>();
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.repository.CobroRepository cobroRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private com.trinia.backend.config.EmpresaConfigService empresaConfigService;
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private VentanaCierreCaja ventanaCierreCaja;

    
    @jakarta.annotation.PostConstruct
    public void inicializarSesionEnPantalla() {
        com.trinia.backend.model.Usuario usuario = sesionService.cargarUsuarioInicial();
        if (usuario != null) {
            labelUsuarioActual.setText(usuario.getNombre() + "   |   " + usuario.getRol());
        }
        // Cargar la mesa "Barra" por defecto desde MySQL
        if (mesaRepository != null && mesaActual == null) {
            com.trinia.backend.model.Mesa barra = mesaRepository.findByZonaOrderByIdMesaAsc("Barra")
                    .stream()
                    .findFirst()
                    .orElse(null);
            seleccionarMesa(barra);
        }
    }
    public void seleccionarMesa(com.trinia.backend.model.Mesa mesa) {
        this.mesaActual = mesa;
        if (mesa == null || "Barra".equalsIgnoreCase(mesa.getZona())) {
            labelZonaActual.setText("Barra");
        } else {
            labelZonaActual.setText(mesa.getZona() + "   |   " + mesa.getNombre());
        }
        cargarComandaDeMesaActual();
    }
    public void cargarComandaDeMesaActual() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tableListaProductos.getModel();
        modelo.setRowCount(0);
        lineasActuales.clear();
        comandaActual = null;
        if (mesaActual == null || comandaRepository == null || listaComandaRepository == null) {
            labelTotal.setText("0,00 €");
            return;
        }
        comandaActual = comandaRepository.findByMesaIdMesaAndEstado(mesaActual.getIdMesa(), "ABIERTA").orElse(null);
        java.math.BigDecimal totalGeneral = java.math.BigDecimal.ZERO;
        if (comandaActual != null) {
            lineasActuales = listaComandaRepository.findByComandaIdComOrderByIdDetalleAsc(comandaActual.getIdCom());
            for (com.trinia.backend.model.ListaComanda linea : lineasActuales) {
                java.math.BigDecimal subtotal = linea.getPrecioUnitario().multiply(linea.getCantidad());
                totalGeneral = totalGeneral.add(subtotal);
                String colEstado = linea.isEnviadoCocina() ? "✔" : "•";
                String colComent = (linea.getComentario() != null && !linea.getComentario().isBlank()) ? "*" : "";
                String desc = linea.getProducto().getNombreProd();
                if (!colComent.isEmpty()) {
                    desc += " (" + linea.getComentario() + ")";
                }
                modelo.addRow(new Object[]{
                    colEstado,
                    colComent,
                    linea.getCantidad().stripTrailingZeros().toPlainString(),
                    desc,
                    String.format("%.2f", linea.getPrecioUnitario()),
                    String.format("%.2f", subtotal)
                });
            }
        }
        labelTotal.setText(String.format("%.2f €", totalGeneral));
    }
    private void pulsarProducto(com.trinia.backend.model.Producto prod) {
        if (mesaActual == null || comandaRepository == null || listaComandaRepository == null) return;
        // 1. Leer cantidad del visor numérico (si está vacío o inválido, añade 1 unidad)
        java.math.BigDecimal cantidadAñadir = java.math.BigDecimal.ONE;
        String textoVisor = jTextFieldNumeros.getText().trim().replace(",", ".");
        if (!textoVisor.isEmpty()) {
            try {
                java.math.BigDecimal val = new java.math.BigDecimal(textoVisor);
                if (val.compareTo(java.math.BigDecimal.ZERO) > 0) cantidadAñadir = val;
            } catch (NumberFormatException ignored) {}
            jTextFieldNumeros.setText("");
        }
        // 2. Si la mesa no tiene comanda ABIERTA, crear una nueva en MySQL
        if (comandaActual == null) {
            comandaActual = new com.trinia.backend.model.Comanda();
            comandaActual.setMesa(mesaActual);
            comandaActual.setUsuario(sesionService.getUsuarioActual());
            comandaActual.setFechaApertura(java.time.LocalDateTime.now());
            comandaActual.setEstado("ABIERTA");
            comandaActual = comandaRepository.save(comandaActual);
        }
        // 3. Buscar si el producto ya está pendiente de enviar a cocina y sin comentario para agrupar unidades
        com.trinia.backend.model.ListaComanda lineaExistente = null;
        for (com.trinia.backend.model.ListaComanda l : lineasActuales) {
            boolean mismoProd = l.getProducto().getIdProd().equals(prod.getIdProd());
            boolean pendiente = !l.isEnviadoCocina();
            boolean sinComentario = (l.getComentario() == null || l.getComentario().isBlank());
            if (mismoProd && pendiente && sinComentario) {
                lineaExistente = l;
                break;
            }
        }
        if (lineaExistente != null) {
            lineaExistente.setCantidad(lineaExistente.getCantidad().add(cantidadAñadir));
            listaComandaRepository.save(lineaExistente);
        } else {
            com.trinia.backend.model.ListaComanda nueva = new com.trinia.backend.model.ListaComanda();
            nueva.setComanda(comandaActual);
            nueva.setProducto(prod);
            nueva.setCantidad(cantidadAñadir);
            nueva.setPrecioUnitario(prod.getPrecio());
            nueva.setEnviadoCocina(false);
            listaComandaRepository.save(nueva);
        }
        // 4. Refrescar tabla y total
        cargarComandaDeMesaActual();
        int ultimaFila = tableListaProductos.getRowCount() - 1;
        if (ultimaFila >= 0) {
            tableListaProductos.setRowSelectionInterval(ultimaFila, ultimaFila);
        }
    }
    public TriniaPOS() {
        setUndecorated(true);
        initComponents();
        setLocationRelativeTo(null);
        panelPrincipal.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        configurarPanelesLateralesCuadrados();
        escalarFuentesProporcionalmente();
        aplicarColorFondoPorDefecto();
        cargarIconosFijos();
        configurarTablaTicket();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                inicializarSesionEnPantalla();
                cargarCategoriasDesdeBD(); // <-- Carga inicial de categorías
            }
        });
        // Maximizar la ventana
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        // Evitar que se pueda cambiar su tamaño
        setResizable(false);
    }
    private void configurarPanelesLateralesCuadrados() {
            int altoPantalla = java.awt.Toolkit.getDefaultToolkit().getScreenSize().height;
            double escala = altoPantalla / 768.0;
            int margenBorde = 12;                           // Coincide con EmptyBorder(12, 12, 12, 12)
            int altoLabel = (int) Math.round(32 * escala);  // Alto de etiqueta debajo de botón
            int separacionV = (int) Math.round(8 * escala); // Aire entre botones
            // 1. Cálculo del lado exacto cuadrado (L x L) según las 8 filas laterales
            int altoDisponible = altoPantalla - (margenBorde * 2) - (separacionV * 7);
            int ladoBoton = (altoDisponible / 8) - altoLabel;
            int anchoPanelLateral = (ladoBoton * 2) + separacionV;
            // 2. Empaquetar paneles laterales (8 filas x 2 columnas)
            empaquetarBotonesConEtiqueta(panelOeste, 8, 2, ladoBoton, altoLabel, separacionV);
            empaquetarBotonesConEtiqueta(panelEste, 8, 2, ladoBoton, altoLabel, separacionV);
            panelCentro.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 14));
            panelOeste.setPreferredSize(new java.awt.Dimension(anchoPanelLateral, altoPantalla));
            panelEste.setPreferredSize(new java.awt.Dimension(anchoPanelLateral, altoPantalla));
            // 3. Empaquetar panelGridProductos (3 filas x 12 columnas = 36 productos cuadrados)
            // Primero aseguramos que panelGridProductos ocupe el CENTER de panelSur (no SOUTH)
            panelSur.remove(panelGridProductos);
            panelSur.add(panelGridProductos, java.awt.BorderLayout.CENTER);
            empaquetarBotonesConEtiqueta(panelGridProductos, 3, 12, ladoBoton, altoLabel, separacionV);
            // 4. Hacer también cuadrados los botones del teclado numérico (4x4)
            int ladoTeclado = (int) Math.round(ladoBoton * 1.05);
            int gapTeclado = 6;
            int anchoTeclado = (ladoTeclado * 4) + (gapTeclado * 3);
            jPanelBotones.setLayout(new java.awt.GridLayout(4, 4, gapTeclado, gapTeclado));
            jPanelBotones.setPreferredSize(new java.awt.Dimension(anchoTeclado, anchoTeclado));
            // Asignar el tamaño exacto a cada botón individual antes de cargar los iconos
            for (java.awt.Component c : jPanelBotones.getComponents()) {
                if (c instanceof javax.swing.JButton btn) {
                    btn.setPreferredSize(new java.awt.Dimension(ladoTeclado, ladoTeclado));
                }
            }
            jTextFieldNumeros.setPreferredSize(new java.awt.Dimension(anchoTeclado, (int) Math.round(ladoTeclado * 0.55)));
            // Limpiar panelNumerico y fijar el bloque arriba para que no se deforme
            panelNumerico.removeAll();
            panelNumerico.setLayout(new java.awt.BorderLayout());
            panelNumerico.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 22, 0, 0));
            javax.swing.JPanel bloqueTeclado = new javax.swing.JPanel(new java.awt.BorderLayout(0, 6));
            bloqueTeclado.setOpaque(false);
            bloqueTeclado.add(jPanelNumeros, java.awt.BorderLayout.NORTH);
            bloqueTeclado.add(jPanelBotones, java.awt.BorderLayout.CENTER);
            panelNumerico.add(bloqueTeclado, java.awt.BorderLayout.NORTH);
            // Aumenta el segundo parámetro (izquierda) de 10 a 22 para dar más aire entre la tabla y el teclado
            panelNumerico.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 22, 0, 0));
        }
    private void configurarTablaTicket() {
        tableListaProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"E", "C", "Ud.", "Descripción", "Precio", "Total"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {return false;}});
            tableListaProductos.setRowHeight(32);
            tableListaProductos.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
            tableListaProductos.getTableHeader().setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
            tableListaProductos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
            // Anchos ajustados estilo Hosteltáctil
            javax.swing.table.TableColumnModel cols = tableListaProductos.getColumnModel();
            cols.getColumn(0).setPreferredWidth(28);  // E (Estado)
            cols.getColumn(0).setMaxWidth(35);
            cols.getColumn(1).setPreferredWidth(28);  // C (Comentario)
            cols.getColumn(1).setMaxWidth(35);
            cols.getColumn(2).setPreferredWidth(42);  // Ud.
            cols.getColumn(2).setMaxWidth(55);
            cols.getColumn(3).setPreferredWidth(210); // Descripción
            cols.getColumn(4).setPreferredWidth(65);  // Precio
            cols.getColumn(5).setPreferredWidth(75);  // Total
            // Alineación centrada/derecha para números
            javax.swing.table.DefaultTableCellRenderer centro = new javax.swing.table.DefaultTableCellRenderer();
            centro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            cols.getColumn(0).setCellRenderer(centro);
            cols.getColumn(1).setCellRenderer(centro);
            cols.getColumn(2).setCellRenderer(centro);
            javax.swing.table.DefaultTableCellRenderer derecha = new javax.swing.table.DefaultTableCellRenderer();
            derecha.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
            cols.getColumn(4).setCellRenderer(derecha);
            cols.getColumn(5).setCellRenderer(derecha);
    }
    private void empaquetarBotonesConEtiqueta(javax.swing.JPanel panel, int filas, int columnas, int ladoBoton, int altoLabel, int gap) {
        java.awt.Component[] comps = panel.getComponents();
        java.util.List<javax.swing.JButton> botones = new java.util.ArrayList<>();
        java.util.List<javax.swing.JLabel> etiquetas = new java.util.ArrayList<>();
        for (java.awt.Component c : comps) {
            if (c instanceof javax.swing.JButton btn) {
                botones.add(btn);
            } else if (c instanceof javax.swing.JLabel lbl) {
                etiquetas.add(lbl);
            }
        }
        panel.removeAll();
        panel.setLayout(new java.awt.GridLayout(filas, columnas, gap, gap));
        for (int i = 0; i < botones.size(); i++) {
            javax.swing.JPanel celda = new javax.swing.JPanel(new java.awt.BorderLayout(0, 1));
            celda.setOpaque(false);
            javax.swing.JButton btn = botones.get(i);
            btn.setPreferredSize(new java.awt.Dimension(ladoBoton, ladoBoton));
            celda.add(btn, java.awt.BorderLayout.CENTER);
            if (i < etiquetas.size()) {
                javax.swing.JLabel lbl = etiquetas.get(i);
                lbl.setPreferredSize(new java.awt.Dimension(ladoBoton, altoLabel));
                lbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                lbl.setVerticalAlignment(javax.swing.SwingConstants.TOP);
                celda.add(lbl, java.awt.BorderLayout.SOUTH);
            }
            panel.add(celda);
        }
        panel.revalidate();
        panel.repaint();
    }
    private void escalarFuentesProporcionalmente() {
        int altoPantalla = java.awt.Toolkit.getDefaultToolkit().getScreenSize().height;
        // Factor de escala: en 768px vale 1.0; en 1080px vale ~1.40
        double escala = altoPantalla / 768.0;
        // 1. Etiquetas debajo de los botones (base 8pt -> ~11pt reales en Full HD: nítido y sin cortes)
        int tamPequeno = Math.max(8, (int) Math.round(8.0 * escala));
        java.awt.Font fuenteBotonLabel = new java.awt.Font("Arial", java.awt.Font.BOLD, tamPequeno);
        // 2. Cabecera del ticket: Zona y Usuario (base 14pt -> ~20pt en Full HD)
        int tamCabecera = Math.max(13, (int) Math.round(14 * escala));
        java.awt.Font fuenteCabecera = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, tamCabecera);
        // 3. Total de la cuenta (base 22pt -> ~31pt en Full HD)
        int tamTotal = Math.max(20, (int) Math.round(22 * escala));
        java.awt.Font fuenteTotal = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, tamTotal);
        // 4. Título de categoría y visor numérico (base 16pt y 24pt)
        int tamCategoria = Math.max(14, (int) Math.round(16 * escala));
        int tamVisor = Math.max(20, (int) Math.round(24 * escala));
        // Aplicar a todas las etiquetas de botones en los tres paneles
        aplicarFuenteEtiquetasPanel(panelOeste, fuenteBotonLabel);
        aplicarFuenteEtiquetasPanel(panelEste, fuenteBotonLabel);
        aplicarFuenteEtiquetasPanel(panelSur, fuenteBotonLabel);
        // Aplicar jerarquía a las etiquetas principales
        labelZonaActual.setFont(fuenteCabecera);
        labelUsuarioActual.setFont(fuenteCabecera);
        labelTotal.setFont(fuenteTotal);
        jLabelCategoria.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, tamCategoria));
        // Opcional: escalar también el visor numérico y la tabla del ticket
        jTextFieldNumeros.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, tamVisor));
        tableListaProductos.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, Math.max(12, (int) Math.round(13 * escala))));
        tableListaProductos.setRowHeight((int) Math.round(24 * escala));
    }
    private void aplicarFuenteEtiquetasPanel(java.awt.Container contenedor, java.awt.Font fuente) {
        for (java.awt.Component comp : contenedor.getComponents()) {
            if (comp instanceof javax.swing.JLabel lbl) {
                if (lbl != jLabelCategoria) {
                    lbl.putClientProperty(javax.swing.JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
                    lbl.setFont(fuente);
                }
            } else if (comp instanceof java.awt.Container subContenedor) {
                aplicarFuenteEtiquetasPanel(subContenedor, fuente);
            }
        }
    }
    private void cargarIconosFijos() {
        // Panel Este (Acciones derecha)
        asignarIconoBoton(btnBarra, "/iconos/barra.jpg");
        asignarIconoBoton(btnMesas, "/iconos/mesas.jpg");
        asignarIconoBoton(btnUsuario, "/iconos/cambiaUser.jpg");
        asignarIconoBoton(btnPrecio, "/iconos/precio.jpg");
        asignarIconoBoton(btnBorrarTiquet, "/iconos/borraTicket.jpg");
        asignarIconoBoton(btnAnularLinea, "/iconos/anulaLinea.jpg");
        asignarIconoBoton(btnComentarioCocina, "/iconos/comentCocina.jpg");
        asignarIconoBoton(btnPedidoCocina, "/iconos/pedidoCocina.jpg");
        asignarIconoBoton(btnAbrirCajon, "/iconos/abrirCajon.jpg");
        asignarIconoBoton(btnCobro, "/iconos/cobro.jpg");
        asignarIconoBoton(btnCerrarTiquet, "/iconos/cerrarTicket.jpg");
        asignarIconoBoton(btnImprTiquet, "/iconos/impTicket.jpg");
        asignarIconoBoton(btnCierreCaja, "/iconos/bGestCierres.jpg");
        asignarIconoBoton(btnMasOpciones, "/iconos/derecha.jpg");
        asignarIconoBoton(btnPanelGestion, "/iconos/panelGestiones.jpg");
        asignarIconoBoton(btnSalir, "/iconos/salir.jpg");
        // Flechas de paginación de Categorías (panelOeste)
        asignarIconoBoton(btnCategoria15, "/iconos/izquierda.jpg");
        asignarIconoBoton(btnCategoria16, "/iconos/derecha.jpg");
        // Flechas de paginación de Productos (panelGridProductos)
        asignarIconoBoton(btnProducto35, "/iconos/izquierda.jpg");
        asignarIconoBoton(btnProducto36, "/iconos/derecha.jpg");
        // Teclado numérico (números 0-9)
        asignarIconoBoton(btnCero, "/iconos/n0.jpg");
        asignarIconoBoton(btnUno, "/iconos/n1.jpg");
        asignarIconoBoton(btnDos, "/iconos/n2.jpg");
        asignarIconoBoton(btnTres, "/iconos/n3.jpg");
        asignarIconoBoton(btnCuatro, "/iconos/n4.jpg");
        asignarIconoBoton(btnCinco, "/iconos/n5.jpg");
        asignarIconoBoton(btnSeis, "/iconos/n6.jpg");
        asignarIconoBoton(btnSiete, "/iconos/n7.jpg");
        asignarIconoBoton(btnOcho, "/iconos/n8.jpg");
        asignarIconoBoton(btnNueve, "/iconos/n9.jpg");
        // Teclado numérico (símbolos y flechas)
        asignarIconoBoton(btnArriba, "/iconos/nu.jpg");    // arriba
        asignarIconoBoton(btnAbajo, "/iconos/nd.jpg");     // abajo
        asignarIconoBoton(btnBorrar, "/iconos/nr.jpg");    // izquierda (retroceso)
        asignarIconoBoton(btnComa, "/iconos/nc.jpg");      // coma
        asignarIconoBoton(btnMas, "/iconos/np.jpg");       // más (+)
        asignarIconoBoton(btnMenos, "/iconos/nm.jpg");     // menos (-)
    }
        private void aplicarColorFondoPorDefecto() {
        java.awt.Color colorCrema = java.awt.Color.decode("#F8F4E9");
        // 1. Aplicar a los botones de Categorías (excepto flechas 15 y 16)
        aplicarColorBotonesPanel(panelOeste, colorCrema);
        // 2. Aplicar a los botones de Productos (excepto flechas 35 y 36)
        aplicarColorBotonesPanel(panelGridProductos, colorCrema);
    }

    private void aplicarColorBotonesPanel(java.awt.Container contenedor, java.awt.Color color, javax.swing.JButton... excluidos) {
        java.util.List<javax.swing.JButton> listaExcluidos = java.util.Arrays.asList(excluidos);
        for (java.awt.Component comp : contenedor.getComponents()) {
            if (comp instanceof javax.swing.JButton btn) {
                if (!listaExcluidos.contains(btn)) {
                    btn.setBackground(color);
                    btn.setOpaque(true);
                    // Opcional: borde suave redondeado a juego con los botones con icono
                    btn.setBorder(new BordeRedondeado(new java.awt.Color(200, 195, 185), 1, 14));
                }
            } else if (comp instanceof java.awt.Container subContenedor) {
                aplicarColorBotonesPanel(subContenedor, color, excluidos);
            }
        }
    }
    private void asignarIconoBoton(javax.swing.JButton boton, String rutaRecurso) {
        java.net.URL url = getClass().getResource(rutaRecurso);
        if (url != null) {
            javax.swing.ImageIcon iconoOriginal = new javax.swing.ImageIcon(url);
            int ancho = boton.getPreferredSize().width;
            int alto = boton.getPreferredSize().height;
            if (ancho <= 0) ancho = 64;
            if (alto <= 0) alto = 64;
            int radio = 14;
            // 1. Creamos el lienzo redondeado y lo rellenamos con #F8F4E9 de base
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
            javax.swing.border.Border bordeNormal = new BordeRedondeado(new java.awt.Color(150, 150, 150), 1, radio);
            javax.swing.border.Border bordePulsado = javax.swing.BorderFactory.createCompoundBorder(
                    new BordeRedondeado(new java.awt.Color(60, 120, 210), 2, radio),
                    javax.swing.BorderFactory.createEmptyBorder(2, 2, 0, 0)
            );
            boton.setMargin(new java.awt.Insets(0, 0, 0, 0));
            boton.setBorder(bordeNormal);
            boton.setBorderPainted(true);
            boton.setContentAreaFilled(false);
            boton.setFocusPainted(false);
            boton.setIconTextGap(0);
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
        } else {
            System.err.println("No se encontró el icono en: " + rutaRecurso);
        }
    }
    
    private void abrirPanelGestion() {
        if (panelGestion != null) {
            java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
            panelGestion.setBounds(0, 0, screen.width, screen.height);
            panelGestion.setVisible(true);
            // 1. Recargar categorías
            Integer idCatAnterior = (categoriaSeleccionada != null) ? categoriaSeleccionada.getIdCat() : null;
            categoriaSeleccionada = null;
            cargarCategoriasDesdeBD();
            // 2. Si había una categoría seleccionada antes de entrar, volver a seleccionarla para refrescar sus productos
            if (idCatAnterior != null) {
                listaCategorias.stream()
                        .filter(c -> c.getIdCat().equals(idCatAnterior))
                        .findFirst()
                        .ifPresent(this::seleccionarCategoria);
            }
        }
    }
        public void cargarCategoriasDesdeBD() {
            if (categoriaRepository == null) return;
            listaCategorias = categoriaRepository.findAll();
            paginaCategorias = 0;
            pintarPaginaCategorias();
            if (!listaCategorias.isEmpty() && categoriaSeleccionada == null) {
                seleccionarCategoria(listaCategorias.get(0));
            }
        }
    private void pintarPaginaCategorias() {
        javax.swing.JButton[] botonesCat = {
            btnCategoria1, btnCategoria2, btnCategoria3, btnCategoria4, btnCategoria5, btnCategoria6, btnCategoria7,
            btnCategoria8, btnCategoria9, btnCategoria10, btnCategoria11, btnCategoria12, btnCategoria13, btnCategoria14
        };
        javax.swing.JLabel[] labelsCat = {
            labelCategoria1, labelCategoria2, labelCategoria3, labelCategoria4, labelCategoria5, labelCategoria6, labelCategoria7,
            labelCategoria8, labelCategoria9, labelCategoria10, labelCategoria11, labelCategoria12, labelCategoria13, labelCategoria14
        };
        int inicio = paginaCategorias * 14;
        java.awt.Color colorCrema = java.awt.Color.decode("#F8F4E9");
        for (int i = 0; i < 14; i++) {
            javax.swing.JButton btn = botonesCat[i];
            javax.swing.JLabel lbl = labelsCat[i];
            // Limpiar listeners previos para no acumular clics al paginar
            for (java.awt.event.ActionListener al : btn.getActionListeners()) {
                btn.removeActionListener(al);
            }
            int indiceReal = inicio + i;
            if (indiceReal < listaCategorias.size()) {
                com.trinia.backend.model.Categoria cat = listaCategorias.get(indiceReal);
                btn.setEnabled(true);
                lbl.setText("<html><center>" + cat.getNombreCat().toUpperCase() + "</center></html>");
                if (cat.getRutaImg() != null && !cat.getRutaImg().isBlank()) {
                    asignarIconoDesdeArchivo(btn, cat.getRutaImg());
                } else {
                    btn.setIcon(null);
                    btn.setBackground(colorCrema);
                    btn.setContentAreaFilled(true);
                }
                btn.addActionListener(e -> seleccionarCategoria(cat));
            } else {
                // Botón vacío si hay menos categorías que huecos
                btn.setIcon(null);
                btn.setText("");
                btn.setBackground(colorCrema);
                btn.setContentAreaFilled(true);
                btn.setEnabled(false);
                lbl.setText("");
            }
        }
        // Control de flechas: solo se activan si superan las 8 categorías y hay página anterior/siguiente
        boolean necesitaFlechas = listaCategorias.size() > 8;
        btnCategoria15.setEnabled(necesitaFlechas && paginaCategorias > 0);
        btnCategoria16.setEnabled(necesitaFlechas && (inicio + 14) < listaCategorias.size());
    }
    private void seleccionarCategoria(com.trinia.backend.model.Categoria cat) {
        this.categoriaSeleccionada = cat;
        jLabelCategoria.setText(cat.getNombreCat());
        cargarProductosDeCategoria(cat.getIdCat());
    }
    public void cargarProductosDeCategoria(Integer idCat) {
        if (productoRepository == null || idCat == null) return;
        listaProductosCategoria = productoRepository.findByCategoriaIdCatAndDisponibleTrue(idCat);
        paginaProductos = 0;
        pintarPaginaProductos();
    }
    private void pintarPaginaProductos() {
        javax.swing.JButton[] botonesProd = {
            btnProducto1, btnProducto2, btnProducto3, btnProducto4, btnProducto5, btnProducto6,
            btnProducto7, btnProducto8, btnProducto9, btnProducto10, btnProducto11, btnProducto12,
            btnProducto13, btnProducto14, btnProducto15, btnProducto16, btnProducto17, btnProducto18,
            btnProducto19, btnProducto20, btnProducto21, btnProducto22, btnProducto23, btnProducto24,
            btnProducto25, btnProducto26, btnProducto27, btnProducto28, btnProducto29, btnProducto30,
            btnProducto31, btnProducto32, btnProducto33, btnProducto34
        };
        javax.swing.JLabel[] labelsProd = {
            labelProducto1, labelProducto2, labelProducto3, labelProducto4, labelProducto5, labelProducto6,
            labelProducto7, labelProducto8, labelProducto9, labelProducto10, labelProducto11, labelProducto12,
            labelProducto13, labelProducto14, labelProducto15, labelProducto16, labelProducto17, labelProducto18,
            labelProducto19, labelProducto20, labelProducto21, labelProducto22, labelProducto23, labelProducto24,
            labelProducto25, labelProducto26, labelProducto27, labelProducto28, labelProducto29, labelProducto30,
            labelProducto31, labelProducto32, labelProducto33, labelProducto34
        };
        int inicio = paginaProductos * 34;
        java.awt.Color colorCrema = java.awt.Color.decode("#F8F4E9");
        for (int i = 0; i < 34; i++) {
            javax.swing.JButton btn = botonesProd[i];
            javax.swing.JLabel lbl = labelsProd[i];
            for (java.awt.event.ActionListener al : btn.getActionListeners()) {
                btn.removeActionListener(al);
            }
            int indiceReal = inicio + i;
            if (indiceReal < listaProductosCategoria.size()) {
                com.trinia.backend.model.Producto prod = listaProductosCategoria.get(indiceReal);
                btn.setEnabled(true);
                lbl.setText("<html><center>" + prod.getNombreProd().toUpperCase() + "</center></html>");
                if (prod.getRutaImg() != null && !prod.getRutaImg().isBlank()) {
                    asignarIconoDesdeArchivo(btn, prod.getRutaImg());
                } else {
                    btn.setIcon(null);
                    btn.setBackground(colorCrema);
                    btn.setContentAreaFilled(true);
                }
                btn.addActionListener(e -> pulsarProducto(prod));
            } else {
                btn.setIcon(null);
                btn.setText("");
                btn.setBackground(colorCrema);
                btn.setContentAreaFilled(true);
                btn.setEnabled(false);
                lbl.setText("");
            }
        }
        // Control de flechas de productos: solo si superan los 25 productos y hay página anterior/siguiente
        boolean necesitaFlechas = listaProductosCategoria.size() > 25;
        btnProducto35.setEnabled(necesitaFlechas && paginaProductos > 0);
        btnProducto36.setEnabled(necesitaFlechas && (inicio + 34) < listaProductosCategoria.size());
    }
    private void asignarIconoDesdeArchivo(javax.swing.JButton boton, String rutaArchivo) {
        java.io.File archivo = new java.io.File(rutaArchivo);
        if (archivo.exists()) {
            javax.swing.ImageIcon iconoOriginal = new javax.swing.ImageIcon(archivo.getAbsolutePath());
            int ancho = boton.getPreferredSize().width > 0 ? boton.getPreferredSize().width : 64;
            int alto = boton.getPreferredSize().height > 0 ? boton.getPreferredSize().height : 64;
            int radio = 14;
            java.awt.image.BufferedImage imgRedondeada = new java.awt.image.BufferedImage(ancho, alto, java.awt.image.BufferedImage.TYPE_INT_ARGB);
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
            boton.setContentAreaFilled(false);
        } else {
            boton.setIcon(null);
            boton.setBackground(java.awt.Color.decode("#F8F4E9"));
            boton.setContentAreaFilled(true);
        }
    }
    // Clase interna para dibujar el borde con esquinas redondeadas limpias
    private static class BordeRedondeado extends javax.swing.border.AbstractBorder {
        private final java.awt.Color color;
        private final int grosor;
        private final int radio;
        public BordeRedondeado(java.awt.Color color, int grosor, int radio) {
            this.color = color;
            this.grosor = grosor;
            this.radio = radio;
        }
        @Override
        public void paintBorder(java.awt.Component c, java.awt.Graphics g, int x, int y, int width, int height) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new java.awt.BasicStroke(grosor));
            g2.drawRoundRect(x + grosor / 2, y + grosor / 2, width - grosor, height - grosor, radio, radio);
            g2.dispose();
        }
    }
    
    private void procesarTeclaVisor(String tecla) {
        String actual = jTextFieldNumeros.getText();
        if ("BACK".equals(tecla)) {
            if (!actual.isEmpty()) {
                jTextFieldNumeros.setText(actual.substring(0, actual.length() - 1));
            }
            return;
        }
        if (",".equals(tecla)) {
            if (actual.contains(",")) return;
            if (actual.isEmpty()) actual = "0";
        }
        jTextFieldNumeros.setText(actual + tecla);
    }

    private void procesarAccionTabla(String accion) {
        switch (accion) {
            case "ARRIBA" -> moverSeleccionTabla(-1);
            case "ABAJO"  -> moverSeleccionTabla(1);
            case "MAS"    -> modificarCantidadLineaSeleccionada(true);
            case "MENOS"  -> modificarCantidadLineaSeleccionada(false);
        }
    }

    private void moverSeleccionTabla(int desplazamiento) {
        int totalFilas = tableListaProductos.getRowCount();
        if (totalFilas == 0) return;

        int filaActual = tableListaProductos.getSelectedRow();
        int nuevaFila = (filaActual == -1) ? 0 : filaActual + desplazamiento;

        if (nuevaFila >= 0 && nuevaFila < totalFilas) {
            tableListaProductos.setRowSelectionInterval(nuevaFila, nuevaFila);
            tableListaProductos.scrollRectToVisible(tableListaProductos.getCellRect(nuevaFila, 0, true));
        }
    }

    private void modificarCantidadLineaSeleccionada(boolean sumar) {
        int fila = tableListaProductos.getSelectedRow();
        if (fila < 0 || fila >= lineasActuales.size()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero una línea del ticket.");
            return;
        }

        java.math.BigDecimal delta = java.math.BigDecimal.ONE;
        String textoVisor = jTextFieldNumeros.getText().trim().replace(",", ".");
        if (!textoVisor.isEmpty()) {
            try {
                java.math.BigDecimal val = new java.math.BigDecimal(textoVisor);
                if (val.compareTo(java.math.BigDecimal.ZERO) > 0) delta = val;
            } catch (NumberFormatException ignored) {}
            jTextFieldNumeros.setText("");
        }

        com.trinia.backend.model.ListaComanda linea = lineasActuales.get(fila);
        java.math.BigDecimal nuevaCantidad = sumar
                ? linea.getCantidad().add(delta)
                : linea.getCantidad().subtract(delta);

        if (nuevaCantidad.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            listaComandaRepository.delete(linea);
        } else {
            linea.setCantidad(nuevaCantidad);
            listaComandaRepository.save(linea);
        }

        cargarComandaDeMesaActual();

        int filasRestantes = tableListaProductos.getRowCount();
        if (filasRestantes > 0) {
            int sel = Math.min(fila, filasRestantes - 1);
            tableListaProductos.setRowSelectionInterval(sel, sel);
        }
    }
    
    private void cambiarPrecioLineaSeleccionada() {
        int fila = tableListaProductos.getSelectedRow();
        if (fila < 0 || fila >= lineasActuales.size()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero una línea del ticket.");
            return;
        }

        String textoPrecio = jTextFieldNumeros.getText().trim().replace(",", ".");
        jTextFieldNumeros.setText("");

        // Si el visor estaba vacío, pedimos el precio en una ventana rápida
        if (textoPrecio.isEmpty()) {
            String actual = lineasActuales.get(fila).getPrecioUnitario().toPlainString();
            String entrada = javax.swing.JOptionPane.showInputDialog(
                    this,
                    "Nuevo precio unitario (€) para " + lineasActuales.get(fila).getProducto().getNombreProd() + ":",
                    actual
            );
            if (entrada == null || entrada.trim().isEmpty()) return;
            textoPrecio = entrada.trim().replace(",", ".");
        }

        try {
            java.math.BigDecimal nuevoPrecio = new java.math.BigDecimal(textoPrecio);
            if (nuevoPrecio.compareTo(java.math.BigDecimal.ZERO) < 0) throw new NumberFormatException();

            com.trinia.backend.model.ListaComanda linea = lineasActuales.get(fila);
            linea.setPrecioUnitario(nuevoPrecio);
            listaComandaRepository.save(linea);

            cargarComandaDeMesaActual();
            tableListaProductos.setRowSelectionInterval(fila, fila);
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Importe no válido.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void anularLineaSeleccionada() {
        int fila = tableListaProductos.getSelectedRow();
        if (fila < 0 || fila >= lineasActuales.size()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero la línea que deseas anular.");
            return;
        }

        com.trinia.backend.model.ListaComanda linea = lineasActuales.get(fila);

        if (linea.isEnviadoCocina()) {
            int resp = javax.swing.JOptionPane.showConfirmDialog(
                    this,
                    "Este artículo ya fue enviado a cocina.\n¿Seguro que deseas anular '" + linea.getProducto().getNombreProd() + "'?",
                    "Confirmar anulación",
                    javax.swing.JOptionPane.YES_NO_OPTION,
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            if (resp != javax.swing.JOptionPane.YES_OPTION) return;
        }

        listaComandaRepository.delete(linea);

        // Si ya no quedan más líneas en esta comanda, cerramos/eliminamos la comanda vacía para liberar la mesa
        if (comandaActual != null && listaComandaRepository.findByComandaIdComOrderByIdDetalleAsc(comandaActual.getIdCom()).isEmpty()) {
            comandaRepository.delete(comandaActual);
            comandaActual = null;
        }

        cargarComandaDeMesaActual();

        int filasRestantes = tableListaProductos.getRowCount();
        if (filasRestantes > 0) {
            int sel = Math.min(fila, filasRestantes - 1);
            tableListaProductos.setRowSelectionInterval(sel, sel);
        }
    }
    
    private void borrarTicketActual() {
        if (comandaActual == null || lineasActuales.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay ningún ticket activo en esta mesa.");
            return;
        }

        String nombreMesa = (mesaActual != null) ? mesaActual.getNombre() : "actual";
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas borrar todo el ticket de " + nombreMesa + "?\nSe eliminarán todas las líneas de esta cuenta.",
                "Confirmar borrado de ticket",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE
        );

        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            listaComandaRepository.deleteAll(lineasActuales);
            comandaRepository.delete(comandaActual);
            comandaActual = null;
            lineasActuales.clear();
            cargarComandaDeMesaActual();
        }
    }

    private void agregarComentarioCocina() {
        int fila = tableListaProductos.getSelectedRow();
        if (fila < 0 || fila >= lineasActuales.size()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona primero la línea a la que quieres añadir un comentario.");
            return;
        }

        com.trinia.backend.model.ListaComanda linea = lineasActuales.get(fila);
        String comentarioActual = (linea.getComentario() != null) ? linea.getComentario() : "";

        String nuevoComentario = (String) javax.swing.JOptionPane.showInputDialog(
                this,
                "Comentario de cocina para '" + linea.getProducto().getNombreProd() + "':\n(Déjalo en blanco para quitar el comentario)",
                "Comentario a cocina",
                javax.swing.JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                comentarioActual
        );

        // Si el usuario pulsa Cancelar, no modificamos nada
        if (nuevoComentario == null) return;

        String textoLimpio = nuevoComentario.trim();
        linea.setComentario(textoLimpio.isEmpty() ? null : textoLimpio);
        listaComandaRepository.save(linea);

        cargarComandaDeMesaActual();
        tableListaProductos.setRowSelectionInterval(fila, fila);
    }

    private void enviarPedidoACocina() {
        if (comandaActual == null || lineasActuales.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay ningún artículo en el ticket para enviar a cocina.");
            return;
        }

        java.util.List<com.trinia.backend.model.ListaComanda> pendientes = new java.util.ArrayList<>();
        for (com.trinia.backend.model.ListaComanda linea : lineasActuales) {
            if (!linea.isEnviadoCocina()) {
                pendientes.add(linea);
            }
        }

        if (pendientes.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Todos los artículos de este ticket ya fueron enviados a cocina.", "Sin pendientes", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Construir resumen de comanda para cocina/barra
        StringBuilder ticketCocina = new StringBuilder();
        String zonaMesa = (mesaActual != null) ? mesaActual.getZona() + " - " + mesaActual.getNombre() : "Barra";
        String camarero = (sesionService.getUsuarioActual() != null) ? sesionService.getUsuarioActual().getNombre() : "";
        String hora = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));

        ticketCocina.append("====================================\n");
        ticketCocina.append("        COMANDA DE COCINA\n");
        ticketCocina.append("====================================\n");
        ticketCocina.append("Mesa: ").append(zonaMesa).append("\n");
        ticketCocina.append("Atiende: ").append(camarero).append("   Hora: ").append(hora).append("\n");
        ticketCocina.append("------------------------------------\n");

        for (com.trinia.backend.model.ListaComanda l : pendientes) {
            String cant = l.getCantidad().stripTrailingZeros().toPlainString();
            ticketCocina.append(cant).append("x  ").append(l.getProducto().getNombreProd().toUpperCase()).append("\n");
            if (l.getComentario() != null && !l.getComentario().isBlank()) {
                ticketCocina.append("    -> NOTA: ").append(l.getComentario()).append("\n");
            }
            l.setEnviadoCocina(true);
        }
        ticketCocina.append("====================================\n");

        // Guardar estado enviado en MySQL y refrescar tabla (aparecerá ✔ en la columna E)
        listaComandaRepository.saveAll(pendientes);
        cargarComandaDeMesaActual();

        javax.swing.JTextArea area = new javax.swing.JTextArea(ticketCocina.toString());
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.BOLD, 14));
        area.setEditable(false);
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area), "Pedido marchado a cocina", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void cerrarTicketRapidoEfectivo() {
        if (comandaActual == null || lineasActuales.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay ningún ticket activo para cerrar.");
            return;
        }

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (com.trinia.backend.model.ListaComanda l : lineasActuales) {
            total = total.add(l.getPrecioUnitario().multiply(l.getCantidad()));
        }

        java.time.LocalDateTime ahora = java.time.LocalDateTime.now();

        // 1. Guardar cobro directo en Efectivo exacto
        com.trinia.backend.model.Cobro cobro = new com.trinia.backend.model.Cobro();
        cobro.setComanda(comandaActual);
        cobro.setMetodo("Efectivo");
        cobro.setImporte(total);
        cobroRepository.save(cobro);

        // 2. Cerrar la comanda en MySQL
        comandaActual.setEstado("COBRADA");
        comandaActual.setFechaCobro(ahora);
        if (sesionService != null && sesionService.getUsuarioActual() != null) {
            comandaActual.setUsuario(sesionService.getUsuarioActual());
        }
        comandaRepository.save(comandaActual);

        // 3. Emitir factura simplificada con los datos de empresa.properties
        java.util.Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new java.util.Properties();
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        if (!emp.getProperty("empresa.razonSocial", "").isEmpty()) sb.append("  ").append(emp.getProperty("empresa.razonSocial")).append("\n");
        if (!emp.getProperty("empresa.cif", "").isEmpty()) sb.append("  NIF/CIF: ").append(emp.getProperty("empresa.cif")).append("\n");
        if (!emp.getProperty("empresa.direccion", "").isEmpty()) sb.append("  ").append(emp.getProperty("empresa.direccion")).append("\n");
        String cpPob = (emp.getProperty("empresa.cp", "") + " " + emp.getProperty("empresa.poblacion", "")).trim();
        if (!cpPob.isEmpty()) sb.append("  ").append(cpPob).append("\n");
        if (!emp.getProperty("empresa.telefono", "").isEmpty()) sb.append("  Tel: ").append(emp.getProperty("empresa.telefono")).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Ticket Nº: ").append(comandaActual.getIdCom()).append("\n");
        sb.append("Fecha: ").append(ahora.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        if (comandaActual.getMesa() != null) {
            sb.append("Mesa: ").append(comandaActual.getMesa().getZona()).append(" - ").append(comandaActual.getMesa().getNombre()).append("\n");
        }
        if (comandaActual.getUsuario() != null) {
            sb.append("Ha sido atendido por: ").append(comandaActual.getUsuario().getNombre()).append("\n");
        }
        sb.append("----------------------------------------\n");
        for (com.trinia.backend.model.ListaComanda l : lineasActuales) {
            java.math.BigDecimal sub = l.getPrecioUnitario().multiply(l.getCantidad());
            sb.append(String.format("%-4s %-22s %8.2f €\n",
                    l.getCantidad().stripTrailingZeros().toPlainString() + "x",
                    l.getProducto().getNombreProd(),
                    sub));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL IVA INCLUIDO:         %8.2f €\n", total));
        sb.append(String.format("  Pago Efectivo:            %8.2f €\n", total));
        sb.append("----------------------------------------\n");
        sb.append("  ").append(emp.getProperty("empresa.pieTicket", "¡Gracias por su visita!")).append("\n");
        sb.append("========================================\n");

        javax.swing.JTextArea area = new javax.swing.JTextArea(sb.toString());
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area), "Factura Simplificada", javax.swing.JOptionPane.INFORMATION_MESSAGE);

        // 4. Limpiar tabla y total en TriniaPOS
        cargarComandaDeMesaActual();
    }

    private void abrirCajonPortamonedas() {
        String empleado = (sesionService != null && sesionService.getUsuarioActual() != null)
                ? sesionService.getUsuarioActual().getNombre()
                : "Usuario actual";

        // En un entorno con impresora ESC/POS conectada por puerto serie/USB se enviaría el comando:
        // byte[] comandoApertura = {0x1B, 0x70, 0x00, 0x19, (byte) 0xFA};
        java.awt.Toolkit.getDefaultToolkit().beep(); // Señal sonora de confirmación
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Impulso enviado: Cajón portamonedas abierto.\nRegistrado por: " + empleado,
                "Apertura de Cajón",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void imprimirPrecuentaActual() {
        if (comandaActual == null || lineasActuales.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay ningún ticket en pantalla para imprimir.");
            return;
        }

        java.util.Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new java.util.Properties();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        if (!emp.getProperty("empresa.razonSocial", "").isEmpty()) sb.append("  ").append(emp.getProperty("empresa.razonSocial")).append("\n");
        if (!emp.getProperty("empresa.cif", "").isEmpty()) sb.append("  NIF/CIF: ").append(emp.getProperty("empresa.cif")).append("\n");
        if (!emp.getProperty("empresa.direccion", "").isEmpty()) sb.append("  ").append(emp.getProperty("empresa.direccion")).append("\n");
        String cpPob = (emp.getProperty("empresa.cp", "") + " " + emp.getProperty("empresa.poblacion", "")).trim();
        if (!cpPob.isEmpty()) sb.append("  ").append(cpPob).append("\n");
        if (!emp.getProperty("empresa.telefono", "").isEmpty()) sb.append("  Tel: ").append(emp.getProperty("empresa.telefono")).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("        PRE-CUENTA / PROFORMA\n");
        sb.append("----------------------------------------\n");
        sb.append("Comanda Nº: ").append(comandaActual.getIdCom()).append("\n");
        sb.append("Fecha: ").append(java.time.LocalDateTime.now().format(fmt)).append("\n");
        if (mesaActual != null) {
            sb.append("Mesa: ").append(mesaActual.getZona()).append(" - ").append(mesaActual.getNombre()).append("\n");
        }
        if (sesionService != null && sesionService.getUsuarioActual() != null) {
            sb.append("Ha sido atendido por: ").append(sesionService.getUsuarioActual().getNombre()).append("\n");
        }
        sb.append("----------------------------------------\n");

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (com.trinia.backend.model.ListaComanda l : lineasActuales) {
            java.math.BigDecimal sub = l.getPrecioUnitario().multiply(l.getCantidad());
            total = total.add(sub);
            sb.append(String.format("%-4s %-22s %8.2f €\n",
                    l.getCantidad().stripTrailingZeros().toPlainString() + "x",
                    l.getProducto().getNombreProd(),
                    sub));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL A PAGAR (IVA INC.):   %8.2f €\n", total));
        sb.append("----------------------------------------\n");
        sb.append("  Documento no válido como factura\n");
        sb.append("  ").append(emp.getProperty("empresa.pieTicket", "¡Gracias por su visita!")).append("\n");
        sb.append("========================================\n");

        javax.swing.JTextArea area = new javax.swing.JTextArea(sb.toString());
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area), "Pre-cuenta / Proforma", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelPrincipal = new javax.swing.JPanel();
        panelOeste = new javax.swing.JPanel();
        btnCategoria1 = new javax.swing.JButton();
        btnCategoria2 = new javax.swing.JButton();
        labelCategoria1 = new javax.swing.JLabel();
        labelCategoria2 = new javax.swing.JLabel();
        btnCategoria3 = new javax.swing.JButton();
        btnCategoria4 = new javax.swing.JButton();
        labelCategoria3 = new javax.swing.JLabel();
        labelCategoria4 = new javax.swing.JLabel();
        btnCategoria5 = new javax.swing.JButton();
        btnCategoria6 = new javax.swing.JButton();
        labelCategoria5 = new javax.swing.JLabel();
        labelCategoria6 = new javax.swing.JLabel();
        btnCategoria7 = new javax.swing.JButton();
        btnCategoria8 = new javax.swing.JButton();
        labelCategoria7 = new javax.swing.JLabel();
        labelCategoria8 = new javax.swing.JLabel();
        btnCategoria9 = new javax.swing.JButton();
        btnCategoria10 = new javax.swing.JButton();
        labelCategoria9 = new javax.swing.JLabel();
        labelCategoria10 = new javax.swing.JLabel();
        btnCategoria11 = new javax.swing.JButton();
        btnCategoria12 = new javax.swing.JButton();
        labelCategoria11 = new javax.swing.JLabel();
        labelCategoria12 = new javax.swing.JLabel();
        btnCategoria13 = new javax.swing.JButton();
        btnCategoria14 = new javax.swing.JButton();
        labelCategoria13 = new javax.swing.JLabel();
        labelCategoria14 = new javax.swing.JLabel();
        btnCategoria15 = new javax.swing.JButton();
        btnCategoria16 = new javax.swing.JButton();
        labelCategoria15 = new javax.swing.JLabel();
        labelCategoria16 = new javax.swing.JLabel();
        panelCentro = new javax.swing.JPanel();
        panelNorte = new javax.swing.JPanel();
        panelListado = new javax.swing.JPanel();
        jPanelNorteLabels = new javax.swing.JPanel();
        labelZonaActual = new javax.swing.JLabel();
        labelUsuarioActual = new javax.swing.JLabel();
        jPanelNorteComanda = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableListaProductos = new javax.swing.JTable();
        labelTotal = new javax.swing.JLabel();
        panelNumerico = new javax.swing.JPanel();
        jPanelNumeros = new javax.swing.JPanel();
        jTextFieldNumeros = new javax.swing.JTextField();
        jPanelBotones = new javax.swing.JPanel();
        btnArriba = new javax.swing.JButton();
        btnSiete = new javax.swing.JButton();
        btnOcho = new javax.swing.JButton();
        btnNueve = new javax.swing.JButton();
        btnAbajo = new javax.swing.JButton();
        btnCuatro = new javax.swing.JButton();
        btnCinco = new javax.swing.JButton();
        btnSeis = new javax.swing.JButton();
        btnMas = new javax.swing.JButton();
        btnUno = new javax.swing.JButton();
        btnDos = new javax.swing.JButton();
        btnTres = new javax.swing.JButton();
        btnMenos = new javax.swing.JButton();
        btnCero = new javax.swing.JButton();
        btnComa = new javax.swing.JButton();
        btnBorrar = new javax.swing.JButton();
        panelSur = new javax.swing.JPanel();
        jLabelCategoria = new javax.swing.JLabel();
        panelGridProductos = new javax.swing.JPanel();
        btnProducto1 = new javax.swing.JButton();
        btnProducto2 = new javax.swing.JButton();
        btnProducto3 = new javax.swing.JButton();
        btnProducto4 = new javax.swing.JButton();
        btnProducto5 = new javax.swing.JButton();
        btnProducto6 = new javax.swing.JButton();
        btnProducto7 = new javax.swing.JButton();
        btnProducto8 = new javax.swing.JButton();
        btnProducto9 = new javax.swing.JButton();
        btnProducto10 = new javax.swing.JButton();
        btnProducto11 = new javax.swing.JButton();
        btnProducto12 = new javax.swing.JButton();
        labelProducto1 = new javax.swing.JLabel();
        labelProducto2 = new javax.swing.JLabel();
        labelProducto3 = new javax.swing.JLabel();
        labelProducto4 = new javax.swing.JLabel();
        labelProducto5 = new javax.swing.JLabel();
        labelProducto6 = new javax.swing.JLabel();
        labelProducto7 = new javax.swing.JLabel();
        labelProducto8 = new javax.swing.JLabel();
        labelProducto9 = new javax.swing.JLabel();
        labelProducto10 = new javax.swing.JLabel();
        labelProducto11 = new javax.swing.JLabel();
        labelProducto12 = new javax.swing.JLabel();
        btnProducto13 = new javax.swing.JButton();
        btnProducto14 = new javax.swing.JButton();
        btnProducto15 = new javax.swing.JButton();
        btnProducto16 = new javax.swing.JButton();
        btnProducto17 = new javax.swing.JButton();
        btnProducto18 = new javax.swing.JButton();
        btnProducto19 = new javax.swing.JButton();
        btnProducto20 = new javax.swing.JButton();
        btnProducto21 = new javax.swing.JButton();
        btnProducto22 = new javax.swing.JButton();
        btnProducto23 = new javax.swing.JButton();
        btnProducto24 = new javax.swing.JButton();
        labelProducto13 = new javax.swing.JLabel();
        labelProducto14 = new javax.swing.JLabel();
        labelProducto15 = new javax.swing.JLabel();
        labelProducto16 = new javax.swing.JLabel();
        labelProducto17 = new javax.swing.JLabel();
        labelProducto18 = new javax.swing.JLabel();
        labelProducto19 = new javax.swing.JLabel();
        labelProducto20 = new javax.swing.JLabel();
        labelProducto21 = new javax.swing.JLabel();
        labelProducto22 = new javax.swing.JLabel();
        labelProducto23 = new javax.swing.JLabel();
        labelProducto24 = new javax.swing.JLabel();
        btnProducto25 = new javax.swing.JButton();
        btnProducto26 = new javax.swing.JButton();
        btnProducto27 = new javax.swing.JButton();
        btnProducto28 = new javax.swing.JButton();
        btnProducto29 = new javax.swing.JButton();
        btnProducto30 = new javax.swing.JButton();
        btnProducto31 = new javax.swing.JButton();
        btnProducto32 = new javax.swing.JButton();
        btnProducto33 = new javax.swing.JButton();
        btnProducto34 = new javax.swing.JButton();
        btnProducto35 = new javax.swing.JButton();
        btnProducto36 = new javax.swing.JButton();
        labelProducto25 = new javax.swing.JLabel();
        labelProducto26 = new javax.swing.JLabel();
        labelProducto27 = new javax.swing.JLabel();
        labelProducto28 = new javax.swing.JLabel();
        labelProducto29 = new javax.swing.JLabel();
        labelProducto30 = new javax.swing.JLabel();
        labelProducto31 = new javax.swing.JLabel();
        labelProducto32 = new javax.swing.JLabel();
        labelProducto33 = new javax.swing.JLabel();
        labelProducto34 = new javax.swing.JLabel();
        labelProducto35 = new javax.swing.JLabel();
        labelProducto36 = new javax.swing.JLabel();
        panelEste = new javax.swing.JPanel();
        btnMesas = new javax.swing.JButton();
        btnBarra = new javax.swing.JButton();
        labelMesas = new javax.swing.JLabel();
        labelBarra = new javax.swing.JLabel();
        btnPrecio = new javax.swing.JButton();
        btnUsuario = new javax.swing.JButton();
        labelPrecio = new javax.swing.JLabel();
        labelUsuario = new javax.swing.JLabel();
        btnAnularLinea = new javax.swing.JButton();
        btnBorrarTiquet = new javax.swing.JButton();
        labelAnularLinea = new javax.swing.JLabel();
        labelBorrarTiquet = new javax.swing.JLabel();
        btnPedidoCocina = new javax.swing.JButton();
        btnComentarioCocina = new javax.swing.JButton();
        labelPedidoCocina = new javax.swing.JLabel();
        labelComentcocina = new javax.swing.JLabel();
        btnCobro = new javax.swing.JButton();
        btnAbrirCajon = new javax.swing.JButton();
        jLabelCobro = new javax.swing.JLabel();
        jLabelAbrirCajon = new javax.swing.JLabel();
        btnImprTiquet = new javax.swing.JButton();
        btnCerrarTiquet = new javax.swing.JButton();
        jLabelImpTiquet = new javax.swing.JLabel();
        jLabelCerrarTiquet = new javax.swing.JLabel();
        btnCierreCaja = new javax.swing.JButton();
        btnMasOpciones = new javax.swing.JButton();
        jLabelCierreCaja = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        btnPanelGestion = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        jLabelPanelGestiones = new javax.swing.JLabel();
        jLabelSalir = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1366, 768));

        panelPrincipal.setPreferredSize(new java.awt.Dimension(1024, 768));
        panelPrincipal.setLayout(new java.awt.BorderLayout(6, 6));

        panelOeste.setLayout(new java.awt.GridLayout(16, 2, 4, 4));

        btnCategoria1.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria1ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria1);

        btnCategoria2.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria2ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria2);

        labelCategoria1.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria1);

        labelCategoria2.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria2);

        btnCategoria3.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria3ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria3);

        btnCategoria4.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria4ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria4);

        labelCategoria3.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria3);

        labelCategoria4.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria4);

        btnCategoria5.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria5ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria5);

        btnCategoria6.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria6ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria6);

        labelCategoria5.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria5);

        labelCategoria6.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria6);

        btnCategoria7.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria7ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria7);

        btnCategoria8.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria8ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria8);

        labelCategoria7.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria7);

        labelCategoria8.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria8);

        btnCategoria9.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria9ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria9);

        btnCategoria10.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria10ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria10);

        labelCategoria9.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria9);

        labelCategoria10.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria10);

        btnCategoria11.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria11ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria11);

        btnCategoria12.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria12ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria12);

        labelCategoria11.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria11);

        labelCategoria12.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria12);

        btnCategoria13.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria13ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria13);

        btnCategoria14.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria14ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria14);

        labelCategoria13.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria13);

        labelCategoria14.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria14);

        btnCategoria15.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria15.setText("←");
        btnCategoria15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria15ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria15);

        btnCategoria16.setForeground(new java.awt.Color(248, 244, 233));
        btnCategoria16.setText("→");
        btnCategoria16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCategoria16ActionPerformed(evt);
            }
        });
        panelOeste.add(btnCategoria16);

        labelCategoria15.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria15);

        labelCategoria16.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelCategoria16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelOeste.add(labelCategoria16);

        panelPrincipal.add(panelOeste, java.awt.BorderLayout.WEST);

        panelCentro.setLayout(new java.awt.GridLayout(2, 1, 14, 14));

        panelNorte.setLayout(new java.awt.BorderLayout(6, 6));

        panelListado.setLayout(new java.awt.BorderLayout());

        jPanelNorteLabels.setLayout(new java.awt.BorderLayout());

        labelZonaActual.setText("Zona");
        jPanelNorteLabels.add(labelZonaActual, java.awt.BorderLayout.WEST);

        labelUsuarioActual.setText("Usuario");
        jPanelNorteLabels.add(labelUsuarioActual, java.awt.BorderLayout.EAST);

        panelListado.add(jPanelNorteLabels, java.awt.BorderLayout.NORTH);

        jPanelNorteComanda.setLayout(new java.awt.BorderLayout());

        tableListaProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "E", "C", "Ud.", "Descripción", "Precio", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tableListaProductos);

        jPanelNorteComanda.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        labelTotal.setText("Total de la cuenta");
        jPanelNorteComanda.add(labelTotal, java.awt.BorderLayout.SOUTH);

        panelListado.add(jPanelNorteComanda, java.awt.BorderLayout.SOUTH);

        panelNorte.add(panelListado, java.awt.BorderLayout.CENTER);

        panelNumerico.setLayout(new java.awt.BorderLayout());

        jTextFieldNumeros.setEditable(false);
        jTextFieldNumeros.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

        javax.swing.GroupLayout jPanelNumerosLayout = new javax.swing.GroupLayout(jPanelNumeros);
        jPanelNumeros.setLayout(jPanelNumerosLayout);
        jPanelNumerosLayout.setHorizontalGroup(
            jPanelNumerosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 110, Short.MAX_VALUE)
            .addGroup(jPanelNumerosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanelNumerosLayout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jTextFieldNumeros)
                    .addContainerGap()))
        );
        jPanelNumerosLayout.setVerticalGroup(
            jPanelNumerosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 79, Short.MAX_VALUE)
            .addGroup(jPanelNumerosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanelNumerosLayout.createSequentialGroup()
                    .addGap(27, 27, 27)
                    .addComponent(jTextFieldNumeros, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        panelNumerico.add(jPanelNumeros, java.awt.BorderLayout.NORTH);

        jPanelBotones.setLayout(new java.awt.GridLayout(4, 4, 6, 6));

        btnArriba.setForeground(new java.awt.Color(248, 244, 233));
        btnArriba.setText("↑");
        btnArriba.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnArribaActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnArriba);

        btnSiete.setForeground(new java.awt.Color(248, 244, 233));
        btnSiete.setText("7");
        btnSiete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSieteActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnSiete);

        btnOcho.setForeground(new java.awt.Color(248, 244, 233));
        btnOcho.setText("8");
        btnOcho.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOchoActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnOcho);

        btnNueve.setForeground(new java.awt.Color(248, 244, 233));
        btnNueve.setText("9");
        btnNueve.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNueveActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnNueve);

        btnAbajo.setForeground(new java.awt.Color(248, 244, 233));
        btnAbajo.setText("↓");
        btnAbajo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbajoActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnAbajo);

        btnCuatro.setForeground(new java.awt.Color(248, 244, 233));
        btnCuatro.setText("4");
        btnCuatro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCuatroActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnCuatro);

        btnCinco.setForeground(new java.awt.Color(248, 244, 233));
        btnCinco.setText("5");
        btnCinco.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCincoActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnCinco);

        btnSeis.setForeground(new java.awt.Color(248, 244, 233));
        btnSeis.setText("6");
        btnSeis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSeisActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnSeis);

        btnMas.setForeground(new java.awt.Color(248, 244, 233));
        btnMas.setText("+");
        btnMas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMasActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnMas);

        btnUno.setForeground(new java.awt.Color(248, 244, 233));
        btnUno.setText("1");
        btnUno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUnoActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnUno);

        btnDos.setForeground(new java.awt.Color(248, 244, 233));
        btnDos.setText("2");
        btnDos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDosActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnDos);

        btnTres.setForeground(new java.awt.Color(248, 244, 233));
        btnTres.setText("3");
        btnTres.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTresActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnTres);

        btnMenos.setForeground(new java.awt.Color(248, 244, 233));
        btnMenos.setText("-");
        btnMenos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenosActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnMenos);

        btnCero.setForeground(new java.awt.Color(248, 244, 233));
        btnCero.setText("0");
        btnCero.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCeroActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnCero);

        btnComa.setForeground(new java.awt.Color(248, 244, 233));
        btnComa.setText(",");
        btnComa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnComaActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnComa);

        btnBorrar.setForeground(new java.awt.Color(248, 244, 233));
        btnBorrar.setText("←");
        btnBorrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBorrarActionPerformed(evt);
            }
        });
        jPanelBotones.add(btnBorrar);

        panelNumerico.add(jPanelBotones, java.awt.BorderLayout.CENTER);

        panelNorte.add(panelNumerico, java.awt.BorderLayout.EAST);

        panelCentro.add(panelNorte);

        panelSur.setLayout(new java.awt.BorderLayout(8, 8));

        jLabelCategoria.setText("Categoria");
        panelSur.add(jLabelCategoria, java.awt.BorderLayout.NORTH);

        panelGridProductos.setLayout(new java.awt.GridLayout(3, 9, 4, 4));

        btnProducto1.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto1);

        btnProducto2.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto2);

        btnProducto3.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto3);

        btnProducto4.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto4);

        btnProducto5.setForeground(new java.awt.Color(248, 244, 233));
        btnProducto5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProducto5ActionPerformed(evt);
            }
        });
        panelGridProductos.add(btnProducto5);

        btnProducto6.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto6);

        btnProducto7.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto7);

        btnProducto8.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto8);

        btnProducto9.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto9);

        btnProducto10.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto10);

        btnProducto11.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto11);

        btnProducto12.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto12);

        labelProducto1.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto1);

        labelProducto2.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto2);

        labelProducto3.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto3);

        labelProducto4.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto4);

        labelProducto5.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto5);

        labelProducto6.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto6);

        labelProducto7.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto7);

        labelProducto8.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto8);

        labelProducto9.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto9);

        labelProducto10.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto10);

        labelProducto11.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto11);

        labelProducto12.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto12);

        btnProducto13.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto13);

        btnProducto14.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto14);

        btnProducto15.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto15);

        btnProducto16.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto16);

        btnProducto17.setForeground(new java.awt.Color(248, 244, 233));
        btnProducto17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProducto17ActionPerformed(evt);
            }
        });
        panelGridProductos.add(btnProducto17);

        btnProducto18.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto18);

        btnProducto19.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto19);

        btnProducto20.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto20);

        btnProducto21.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto21);

        btnProducto22.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto22);

        btnProducto23.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto23);

        btnProducto24.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto24);

        labelProducto13.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto13);

        labelProducto14.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto14);

        labelProducto15.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto15);

        labelProducto16.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto16);

        labelProducto17.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto17);

        labelProducto18.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto18);

        labelProducto19.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto19);

        labelProducto20.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto20);

        labelProducto21.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto21);

        labelProducto22.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto22);

        labelProducto23.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto23);

        labelProducto24.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto24.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto24);

        btnProducto25.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto25);

        btnProducto26.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto26);

        btnProducto27.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto27);

        btnProducto28.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto28);

        btnProducto29.setForeground(new java.awt.Color(248, 244, 233));
        btnProducto29.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProducto29ActionPerformed(evt);
            }
        });
        panelGridProductos.add(btnProducto29);

        btnProducto30.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto30);

        btnProducto31.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto31);

        btnProducto32.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto32);

        btnProducto33.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto33);

        btnProducto34.setForeground(new java.awt.Color(248, 244, 233));
        panelGridProductos.add(btnProducto34);

        btnProducto35.setForeground(new java.awt.Color(248, 244, 233));
        btnProducto35.setText("←");
        btnProducto35.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProducto35ActionPerformed(evt);
            }
        });
        panelGridProductos.add(btnProducto35);

        btnProducto36.setForeground(new java.awt.Color(248, 244, 233));
        btnProducto36.setText("→");
        btnProducto36.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProducto36ActionPerformed(evt);
            }
        });
        panelGridProductos.add(btnProducto36);

        labelProducto25.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto25.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto25);

        labelProducto26.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto26.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto26);

        labelProducto27.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto27.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto27);

        labelProducto28.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto28);

        labelProducto29.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto29.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto29);

        labelProducto30.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto30.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto30);

        labelProducto31.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto31.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto31);

        labelProducto32.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto32.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto32);

        labelProducto33.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto33.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto33);

        labelProducto34.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto34.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto34);

        labelProducto35.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto35.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto35);

        labelProducto36.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelProducto36.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelGridProductos.add(labelProducto36);

        panelSur.add(panelGridProductos, java.awt.BorderLayout.SOUTH);

        panelCentro.add(panelSur);

        panelPrincipal.add(panelCentro, java.awt.BorderLayout.CENTER);

        panelEste.setLayout(new java.awt.GridLayout(16, 2, 4, 4));

        btnMesas.setForeground(new java.awt.Color(248, 244, 233));
        btnMesas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMesasActionPerformed(evt);
            }
        });
        panelEste.add(btnMesas);

        btnBarra.setForeground(new java.awt.Color(248, 244, 233));
        btnBarra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBarraActionPerformed(evt);
            }
        });
        panelEste.add(btnBarra);

        labelMesas.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelMesas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMesas.setText("<html><center>MESAS Y<br>CUENTAS</center></html>");
        panelEste.add(labelMesas);

        labelBarra.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelBarra.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelBarra.setText("<html><center>BARRA<br>(C. RÁPIDA)</center></html>");
        panelEste.add(labelBarra);

        btnPrecio.setForeground(new java.awt.Color(248, 244, 233));
        btnPrecio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrecioActionPerformed(evt);
            }
        });
        panelEste.add(btnPrecio);

        btnUsuario.setForeground(new java.awt.Color(248, 244, 233));
        btnUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUsuarioActionPerformed(evt);
            }
        });
        panelEste.add(btnUsuario);

        labelPrecio.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelPrecio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelPrecio.setText("<html><center>PRECIO</center></html>");
        panelEste.add(labelPrecio);

        labelUsuario.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelUsuario.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelUsuario.setText("<html><center>CAMBIAR<br>USUARIO</center></html>");
        panelEste.add(labelUsuario);

        btnAnularLinea.setForeground(new java.awt.Color(248, 244, 233));
        btnAnularLinea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnularLineaActionPerformed(evt);
            }
        });
        panelEste.add(btnAnularLinea);

        btnBorrarTiquet.setForeground(new java.awt.Color(248, 244, 233));
        btnBorrarTiquet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBorrarTiquetActionPerformed(evt);
            }
        });
        panelEste.add(btnBorrarTiquet);

        labelAnularLinea.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelAnularLinea.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelAnularLinea.setText("<html><center>ANULAR LÍNEA</center></html>");
        panelEste.add(labelAnularLinea);

        labelBorrarTiquet.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelBorrarTiquet.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelBorrarTiquet.setText("<html><center>BORRAR<br>TICKET</center></html>");
        panelEste.add(labelBorrarTiquet);

        btnPedidoCocina.setForeground(new java.awt.Color(248, 244, 233));
        btnPedidoCocina.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPedidoCocinaActionPerformed(evt);
            }
        });
        panelEste.add(btnPedidoCocina);

        btnComentarioCocina.setForeground(new java.awt.Color(248, 244, 233));
        btnComentarioCocina.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnComentarioCocinaActionPerformed(evt);
            }
        });
        panelEste.add(btnComentarioCocina);

        labelPedidoCocina.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelPedidoCocina.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelPedidoCocina.setText("<html><center>PEDIDO A<br>COCINA</center></html>");
        panelEste.add(labelPedidoCocina);

        labelComentcocina.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelComentcocina.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelComentcocina.setText("<html><center>COMENTARIO<br>A COCINA</center></html>");
        panelEste.add(labelComentcocina);

        btnCobro.setForeground(new java.awt.Color(248, 244, 233));
        btnCobro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCobroActionPerformed(evt);
            }
        });
        panelEste.add(btnCobro);

        btnAbrirCajon.setForeground(new java.awt.Color(248, 244, 233));
        btnAbrirCajon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbrirCajonActionPerformed(evt);
            }
        });
        panelEste.add(btnAbrirCajon);

        jLabelCobro.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelCobro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelCobro.setText("<html><center>COBROS</center></html>");
        panelEste.add(jLabelCobro);

        jLabelAbrirCajon.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelAbrirCajon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelAbrirCajon.setText("<html><center>ABRIR CAJÓN<br>DE MONEDAS</center></html>");
        panelEste.add(jLabelAbrirCajon);

        btnImprTiquet.setForeground(new java.awt.Color(248, 244, 233));
        btnImprTiquet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImprTiquetActionPerformed(evt);
            }
        });
        panelEste.add(btnImprTiquet);

        btnCerrarTiquet.setForeground(new java.awt.Color(248, 244, 233));
        btnCerrarTiquet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarTiquetActionPerformed(evt);
            }
        });
        panelEste.add(btnCerrarTiquet);

        jLabelImpTiquet.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelImpTiquet.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelImpTiquet.setText("<html><center>IMPRIMIR<br>TICKET</center></html>");
        panelEste.add(jLabelImpTiquet);

        jLabelCerrarTiquet.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelCerrarTiquet.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelCerrarTiquet.setText("<html><center>CERRAR<br>TICKET</center></html>");
        panelEste.add(jLabelCerrarTiquet);

        btnCierreCaja.setForeground(new java.awt.Color(248, 244, 233));
        btnCierreCaja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCierreCajaActionPerformed(evt);
            }
        });
        panelEste.add(btnCierreCaja);

        btnMasOpciones.setForeground(new java.awt.Color(248, 244, 233));
        btnMasOpciones.setText("→");
        panelEste.add(btnMasOpciones);

        jLabelCierreCaja.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelCierreCaja.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelCierreCaja.setText("<html><center>CIERRE<br>DE CAJA</center></html>");
        panelEste.add(jLabelCierreCaja);

        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panelEste.add(jLabel13);

        btnPanelGestion.setForeground(new java.awt.Color(248, 244, 233));
        btnPanelGestion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPanelGestionActionPerformed(evt);
            }
        });
        panelEste.add(btnPanelGestion);

        btnSalir.setForeground(new java.awt.Color(248, 244, 233));
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });
        panelEste.add(btnSalir);

        jLabelPanelGestiones.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelPanelGestiones.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelPanelGestiones.setText("<html><center>PANEL DE<br>GESTIÓN</center></html>");
        panelEste.add(jLabelPanelGestiones);

        jLabelSalir.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelSalir.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelSalir.setText("<html><center>SALIR</center></html>");
        panelEste.add(jLabelSalir);

        panelPrincipal.add(panelEste, java.awt.BorderLayout.EAST);

        getContentPane().add(panelPrincipal, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBarraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBarraActionPerformed
        if (mesaRepository != null) {
            mesaRepository.findByZonaOrderByIdMesaAsc("Barra")
                    .stream()
                    .findFirst()
                    .ifPresent(this::seleccionarMesa);
        }
    }//GEN-LAST:event_btnBarraActionPerformed

    private void btnMesasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMesasActionPerformed
        if (selectorMesas != null) {
            String zonaActual = (mesaActual != null) ? mesaActual.getZona() : "Barra";
            com.trinia.backend.model.Mesa elegida = selectorMesas.abrirYSeleccionar(this, zonaActual);
            if (elegida != null) {
                seleccionarMesa(elegida);
            }
        }
    }//GEN-LAST:event_btnMesasActionPerformed

    private void btnProducto5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProducto5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnProducto5ActionPerformed

    private void btnCategoria1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria1ActionPerformed

    private void btnCategoria2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria2ActionPerformed

    private void btnCategoria3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria3ActionPerformed

    private void btnCategoria4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria4ActionPerformed

    private void btnCategoria5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria5ActionPerformed

    private void btnCategoria6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria6ActionPerformed

    private void btnCategoria7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria7ActionPerformed

    private void btnCategoria8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria8ActionPerformed

    private void btnCategoria9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria9ActionPerformed

    private void btnCategoria10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria10ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria10ActionPerformed

    private void btnCategoria11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria11ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria11ActionPerformed

    private void btnCategoria12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria12ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria12ActionPerformed

    private void btnCategoria13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria13ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria13ActionPerformed

    private void btnCategoria14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria14ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria14ActionPerformed

    private void btnCategoria15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria15ActionPerformed
        if (paginaCategorias > 0) {
            paginaCategorias--;
            pintarPaginaCategorias();
        }
    }//GEN-LAST:event_btnCategoria15ActionPerformed

    private void btnCategoria16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria16ActionPerformed
        if ((paginaCategorias + 1) * 14 < listaCategorias.size()) {
            paginaCategorias++;
            pintarPaginaCategorias();
        }
    }//GEN-LAST:event_btnCategoria16ActionPerformed

    private void btnProducto17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProducto17ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnProducto17ActionPerformed

    private void btnProducto29ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProducto29ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnProducto29ActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnSalirActionPerformed

    private void btnBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBorrarActionPerformed
        procesarTeclaVisor("BACK");
    }//GEN-LAST:event_btnBorrarActionPerformed

    private void btnPanelGestionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPanelGestionActionPerformed
        abrirPanelGestion();
    }//GEN-LAST:event_btnPanelGestionActionPerformed

    private void btnProducto35ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProducto35ActionPerformed
        if (paginaProductos > 0) {
            paginaProductos--;
            pintarPaginaProductos();
        }
    }//GEN-LAST:event_btnProducto35ActionPerformed

    private void btnProducto36ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProducto36ActionPerformed
        if ((paginaProductos + 1) * 34 < listaProductosCategoria.size()) {
            paginaProductos++;
            pintarPaginaProductos();
        }
    }//GEN-LAST:event_btnProducto36ActionPerformed

    private void btnUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsuarioActionPerformed
        if (selectorUsuarios != null) {
            com.trinia.backend.model.Usuario elegido = selectorUsuarios.abrirYSeleccionar(this);
            if (elegido != null) {
                sesionService.setUsuarioActual(elegido);
                labelUsuarioActual.setText(elegido.getNombre() + "   |   " + elegido.getRol());
            }
        }
    }//GEN-LAST:event_btnUsuarioActionPerformed

    private void btnArribaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnArribaActionPerformed
        procesarAccionTabla("ARRIBA");
    }//GEN-LAST:event_btnArribaActionPerformed

    private void btnCeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCeroActionPerformed
        procesarTeclaVisor("0");
    }//GEN-LAST:event_btnCeroActionPerformed

    private void btnUnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnoActionPerformed
        procesarTeclaVisor("1");
    }//GEN-LAST:event_btnUnoActionPerformed

    private void btnDosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDosActionPerformed
        procesarTeclaVisor("2");
    }//GEN-LAST:event_btnDosActionPerformed

    private void btnTresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTresActionPerformed
        procesarTeclaVisor("3");
    }//GEN-LAST:event_btnTresActionPerformed

    private void btnCuatroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCuatroActionPerformed
        procesarTeclaVisor("4");
    }//GEN-LAST:event_btnCuatroActionPerformed

    private void btnCincoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCincoActionPerformed
        procesarTeclaVisor("5");
    }//GEN-LAST:event_btnCincoActionPerformed

    private void btnSeisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSeisActionPerformed
        procesarTeclaVisor("6");
    }//GEN-LAST:event_btnSeisActionPerformed

    private void btnSieteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSieteActionPerformed
        procesarTeclaVisor("7");
    }//GEN-LAST:event_btnSieteActionPerformed

    private void btnOchoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOchoActionPerformed
        procesarTeclaVisor("8");
    }//GEN-LAST:event_btnOchoActionPerformed

    private void btnNueveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNueveActionPerformed
        procesarTeclaVisor("9");
    }//GEN-LAST:event_btnNueveActionPerformed

    private void btnComaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComaActionPerformed
        procesarTeclaVisor(",");
    }//GEN-LAST:event_btnComaActionPerformed

    private void btnAbajoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbajoActionPerformed
        procesarAccionTabla("ABAJO");
    }//GEN-LAST:event_btnAbajoActionPerformed

    private void btnMasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMasActionPerformed
        procesarAccionTabla("MAS");
    }//GEN-LAST:event_btnMasActionPerformed

    private void btnMenosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenosActionPerformed
        procesarAccionTabla("MENOS");
    }//GEN-LAST:event_btnMenosActionPerformed

    private void btnPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrecioActionPerformed
        cambiarPrecioLineaSeleccionada();
    }//GEN-LAST:event_btnPrecioActionPerformed

    private void btnAnularLineaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnularLineaActionPerformed
        anularLineaSeleccionada();
    }//GEN-LAST:event_btnAnularLineaActionPerformed

    private void btnBorrarTiquetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBorrarTiquetActionPerformed
        borrarTicketActual();
    }//GEN-LAST:event_btnBorrarTiquetActionPerformed

    private void btnComentarioCocinaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComentarioCocinaActionPerformed
        agregarComentarioCocina();
    }//GEN-LAST:event_btnComentarioCocinaActionPerformed

    private void btnPedidoCocinaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPedidoCocinaActionPerformed
        enviarPedidoACocina();
    }//GEN-LAST:event_btnPedidoCocinaActionPerformed

    private void btnCobroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCobroActionPerformed
        if (comandaActual == null || lineasActuales.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay ningún ticket activo para cobrar.");
            return;
        }
        if (ventanaCobros != null) {
            boolean cobrado = ventanaCobros.abrirYProcesarCobro(this, comandaActual, lineasActuales);
            if (cobrado) {
                // Refresca la tabla del ticket (quedará limpia porque la comanda pasó a COBRADA)
                cargarComandaDeMesaActual();
            }
        }
    }//GEN-LAST:event_btnCobroActionPerformed

    private void btnCerrarTiquetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarTiquetActionPerformed
        cerrarTicketRapidoEfectivo();
    }//GEN-LAST:event_btnCerrarTiquetActionPerformed

    private void btnCierreCajaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCierreCajaActionPerformed
        if (ventanaCierreCaja != null) {
            ventanaCierreCaja.abrirCierreTurnoActual(this);
        }
    }//GEN-LAST:event_btnCierreCajaActionPerformed

    private void btnImprTiquetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImprTiquetActionPerformed
        imprimirPrecuentaActual();
    }//GEN-LAST:event_btnImprTiquetActionPerformed

    private void btnAbrirCajonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbrirCajonActionPerformed
        abrirCajonPortamonedas();
    }//GEN-LAST:event_btnAbrirCajonActionPerformed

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
            java.util.logging.Logger.getLogger(TriniaPOS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TriniaPOS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TriniaPOS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TriniaPOS.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TriniaPOS().setVisible(true);
            }
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbajo;
    private javax.swing.JButton btnAbrirCajon;
    private javax.swing.JButton btnAnularLinea;
    private javax.swing.JButton btnArriba;
    private javax.swing.JButton btnBarra;
    private javax.swing.JButton btnBorrar;
    private javax.swing.JButton btnBorrarTiquet;
    private javax.swing.JButton btnCategoria1;
    private javax.swing.JButton btnCategoria10;
    private javax.swing.JButton btnCategoria11;
    private javax.swing.JButton btnCategoria12;
    private javax.swing.JButton btnCategoria13;
    private javax.swing.JButton btnCategoria14;
    private javax.swing.JButton btnCategoria15;
    private javax.swing.JButton btnCategoria16;
    private javax.swing.JButton btnCategoria2;
    private javax.swing.JButton btnCategoria3;
    private javax.swing.JButton btnCategoria4;
    private javax.swing.JButton btnCategoria5;
    private javax.swing.JButton btnCategoria6;
    private javax.swing.JButton btnCategoria7;
    private javax.swing.JButton btnCategoria8;
    private javax.swing.JButton btnCategoria9;
    private javax.swing.JButton btnCero;
    private javax.swing.JButton btnCerrarTiquet;
    private javax.swing.JButton btnCierreCaja;
    private javax.swing.JButton btnCinco;
    private javax.swing.JButton btnCobro;
    private javax.swing.JButton btnComa;
    private javax.swing.JButton btnComentarioCocina;
    private javax.swing.JButton btnCuatro;
    private javax.swing.JButton btnDos;
    private javax.swing.JButton btnImprTiquet;
    private javax.swing.JButton btnMas;
    private javax.swing.JButton btnMasOpciones;
    private javax.swing.JButton btnMenos;
    private javax.swing.JButton btnMesas;
    private javax.swing.JButton btnNueve;
    private javax.swing.JButton btnOcho;
    private javax.swing.JButton btnPanelGestion;
    private javax.swing.JButton btnPedidoCocina;
    private javax.swing.JButton btnPrecio;
    private javax.swing.JButton btnProducto1;
    private javax.swing.JButton btnProducto10;
    private javax.swing.JButton btnProducto11;
    private javax.swing.JButton btnProducto12;
    private javax.swing.JButton btnProducto13;
    private javax.swing.JButton btnProducto14;
    private javax.swing.JButton btnProducto15;
    private javax.swing.JButton btnProducto16;
    private javax.swing.JButton btnProducto17;
    private javax.swing.JButton btnProducto18;
    private javax.swing.JButton btnProducto19;
    private javax.swing.JButton btnProducto2;
    private javax.swing.JButton btnProducto20;
    private javax.swing.JButton btnProducto21;
    private javax.swing.JButton btnProducto22;
    private javax.swing.JButton btnProducto23;
    private javax.swing.JButton btnProducto24;
    private javax.swing.JButton btnProducto25;
    private javax.swing.JButton btnProducto26;
    private javax.swing.JButton btnProducto27;
    private javax.swing.JButton btnProducto28;
    private javax.swing.JButton btnProducto29;
    private javax.swing.JButton btnProducto3;
    private javax.swing.JButton btnProducto30;
    private javax.swing.JButton btnProducto31;
    private javax.swing.JButton btnProducto32;
    private javax.swing.JButton btnProducto33;
    private javax.swing.JButton btnProducto34;
    private javax.swing.JButton btnProducto35;
    private javax.swing.JButton btnProducto36;
    private javax.swing.JButton btnProducto4;
    private javax.swing.JButton btnProducto5;
    private javax.swing.JButton btnProducto6;
    private javax.swing.JButton btnProducto7;
    private javax.swing.JButton btnProducto8;
    private javax.swing.JButton btnProducto9;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnSeis;
    private javax.swing.JButton btnSiete;
    private javax.swing.JButton btnTres;
    private javax.swing.JButton btnUno;
    private javax.swing.JButton btnUsuario;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabelAbrirCajon;
    private javax.swing.JLabel jLabelCategoria;
    private javax.swing.JLabel jLabelCerrarTiquet;
    private javax.swing.JLabel jLabelCierreCaja;
    private javax.swing.JLabel jLabelCobro;
    private javax.swing.JLabel jLabelImpTiquet;
    private javax.swing.JLabel jLabelPanelGestiones;
    private javax.swing.JLabel jLabelSalir;
    private javax.swing.JPanel jPanelBotones;
    private javax.swing.JPanel jPanelNorteComanda;
    private javax.swing.JPanel jPanelNorteLabels;
    private javax.swing.JPanel jPanelNumeros;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextFieldNumeros;
    private javax.swing.JLabel labelAnularLinea;
    private javax.swing.JLabel labelBarra;
    private javax.swing.JLabel labelBorrarTiquet;
    private javax.swing.JLabel labelCategoria1;
    private javax.swing.JLabel labelCategoria10;
    private javax.swing.JLabel labelCategoria11;
    private javax.swing.JLabel labelCategoria12;
    private javax.swing.JLabel labelCategoria13;
    private javax.swing.JLabel labelCategoria14;
    private javax.swing.JLabel labelCategoria15;
    private javax.swing.JLabel labelCategoria16;
    private javax.swing.JLabel labelCategoria2;
    private javax.swing.JLabel labelCategoria3;
    private javax.swing.JLabel labelCategoria4;
    private javax.swing.JLabel labelCategoria5;
    private javax.swing.JLabel labelCategoria6;
    private javax.swing.JLabel labelCategoria7;
    private javax.swing.JLabel labelCategoria8;
    private javax.swing.JLabel labelCategoria9;
    private javax.swing.JLabel labelComentcocina;
    private javax.swing.JLabel labelMesas;
    private javax.swing.JLabel labelPedidoCocina;
    private javax.swing.JLabel labelPrecio;
    private javax.swing.JLabel labelProducto1;
    private javax.swing.JLabel labelProducto10;
    private javax.swing.JLabel labelProducto11;
    private javax.swing.JLabel labelProducto12;
    private javax.swing.JLabel labelProducto13;
    private javax.swing.JLabel labelProducto14;
    private javax.swing.JLabel labelProducto15;
    private javax.swing.JLabel labelProducto16;
    private javax.swing.JLabel labelProducto17;
    private javax.swing.JLabel labelProducto18;
    private javax.swing.JLabel labelProducto19;
    private javax.swing.JLabel labelProducto2;
    private javax.swing.JLabel labelProducto20;
    private javax.swing.JLabel labelProducto21;
    private javax.swing.JLabel labelProducto22;
    private javax.swing.JLabel labelProducto23;
    private javax.swing.JLabel labelProducto24;
    private javax.swing.JLabel labelProducto25;
    private javax.swing.JLabel labelProducto26;
    private javax.swing.JLabel labelProducto27;
    private javax.swing.JLabel labelProducto28;
    private javax.swing.JLabel labelProducto29;
    private javax.swing.JLabel labelProducto3;
    private javax.swing.JLabel labelProducto30;
    private javax.swing.JLabel labelProducto31;
    private javax.swing.JLabel labelProducto32;
    private javax.swing.JLabel labelProducto33;
    private javax.swing.JLabel labelProducto34;
    private javax.swing.JLabel labelProducto35;
    private javax.swing.JLabel labelProducto36;
    private javax.swing.JLabel labelProducto4;
    private javax.swing.JLabel labelProducto5;
    private javax.swing.JLabel labelProducto6;
    private javax.swing.JLabel labelProducto7;
    private javax.swing.JLabel labelProducto8;
    private javax.swing.JLabel labelProducto9;
    private javax.swing.JLabel labelTotal;
    private javax.swing.JLabel labelUsuario;
    private javax.swing.JLabel labelUsuarioActual;
    private javax.swing.JLabel labelZonaActual;
    private javax.swing.JPanel panelCentro;
    private javax.swing.JPanel panelEste;
    private javax.swing.JPanel panelGridProductos;
    private javax.swing.JPanel panelListado;
    private javax.swing.JPanel panelNorte;
    private javax.swing.JPanel panelNumerico;
    private javax.swing.JPanel panelOeste;
    private javax.swing.JPanel panelPrincipal;
    private javax.swing.JPanel panelSur;
    private javax.swing.JTable tableListaProductos;
    // End of variables declaration//GEN-END:variables
}
