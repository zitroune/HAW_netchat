package entity;

import lombok.*;
import jakarta.persistence.*;
import material.Chat;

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
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private InetAddress address;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int index;

    // Custom constructor ohne ID
    public User(InetAddress address, String name, int index) {
        this.address = address;
        this.name = name;
        this.index = index;
    }
}