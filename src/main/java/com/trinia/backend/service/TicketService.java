package com.trinia.backend.service;

import com.trinia.backend.config.EmpresaConfigService;
import com.trinia.backend.config.SesionService;
import com.trinia.backend.model.Cobro;
import com.trinia.backend.model.Comanda;
import com.trinia.backend.model.ListaComanda;
import com.trinia.backend.model.Mesa;
import com.trinia.backend.repository.CobroRepository;
import com.trinia.backend.repository.ComandaRepository;
import com.trinia.backend.repository.ListaComandaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Service
public class TicketService {

    private final CobroRepository cobroRepository;
    private final ComandaRepository comandaRepository;
    private final ListaComandaRepository listaComandaRepository;
    private final EmpresaConfigService empresaConfigService;
    private final SesionService sesionService;

    public TicketService(CobroRepository cobroRepository,
                         ComandaRepository comandaRepository,
                         ListaComandaRepository listaComandaRepository,
                         EmpresaConfigService empresaConfigService,
                         SesionService sesionService) {
        this.cobroRepository = cobroRepository;
        this.comandaRepository = comandaRepository;
        this.listaComandaRepository = listaComandaRepository;
        this.empresaConfigService = empresaConfigService;
        this.sesionService = sesionService;
    }

    @Transactional
    public String cobrarTicketRapidoEfectivo(Comanda comanda, List<ListaComanda> lineas) {
        BigDecimal total = BigDecimal.ZERO;
        for (ListaComanda l : lineas) {
            total = total.add(l.getPrecioUnitario().multiply(l.getCantidad()));
        }

        List<Object[]> pagoUnico = new ArrayList<>();
        pagoUnico.add(new Object[]{"Efectivo", total});
        return procesarCobroDetallado(comanda, lineas, total, pagoUnico, BigDecimal.ZERO);
    }

    @Transactional
    public String procesarCobroDetallado(Comanda comanda,
                                         List<ListaComanda> lineas,
                                         BigDecimal totalCuenta,
                                         List<Object[]> pagos,
                                         BigDecimal cambioDevolver) {
        LocalDateTime ahora = LocalDateTime.now();

        // 1. Guardar cada pago en MySQL
        for (Object[] pago : pagos) {
            Cobro cobro = new Cobro();
            cobro.setComanda(comanda);
            cobro.setMetodo((String) pago[0]);
            cobro.setImporte((BigDecimal) pago[1]);
            cobroRepository.save(cobro);
        }

        // 2. Cerrar la comanda
        comanda.setEstado("COBRADA");
        comanda.setFechaCobro(ahora);
        if (sesionService != null && sesionService.getUsuarioActual() != null) {
            comanda.setUsuario(sesionService.getUsuarioActual());
        }
        comandaRepository.save(comanda);

        // 3. Devolver el ticket formateado
        return generarTextoFacturaSimplificada(comanda, lineas, totalCuenta, pagos, cambioDevolver, ahora);
    }

    public String obtenerCopiaFactura(Comanda com) {
        List<ListaComanda> lineas = listaComandaRepository.findByComandaIdComOrderByIdDetalleAsc(com.getIdCom());
        List<Cobro> cobros = cobroRepository.findByComandaIdCom(com.getIdCom());

        BigDecimal total = BigDecimal.ZERO;
        for (ListaComanda l : lineas) {
            total = total.add(l.getPrecioUnitario().multiply(l.getCantidad()));
        }

        List<Object[]> pagos = new ArrayList<>();
        for (Cobro c : cobros) {
            pagos.add(new Object[]{c.getMetodo(), c.getImporte()});
        }

        LocalDateTime fecha = (com.getFechaCobro() != null) ? com.getFechaCobro() : LocalDateTime.now();
        String ticket = generarTextoFacturaSimplificada(com, lineas, total, pagos, BigDecimal.ZERO, fecha);

        return ticket.replace("Ticket Nº:", "COPIA FACTURA SIMPLIFICADA Nº:");
    }

    public String generarTextoFacturaSimplificada(Comanda comanda,
                                                  List<ListaComanda> lineas,
                                                  BigDecimal totalCuenta,
                                                  List<Object[]> pagos,
                                                  BigDecimal cambioDevolver,
                                                  LocalDateTime fechaHora) {
        Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new Properties();
        StringBuilder sb = new StringBuilder();

        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        if (!emp.getProperty("empresa.razonSocial", "").isEmpty()) {
            sb.append("  ").append(emp.getProperty("empresa.razonSocial")).append("\n");
        }
        if (!emp.getProperty("empresa.cif", "").isEmpty()) {
            sb.append("  NIF/CIF: ").append(emp.getProperty("empresa.cif")).append("\n");
        }
        if (!emp.getProperty("empresa.direccion", "").isEmpty()) {
            sb.append("  ").append(emp.getProperty("empresa.direccion")).append("\n");
        }
        String cpPob = (emp.getProperty("empresa.cp", "") + " " + emp.getProperty("empresa.poblacion", "")).trim();
        if (!cpPob.isEmpty()) {
            sb.append("  ").append(cpPob).append("\n");
        }
        if (!emp.getProperty("empresa.telefono", "").isEmpty()) {
            sb.append("  Tel: ").append(emp.getProperty("empresa.telefono")).append("\n");
        }

        sb.append("----------------------------------------\n");
        sb.append("Ticket Nº: ").append(comanda.getIdCom()).append("\n");
        sb.append("Fecha: ").append(fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        if (comanda.getMesa() != null) {
            sb.append("Mesa: ").append(comanda.getMesa().getZona()).append(" - ").append(comanda.getMesa().getNombre()).append("\n");
        }
        if (comanda.getUsuario() != null) {
            sb.append("Ha sido atendido por: ").append(comanda.getUsuario().getNombre()).append("\n");
        }

        sb.append("----------------------------------------\n");
        for (ListaComanda l : lineas) {
            BigDecimal sub = l.getPrecioUnitario().multiply(l.getCantidad());
            sb.append(String.format("%-4s %-22s %8.2f €\n",
                    l.getCantidad().stripTrailingZeros().toPlainString() + "x",
                    l.getProducto().getNombreProd(),
                    sub));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL IVA INCLUIDO:         %8.2f €\n", totalCuenta));
        for (Object[] pago : pagos) {
            sb.append(String.format("  Pago %-15s      %8.2f €\n", pago[0] + ":", (BigDecimal) pago[1]));
        }
        if (cambioDevolver.compareTo(BigDecimal.ZERO) > 0) {
            sb.append(String.format("  Cambio devuelto:          %8.2f €\n", cambioDevolver));
        }
        sb.append("----------------------------------------\n");
        sb.append("  ").append(emp.getProperty("empresa.pieTicket", "¡Gracias por su visita!")).append("\n");
        sb.append("========================================\n");

        return sb.toString();
    }
    
        public String generarTextoPrecuenta(Comanda comanda, Mesa mesa, List<ListaComanda> lineas) {
        Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new Properties();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        if (!emp.getProperty("empresa.razonSocial", "").isEmpty()) {
            sb.append("  ").append(emp.getProperty("empresa.razonSocial")).append("\n");
        }
        if (!emp.getProperty("empresa.cif", "").isEmpty()) {
            sb.append("  NIF/CIF: ").append(emp.getProperty("empresa.cif")).append("\n");
        }
        if (!emp.getProperty("empresa.direccion", "").isEmpty()) {
            sb.append("  ").append(emp.getProperty("empresa.direccion")).append("\n");
        }
        String cpPob = (emp.getProperty("empresa.cp", "") + " " + emp.getProperty("empresa.poblacion", "")).trim();
        if (!cpPob.isEmpty()) {
            sb.append("  ").append(cpPob).append("\n");
        }
        if (!emp.getProperty("empresa.telefono", "").isEmpty()) {
            sb.append("  Tel: ").append(emp.getProperty("empresa.telefono")).append("\n");
        }
        sb.append("----------------------------------------\n");
        sb.append("        PRE-CUENTA / PROFORMA\n");
        sb.append("----------------------------------------\n");
        sb.append("Comanda Nº: ").append(comanda.getIdCom()).append("\n");
        sb.append("Fecha: ").append(LocalDateTime.now().format(fmt)).append("\n");
        if (mesa != null) {
            sb.append("Mesa: ").append(mesa.getZona()).append(" - ").append(mesa.getNombre()).append("\n");
        }
        if (sesionService != null && sesionService.getUsuarioActual() != null) {
            sb.append("Ha sido atendido por: ").append(sesionService.getUsuarioActual().getNombre()).append("\n");
        }
        sb.append("----------------------------------------\n");

        BigDecimal total = BigDecimal.ZERO;
        for (ListaComanda l : lineas) {
            BigDecimal sub = l.getPrecioUnitario().multiply(l.getCantidad());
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

        return sb.toString();
    }
}

