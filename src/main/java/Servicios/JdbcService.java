package com.cesur.taller.service;

import com.cesur.taller.config.DbConfig;
import com.cesur.taller.model.Cita;
import com.cesur.taller.model.Cliente;
import com.cesur.taller.model.TipoCliente;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    public int importarClientes(List<Cliente> clientes) throws SQLException {
        String sqlExiste = """
                SELECT id FROM cliente
                WHERE nombre = ? AND persona_contacto = ?
                """;
        String sqlInsertCliente = """
                INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        String sqlInsertCita = """
                INSERT INTO cita (fecha, motivo, importe, cliente_id)
                VALUES (?, ?, ?, ?)
                """;

        int insertados = 0;

        try (Connection conn = DbConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (Cliente cliente : clientes) {
                    Long idExistente = null;
                    try (PreparedStatement psExiste = conn.prepareStatement(sqlExiste)) {
                        psExiste.setString(1, cliente.getNombre());
                        psExiste.setString(2, cliente.getPersonaContacto());
                        try (ResultSet rs = psExiste.executeQuery()) {
                            if (rs.next()) {
                                idExistente = rs.getLong("id");
                            }
                        }
                    }

                    if (idExistente == null) {
                        long nuevoId;
                        try (PreparedStatement psInsert = conn.prepareStatement(
                                sqlInsertCliente, Statement.RETURN_GENERATED_KEYS)) {
                            psInsert.setString(1, cliente.getNombre());

                            TipoCliente tipo = cliente.getTipo() != null ? cliente.getTipo() : TipoCliente.PARTICULAR;
                            psInsert.setString(2, tipo.name());

                            if (cliente.getFechaAlta() != null) {
                                psInsert.setDate(3, Date.valueOf(cliente.getFechaAlta()));
                            } else {
                                psInsert.setNull(3, Types.DATE);
                            }

                            psInsert.setString(4, cliente.getPersonaContacto());

                            if (cliente.getTelefonoContacto() != null) {
                                psInsert.setString(5, cliente.getTelefonoContacto());
                            } else {
                                psInsert.setNull(5, Types.VARCHAR);
                            }

                            if (cliente.getUltimaCita() != null) {
                                psInsert.setDate(6, Date.valueOf(cliente.getUltimaCita()));
                            } else {
                                psInsert.setNull(6, Types.DATE);
                            }

                            psInsert.executeUpdate();

                            try (ResultSet keys = psInsert.getGeneratedKeys()) {
                                if (!keys.next()) {
                                    throw new SQLException("No se obtuvo el ID generado para el cliente: " + cliente.getNombre());
                                }
                                nuevoId = keys.getLong(1);
                            }
                        }

                        if (cliente.getCitas() != null) {
                            try (PreparedStatement psCita = conn.prepareStatement(sqlInsertCita)) {
                                for (Cita cita : cliente.getCitas()) {
                                    psCita.setDate(1, Date.valueOf(cita.getFecha()));
                                    psCita.setString(2, cita.getMotivo());
                                    psCita.setBigDecimal(3, cita.getImporte());
                                    psCita.setLong(4, nuevoId);
                                    psCita.addBatch();
                                }
                                psCita.executeBatch();
                            }
                        }
                        insertados++;
                    }
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return insertados;
    }

    public void registrarCita(long clienteId, LocalDate fecha, String motivo, BigDecimal importe) throws SQLException {
        String sqlExisteCliente = "SELECT id FROM cliente WHERE id = ?";
        String sqlInsertCita = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";
        String sqlUpdateCliente = "UPDATE cliente SET ultima_cita = ? WHERE id = ?";

        try (Connection conn = DbConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psCheck = conn.prepareStatement(sqlExisteCliente)) {
                    psCheck.setLong(1, clienteId);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe el cliente con id: " + clienteId);
                        }
                    }
                }

                try (PreparedStatement psCita = conn.prepareStatement(sqlInsertCita)) {
                    psCita.setDate(1, Date.valueOf(fecha));
                    psCita.setString(2, motivo);
                    psCita.setBigDecimal(3, importe);
                    psCita.setLong(4, clienteId);
                    psCita.executeUpdate();
                }

                try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateCliente)) {
                    psUpdate.setDate(1, Date.valueOf(fecha));
                    psUpdate.setLong(2, clienteId);
                    psUpdate.executeUpdate();
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Map<Long, BigDecimal> facturacionPorCliente() throws SQLException {
        String sql = """
                SELECT c.id AS cliente_id, COALESCE(SUM(ci.importe), 0) AS total_facturado
                FROM cliente c
                LEFT JOIN cita ci ON ci.cliente_id = c.id
                GROUP BY c.id
                ORDER BY c.id
                """;

        Map<Long, BigDecimal> resultado = new LinkedHashMap<>();
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getLong("cliente_id"), rs.getBigDecimal("total_facturado"));
            }
        }
        return resultado;
    }
}