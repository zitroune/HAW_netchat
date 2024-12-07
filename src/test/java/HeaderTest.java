import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.Header;
import fachwert.IMessageHeader;
import fachwert.MessageType;
import org.junit.jupiter.api.Test;
import service.Serializer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HeaderTest {

    @Test
    public void testHeaderByteStreamConstructor() {
        byte msgType = MessageType.TEXT.toByte();
        byte[] ttl = Serializer.byteToBytes((byte) 16);
        byte[] size = Serializer.shortToBytes((short) 40);
        byte[] senderIp = Serializer.longToIntBytes(3232235521L);
        byte[] destinationIP = Serializer.longToIntBytes(3232235522L);
        byte[] senderPort = Serializer.shortToBytes((short) 9090);
        byte[] destinationPort = Serializer.shortToBytes((short) 9090);
        byte[] checksum = Serializer.longToBytes(0L);

        byte[] byteStream = new byte[]{msgType,
                                        ttl[0],
                                        size[0], size[1],
                                        senderIp[0], senderIp[1], senderIp[2], senderIp[3],
                                        destinationIP[0], destinationIP[1], destinationIP[2], destinationIP[3],
                                        senderPort[0], senderPort[1], destinationPort[0], destinationPort[1],
                                        checksum[0], checksum[1], checksum[2], checksum[3]
        };
        Header header = new Header(byteStream);

        assertEquals(header.getMsgType(), MessageType.TEXT);
        assertEquals(header.getTtl(), (byte) 16);
        assertEquals(header.getSize(), 40);
        assertEquals(header.getSenderIP(), 3232235521L);
        assertEquals(header.getDestinationIP(), 3232235522L);
        assertEquals(header.getSenderPort(), 9090);
        assertEquals(header.getDestinationPort(), 9090);
        assertEquals(header.getChecksum(), 0L);
    }

    @Test
    void testHeaderAllArgsConstructor() {
        Header header = new Header(MessageType.TEXT, (short)16, 40, 3232235521L, 3232235522L, 9090, 9090, 0L);

        assertEquals(header.getMsgType(), MessageType.TEXT);
        assertEquals(header.getTtl(), (short) 16);
        assertEquals(header.getSize(), 40);
        assertEquals(header.getSenderIP(), 3232235521L);
        assertEquals(header.getDestinationIP(), 3232235522L);
        assertEquals(header.getSenderPort(), 9090);
        assertEquals(header.getDestinationPort(), 9090);
        assertEquals(header.getChecksum(), 0L);
    }

    @Test
    void testHeaderToJSONString() throws JsonProcessingException {
        Header header = new Header(MessageType.TEXT, (short)16, 40, 3232235521L, 3232235522L, 9090, 9090, 0L);
        String headerJsonStr = header.toJSONString();
        ObjectMapper mapper = new ObjectMapper();
        String normalizedExpected = mapper.writeValueAsString(mapper.readTree("{\n" +
                "        \"MSG_TYPE\" : 0,\n" +
                "        \"TTL\" : 16,\n" +
                "        \"SIZE\" : 40,\n" +
                "        \"SENDER_IP\" : 3232235521,\n" +
                "        \"DESTINATION_IP\" : 3232235522,\n" +
                "        \"SENDER_PORT\" : 9090,\n" +
                "        \"DESTINATION_PORT\" : 9090,\n" +
                "        \"CHECKSUM\" : 0\n" +
                "    }"));
        String normalizedActual = mapper.writeValueAsString(mapper.readTree(headerJsonStr));
        assertEquals(normalizedExpected, normalizedActual);
    }

    @Test
    void testJSONStringToHeader() throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonHeader = objectMapper.writeValueAsString(objectMapper.readTree("{\n" +
                "        \"MSG_TYPE\" : 0,\n" +
                "        \"TTL\" : 17,\n" +
                "        \"SIZE\" : 40,\n" +
                "        \"SENDER_IP\" : 3232235521,\n" +
                "        \"DESTINATION_IP\" : 3232235522,\n" +
                "        \"SENDER_PORT\" : 9090,\n" +
                "        \"DESTINATION_PORT\" : 9090,\n" +
                "        \"CHECKSUM\" : 0\n" +
                "    }"));

        try {
            Header header = objectMapper.readValue(jsonHeader, Header.class);
            assertEquals(header.getMsgType(), MessageType.TEXT);
            assertEquals(header.getTtl(), (short) 17);
            assertEquals(header.getSize(), 40);
            assertEquals(header.getSenderIP(), 3232235521L);
            assertEquals(header.getDestinationIP(), 3232235522L);
            assertEquals(header.getSenderPort(), 9090);
            assertEquals(header.getDestinationPort(), 9090);
            assertEquals(header.getChecksum(), 0L);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testIMessageHeaderToJson() throws JsonProcessingException {
        IMessageHeader header = new Header(MessageType.TEXT, (short)16, 40, 3232235521L, 3232235522L, 9090, 9090, 0L);
        String headerJsonStr = header.toJSONString();
        ObjectMapper mapper = new ObjectMapper();
        String normalizedExpected = mapper.writeValueAsString(mapper.readTree("{\n" +
                "        \"MSG_TYPE\" : 0,\n" +
                "        \"TTL\" : 16,\n" +
                "        \"SIZE\" : 40,\n" +
                "        \"SENDER_IP\" : 3232235521,\n" +
                "        \"DESTINATION_IP\" : 3232235522,\n" +
                "        \"SENDER_PORT\" : 9090,\n" +
                "        \"DESTINATION_PORT\" : 9090,\n" +
                "        \"CHECKSUM\" : 0\n" +
                "    }"));
        String normalizedActual = mapper.writeValueAsString(mapper.readTree(headerJsonStr));
        assertEquals(normalizedExpected, normalizedActual);
    }
}
