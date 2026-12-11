package com.cesur.taller;

import com.cesur.taller.config.HibernateUtil;
import com.cesur.taller.model.Cita;
import com.cesur.taller.model.Cliente;
import com.cesur.taller.model.TipoCliente;
import com.cesur.taller.service.FicherosService;
import com.cesur.taller.service.HibernateService;
import com.cesur.taller.service.JdbcService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();
        JdbcService jdbcService = new JdbcService();
        HibernateService hibernateService = new HibernateService();

        try {
            System.out.println("--- H1: leerClientes ---");
            List<Cliente> clientes = ficherosService.leerClientes("src/main/resources/clientes.json");
            System.out.println("Clientes cargados desde JSON: " + clientes.size());

            System.out.println("\n--- H2: generarAgenda ---");
            LocalDate fechaAgenda = LocalDate.of(2026, 2, 18);
            Path agendaGenerada = ficherosService.generarAgenda(clientes, fechaAgenda, "salida/agenda.txt");
            System.out.println("Agenda generada en: " + agendaGenerada.toAbsolutePath());

            System.out.println("\n--- H3: importarClientes ---");
            int insertadosPrimera = jdbcService.importarClientes(clientes);
            int insertadosSegunda = jdbcService.importarClientes(clientes);
            System.out.println("Insertados 1ª vez: " + insertadosPrimera + " | Insertados 2ª vez: " + insertadosSegunda);

            System.out.println("\n--- H4: registrarCita ---");
            jdbcService.registrarCita(1L, LocalDate.of(2026, 6, 1), "Cambio de aceite y filtros", new BigDecimal("95.50"));
            System.out.println("Cita registrada para el cliente 1.");

            System.out.println("\n--- H5: facturacionPorCliente ---");
            Map<Long, BigDecimal> facturacion = jdbcService.facturacionPorCliente();
            facturacion.forEach((id, total) -> System.out.println("Cliente ID " + id + " -> Total: " + total + " €"));

            System.out.println("\n--- H6: guardarClienteConCitas ---");
            Cliente nuevoCliente = new Cliente(
                    "Talleres Sur SL",
                    TipoCliente.EMPRESA,
                    LocalDate.of(2026, 6, 1),
                    "Laura Gómez",
                    "611223344",
                    LocalDate.of(2026, 6, 5)
            );
            Cita c1 = new Cita(LocalDate.of(2026, 6, 5), "Revisión frenos", new BigDecimal("210.00"));
            Cita c2 = new Cita(LocalDate.of(2026, 6, 12), "Alineación dirección", new BigDecimal("65.00"));
            Cliente guardado = hibernateService.guardarClienteConCitas(nuevoCliente, List.of(c1, c2));
            System.out.println("Cliente guardado con ID: " + guardado.getId());

            System.out.println("\n--- H7: buscarFichaCompleta ---");
            hibernateService.buscarFichaCompleta(guardado.getId()).ifPresentOrElse(
                    cli -> {
                        System.out.println("Ficha: " + cli.getNombre() + " (" + cli.getPersonaContacto() + ") - Citas: " + cli.getCitas().size());
                        cli.getCitas().forEach(ci -> System.out.println("  * " + ci.getFecha() + " | " + ci.getMotivo() + " | " + ci.getImporte() + " €"));
                    },
                    () -> System.out.println("Cliente no encontrado.")
            );

            System.out.println("\n--- H8: moverCita ---");
            if (!guardado.getCitas().isEmpty()) {
                Long citaAMoverId = guardado.getCitas().get(0).getId();
                hibernateService.moverCita(citaAMoverId, 1L);
                System.out.println("Cita ID " + citaAMoverId + " movida al cliente ID 1.");
            }

            System.out.println("\n--- H9: citasCaras ---");
            List<Cita> caras = hibernateService.citasCaras(new BigDecimal("100.00"));
            for (Cita cita : caras) {
                System.out.println(cita.getFecha() + " | " + cita.getMotivo() + " | " + cita.getImporte() + " € | Cliente: "
                        + cita.getCliente().getNombre() + " | Contacto: " + cita.getCliente().getPersonaContacto());
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            HibernateUtil.close();
        }
    }
}