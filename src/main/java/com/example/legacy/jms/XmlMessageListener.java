package com.example.legacy.jms;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;

import com.example.legacy.jms.model.OrderEvent;

/**
 * Consumes XML JMS messages from the Liberty messaging engine (WAS SIBus
 * lineage) and unmarshals them back into {@link OrderEvent} objects with JAXB.
 * The most recent results are kept in memory for display in the JSP UI.
 */
public class XmlMessageListener implements MessageListener {

    private static final Logger LOG = Logger.getLogger(XmlMessageListener.class.getName());
    private static final int MAX_KEPT = 20;

    private final Deque<String> received = new ConcurrentLinkedDeque<>();

    @Override
    public void onMessage(Message message) {
        try {
            String xml = ((TextMessage) message).getText();
            Unmarshaller unmarshaller = JAXBContext.newInstance(OrderEvent.class).createUnmarshaller();
            OrderEvent event = (OrderEvent) unmarshaller.unmarshal(new StringReader(xml));

            String summary = String.format(
                    "Consumed orderId=%s customer=%s amount=%s status=%s",
                    event.getOrderId(), event.getCustomer(), event.getAmount(), event.getStatus());
            LOG.info(summary);

            received.addFirst(summary);
            while (received.size() > MAX_KEPT) {
                received.pollLast();
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Failed to process JMS XML message", e);
        }
    }

    /** Snapshot of recently consumed messages, newest first. */
    public List<String> getReceived() {
        return new ArrayList<>(received);
    }
}
