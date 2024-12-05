package material;

import fachwert.Route;
import lombok.NonNull;

import java.net.InetAddress;
import java.util.List;
import java.util.Map;

public interface RoutingTableRepository {
    /**
     * Aktualisiert die Routing-Tabelle basierend auf einer anderen Tabelle.
     */
    void update(RoutingTableRepository other);

    /**
     * Gibt die Tabelle als Liste von Routen zurück.
     */
    Map<InetAddress, List<Route>> getTableData();

    /**
     * Sucht die schnellste Route zu einer gegebenen IClient-Adresse.
     */
    Route getFastestRouteToClient(InetAddress clientAddress);

    /**
     * Serialisiert die Tabelle in JSON-Format.
     */
    String toJSONString();

    void update(@NonNull RoutingTableRepository other, InetAddress srcClient);
}

