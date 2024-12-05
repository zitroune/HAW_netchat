package fachwert;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public class Route {
    private byte[] gateway;
    private int hopCount;


}
