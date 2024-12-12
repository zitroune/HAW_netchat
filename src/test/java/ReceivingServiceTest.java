package service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import werkzeug.Dispatcher;
import werkzeug.IpProvider;
import reactor.core.publisher.Flux;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
/*
class ReceivingServiceTest {

    private ReceivingService receivingService;

    @Mock
    private Dispatcher dispatcher;

    @Mock
    private SelectionKey selectionKey;

    @Mock
    private SocketChannel socketChannel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(dispatcher.getEvents()).thenReturn(Flux.empty());
        doAnswer(invocation -> null).when(dispatcher).publish(any(IEvent.class));
        receivingService = new ReceivingService(dispatcher);
    }

    @Test
    void testHandleReadableSelectedKeyEventValidMessage() throws Exception {
        String validJson = "{\"HEADER\":{\"MSG_TYPE\":0,\"TTL\":16,\"SIZE\":40,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":3232235522,\"CHECKSUM\":0},\"BODY\":{\"TEXT\":\"Hello\",\"MSG_ID\":1}}";
        when(selectionKey.channel()).thenReturn(socketChannel);
        when(socketChannel.read(any(ByteBuffer.class))).thenAnswer(new Answer<Integer>() {
            private boolean firstCall = true;

            @Override
            public Integer answer(InvocationOnMock invocation) throws Throwable {
                ByteBuffer buffer = invocation.getArgument(0);
                if (firstCall) {
                    firstCall = false;
                    buffer.put(validJson.getBytes());
                    return validJson.length(); // Anzahl der geschriebenen Bytes zurückgeben
                } else {
                    return -1; // Zweiter Aufruf simuliert Ende des Streams
                }
            }
        });


        ReadableSelectedKeyEvent event = new ReadableSelectedKeyEvent(selectionKey);

        receivingService.handleReadableSelectedKeyEvent(event);

        ArgumentCaptor<IEvent> eventCaptor = ArgumentCaptor.forClass(IEvent.class);
        verify(dispatcher, atLeastOnce()).publish(eventCaptor.capture());

        assertTrue(eventCaptor.getAllValues().stream()
                .anyMatch(e -> e instanceof ReceiveTextEvent));
    }

    @Test
    void handleReadableSelectedKeyEvent_invalidMessage() throws Exception {
        String invalidJson = "{\"HEADER\":{\"MSG_TYPE\":0}}"; // Missing BODY
        when(selectionKey.channel()).thenReturn(socketChannel);
        when(socketChannel.read(any(ByteBuffer.class))).thenAnswer(invocation -> {
            ByteBuffer buffer = invocation.getArgument(0);
            buffer.put(invalidJson.getBytes());
            return invalidJson.length();
        });

        ReadableSelectedKeyEvent event = new ReadableSelectedKeyEvent(selectionKey);

        receivingService.handleReadableSelectedKeyEvent(event);

        ArgumentCaptor<IEvent> eventCaptor = ArgumentCaptor.forClass(IEvent.class);
        verify(dispatcher, atLeastOnce()).publish(eventCaptor.capture());

        assertTrue(eventCaptor.getAllValues().stream()
                .anyMatch(e -> e instanceof RequestSendMessageEvent));
    }

    @Test
    void handleMessage_messageForUs() {
        Header header = new Header(MessageType.TEXT, (short)16, 40, IpProvider.getIpAddress(), 0, 0);
        TextPayload payload = new TextPayload(1L, "Hello");
        Message message = new Message(header, payload);

        receivingService.handleMessage(InetAddress.getLoopbackAddress(), message);

        ArgumentCaptor<IEvent> eventCaptor = ArgumentCaptor.forClass(IEvent.class);
        verify(dispatcher, atLeastOnce()).publish(eventCaptor.capture());

        assertTrue(eventCaptor.getAllValues().stream()
                .anyMatch(e -> e instanceof ReceiveTextEvent));
    }

    @Test
    void handleMessage_messageForOthers() {
        Header header = new Header(MessageType.TEXT, (short)16, 40, 12345L, 0, 0); // Different IP
        TextPayload payload = new TextPayload("Hello", 1L);
        Message message = new Message(header, payload);

        receivingService.handleMessage(InetAddress.getLoopbackAddress(), message);

        ArgumentCaptor<IEvent> eventCaptor = ArgumentCaptor.forClass(IEvent.class);
        verify(dispatcher, atLeastOnce()).publish(eventCaptor.capture());

        assertTrue(eventCaptor.getAllValues().stream()
                .anyMatch(e -> e instanceof RequestSendMessageEvent));
    }
}*/

