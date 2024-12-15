package service;

import fachwert.message.Message;

import java.net.InetAddress;

public interface IReceivingService {
    void handleMessage(InetAddress neighbour, Message message);
}
