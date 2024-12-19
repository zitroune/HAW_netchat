package fachwert.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.context.annotation.Primary;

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
    @JsonIgnore
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false)
    private long destination;

    @Column(nullable = false)
    private long gateway;

    @Column(nullable = false)
    private int hopCount; // hops

    // Custom constructor ohne ID
    public Route(long destination, long gateway, int hopCount) {
        this.destination = destination;
        this.gateway = gateway;
        this.hopCount = hopCount;
    }
}