package service;

import fachwert.events.*;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.channels.*;

public class ConnectionService extends AService {
    private final Selector selector;
    private final ServerSocketChannel serverSocketChannel;
    private final Dispatcher dispatcher;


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
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(OpenChannelToWriteEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(DisconnectFromNetworkEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(ConnectToNetworkEvent.class)
                .subscribe(eventQueue::offer);
    }

    @Override
    void handleEvent(IEvent event) {
        try {
            switch (event) {
                case AcceptableSelectedKeyEvent acceptableSelectedKeyEvent -> handleAcceptableSelectedKey(acceptableSelectedKeyEvent);
                case OpenChannelToWriteEvent openChannelToWriteEvent -> handleOpenChannelForWriteEvent(openChannelToWriteEvent);
                case DisconnectFromNetworkEvent disconnectFromNetworkEvent -> handleDisconnectFromNetworkEvent(disconnectFromNetworkEvent);
                case ConnectToNetworkEvent connectToNetworkEvent -> handleConnectToNetworkEvent(connectToNetworkEvent);
                default -> DebugPrinter.debug("Unhandled event type: " + event.getClass().getSimpleName());
            }
        } catch (Exception e) {
            DebugPrinter.debug("Error processing event: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void handleConnectToNetworkEvent(ConnectToNetworkEvent connectToNetworkEvent) {
        try {
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
        } catch (ClosedChannelException e) {
            DebugPrinter.debug("Unable to register ServerSocketChannel");
        }
    }

    private void handleDisconnectFromNetworkEvent(DisconnectFromNetworkEvent disconnectFromNetworkEvent) {
        serverSocketChannel.keyFor(selector).cancel();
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
