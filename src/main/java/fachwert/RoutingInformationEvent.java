package fachwert;

import com.fasterxml.jackson.annotation.JsonProperty;
import entity.Route;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class RoutingInformationEvent implements IEvent, IPayload {

    @JsonProperty("ROUTING_TABLE")
    List<Route> routingTable;
}
