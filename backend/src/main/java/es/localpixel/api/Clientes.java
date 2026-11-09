package es.localpixel.api;

import es.localpixel.modelo.Cliente;

import org.springframework.data.jpa.repository.JpaRepository;

interface Clientes extends JpaRepository<Cliente, Integer> {}
