// File: src/main/java/com/example/hospital/elastic/ElasticsearchServiceImpl.java
// Replace the entire content of this file with the code below.

package com.example.hospital.elastic;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.core.query.StringQuery;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.hospital.elastic.model.DoctorEs;
import com.example.hospital.elastic.repository.DoctorEsRepository;
import com.example.hospital.entity.Doctor;
import com.example.hospital.repository.DoctorRepository;

@Service
public class ElasticsearchServiceImpl implements ElasticsearchService {

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private DoctorEsRepository doctorEsRepository;

	@Autowired
	private ElasticsearchOperations elasticsearchOperations;

	@Override
	public void indexAllDoctors() {
		List<Doctor> doctors = doctorRepository.findAll();
		List<DoctorEs> doctorEsList = doctors.stream()
				.map(this::convertToEsModel)
				.collect(Collectors.toList());
		doctorEsRepository.saveAll(doctorEsList);

		System.out.println("Successfully indexed " + doctorEsList.size() + " doctors into Elasticsearch.");

	}

	private DoctorEs convertToEsModel(Doctor doctor) {
		DoctorEs doctorEs = new DoctorEs();

		// Correct mapping from Doctor entity to DoctorEs model
		doctorEs.setId((long) doctor.getDoctorId());
		doctorEs.setName(doctor.getDoctorName());
		doctorEs.setSpecialization(doctor.getSpecialization());
		doctorEs.setExperience(doctor.getExperience());

		if (doctor.getUser() != null) {
			doctorEs.setContactNumber(doctor.getUser().getUsername());
		}

		return doctorEs;
	}

	@Override
	public List<DoctorEs> searchDoctors(String query) {
		// If query is empty or null, return all doctors.
		if (!StringUtils.hasText(query)) {
			Iterable<DoctorEs> allDoctors = doctorEsRepository.findAll();
			return StreamSupport.stream(allDoctors.spliterator(), false)
					.collect(Collectors.toList());
		}

		// ⭐ This is the final, correct search query that handles all field types ⭐
		StringBuilder jsonQueryBuilder = new StringBuilder();
		jsonQueryBuilder.append("{");
		jsonQueryBuilder.append("\"bool\": {");
		jsonQueryBuilder.append("\"should\": [");

		// 1. Wildcard query for all text-based fields
		jsonQueryBuilder.append("{");
		jsonQueryBuilder.append("\"wildcard\": {");
		jsonQueryBuilder.append("\"name\": { \"value\": \"*" + query.toLowerCase() + "*\" }");
		jsonQueryBuilder.append("}");
		jsonQueryBuilder.append("},");
		jsonQueryBuilder.append("{");
		jsonQueryBuilder.append("\"wildcard\": {");
		jsonQueryBuilder.append("\"specialization\": { \"value\": \"*" + query.toLowerCase() + "*\" }");
		jsonQueryBuilder.append("}");
		jsonQueryBuilder.append("},");
		jsonQueryBuilder.append("{");
		jsonQueryBuilder.append("\"wildcard\": {");
		jsonQueryBuilder.append("\"contactNumber\": { \"value\": \"*" + query.toLowerCase() + "*\" }");
		jsonQueryBuilder.append("}");
		jsonQueryBuilder.append("}");

		// 2. Add a term query for numeric fields if the input is a number
		try {
			// Check if the query is a number
			int numericQuery = Integer.parseInt(query);
			jsonQueryBuilder.append(",");
			jsonQueryBuilder.append("{");
			jsonQueryBuilder.append("\"term\": {");
			jsonQueryBuilder.append("\"id\": { \"value\": " + numericQuery + " }");
			jsonQueryBuilder.append("}");
			jsonQueryBuilder.append("},");
			jsonQueryBuilder.append("{");
			jsonQueryBuilder.append("\"term\": {");
			jsonQueryBuilder.append("\"experience\": { \"value\": " + numericQuery + " }");
			jsonQueryBuilder.append("}");
			jsonQueryBuilder.append("}");
		} catch (NumberFormatException e) {
			// If it's not a number, we don't add the numeric search clauses.
		}

		jsonQueryBuilder.append("]");
		jsonQueryBuilder.append("}");
		jsonQueryBuilder.append("}");

		Query esQuery = new StringQuery(jsonQueryBuilder.toString());

		SearchHits<DoctorEs> searchHits = elasticsearchOperations.search(esQuery, DoctorEs.class);

		return searchHits.stream()
				.map(hit -> hit.getContent())
				.collect(Collectors.toList());
	}
}
