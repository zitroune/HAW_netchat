import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class MessageTest {

    private ObjectMapper objectMapper;
    private String textMessageJson = "{\"HEADER\":{\"MSG_TYPE\":0,\"TTL\":16,\"SIZE\":40,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":3232235522,\"SENDER_PORT\":8080,\"DESTINATION_PORT\":9090,\"CHECKSUM\":0},\"BODY\":{\"TEXT\":\"Hallo, dies ist eine Beispielnachricht.\",\"MSG_ID\":0}}";

    private String routingInformationJson = "{\"HEADER\":{\"MSG_TYPE\":1,\"TTL\":1,\"SIZE\":39,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":3232235522,\"SENDER_PORT\":8080,\"DESTINATION_PORT\":9090,\"CHECKSUM\":0},\"BODY\":{\"ROUTING_TABLE\":[{\"DESTINATION\":3232236032,\"NETMASK\":4294967040,\"GATEWAY\":3232236034,\"HOP_COUNT\":2},{\"DESTINATION\":167772160,\"NETMASK\":4278190080,\"GATEWAY\":3232236035,\"HOP_COUNT\":3},{\"DESTINATION\":2886729728,\"NETMASK\":4293918720,\"GATEWAY\":3232236036,\"HOP_COUNT\":1}]}}";

    private String acknowledgeJson = "{\"HEADER\":{\"MSG_TYPE\":2,\"TTL\":16,\"SIZE\":1,\"SENDER_IP\":3232235522,\"DESTINATION_IP\":3232235521,\"SENDER_PORT\":9090,\"DESTINATION_PORT\":8080,\"CHECKSUM\":0},\"BODY\":{\"MSG_ID\":0}}";

    private String notAcknowledgeJson = "{\"HEADER\":{\"MSG_TYPE\":3,\"TTL\":16,\"SIZE\":2,\"SENDER_IP\":3232235522,\"DESTINATION_IP\":3232235521,\"SENDER_PORT\":9090,\"DESTINATION_PORT\":8080,\"CHECKSUM\":0},\"BODY\":{\"MSG_ID\":0,\"ERROR_CODE\":0}}";


    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @AfterEach
    void tearDown() {
        objectMapper = null;
    }

    @Test
    public void testTextJsonToMessage() throws JsonProcessingException {
        IMessage message = Message.deserializeJson(textMessageJson);
        assertEquals(textMessageJson, message.toJSONString());
    }

    /*@Test
    public void testRoutingInformationJsonToMessage() throws JsonProcessingException {
        IMessage message = Message.deserializeJson(routingInformationJson);
        assertEquals(routingInformationJson, message.toJSONString());
    }*/

    @Test
    public void testAcknowledgeJsonToMessage() throws JsonProcessingException {
        IMessage message = Message.deserializeJson(acknowledgeJson);
        assertEquals(acknowledgeJson, message.toJSONString());
    }

    @Test
    public void testNotAcknowledgeJsonToMessage() throws JsonProcessingException {
        IMessage message = Message.deserializeJson(notAcknowledgeJson);
        assertEquals(notAcknowledgeJson, message.toJSONString());
    }

    @Test
    public void testMessageIDIncrement() throws JsonProcessingException {
        IMessage message01 = Message.deserializeJson(textMessageJson);
        IMessage message02 = Message.deserializeJson(acknowledgeJson);
        assertNotEquals(message01.getID(), message02.getID());
    }

    @Test
    public void testGetPayloadValue() throws JsonProcessingException {
        IMessage message = Message.deserializeJson(textMessageJson);
        TextPayload payload = (TextPayload) message.getPayload();
        assertEquals("Hallo, dies ist eine Beispielnachricht.", payload.getText());

    }
}
