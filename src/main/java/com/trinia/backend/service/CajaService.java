package com.trinia.backend.service;

import com.trinia.backend.config.EmpresaConfigService;
import com.trinia.backend.config.SesionService;
import com.trinia.backend.model.CierreCaja;
import com.trinia.backend.model.Cobro;
import com.trinia.backend.model.Usuario;
import com.trinia.backend.repository.CierreCajaRepository;
import com.trinia.backend.repository.CobroRepository;
import com.trinia.backend.repository.ComandaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

@Service
public class CajaService {

    public record ResumenTurno(
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            boolean tieneCierrePrevio,
            BigDecimal efectivo,
            BigDecimal tarjeta,
            BigDecimal bizum,
            BigDecimal totalRecaudado
    ) {}

    private final CierreCajaRepository cierreCajaRepository;
    private final CobroRepository cobroRepository;
    private final ComandaRepository comandaRepository;
    private final SesionService sesionService;
    private final EmpresaConfigService empresaConfigService;

    public CajaService(CierreCajaRepository cierreCajaRepository,
                       CobroRepository cobroRepository,
                       ComandaRepository comandaRepository,
                       SesionService sesionService,
                       EmpresaConfigService empresaConfigService) {
        this.cierreCajaRepository = cierreCajaRepository;
        this.cobroRepository = cobroRepository;
        this.comandaRepository = comandaRepository;
        this.sesionService = sesionService;
        this.empresaConfigService = empresaConfigService;
    }

    public long contarMesasAbiertas() {
        return comandaRepository.findByEstado("ABIERTA").size();
    }

    public ResumenTurno calcularResumenTurnoActual() {
        Optional<CierreCaja> ultimoCierre = cierreCajaRepository.findTopByOrderByFechaCierreDesc();
        LocalDateTime fechaInicio = ultimoCierre.map(CierreCaja::getFechaCierre)
                .orElse(LocalDateTime.of(2000, 1, 1, 0, 0));
        LocalDateTime ahora = LocalDateTime.now();

        BigDecimal efectivo = BigDecimal.ZERO;
        BigDecimal tarjeta = BigDecimal.ZERO;
        BigDecimal bizum = BigDecimal.ZERO;

        List<Cobro> cobros = cobroRepository.findCobrosEntreFechas(fechaInicio, ahora);
        for (Cobro c : cobros) {
            if ("Efectivo".equalsIgnoreCase(c.getMetodo())) {
                efectivo = efectivo.add(c.getImporte());
            } else if ("Tarjeta".equalsIgnoreCase(c.getMetodo())) {
                tarjeta = tarjeta.add(c.getImporte());
            } else if ("Bizum".equalsIgnoreCase(c.getMetodo())) {
                bizum = bizum.add(c.getImporte());
            }
        }

        BigDecimal total = efectivo.add(tarjeta).add(bizum);
        return new ResumenTurno(fechaInicio, ahora, ultimoCierre.isPresent(), efectivo, tarjeta, bizum, total);
    }

    @Transactional
    public String registrarCierreZ(ResumenTurno resumen, BigDecimal efectivoContado) {
        LocalDateTime ahora = LocalDateTime.now();
        Usuario usuario = (sesionService != null) ? sesionService.getUsuarioActual() : null;

        // 1. Guardar marca de cierre en MySQL
        CierreCaja cierre = new CierreCaja();
        cierre.setUsuario(usuario);
        cierre.setFechaCierre(ahora);
        cierre.setEfectivoContado(efectivoContado);
        cierreCajaRepository.save(cierre);

        // 2. Generar informe impreso de Cierre Z
        BigDecimal descuadre = efectivoContado.subtract(resumen.efectivo());
        Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new Properties();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        sb.append("            INFORME CIERRE Z\n");
        sb.append("========================================\n");
        sb.append("Fecha cierre: ").append(ahora.format(fmt)).append("\n");
        if (usuario != null) {
            sb.append("Responsable:  ").append(usuario.getNombre()).append("\n");
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Efectivo (Sistema):         %8.2f €\n", resumen.efectivo()));
        sb.append(String.format("Tarjeta:                    %8.2f €\n", resumen.tarjeta()));
        sb.append(String.format("Bizum:                      %8.2f €\n", resumen.bizum()));
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL RECAUDADO:            %8.2f €\n", resumen.totalRecaudado()));
        sb.append(String.format("Efectivo en cajón:          %8.2f €\n", efectivoContado));
        sb.append(String.format("Descuadre:                  %+8.2f €\n", descuadre));
        sb.append("========================================\n");

        return sb.toString();
    }
    
    public ResumenTurno calcularResumenEntreFechas(LocalDateTime inicio, LocalDateTime fin, boolean tieneCierrePrevio) {
        BigDecimal efectivo = BigDecimal.ZERO;
        BigDecimal tarjeta = BigDecimal.ZERO;
        BigDecimal bizum = BigDecimal.ZERO;

        List<Cobro> cobros = cobroRepository.findCobrosEntreFechas(inicio, fin);
        for (Cobro c : cobros) {
            if ("Efectivo".equalsIgnoreCase(c.getMetodo())) {
                efectivo = efectivo.add(c.getImporte());
            } else if ("Tarjeta".equalsIgnoreCase(c.getMetodo())) {
                tarjeta = tarjeta.add(c.getImporte());
            } else if ("Bizum".equalsIgnoreCase(c.getMetodo())) {
                bizum = bizum.add(c.getImporte());
            }
        }

        BigDecimal total = efectivo.add(tarjeta).add(bizum);
        return new ResumenTurno(inicio, fin, tieneCierrePrevio, efectivo, tarjeta, bizum, total);
    }

    public String generarCopiaInformeZ(CierreCaja cierre, ResumenTurno resumen) {
        BigDecimal contado = cierre.getEfectivoContado();
        BigDecimal descuadre = contado.subtract(resumen.efectivo());
        Properties emp = (empresaConfigService != null) ? empresaConfigService.cargarDatos() : new Properties();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  ").append(emp.getProperty("empresa.nombreComercial", "TRINIA POS").toUpperCase()).append("\n");
        sb.append("        COPIA INFORME CIERRE Z #").append(cierre.getIdCierre()).append("\n");
        sb.append("========================================\n");
        sb.append("Fecha cierre: ").append(cierre.getFechaCierre().format(fmt)).append("\n");
        if (cierre.getUsuario() != null) {
            sb.append("Responsable:  ").append(cierre.getUsuario().getNombre()).append("\n");
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Efectivo (Sistema):         %8.2f €\n", resumen.efectivo()));
        sb.append(String.format("Tarjeta:                    %8.2f €\n", resumen.tarjeta()));
        sb.append(String.format("Bizum:                      %8.2f €\n", resumen.bizum()));
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL RECAUDADO:            %8.2f €\n", resumen.totalRecaudado()));
        sb.append(String.format("Efectivo en cajón:          %8.2f €\n", contado));
        sb.append(String.format("Descuadre:                  %+8.2f €\n", descuadre));
        sb.append("========================================\n");

        return sb.toString();
    }
}