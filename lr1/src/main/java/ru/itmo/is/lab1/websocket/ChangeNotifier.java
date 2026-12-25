package ru.itmo.is.lab1.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import ru.itmo.is.lab1.service.ChangeEvent;

@ApplicationScoped
public class ChangeNotifier {
    public void onChange(@Observes(during = TransactionPhase.AFTER_SUCCESS) ChangeEvent e) {
        ChangeSocket.broadcast(e.entity());
    }
}
