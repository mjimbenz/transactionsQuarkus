package org.dtex.transactions.infrastructure.kafka;
import com.dtex.transactions.events.TransactionCanceledEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.service.TransactionService;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import io.smallrye.common.annotation.RunOnVirtualThread;
import org.jboss.logging.Logger;

/**
 * Consumer responsible for handling incoming TransactionCanceledEvent messages.
 *
 * This class listens to the "transactions-in" channel and triggers cancel
 * operations on existing transactions. Proper logging and structured exception
 * handling are implemented to simplify debugging and traceability.
 */
@ApplicationScoped
public class TransactionConsumer {

    private static final Logger LOG = Logger.getLogger(TransactionConsumer.class);

    @Inject
    TransactionService service;

    /**
     * Consumes a TransactionCanceledEvent from the "transactions-in" messaging channel.
     *
     * @param event the incoming transaction canceled event
     */
    @Incoming("transactions-in")
    @RunOnVirtualThread
    public void consume(TransactionCanceledEvent event) {
        LOG.infof("Received TransactionCanceledEvent: %s", event);

        try {
            Transaction exist = service.getById(event.getTransactionId());

            if (exist != null) {
                LOG.infof("Canceling transaction with ID: %s", event.getTransactionId());
                service.cancel(event.getTransactionId());
            } else {
                LOG.warnf("Transaction with ID %s not found. No action taken.", event.getTransactionId());
            }

        } catch (Exception e) {
            LOG.errorf(e, "Error while processing cancellation for transactionId=%s", event.getTransactionId());
            throw new NotFoundException("Could not process transaction cancellation: " + e.getMessage());
        }
    }
}