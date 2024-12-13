package fachwert;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import entity.Route;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class RoutingInformationPayload implements IPayload {

    @JsonProperty("ROUTING_TABLE")
    List<Route> routingTable;

    /**
     * @return
     */
    @Override
    @JsonIgnore
    public long getMsgID() {
        return -1;
    }
}
