package com.example.hospital.elastic;

import com.example.hospital.elastic.model.DoctorEs;
import java.util.List;

public interface ElasticsearchService {
    void indexAllDoctors();
    
    List<DoctorEs> searchDoctors(String query);
}
