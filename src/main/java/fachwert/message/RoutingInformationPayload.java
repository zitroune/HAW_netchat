package fachwert.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fachwert.entity.Route;
import fachwert.message.IPayload;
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
    public Long getMsgID() {
        return -1L;
    }
}
