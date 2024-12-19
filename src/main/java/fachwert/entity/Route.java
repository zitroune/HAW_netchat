package fachwert.entity;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.context.annotation.Primary;
import werkzeug.InetAddressHelper;

import java.net.InetAddress;
import java.net.UnknownHostException;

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
    @JsonIgnore // Ignoriere den Lombok-Getter/Setter
    private InetAddress destination;

    @Column(nullable = false)
    @JsonIgnore // Ignoriere den Lombok-Getter/Setter
    private InetAddress gateway;

    // Custom getter for "DESTINATION"
    @JsonGetter("DESTINATION")
    public long getDestinationAsInt() {
        return InetAddressHelper.InetAddressToLong(destination);
    }

    // Custom getter for "GATEWAY"
    @JsonGetter("GATEWAY")
    public long getGatewayAsInt() {
        return InetAddressHelper.InetAddressToLong(gateway);
    }

    @Column(nullable = false)
    @JsonProperty("HOP_COUNT")
    private int hopCount; // hops

    // Custom setter for "DESTINATION"
    @JsonSetter("DESTINATION")
    public void setDestinationFromInt(long destination) throws UnknownHostException {
        this.destination = InetAddressHelper.longToInetAddress(destination);
    }

    // Custom setter for "GATEWAY"
    @JsonSetter("GATEWAY")
    public void setGatewayFromInt(long gateway) throws UnknownHostException {
        this.gateway = InetAddressHelper.longToInetAddress(gateway);
    }

    // Custom constructor ohne ID
    public Route(InetAddress destination, InetAddress gateway, int hopCount) {
        this.destination = destination;
        this.gateway = gateway;
        this.hopCount = hopCount;
    }
}