package service;

import fachwert.Message;

import java.net.InetAddress;

public interface IReceivingService {
    void handleMessage(InetAddress neighbour, Message message);
}
