package org.dtex.transactions.infrastructure.kafka;


import com.dtex.transactions.events.TransactionCanceledEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

@ApplicationScoped
public class TransactionCanceledProducer {

    @Inject
    @Channel("transactions-canceled-out")
    Emitter<TransactionCanceledEvent> emitter;

    public void send() {

        var event = TransactionCanceledEvent.newBuilder()
                .setTransactionId("ABC-999")
                .setStatus("Test cancel")
                .setCanceledAt("2026-04-04T03:00:00")
                .build();

        emitter.send(event)
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        System.err.println("❌ Error enviando: " + ex.getMessage());
                    } else {
                        System.out.println("✅ Enviado evento cancelado: " + event.getTransactionId());
                    }
                });
    }
}
