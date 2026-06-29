package com.example.legacy.web;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.legacy.jms.XmlMessageListener;
import com.example.legacy.jms.XmlMessageProducer;
import com.example.legacy.jms.model.OrderEvent;

/** JMS subsystem: publish an XML message and view what the listener consumed. */
@Controller
@RequestMapping("/jms")
public class JmsController {

    private final XmlMessageProducer producer;
    private final XmlMessageListener listener;

    @Autowired
    public JmsController(XmlMessageProducer producer, XmlMessageListener listener) {
        this.producer = producer;
        this.listener = listener;
    }

    @GetMapping
    public String view(Model model) {
        model.addAttribute("received", listener.getReceived());
        return "jms";
    }

    @PostMapping
    public String publish(@RequestParam String orderId,
                          @RequestParam String customer,
                          @RequestParam String amount,
                          Model model) {
        try {
            OrderEvent event = new OrderEvent(orderId, customer, new BigDecimal(amount.trim()), "NEW");
            model.addAttribute("sentXml", producer.send(event));
        } catch (NumberFormatException e) {
            model.addAttribute("error", "Amount must be numeric, e.g. 250.00");
        } catch (Exception e) {
            model.addAttribute("error", "JMS publish failed: " + e.getMessage());
        }
        model.addAttribute("received", listener.getReceived());
        return "jms";
    }
}
