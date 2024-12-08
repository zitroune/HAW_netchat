package service;

import org.springframework.cglib.proxy.Dispatcher;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;

public class ConnectionService {
    private ServerSocketChannel serverSocketChannel;
    private final Dispatcher dispatcher;

    public ConnectionService(Selector selector, Dispatcher dispatcher) throws IOException {
        serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),8080));
        serverSocketChannel.configureBlocking(false);
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(RoutingInformationEvent.class)
                .subscribe(this::handleRoutingInformationPayload);

    }
}
