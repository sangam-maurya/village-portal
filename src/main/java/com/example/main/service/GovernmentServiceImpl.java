package com.example.main.service;

import com.example.main.entity.GovernmentServiceEntity;
import com.example.main.payload.GovernmentServiceDto;
import com.example.main.reposetry.GovernmentServiceRepository;
import com.example.main.service.Interface.GovernmentService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
@Transactional
public class GovernmentServiceImpl implements GovernmentService {

    private static final Logger logger =
            LoggerFactory.getLogger(GovernmentServiceImpl.class);

    private final GovernmentServiceRepository repository;
    private final ModelMapper modelMapper;

    public GovernmentServiceImpl(
            GovernmentServiceRepository repository,
            ModelMapper modelMapper) {
        this.repository = repository;
        this.modelMapper = modelMapper;
    }

    @Override
    public GovernmentServiceDto create(GovernmentServiceDto dto) {

        logger.info("Creating government service");

        validate(dto);

        GovernmentServiceEntity entity =
                modelMapper.map(dto, GovernmentServiceEntity.class);

        setDefaultLocation(entity);

        GovernmentServiceEntity saved = repository.save(entity);

        logger.info("Government service created successfully. ID: {}", saved.getId());

        return modelMapper.map(saved, GovernmentServiceDto.class);
    }

    @Override
    public GovernmentServiceDto update(Long id, GovernmentServiceDto dto) {

        logger.info("Updating government service with ID: {}", id);

        if (dto == null) {
            logger.warn("Update request body cannot be null");
            throw new IllegalArgumentException("Request body cannot be null");
        }

        GovernmentServiceEntity entity = repository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Government service not found with ID: {}", id);
                    return new IllegalArgumentException(
                            "Government service not found: " + id);
                });

        // Title: nayi value aayi to update, warna purani value rahegi
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            entity.setTitle(dto.getTitle());
        }

        // Category
        if (dto.getCategory() != null && !dto.getCategory().isBlank()) {
            entity.setCategory(dto.getCategory());
        }

        // Description
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }

        // Eligibility
        if (dto.getEligibility() != null) {
            entity.setEligibility(dto.getEligibility());
        }

        // Required documents
        if (dto.getRequiredDocuments() != null) {
            entity.setRequiredDocuments(dto.getRequiredDocuments());
        }

        // Application steps
        if (dto.getApplicationSteps() != null) {
            entity.setApplicationSteps(dto.getApplicationSteps());
        }

        // Official URL
        if (dto.getOfficialUrl() != null) {
            entity.setOfficialUrl(dto.getOfficialUrl());
        }

        // Location fixed rahegi
        setDefaultLocation(entity);

        GovernmentServiceEntity updated = repository.save(entity);

        logger.info("Government service updated successfully. ID: {}", id);

        return modelMapper.map(updated, GovernmentServiceDto.class);
    }

    @Override
    public void delete(Long id) {

        logger.info("Deleting government service with ID: {}", id);

        GovernmentServiceEntity entity = repository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Government service not found with ID: {}", id);
                    return new IllegalArgumentException(
                            "Government service not found: " + id);
                });

        repository.delete(entity);

        logger.info("Government service deleted successfully. ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GovernmentServiceDto> getPublishedServices() {

        logger.info("Fetching all published government services");

        return repository.findByPublishedTrueOrderByTitleAsc()
                .stream()
                .map(entity ->
                        modelMapper.map(entity, GovernmentServiceDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GovernmentServiceDto> getPublishedByCategory(String category) {

        logger.info("Fetching published government services by category: {}", category);

        return repository
                .findByPublishedTrueAndCategoryIgnoreCaseOrderByTitleAsc(category)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, GovernmentServiceDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GovernmentServiceDto getPublishedById(Long id) {

        logger.info("Fetching published government service by ID: {}", id);

        GovernmentServiceEntity entity = repository.findById(id)
                .filter(GovernmentServiceEntity::isPublished)
                .orElseThrow(() -> {
                    logger.warn("Published government service not found. ID: {}", id);
                    return new IllegalArgumentException(
                            "Published service not found: " + id);
                });

        return modelMapper.map(entity, GovernmentServiceDto.class);
    }

    private void setDefaultLocation(GovernmentServiceEntity entity) {

        logger.debug("Setting default government service location");

        entity.setState("Uttar Pradesh");
        entity.setDistrict("Jaunpur");
        entity.setTehsil("Badlapur");
    }

    private void validate(GovernmentServiceDto dto) {

        logger.debug("Validating government service request");

        if (dto == null
                || dto.getTitle() == null || dto.getTitle().isBlank()
                || dto.getCategory() == null || dto.getCategory().isBlank()
                || dto.getDescription() == null
                || dto.getDescription().isBlank()) {
            logger.warn("Government service validation failed: Required fields missing");
            throw new IllegalArgumentException(
                    "Title, category and description are required");
        }

        if (dto.getTitle().trim().length() > 150) {
            logger.warn("Government service validation failed: Title exceeds 150 characters");
            throw new IllegalArgumentException(
                    "Title must not exceed 150 characters");
        }

        String url = dto.getOfficialUrl();

        if (url != null && !url.isBlank()
                && !url.matches("^https?://.+")) {
            logger.warn("Government service validation failed: Invalid official URL");
            throw new IllegalArgumentException(
                    "Official URL must start with http:// or https://");
        }

        logger.debug("Government service validation successful");
    }
}