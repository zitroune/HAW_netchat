package repository;

import entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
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
    List<Route> findByDestination(InetAddress destination);
}

