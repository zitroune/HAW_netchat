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

public class ConnectionService {
    private final Selector selector;
    private ServerSocketChannel serverSocketChannel;
    private final Dispatcher dispatcher;

    public ConnectionService(Selector selector, Dispatcher dispatcher) throws IOException {
        this.selector = selector;

        openServerSocketChannel();
        System.out.println("Server listening on address: " + serverSocketChannel.getLocalAddress());
        System.out.println("Listening on port 8080");

        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(AcceptableSelectedKeyEvent.class)
                .subscribe(this::handleAcceptableSelectedKey);


        dispatcher.getEvents()
                .ofType(OpenChannelToWriteEvent.class)
                .subscribe(this::handleOpenChannelForWriteEvent);

        dispatcher.getEvents()
                .ofType(DisconnectFromNetworkEvent.class)
                .subscribe(this::handleDisconnectFromNetworkEvent);

        dispatcher.getEvents()
                .ofType(ConnectToNetworkEvent.class)
                .subscribe(this::handleConnectToNetworkEvent);
    }

    private void openServerSocketChannel() {
        try {
            InetAddress address = InetAddressHelper.longToInetAddress(IpProvider.getIpAddress());
            InetSocketAddress serverAddress = new InetSocketAddress(address, 8080);
            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.bind(serverAddress);
            serverSocketChannel.configureBlocking(false);
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
        }
        catch (IOException e) {
            try {
                serverSocketChannel.close();
            } catch (IOException ex) {
                System.err.println("Failed to close server socket channel: " + ex.getMessage());
            }
            System.err.println("Unable to open server socket channel: " + e.getMessage());
        }
    }

    private void handleConnectToNetworkEvent(ConnectToNetworkEvent connectToNetworkEvent) {
        openServerSocketChannel();
        selector.wakeup();
    }

    private void handleDisconnectFromNetworkEvent(DisconnectFromNetworkEvent disconnectFromNetworkEvent) {
        serverSocketChannel.keyFor(selector).cancel();
        try {
            serverSocketChannel.close();
        } catch (IOException e) {
            System.err.println("Unable to close server socket " + e.getMessage());
        }
        selector.wakeup();
    }

    private void handleOpenChannelForWriteEvent(OpenChannelToWriteEvent openChannelToWriteEvent) {
        InetSocketAddress userAddress = new InetSocketAddress(openChannelToWriteEvent.userAddress(), 8080);
        SocketChannel userSocketChannel = null;
        try {
            userSocketChannel = SocketChannel.open();
            userSocketChannel.configureBlocking(false);
            userSocketChannel.connect(userAddress);
            userSocketChannel.register(selector, SelectionKey.OP_CONNECT);
            selector.wakeup();
        } catch (IOException e) {
            System.err.println("Could not connect to " + userAddress);
            dispatcher.publish(new DisconnectUserEvent(userAddress.getAddress()));
            closeChannel(userSocketChannel);
        }
    }

    public void finishConnect(SocketChannel userSocketChannel) {
        try {
            userSocketChannel.finishConnect();
            userSocketChannel.register(selector, SelectionKey.OP_WRITE);
        } catch (IOException e) {
            System.err.println("Could not finish connect to " + userSocketChannel.socket().getInetAddress());
            dispatcher.publish(new DisconnectUserEvent(userSocketChannel.socket().getInetAddress()));
            closeChannel(userSocketChannel);
        }
    }

    private void closeChannel(SocketChannel userSocketChannel) {
        if (userSocketChannel == null) {
            return;
        }
        try {
            userSocketChannel.close();
        } catch (IOException closeException) {
            System.err.println("Error while closing channel: " + closeException.getMessage());
        }
    }

    public void handleAcceptableSelectedKey(AcceptableSelectedKeyEvent acceptableSelectedKeyEvent) {
        SelectionKey key = acceptableSelectedKeyEvent.key();

        if (key.isAcceptable()) {
            try {
                SocketChannel socketChannel = serverSocketChannel.accept();
                if (socketChannel != null) {
                    socketChannel.configureBlocking(false);
                    socketChannel.register(selector, SelectionKey.OP_READ);
                    //selector.wakeup();
                }
            } catch (IOException e) {
                System.err.println("Unable to accept new connection. Error: " + e.getMessage());
            }
        }
    }
}

