import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

import fachwert.IMessage;
import material.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class ClientTest {

    @Mock
    private SocketChannel mockChannel;

    @Mock
    private IMessage mockMessage;

    private Client client;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);  //init Mock objects with the "@Mock" Annotation
        InetSocketAddress mockAddress = new InetSocketAddress("localhost", 8080);
        client = new Client(mockChannel, mockAddress);
    }

    @Test
    public void testSendMessage() throws IOException {
        String jsonMessage = "{\"HEADER\":{\"MSG_TYPE\":0,\"TTL\":16,\"SIZE\":40,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":3232235522,\"SENDER_PORT\":8080,\"DESTINATION_PORT\":9090,\"CHECKSUM\":0},\"BODY\":{\"TEXT\":\"Hallo, dies ist eine Beispielnachricht.\",\"MSG_ID\":0}}";
        when(mockMessage.toJSONString()).thenReturn(jsonMessage);  //mock the toJSONString Method

        client.sendMessage(mockMessage);


        //ArgumentCaptor special Mockito object for catching arguments, which are given for a method
        ArgumentCaptor<ByteBuffer> byteBufferCaptor = ArgumentCaptor.forClass(ByteBuffer.class);
        verify(mockChannel).write(byteBufferCaptor.capture());  //catch the actual argument

        ByteBuffer capturedBuffer = byteBufferCaptor.getValue();
        assertNotNull(capturedBuffer);

        // Check what the write method would actually write
        String sentMessage = new String(capturedBuffer.array(), capturedBuffer.position(), capturedBuffer.remaining());
        assertEquals(jsonMessage, sentMessage);
    }

    @Test
    public void testAckMessage() throws IOException {
        String jsonMessage = "{\"HEADER\":{\"MSG_TYPE\":0,\"TTL\":16,\"SIZE\":40,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":3232235522,\"SENDER_PORT\":8080,\"DESTINATION_PORT\":9090,\"CHECKSUM\":0},\"BODY\":{\"TEXT\":\"Hallo, dies ist eine Beispielnachricht.\",\"MSG_ID\":0}}";
        when(mockMessage.toJSONString()).thenReturn(jsonMessage);
        when(mockMessage.getID()).thenReturn(123L);
        client.sendMessage(mockMessage);

        client.ackMessage(123L);

        assertTrue(client.getMessagesSend().isEmpty());
    }

    @Test
    public void testSendMessageWithNull() throws IOException {
        client.sendMessage(null);

        verify(mockChannel, never()).write(any(ByteBuffer.class));  // Überprüfen, dass keine Nachricht gesendet wurde
    }

    @Test
    public void testAckMessageWithInvalidID() throws IOException {
        String jsonMessage = "{\"HEADER\":{\"MSG_TYPE\":0,\"TTL\":16,\"SIZE\":40,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":3232235522,\"SENDER_PORT\":8080,\"DESTINATION_PORT\":9090,\"CHECKSUM\":0},\"BODY\":{\"TEXT\":\"Hallo, dies ist eine Beispielnachricht.\",\"MSG_ID\":0}}";
        when(mockMessage.toJSONString()).thenReturn(jsonMessage);
        when(mockMessage.getID()).thenReturn(123L);
        client.sendMessage(mockMessage);

        client.ackMessage(999L);
        assertEquals(1, client.getMessagesSend().size());
    }
}
