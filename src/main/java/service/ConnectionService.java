package service;

import entity.Route;
import fachwert.*;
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
import java.util.ArrayList;
import java.util.List;

public class ConnectionService {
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
                .subscribe(this::handleAcceptableSelectedKey);

        dispatcher.getEvents()
                .ofType(ConnectToNewUserEvent.class)
                .subscribe(this::handleConnectToNewUser);

        dispatcher.getEvents()
                .ofType(RequestSendeTextMessageEvent.class)
                .subscribe(this::handleRequestSendeTextMessageEvent);

    }

    private void handleRequestSendeTextMessageEvent(RequestSendeTextMessageEvent requestSendeTextMessageEvent) {
        InetSocketAddress userAddress = new InetSocketAddress(requestSendeTextMessageEvent.destination(), 8080);

        try {
            SocketChannel userSocketChannel = SocketChannel.open(userAddress);
            userSocketChannel.configureBlocking(false);
            userSocketChannel.register(selector, SelectionKey.OP_READ);
            selector.wakeup();
            logSocketInfo(userSocketChannel);
            dispatcher.publish(new RequestSendMessageEvent(requestSendeTextMessageEvent.msg(), requestSendeTextMessageEvent.destination()));
        } catch (IOException e) {
            System.err.println("Could not connect to " + userAddress);
        }

    }

    private void handleConnectToNewUser(ConnectToNewUserEvent connectToNewUserEvent) {
        InetSocketAddress userAddress = new InetSocketAddress(connectToNewUserEvent.userAddress(), 8080);

        try {
            SocketChannel userSocketChannel = SocketChannel.open(userAddress);
            userSocketChannel.configureBlocking(false);
            userSocketChannel.register(selector, SelectionKey.OP_READ);
            selector.wakeup();
            logSocketInfo(userSocketChannel);

            Message routingInformationMessage = Message.build(connectToNewUserEvent.userAddress(), MessageType.ROUTING_INFORMATION, null);

            // TODO Dummy, ich sende erstmal nur mich selber als Routing Information in erster Nachricht
//            InetAddress destination = InetAddressHelper.longToInetAddress(IpProvider.getIpAddress());
//            Route route = new Route(destination, 24, destination, 1);
//            List<Route> routingTable = new ArrayList<>();
//            routingTable.add(route);
//            RoutingInformationPayload routePayload = new RoutingInformationPayload();
//            routePayload.setRoutingTable(routingTable);
//            routingInformationMessage.setPayload(routePayload);

            dispatcher.publish(new RequestSendMessageEvent(routingInformationMessage, connectToNewUserEvent.userAddress()));


            // TODO Send RequestRoutingTable
            // Problem: muss ich hier warten?

        } catch (IOException e) {
            System.err.println("Could not connect to " + userAddress);
        }


    }

    private void handleAcceptableSelectedKey(AcceptableSelectedKeyEvent acceptableSelectedKeyEvent) {
        SelectionKey key = acceptableSelectedKeyEvent.key();

        if (key.isAcceptable()) {
            try {
                SocketChannel socketChannel = serverSocketChannel.accept();
                socketChannel.configureBlocking(false);
                socketChannel.register(selector, SelectionKey.OP_READ);
                selector.wakeup();
                //TODO Attach Channel with an Object which publish an Event when the channel doesnt send routing information
                logSocketInfo(socketChannel);
            } catch (IOException e) {
                System.err.println("Unable to accept new connection. Error: " + e.getMessage());
            }
        }
    }

    private void logSocketInfo(SocketChannel socketChannel) throws IOException {
        InetSocketAddress localAddress = (InetSocketAddress) socketChannel.getLocalAddress();
        InetSocketAddress remoteAddress = (InetSocketAddress) socketChannel.getRemoteAddress();

        System.out.println("Connection Info: ");
        System.out.println("Local Address: " + localAddress.getAddress().getHostAddress() + ":" + localAddress.getPort());
        System.out.println("Remote Address: " + remoteAddress.getAddress().getHostAddress() + ":" + remoteAddress.getPort());
    }
}
