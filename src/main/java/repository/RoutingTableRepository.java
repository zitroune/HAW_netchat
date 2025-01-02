package repository;

import fachwert.entity.Route;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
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
    @Transactional(readOnly = true)
    List<Route> findByDestination(InetAddress destination);

    /**
     * Gibt alle Routen zu einem bestimmten Gateway zurück.
     */
    @Transactional(readOnly = true)
    List<Route> findByGateway(InetAddress gateway);

    @Transactional
    Route findGatewayByDestination(InetAddress destination);

    @Transactional(readOnly = true)
    @Query("SELECT r FROM Route r WHERE r.destination IN (" +
            "SELECT DISTINCT sub.destination FROM Route sub" +
            ")")
    List<Route> findAllUniqueDestinations();

    @Query("SELECT r.destination AS destination, MIN(r.hopCount) AS hopCount, MIN(r.gateway) AS gateway FROM Route r GROUP BY r.destination")
    List<Object[]> findDistinctRoutes();



    @Modifying
    @Transactional
    @Query("DELETE FROM Route r WHERE r.gateway = :gateway")
    void deleteByGateway(@Param("gateway") InetAddress gateway);
    @Transactional(readOnly = true)
    @Query("SELECT DISTINCT r.gateway FROM Route r")
    List<InetAddress> findDistinctGateways();

    @Transactional(readOnly = true)
    @Query("SELECT DISTINCT r.gateway FROM Route r WHERE r.hopCount = 1")
    List<InetAddress> findNeighbours();

    @Transactional(readOnly = true)
    @Query("SELECT DISTINCT r.destination FROM Route r")
    List<InetAddress> findDistinctDestinations();

    @Transactional
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN TRUE ELSE FALSE END " +
            "FROM Route r WHERE r.destination = ?1 AND r.hopCount < ?2")
    boolean existsByDestinationAndHopCountLessThan(InetAddress destination, int hopCount);

    @Transactional
    @Modifying
    @Query("DELETE FROM Route r WHERE r.destination = ?1 AND r.hopCount > ?2")
    void deleteByDestinationAndHopCountGreaterThan(InetAddress destination, int hopCount);
}

