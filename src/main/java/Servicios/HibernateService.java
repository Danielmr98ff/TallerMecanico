package com.cesur.taller.service;

import com.cesur.taller.config.HibernateUtil;
import com.cesur.taller.model.Cita;
import com.cesur.taller.model.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HibernateService {

    public Cliente guardarClienteConCitas(Cliente cliente, List<Cita> citas) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (citas != null) {
                for (Cita cita : citas) {
                    cliente.addCita(cita);
                }
            }
            em.persist(cliente);
            tx.commit();
            return cliente;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Cliente> buscarFichaCompleta(Long clienteId) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Cliente> resultados = em.createQuery(
                            "SELECT DISTINCT c FROM Cliente c LEFT JOIN FETCH c.citas WHERE c.id = :id",
                            Cliente.class)
                    .setParameter("id", clienteId)
                    .getResultList();
            return resultados.stream().findFirst();
        } finally {
            em.close();
        }
    }

    public void moverCita(Long citaId, Long nuevoClienteId) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Cita cita = em.find(Cita.class, citaId);
            if (cita == null) {
                throw new IllegalArgumentException("No existe la cita con id: " + citaId);
            }
            Cliente destino = em.find(Cliente.class, nuevoClienteId);
            if (destino == null) {
                throw new IllegalArgumentException("No existe el cliente de destino con id: " + nuevoClienteId);
            }

            Cliente origen = cita.getCliente();
            if (origen != null && !origen.getId().equals(destino.getId())) {
                origen.removeCita(cita);
            }
            destino.addCita(cita);

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Cita> citasCaras(BigDecimal importeMinimo) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT ci FROM Cita ci JOIN FETCH ci.cliente c WHERE ci.importe > :minimo ORDER BY ci.importe DESC",
                            Cita.class)
                    .setParameter("minimo", importeMinimo)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}