package com.example.legacy.jms;

import java.io.StringWriter;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;

import org.springframework.jms.core.JmsTemplate;

import com.example.legacy.jms.model.OrderEvent;

/**
 * Marshals an {@link OrderEvent} to XML (JAXB) and publishes it as a JMS
 * TextMessage onto the Liberty embedded messaging engine (WAS SIBus lineage)
 * via Spring's {@link JmsTemplate}.
 */
public class XmlMessageProducer {

    private final JmsTemplate jmsTemplate;

    public XmlMessageProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    /** Publishes the event as an XML payload and returns the XML that was sent. */
    public String send(OrderEvent event) throws JAXBException {
        Marshaller marshaller = JAXBContext.newInstance(OrderEvent.class).createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        StringWriter writer = new StringWriter();
        marshaller.marshal(event, writer);
        String xml = writer.toString();

        // SimpleMessageConverter turns the String into a javax.jms.TextMessage.
        jmsTemplate.convertAndSend(xml);
        return xml;
    }
}
