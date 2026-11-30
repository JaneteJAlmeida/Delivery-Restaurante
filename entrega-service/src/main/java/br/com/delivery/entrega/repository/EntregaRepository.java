package br.com.delivery.entrega.repository;

import br.com.delivery.entrega.entity.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {
}
