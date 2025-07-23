package com.example.hospital.controller;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import com.example.hospital.entity.Medicine;
import com.example.hospital.repository.MedicineRepository;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "*") // Optional: Allow frontend to access
public class MedicineController {

    @Autowired
    private MedicineRepository medicineRepository;

    // ✅ 1. Upload CSV
    @PostMapping("/upload")
    public ResponseEntity<String> uploadCSV(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Error: Uploaded file is empty.");
        }

        int insertedCount = 0;
        int duplicateCount = 0;
        int rowNum = 1;

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            CSVReader csvReader = new CSVReaderBuilder(reader).withSkipLines(1).build();
            List<String[]> rows = csvReader.readAll();
            List<Medicine> medicines = new ArrayList<>();

            for (String[] row : rows) {
                rowNum++;
                if (row.length != 3) {
                    return ResponseEntity.badRequest().body("❌ Error: Invalid format at row " + rowNum + ": " + Arrays.toString(row));
                }

                try {
                    String name = row[0].trim();
                    String type = row[1].trim();
                    double price = Double.parseDouble(row[2].trim());

                    if (medicineRepository.existsByNameAndType(name, type)) {
                        duplicateCount++;
                        continue;
                    }

                    Medicine med = new Medicine();
                    med.setName(name);
                    med.setType(type);
                    med.setPrice(price);
                    medicines.add(med);
                    insertedCount++;
                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body("❌ Error: Invalid price at row " + rowNum + ": " + Arrays.toString(row));
                } catch (Exception e) {
                    return ResponseEntity.badRequest().body("❌ Error processing row " + rowNum + ": " + Arrays.toString(row));
                }
            }

            if (insertedCount == 0 && duplicateCount > 0) {
                return ResponseEntity.ok("⚠️ Note: All rows are duplicates. No new records inserted.");
            }

            medicineRepository.saveAll(medicines);
            return ResponseEntity.ok("✅ Upload successful. Inserted: " + insertedCount + ", Skipped (duplicates): " + duplicateCount);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Server error while processing file: " + e.getMessage());
        }
    }

    // ✅ 2. Get all medicines (for dropdown in Doctor UI)
    @GetMapping
    public ResponseEntity<List<Medicine>> getAllMedicines() {
        try {
            List<Medicine> allMeds = medicineRepository.findAll();
            return ResponseEntity.ok(allMeds);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
