/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.trinia.backend.pos;

/**
 * 
 * @author Francisco José Tomé Cañada
 */

import org.springframework.stereotype.Component;

@Component
public class TriniaPOS extends javax.swing.JFrame {
@org.springframework.beans.factory.annotation.Autowired
private PanelGestion panelGestion;

    /**
     * Creates new form TriniaPOS
     */
    public TriniaPOS() {
        // Quita la barra superior y los bordes de la ventana (DEBE ir antes de initComponents)
        setUndecorated(true);
        initComponents();

        // Centrar la ventana
        setLocationRelativeTo(null);
        
        // Margen general de 12px arriba, izquierda, abajo y derecha respecto a los bordes del monitor
        panelPrincipal.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        
        configurarPanelesLateralesCuadrados();
        
        escalarFuentesProporcionalmente();
        aplicarColorFondoPorDefecto();
        cargarIconosFijos();
        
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
        panelGestion.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        panelGestion.setVisible(true);
        panelGestion.toFront();
    } else {
        // Respaldo por si ejecutas TriniaPOS.main() directamente sin Spring
        new PanelGestion().setVisible(true);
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



    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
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
        btnBarra = new javax.swing.JButton();
        btnMesas = new javax.swing.JButton();
        labelBarra = new javax.swing.JLabel();
        labelMesas = new javax.swing.JLabel();
        btnUsuario = new javax.swing.JButton();
        btnPrecio = new javax.swing.JButton();
        labelUsuario = new javax.swing.JLabel();
        labelPrecio = new javax.swing.JLabel();
        btnBorrarTiquet = new javax.swing.JButton();
        btnAnularLinea = new javax.swing.JButton();
        labelBorrarTiquet = new javax.swing.JLabel();
        labelAnularLinea = new javax.swing.JLabel();
        btnComentarioCocina = new javax.swing.JButton();
        btnPedidoCocina = new javax.swing.JButton();
        labelComentcocina = new javax.swing.JLabel();
        labelPedidoCocina = new javax.swing.JLabel();
        btnAbrirCajon = new javax.swing.JButton();
        btnCobro = new javax.swing.JButton();
        jLabelAbrirCajon = new javax.swing.JLabel();
        jLabelCobro = new javax.swing.JLabel();
        btnCerrarTiquet = new javax.swing.JButton();
        btnImprTiquet = new javax.swing.JButton();
        jLabelCerrarTiquet = new javax.swing.JLabel();
        jLabelImpTiquet = new javax.swing.JLabel();
        btnModificar = new javax.swing.JButton();
        btnMasOpciones = new javax.swing.JButton();
        jLabelModificar = new javax.swing.JLabel();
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
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tableListaProductos);

        jPanelNorteComanda.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        labelTotal.setText("Total de la cuenta");
        jPanelNorteComanda.add(labelTotal, java.awt.BorderLayout.SOUTH);

        panelListado.add(jPanelNorteComanda, java.awt.BorderLayout.SOUTH);

        panelNorte.add(panelListado, java.awt.BorderLayout.CENTER);

        panelNumerico.setLayout(new java.awt.BorderLayout());

        jTextFieldNumeros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextFieldNumerosActionPerformed(evt);
            }
        });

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
        jPanelBotones.add(btnArriba);

        btnSiete.setForeground(new java.awt.Color(248, 244, 233));
        btnSiete.setText("7");
        jPanelBotones.add(btnSiete);

        btnOcho.setForeground(new java.awt.Color(248, 244, 233));
        btnOcho.setText("8");
        jPanelBotones.add(btnOcho);

        btnNueve.setForeground(new java.awt.Color(248, 244, 233));
        btnNueve.setText("9");
        jPanelBotones.add(btnNueve);

        btnAbajo.setForeground(new java.awt.Color(248, 244, 233));
        btnAbajo.setText("↓");
        jPanelBotones.add(btnAbajo);

        btnCuatro.setForeground(new java.awt.Color(248, 244, 233));
        btnCuatro.setText("4");
        jPanelBotones.add(btnCuatro);

        btnCinco.setForeground(new java.awt.Color(248, 244, 233));
        btnCinco.setText("5");
        jPanelBotones.add(btnCinco);

        btnSeis.setForeground(new java.awt.Color(248, 244, 233));
        btnSeis.setText("6");
        jPanelBotones.add(btnSeis);

        btnMas.setForeground(new java.awt.Color(248, 244, 233));
        btnMas.setText("+");
        jPanelBotones.add(btnMas);

        btnUno.setForeground(new java.awt.Color(248, 244, 233));
        btnUno.setText("1");
        jPanelBotones.add(btnUno);

        btnDos.setForeground(new java.awt.Color(248, 244, 233));
        btnDos.setText("2");
        jPanelBotones.add(btnDos);

        btnTres.setForeground(new java.awt.Color(248, 244, 233));
        btnTres.setText("3");
        jPanelBotones.add(btnTres);

        btnMenos.setForeground(new java.awt.Color(248, 244, 233));
        btnMenos.setText("-");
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
        panelGridProductos.add(btnProducto35);

        btnProducto36.setForeground(new java.awt.Color(248, 244, 233));
        btnProducto36.setText("→");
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

        btnBarra.setForeground(new java.awt.Color(248, 244, 233));
        btnBarra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBarraActionPerformed(evt);
            }
        });
        panelEste.add(btnBarra);

        btnMesas.setForeground(new java.awt.Color(248, 244, 233));
        btnMesas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMesasActionPerformed(evt);
            }
        });
        panelEste.add(btnMesas);

        labelBarra.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelBarra.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelBarra.setText("<html><center>BARRA<br>(C. RÁPIDA)</center></html>");
        panelEste.add(labelBarra);

        labelMesas.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelMesas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMesas.setText("<html><center>MESAS Y<br>CUENTAS</center></html>");
        panelEste.add(labelMesas);

        btnUsuario.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnUsuario);

        btnPrecio.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnPrecio);

        labelUsuario.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelUsuario.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelUsuario.setText("<html><center>CAMBIAR<br>USUARIO</center></html>");
        panelEste.add(labelUsuario);

        labelPrecio.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelPrecio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelPrecio.setText("<html><center>PRECIO</center></html>");
        panelEste.add(labelPrecio);

        btnBorrarTiquet.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnBorrarTiquet);

        btnAnularLinea.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnAnularLinea);

        labelBorrarTiquet.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelBorrarTiquet.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelBorrarTiquet.setText("<html><center>BORRAR<br>TICKET</center></html>");
        panelEste.add(labelBorrarTiquet);

        labelAnularLinea.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelAnularLinea.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelAnularLinea.setText("<html><center>ANULAR LÍNEA</center></html>");
        panelEste.add(labelAnularLinea);

        btnComentarioCocina.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnComentarioCocina);

        btnPedidoCocina.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnPedidoCocina);

        labelComentcocina.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelComentcocina.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelComentcocina.setText("<html><center>COMENTARIO<br>A COCINA</center></html>");
        panelEste.add(labelComentcocina);

        labelPedidoCocina.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        labelPedidoCocina.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelPedidoCocina.setText("<html><center>PEDIDO A<br>COCINA</center></html>");
        panelEste.add(labelPedidoCocina);

        btnAbrirCajon.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnAbrirCajon);

        btnCobro.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnCobro);

        jLabelAbrirCajon.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelAbrirCajon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelAbrirCajon.setText("<html><center>ABRIR CAJÓN<br>DE MONEDAS</center></html>");
        panelEste.add(jLabelAbrirCajon);

        jLabelCobro.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelCobro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelCobro.setText("<html><center>COBROS</center></html>");
        panelEste.add(jLabelCobro);

        btnCerrarTiquet.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnCerrarTiquet);

        btnImprTiquet.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnImprTiquet);

        jLabelCerrarTiquet.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelCerrarTiquet.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelCerrarTiquet.setText("<html><center>CERRAR<br>TICKET</center></html>");
        panelEste.add(jLabelCerrarTiquet);

        jLabelImpTiquet.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelImpTiquet.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelImpTiquet.setText("<html><center>IMPRIMIR<br>TICKET</center></html>");
        panelEste.add(jLabelImpTiquet);

        btnModificar.setForeground(new java.awt.Color(248, 244, 233));
        panelEste.add(btnModificar);

        btnMasOpciones.setForeground(new java.awt.Color(248, 244, 233));
        btnMasOpciones.setText("→");
        panelEste.add(btnMasOpciones);

        jLabelModificar.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jLabelModificar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelModificar.setText("<html><center>MODIFICAR<br>MENÚ / COMB</center></html>");
        panelEste.add(jLabelModificar);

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
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBarraActionPerformed

    private void jTextFieldNumerosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextFieldNumerosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextFieldNumerosActionPerformed

    private void btnMesasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMesasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMesasActionPerformed

    private void btnCeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCeroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCeroActionPerformed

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
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCategoria15ActionPerformed

    private void btnCategoria16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCategoria16ActionPerformed
        // TODO add your handling code here:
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
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBorrarActionPerformed

    private void btnPanelGestionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPanelGestionActionPerformed
        abrirPanelGestion();
    }//GEN-LAST:event_btnPanelGestionActionPerformed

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
    private javax.swing.JButton btnModificar;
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
    private javax.swing.JLabel jLabelCobro;
    private javax.swing.JLabel jLabelImpTiquet;
    private javax.swing.JLabel jLabelModificar;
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
