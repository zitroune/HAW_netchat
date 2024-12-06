package entity;

import lombok.*;
import jakarta.persistence.*;
import java.net.InetAddress;

/**
 * Entity Route for RoutingTable Database
 * Columns: id, netMask, destination, hopCount, gateway
 **/
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int netMask;

    @Column(nullable = false)
    private InetAddress destination;

    @Column(nullable = false)
    private int hopCount; // hops

    @Column(nullable = false)
    private InetAddress gateway;
}