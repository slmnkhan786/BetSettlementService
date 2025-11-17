package com.betting.settlement.producer;

public interface MessageProducer<T> {
    void sendMessage(String topic, T message);
}

