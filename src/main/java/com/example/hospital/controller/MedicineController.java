package com.example.hospital.controller;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.hospital.kafka.MedicineProducer;
import com.example.hospital.repository.MedicineRepository;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "*")
public class MedicineController {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private MedicineProducer kafkaProducer;
    @PostMapping("/upload")
    public ResponseEntity<String> uploadCSV(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Error: Uploaded file is empty.");
        }

        int sentCount = 0;
        int duplicateCount = 0;
        int rowNum = 1;

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            CSVReader csvReader = new CSVReaderBuilder(reader).withSkipLines(1).build();
            List<String[]> rows = csvReader.readAll();

            for (String[] row : rows) {
                rowNum++;

                if (row.length != 9) {
                    return ResponseEntity.badRequest().body("❌ Error: Invalid format at row " + rowNum + ": " + Arrays.toString(row));
                }

                try {
                    int id = Integer.parseInt(row[0].trim());
                    String name = row[1].trim();
                    double price = Double.parseDouble(row[2].trim());
                    boolean isDiscontinued = Boolean.parseBoolean(row[3].trim());
                    String manufacturerName = row[4].trim();
                    String type = row[5].trim();
                    String packSizeLabel = row[6].trim();
                    String shortComp1 = row[7].trim();
                    String shortComp2 = row[8].trim();

                    // ✅ Check for duplicates (by name+type)
                    if (medicineRepository.existsByNameAndType(name, type)) {
                        duplicateCount++;
                        continue;
                    }

                    // ✅ Send JSON instead of plain CSV
                    String message = String.format(
                            "{\"id\":%d,\"name\":\"%s\",\"price\":%.2f,\"isDiscontinued\":%b," +
                            "\"manufacturerName\":\"%s\",\"type\":\"%s\",\"packSizeLabel\":\"%s\"," +
                            "\"shortComposition1\":\"%s\",\"shortComposition2\":\"%s\"}",
                            id, name, price, isDiscontinued, manufacturerName, type, packSizeLabel, shortComp1, shortComp2
                    );

                    kafkaProducer.sendMedicineData(message);
                    sentCount++;

                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body("❌ Error: Invalid number at row " + rowNum + ": " + Arrays.toString(row));
                } catch (Exception e) {
                    return ResponseEntity.badRequest().body("❌ Error processing row " + rowNum + ": " + Arrays.toString(row));
                }
            }

            if (sentCount == 0) {
                return ResponseEntity.ok("⚠️ All rows were duplicates or invalid. Nothing sent to Kafka.");
            }

            return ResponseEntity.ok("✅ Sent to Kafka: " + sentCount + " | Skipped (duplicates): " + duplicateCount);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Server error while processing file: " + e.getMessage());
        }
    }


    @GetMapping
    public ResponseEntity<List<com.example.hospital.entity.Medicine>> getAllMedicines() {
        try {
            List<com.example.hospital.entity.Medicine> allMeds = medicineRepository.findAll();
            return ResponseEntity.ok(allMeds);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
