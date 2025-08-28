package com.example.hospital.elastic.repository;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import com.example.hospital.elastic.model.DoctorEs;

@Repository
public interface DoctorEsRepository extends ElasticsearchRepository<DoctorEs, Long> {
}
