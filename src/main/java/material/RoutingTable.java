package material;

import fachwert.Route;

import java.net.InetAddress;
import java.util.List;
import java.util.Map;

public interface RoutingTable {
    /**
     * Aktualisiert die Routing-Tabelle basierend auf einer anderen Tabelle.
     */
    void update(RoutingTable other);

    /**
     * Gibt die Tabelle als Liste von Routen zurück.
     */
    Map<InetAddress, List<Route>> getTableData();

    /**
     * Sucht die schnellste Route zu einer gegebenen Client-Adresse.
     */
    Route getFastestRouteToClient(InetAddress clientAddress);

    /**
     * Serialisiert die Tabelle in JSON-Format.
     */
    String toJSONString();
}

