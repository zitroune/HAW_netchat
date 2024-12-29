package service;

import fachwert.events.AcceptableSelectedKeyEvent;
import fachwert.events.ReadableSelectedKeyEvent;
import fachwert.events.ResponseSelectedKeyWritableEvent;
import werkzeug.DebugPrinter;
import werkzeug.InetAddressHelper;

import java.io.IOException;
import java.nio.channels.*;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static werkzeug.DebugPrinter.DebugCategory.*;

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
                 System.err.println("SelectorService select error: " + e);
             }
         }
    }

    private void handleKey(SelectionKey key) {
        if (!key.isValid()) {
            key.cancel();
            return;
        }

        tryAcceptableKey(key);
        tryReadableKey(key);
        tryWritableKey(key);
        tryConnectableKey(key);
    }

    private void tryAcceptableKey(SelectionKey key) {
        try {
            if (!key.isAcceptable()) {
                return;
            }
        } catch(CancelledKeyException k) {
            DebugPrinter.debug(ERROR,"Error: key is not Acceptable" + k.getMessage());
        }

        try {
            DebugPrinter.debug(SELECTOR, "key isAcceptable" + key.hashCode());
            cService.handleAcceptableSelectedKey(new AcceptableSelectedKeyEvent(key));
        } catch (Exception e) {
            DebugPrinter.debug(ERROR, "Error: isAcceptable, processing key: " + key + " - " + e.getMessage());
            key.cancel();
            selector.selectedKeys().remove(key);
        }
    }

    private void tryReadableKey(SelectionKey key) {
        try {
            if (!key.isReadable()) {
                return;
            }
        } catch(CancelledKeyException k) {
            DebugPrinter.debug(ERROR,"Error: key is not Readable" + k.getMessage());
        }

        try {
            DebugPrinter.debug(SELECTOR, "key isReadable" + key.hashCode());
            key.interestOpsAnd(~SelectionKey.OP_READ);
            executorService.submit(() -> rService.handleReadableSelectedKeyEvent(new ReadableSelectedKeyEvent(key)));
        } catch (Exception e) {
            DebugPrinter.debug(ERROR,"Error: isReadable, processing key: " + key + " - " + e.getMessage());
            key.cancel();
            selector.selectedKeys().remove(key);
        }
    }

    private void tryWritableKey(SelectionKey key) {
        try {
            if (!key.isWritable()) {
                return;
            }
        } catch(CancelledKeyException k) {
            DebugPrinter.debug(ERROR,"Error: key is not Writable" + k.getMessage());
        }

        try {
            DebugPrinter.debug(SELECTOR, "key isWritable " + key.hashCode() + " for channel " +
                    InetAddressHelper.InetAddressToLong(((SocketChannel) key.channel()).socket().getInetAddress()));
            key.interestOpsAnd(~SelectionKey.OP_WRITE);
            executorService.submit(() -> wService.ResponseSelectedKeyWritableEvent(new ResponseSelectedKeyWritableEvent(key)));
            DebugPrinter.debug(SELECTOR, "published ResponseSelectedKeyWritableEvent for key " +
                    key.hashCode() + " for channel " + InetAddressHelper.InetAddressToLong(((SocketChannel) key.channel()).socket().getInetAddress()));
        } catch (Exception e) {
            DebugPrinter.debug(ERROR,"Error: isWritable, processing key: " + key + " - " + e.getMessage());
            key.cancel();
            selector.selectedKeys().remove(key);
        }
    }

    private void tryConnectableKey(SelectionKey key) {
        try {
            if (!key.isConnectable()) {
                return;
            }
        } catch(CancelledKeyException k) {
            DebugPrinter.debug(ERROR,"Error: key is not Connectable" + k.getMessage());
        }

        try {
            DebugPrinter.debug(SELECTOR, "key isConnectable" + key.hashCode());
            key.interestOpsAnd(~SelectionKey.OP_CONNECT);
            cService.finishConnect((SocketChannel) key.channel());
        } catch (Exception e) {
            DebugPrinter.debug(ERROR, "Error: isConnectable, processing key: " + key + " - " + e.getMessage());
        }
    }
}