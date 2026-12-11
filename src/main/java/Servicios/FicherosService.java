package com.cesur.taller.service;

import com.cesur.taller.model.Cita;
import com.cesur.taller.model.Cliente;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class FicherosService {

    private final ObjectMapper objectMapper;

    public FicherosService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public List<Cliente> leerClientes(String rutaJson) throws IOException {
        File archivo = new File(rutaJson);
        if (!archivo.exists()) {
            throw new IOException("No se ha encontrado el fichero JSON en: " + rutaJson);
        }
        List<Cliente> clientes = objectMapper.readValue(archivo, new TypeReference<List<Cliente>>() {});
        for (Cliente cliente : clientes) {
            if (cliente.getCitas() != null) {
                for (Cita cita : cliente.getCitas()) {
                    cita.setCliente(cliente);
                }
            }
        }
        return clientes;
    }

    public Path generarAgenda(List<Cliente> clientes, LocalDate fecha, String rutaSalida) throws IOException {
        record EntradaAgenda(String nombreCliente, String motivo) {}

        List<EntradaAgenda> citasDelDia = clientes.stream()
                .filter(c -> c.getCitas() != null)
                .flatMap(c -> c.getCitas().stream()
                        .filter(cita -> fecha.equals(cita.getFecha()))
                        .map(cita -> new EntradaAgenda(c.getNombre(), cita.getMotivo())))
                .sorted(Comparator.comparing(EntradaAgenda::nombreCliente, String.CASE_INSENSITIVE_ORDER))
                .toList();

        Path salida = Path.of(rutaSalida);
        if (salida.getParent() != null) {
            Files.createDirectories(salida.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(salida, StandardCharsets.UTF_8)) {
            writer.write("=== AGENDA DEL DÍA " + fecha + " ===");
            writer.newLine();
            if (citasDelDia.isEmpty()) {
                writer.write("No hay citas programadas para la fecha " + fecha + ".");
                writer.newLine();
            } else {
                for (EntradaAgenda entrada : citasDelDia) {
                    writer.write("Cliente: " + entrada.nombreCliente() + " | Motivo: " + entrada.motivo());
                    writer.newLine();
                }
            }
        }
        return salida;
    }
}