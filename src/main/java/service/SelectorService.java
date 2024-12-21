package service;

import fachwert.events.AcceptableSelectedKeyEvent;
import fachwert.events.ReadableSelectedKeyEvent;
import fachwert.events.RequestWriteKeyEvent;
import fachwert.events.ResponseSelectedKeyWritableEvent;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;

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
    private final ExecutorService executorService;

    private final WriteService wService;
    private final ReceivingService rService;
    private final ConnectionService cService;

    public SelectorService(WriteService wService, ReceivingService rService, ConnectionService cService, Selector selector) throws IOException {
        this.selector = selector;
        this.rService = rService;
        this.wService = wService;
        this.cService = cService;
        executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

    }

    @Override
    public void run() {
         while (selector.isOpen()) {
             try {
                 int readyChannels = selector.select();
                 DebugPrinter.debug("select passed, readChannels: " + readyChannels);
                 if (readyChannels == 0) {
                     continue;
                 }
                 Set<SelectionKey> selectedKeys = new HashSet<>(selector.selectedKeys());
                 selector.selectedKeys().clear();
                 selectedKeys.forEach(this::handleKey);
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
                DebugPrinter.debug("key isAcceptable" + key.hashCode());
                //dispatcher.publish(new AcceptableSelectedKeyEvent(key));

                cService.handleAcceptableSelectedKey(new AcceptableSelectedKeyEvent(key));

//                executorService.submit( ()-> {
//                    cService.handleAcceptableSelectedKey(new AcceptableSelectedKeyEvent(key));
//                });

            }
        } catch (Exception e) {
            DebugPrinter.debug("Error: isAcceptable, processing key: " + key + " - " + e.getMessage());
            selector.selectedKeys().remove(key);
            key.cancel();
        }

        try {
            if (key.isReadable()) {
                DebugPrinter.debug("key isReadable" + key.hashCode());
                //dispatcher.publish(new ReadableSelectedKeyEvent(key));

                key.interestOpsAnd(~SelectionKey.OP_READ);
                executorService.submit( ()-> {
                    rService.handleReadableSelectedKeyEvent(new ReadableSelectedKeyEvent(key));
                });
            }
        } catch (Exception e) {
            DebugPrinter.debug("Error: isReadable, processing key: " + key + " - " + e.getMessage());
            selector.selectedKeys().remove(key);
            key.cancel();
        }

        try {
            if (key.isWritable()) {
                DebugPrinter.debug("key isWritable " + key.hashCode() + " for channel " + InetAddressHelper.InetAddressToLong(((SocketChannel) key.channel()).socket().getInetAddress()));
                //Thread.sleep(50);

                key.interestOpsAnd(~SelectionKey.OP_WRITE); // OP_WRITE entfernen
                executorService.submit( ()-> {
                    wService.ResponseSelectedKeyWritableEvent(new ResponseSelectedKeyWritableEvent(key));
                });
                //dispatcher.publish(new ResponseSelectedKeyWritableEvent(key));
                DebugPrinter.debug("published ResponseSelectedKeyWritableEvent for key "  + key.hashCode() + " for channel " + InetAddressHelper.InetAddressToLong(((SocketChannel) key.channel()).socket().getInetAddress()));

            }
        } catch (Exception e) {
            DebugPrinter.debug("Error: isWritable, processing key: " + key + " - " + e.getMessage());
            selector.selectedKeys().remove(key);
            key.cancel();
        }

        try {
            if (key.isConnectable()) {
                DebugPrinter.debug("key isConnectable" + key.hashCode());
                key.interestOpsAnd(~SelectionKey.OP_CONNECT);
                cService.finishConnect((SocketChannel) key.channel());
            }
        } catch (Exception e) {
            DebugPrinter.debug("Error: isConnectable, processing key: " + key + " - " + e.getMessage());
        }
    }
}
