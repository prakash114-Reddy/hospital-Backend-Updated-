package com.example.hospital.kafka;

import com.example.hospital.entity.Medicine;
import com.example.hospital.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class MedicineConsumer {

    @Autowired
    private MedicineRepository medicineRepository;

    @KafkaListener(topics = "medicine-upload-topic", groupId = "medicine-upload-group")
    public void consume(String line) {
        try {
            // Format: name,type,price,quantity
            String[] fields = line.split(",");
            if (fields.length < 4) {
                System.err.println("❌ Skipping invalid line: " + line);
                return;
            }

            Medicine medicine = new Medicine();
            medicine.setName(fields[0].trim());
            medicine.setType(fields[1].trim());
            medicine.setPrice(Double.parseDouble(fields[2].trim()));
            medicine.setQuantity(Integer.parseInt(fields[3].trim()));

            medicineRepository.save(medicine);
            System.out.println("✅ Medicine saved: " + medicine.getName());
        } catch (Exception e) {
            System.err.println("❌ Error while consuming: " + e.getMessage());
        }
    }
}
