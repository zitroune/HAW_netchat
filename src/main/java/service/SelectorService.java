package service;

import fachwert.AcceptableSelectedKeyEvent;
import fachwert.SendMessageEvent;
import werkzeug.Dispatcher;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SelectorService implements Runnable {
    private final int THREAD_POOL_SIZE = 10;

    private final Selector selector;
    private final Dispatcher dispatcher;
    private final ExecutorService executorService;

    public SelectorService(Selector selector, Dispatcher dispatcher) throws IOException {
        this.selector = selector;
        this.dispatcher = dispatcher;
        executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        dispatcher.getEvents()
                .ofType(SendMessageEvent.class)
                .subscribe(this::handleSendMessageEvent);
    }

    @Override
    public void run() {
         while (selector.isOpen()) {
             try {
                 selector.select();
                 Set<SelectionKey> selectedKeys = new HashSet<>(selector.selectedKeys()); //Copy all Keys into a separate Set for Thread safety
                 selector.selectedKeys().clear();
                 executorService.submit(() -> selectedKeys.forEach(this::handleKey));
             } catch (IOException e) {
                 throw new RuntimeException(e);
             }

         }
    }

    private void handleKey(SelectionKey key) {
        try {
            if (key.isAcceptable()) {
                dispatcher.publish(new AcceptableSelectedKeyEvent(selector, key));
            }
            if (key.isReadable()) {
                //TODO publish ReadableSelectedKeyEvent
            }
            if (key.isWritable()) {
                //TODO publish WritableSelectedKeyEvent
            }
        } catch (Exception e) {
            System.err.println("Error processing key: " + key + " - " + e.getMessage());
            key.cancel();
        }
    }

    private void handleSendMessageEvent(SendMessageEvent event)  {
        try {
            Set<SelectionKey> keys = selector.keys();
            for (SelectionKey key : keys) {
                SocketChannel channel = (SocketChannel) key.channel();
                InetSocketAddress remoteAddress = (InetSocketAddress) channel.getLocalAddress();
                String hostAddress = remoteAddress.getAddress().getHostAddress();
                String destAddress = event.address();
                if(hostAddress.equals(destAddress)) {
                    key.interestOpsOr(SelectionKey.OP_WRITE);
                    selector.wakeup();
                    break;
                }
            }
        }
        catch (IOException e) {
            System.err.println("Can't handle send message event: " + e.getMessage());
        }
    }
}
