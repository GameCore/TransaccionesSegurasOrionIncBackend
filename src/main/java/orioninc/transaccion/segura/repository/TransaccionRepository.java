package orioninc.transaccion.segura.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import orioninc.transaccion.segura.entity.Transaccion;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    @Transactional
    @Modifying
    @Query("UPDATE Transaccion t SET t.estatus = :nuevoEstatus WHERE t.id = :id AND t.referencia = :referencia AND t.estatus = 'Aprobada'")
    int cancelarTransaccion(
            @Param("id") Long id,
            @Param("referencia") String referencia,
            @Param("nuevoEstatus") String nuevoEstatus
    );
}
