package com.example.hospital.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class MedicineProducer {

    private static final String TOPIC = "medicine-upload-topic";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void sendMedicineData(String line) {
        try {
            kafkaTemplate.send(TOPIC, line);
            System.out.println("✅ Sent to Kafka: " + line);
        } catch (Exception e) {
            System.out.println("❌ Failed to send message: " + e.getMessage());
        }
    }
}
