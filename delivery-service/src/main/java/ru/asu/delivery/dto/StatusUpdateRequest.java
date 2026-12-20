package ru.asu.delivery.dto;
import jakarta.validation.constraints.NotBlank;public record StatusUpdateRequest(@NotBlank String status){}
