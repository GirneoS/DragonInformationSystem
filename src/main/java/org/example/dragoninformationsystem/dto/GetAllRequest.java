package org.example.dragoninformationsystem.dto;

public record GetAllRequest (
    int page,
    int size,
    String sortBy,
    String sortOrder
) {}
