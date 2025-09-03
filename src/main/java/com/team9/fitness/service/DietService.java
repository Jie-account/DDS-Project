package com.team9.fitness.service;

import com.team9.fitness.entity.Diet;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

public interface DietService {

    ResponseEntity<Map<String, Object>> getAll();

    ResponseEntity<Map<String, Object>> save(Long id, List<Diet> diets);
}
