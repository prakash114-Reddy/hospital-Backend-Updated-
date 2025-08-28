package com.example.hospital.elastic;


import com.example.hospital.elastic.model.DoctorEs;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/es")
public class ElasticsearchController {

    @Autowired
    private ElasticsearchService elasticsearchService;

    @GetMapping("/index-doctors")
    public ResponseEntity<ResponseStructure<String>> indexDoctors() {
        elasticsearchService.indexAllDoctors();
        
        ResponseStructure<String> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Successfully indexed doctors into Elasticsearch.");
        structure.setData("Indexing complete.");
        
        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
    
    // ⭐ Add this new search endpoint ⭐
    @GetMapping("/search-doctors")
    public ResponseEntity<ResponseStructure<List<DoctorEs>>> searchDoctors(@RequestParam String q) {
        List<DoctorEs> doctors = elasticsearchService.searchDoctors(q);
        
        ResponseStructure<List<DoctorEs>> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Doctors fetched successfully from Elasticsearch.");
        structure.setData(doctors);
        
        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
}