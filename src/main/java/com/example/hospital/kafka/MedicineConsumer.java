package com.example.hospital.kafka;

import com.example.hospital.entity.Medicine;
import com.example.hospital.repository.MedicineRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class MedicineConsumer {

    @Autowired
    private MedicineRepository medicineRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "medicine-upload-topic", groupId = "medicine-upload-group")
    public void consume(String message) {
        try {
            // ✅ Convert JSON string directly into Medicine object
            Medicine medicine = objectMapper.readValue(message, Medicine.class);

            // Save into DB
            medicineRepository.save(medicine);
            System.out.println("✅ Medicine saved: " + medicine.getName());

        } catch (Exception e) {
            System.err.println("❌ Error while consuming: " + e.getMessage() + " | message: " + message);
        }
    }
}
