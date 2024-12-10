package entity;

import lombok.*;
import jakarta.persistence.*;
import java.net.InetAddress;

/**
 * Entity Route for RoutingTable Database
 * Columns: id, destination, netMask, hopCount, gateway
 **/
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private InetAddress destination;

    @Column(nullable = false)
    private int netMask;

    @Column(nullable = false)
    private InetAddress gateway;

    @Column(nullable = false)
    private int hopCount; // hops

    // Custom constructor ohne ID
    public Route(InetAddress destination, int netMask, InetAddress gateway, int hopCount) {
        this.destination = destination;
        this.netMask = netMask;
        this.gateway = gateway;
        this.hopCount = hopCount;
    }
}