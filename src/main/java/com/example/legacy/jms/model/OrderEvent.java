package com.example.legacy.jms.model;

import java.math.BigDecimal;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * JMS payload model, bound to/from XML with JAXB (javax.xml.bind, built into JDK 8).
 */
@XmlRootElement(name = "orderEvent")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrderEvent {

    @XmlElement
    private String orderId;
    @XmlElement
    private String customer;
    @XmlElement
    private BigDecimal amount;
    @XmlElement
    private String status;

    /** Required no-arg constructor for JAXB. */
    public OrderEvent() {
    }

    public OrderEvent(String orderId, String customer, BigDecimal amount, String status) {
        this.orderId = orderId;
        this.customer = customer;
        this.amount = amount;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomer() {
        return customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }
}
