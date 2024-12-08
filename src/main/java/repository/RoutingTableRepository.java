package repository;

import entity.Route;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.net.InetAddress;
import java.util.List;

/**
 * RoutingTableRepository, Database for RoutingTable
 * Entities: Routes (Route)
 * Primary Key: id (Long)
 **/
@Repository
public interface RoutingTableRepository extends JpaRepository<Route, Long> {
    /**
     * Gibt alle Routen zu einer bestimmten Zieladresse zurück.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Route> findByDestination(InetAddress destination);

    /**
     * Gibt alle Routen zu einem bestimmten Gateway zurück.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Route> findByGateway(InetAddress gateway);

    @Modifying
    @Query("DELETE FROM Route r WHERE r.gateway = :gateway")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    void deleteByGateway(@Param("gateway") InetAddress gateway);

    @Query("SELECT DISTINCT r.gateway FROM Route r")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<InetAddress> findDistinctGateways();

    @Query("SELECT DISTINCT r.destination FROM Route r")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<InetAddress> findDistinctDestinations();
}

