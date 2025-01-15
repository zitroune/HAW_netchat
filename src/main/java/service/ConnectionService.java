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

import static werkzeug.DebugPrinter.DebugCategory.ERROR;

/**
 * Service for managing network connections, including accepting new connections,
 * handling disconnections, and managing events related to the network.
 */
public class ConnectionService {

    private final Selector selector; // Selector to manage non-blocking channel operations
    private ServerSocketChannel serverSocketChannel; // Server socket for accepting incoming connections
    private final Dispatcher dispatcher; // Event dispatcher for handling events

    /**
     * Constructor for initializing the ConnectionService.
     *
     * @param selector   The Selector for managing channel operations
     * @param dispatcher The Dispatcher for event handling
     * @throws IOException If the server socket channel cannot be opened
     */
    public ConnectionService(Selector selector, Dispatcher dispatcher) throws IOException {
        this.selector = selector;
        this.dispatcher = dispatcher;

        openServerSocketChannel();

        // Subscribe to different types of network-related events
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

    /**
     * Opens and configures the server socket channel for accepting connections.
     */
    private void openServerSocketChannel() {
        try {
            InetAddress address = InetAddressHelper.longToInetAddress(IpProvider.getIpAddress());
            InetSocketAddress serverAddress = new InetSocketAddress(address, 8080);

            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.bind(serverAddress);
            serverSocketChannel.configureBlocking(false);
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT); // Register for accept operations
        } catch (IOException e) {
            try {
                serverSocketChannel.close();
            } catch (IOException ex) {
                DebugPrinter.debug(ERROR, "Error: Failed to close server socket channel: " + ex.getMessage());
            }
            DebugPrinter.debug(ERROR, "Error: Unable to open server socket channel: " + e.getMessage());
        }
    }

    /**
     * Handles events to connect to the network by reopening the server socket channel.
     *
     * @param connectToNetworkEvent The event triggering the connection to the network
     */
    private void handleConnectToNetworkEvent(ConnectToNetworkEvent connectToNetworkEvent) {
        openServerSocketChannel();
        selector.wakeup(); // Notify the selector of changes
    }

    /**
     * Handles events to disconnect from the network by closing the server socket channel.
     *
     * @param disconnectFromNetworkEvent The event triggering the disconnection from the network
     */
    private void handleDisconnectFromNetworkEvent(DisconnectFromNetworkEvent disconnectFromNetworkEvent) {
        serverSocketChannel.keyFor(selector).cancel(); // Cancel the key for the selector
        try {
            serverSocketChannel.close();
        } catch (IOException e) {
            DebugPrinter.debug(ERROR, "Unable to close server socket: " + e.getMessage());
        }
        selector.wakeup(); // Notify the selector of changes
    }

    /**
     * Handles events to open a channel for writing by connecting to a specified address.
     *
     * @param openChannelToWriteEvent The event containing the target address for the connection
     */
    private void handleOpenChannelForWriteEvent(OpenChannelToWriteEvent openChannelToWriteEvent) {
        InetSocketAddress userAddress = new InetSocketAddress(openChannelToWriteEvent.userAddress(), 8080);
        SocketChannel userSocketChannel = null;
        try {
            userSocketChannel = SocketChannel.open();
            userSocketChannel.configureBlocking(false);
            userSocketChannel.connect(userAddress);
            userSocketChannel.register(selector, SelectionKey.OP_CONNECT); // Register for connect operations
            selector.wakeup(); // Notify the selector
        } catch (IOException e) {
            DebugPrinter.debug(ERROR, "Error: Could not connect to " + userAddress);
            closeChannel(userSocketChannel); // Close the channel if connection fails
        }
    }

    /**
     * Completes the connection process for a channel.
     *
     * @param userSocketChannel The channel to finish connecting
     */
    public void finishConnect(SocketChannel userSocketChannel) {
        try {
            userSocketChannel.finishConnect();
            userSocketChannel.register(selector, SelectionKey.OP_WRITE); // Register for write operations
        } catch (IOException e) {
            DebugPrinter.debug(ERROR, "Error: Could not finish connect to " + userSocketChannel.socket().getInetAddress());
            closeChannel(userSocketChannel); // Close the channel if the connection cannot be completed
        }
    }

    /**
     * Closes a socket channel safely.
     *
     * @param userSocketChannel The channel to be closed
     */
    private void closeChannel(SocketChannel userSocketChannel) {
        if (userSocketChannel == null) {
            return;
        }
        try {
            userSocketChannel.close();
        } catch (IOException closeException) {
            DebugPrinter.debug(ERROR, "Error while closing channel: " + closeException.getMessage());
        }
    }

    /**
     * Handles acceptable selection key events by accepting incoming connections.
     *
     * @param acceptableSelectedKeyEvent The event containing the selection key for an acceptable channel
     */
    public void handleAcceptableSelectedKey(AcceptableSelectedKeyEvent acceptableSelectedKeyEvent) {
        try {
            SocketChannel socketChannel = serverSocketChannel.accept(); // Accept the incoming connection
            if (socketChannel != null) {
                socketChannel.configureBlocking(false);
                socketChannel.register(selector, SelectionKey.OP_READ); // Register for read operations
            }
        } catch (IOException e) {
            DebugPrinter.debug(ERROR, "Error: Unable to accept new connection. Error: " + e.getMessage());
        }
    }
}
