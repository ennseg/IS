package ru.itmo.is.lab1.websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws")
public class ChangeSocket {
    private static final Set<Session> sessions = ConcurrentHashMap.newKeySet();

    @OnOpen
    public void open(Session s) {
        sessions.add(s);
    }

    @OnClose
    public void close(Session s) {
        sessions.remove(s);
    }

    @OnError
    public void error(Session s, Throwable t) {
        sessions.remove(s);
    }

    public static void broadcast(String msg) {
        for (Session s : sessions) {
            synchronized (s) {
                try {
                    s.getBasicRemote().sendText(msg);
                } catch (IOException | IllegalStateException e) {
                    sessions.remove(s);
                }
            }
        }
    }
}
