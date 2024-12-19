package service;

import fachwert.events.AcceptableSelectedKeyEvent;
import fachwert.events.ReadableSelectedKeyEvent;
import fachwert.events.RequestWriteKeyEvent;
import fachwert.events.ResponseSelectedKeyWritableEvent;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.channels.*;
import java.util.HashSet;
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
                .ofType(RequestWriteKeyEvent.class)
                .subscribe(this::handleRequestWriteKeyEvent);
    }

    @Override
    public void run() {
         while (selector.isOpen()) {
             try {
                 selector.select();

                 Set<SelectionKey> selectedKeys = new HashSet<>(selector.selectedKeys());
                 System.out.println("selectedKeys count: " + selectedKeys.size());
                 selector.selectedKeys().clear();
                 executorService.submit(() -> selectedKeys.forEach(this::handleKey));
             } catch (IOException e) {
                 throw new RuntimeException(e);
             }

         }
    }

    private void handleKey(SelectionKey key) {
        if (!key.isValid()) {
            key.cancel();
            return;
        }
        try {
            if (key.isAcceptable()) {
                System.out.println("acceptable key for channel: " + ((SocketChannel)key.channel()).getLocalAddress());
                dispatcher.publish(new AcceptableSelectedKeyEvent(key));
            }
            if (key.isReadable()) {
                System.out.println("readable key for channel:" + ((SocketChannel)key.channel()).getLocalAddress());
                dispatcher.publish(new ReadableSelectedKeyEvent(key));
            }
            if (key.isWritable()) {
                System.out.println("writable key for channel: " + ((SocketChannel)key.channel()).getLocalAddress());
                dispatcher.publish(new ResponseSelectedKeyWritableEvent(key));
            }
        } catch (Exception e) {
            System.err.println("Error processing key: " + key + " - " + e.getMessage());
            key.cancel();
        }
    }

    private void handleRequestWriteKeyEvent(RequestWriteKeyEvent requestWriteKeyEvent)  {
        Set<SelectionKey> keys = selector.keys();
        for (SelectionKey key : keys) {
            Channel channel = key.channel();
            if (channel instanceof ServerSocketChannel) {
                continue;
            }
            SocketChannel socketChannel = (SocketChannel) key.channel();
            InetAddress channelAddress = socketChannel.socket().getInetAddress();
            InetAddress gatewayAddress = requestWriteKeyEvent.gateway();
            if(channelAddress.equals(gatewayAddress)) {
                key.interestOpsOr(SelectionKey.OP_WRITE);
                selector.wakeup();
                break;
            }
        }
    }
}
