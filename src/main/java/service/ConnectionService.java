package service;

import fachwert.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

@Service
public class ConnectionService {
    private final Selector selector;
    private final ServerSocketChannel serverSocketChannel;
    private final Dispatcher dispatcher;

    @Autowired
    public ConnectionService(Selector selector, Dispatcher dispatcher) throws IOException {
        this.selector = selector;

        InetAddress address = InetAddressHelper.longToInetAddress(IpProvider.getIpAddress());


        InetSocketAddress serverAddress = new InetSocketAddress(address, 8080);
        serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.bind(serverAddress);
        serverSocketChannel.configureBlocking(false);
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
        System.out.println("Server listening on address: " + serverSocketChannel.getLocalAddress());
        System.out.println("Listening on port 8080");

        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(AcceptableSelectedKeyEvent.class)
                .subscribe(this::handleAcceptableSelectedKey);


        dispatcher.getEvents()
                .ofType(OpenChannelToWriteEvent.class)
                .subscribe(this::handleOpenChannelForWriteEvent);
    }

    private void handleOpenChannelForWriteEvent(OpenChannelToWriteEvent openChannelToWriteEvent) {
        InetSocketAddress userAddress = new InetSocketAddress(openChannelToWriteEvent.userAddress(), 8080);
        try {
            SocketChannel userSocketChannel = SocketChannel.open(userAddress);
            Thread.sleep(100);
            userSocketChannel.configureBlocking(false);
            userSocketChannel.register(selector, SelectionKey.OP_WRITE);
            selector.wakeup();
            logSocketInfo(userSocketChannel);
            // TODO muss hier noch was gepublisht werden?
            //Message routingInformationMessage = Message.build(openChannelToWriteEvent.userAddress(), MessageType.ROUTING_INFORMATION, null);
            //dispatcher.publish(new RequestSendMessageEvent(routingInformationMessage, openChannelToWriteEvent.userAddress()));

        } catch (IOException | InterruptedException e) {
            System.err.println("Could not connect to " + userAddress);
        }
    }

    private void handleAcceptableSelectedKey(AcceptableSelectedKeyEvent acceptableSelectedKeyEvent) {
        SelectionKey key = acceptableSelectedKeyEvent.key();

        if (key.isAcceptable()) {
            try {
                SocketChannel socketChannel = serverSocketChannel.accept();
                if (socketChannel != null) {
                    socketChannel.configureBlocking(false);
                    socketChannel.register(selector, SelectionKey.OP_READ);
                    selector.wakeup();
                    //TODO Attach Channel with an Object which publish an Event when the channel doesnt send routing information
                    logSocketInfo(socketChannel);
                }
            } catch (IOException e) {
                System.err.println("Unable to accept new connection. Error: " + e.getMessage());
            }
        }
    }

    private void logSocketInfo(SocketChannel socketChannel) throws IOException {
        InetSocketAddress localAddress = (InetSocketAddress) socketChannel.getLocalAddress();
        InetSocketAddress remoteAddress = (InetSocketAddress) socketChannel.getRemoteAddress();

        DebugPrinter.debug("Connection Info: ");
        DebugPrinter.debug("Local Address: " + localAddress.getAddress().getHostAddress() + ":" + localAddress.getPort());
        DebugPrinter.debug("Remote Address: " + remoteAddress.getAddress().getHostAddress() + ":" + remoteAddress.getPort());
    }
}
