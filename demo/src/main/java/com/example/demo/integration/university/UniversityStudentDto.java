package com.example.demo.integration.university;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * External system payload. It must never leave the adapter package:
 * unknown fields are ignored so a new field on their side cannot break us.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record UniversityStudentDto(String fullName, String group) {
}
