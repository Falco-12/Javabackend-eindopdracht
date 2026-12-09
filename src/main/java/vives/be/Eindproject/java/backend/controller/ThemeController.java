package vives.be.Eindproject.java.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import vives.be.Eindproject.java.backend.dto.ThemeResponse;
import vives.be.Eindproject.java.backend.service.ThemeService;

@RestController
@RequestMapping("/api/themes")
@SecurityRequirements
public class ThemeController {

	private final ThemeService themeService;

	public ThemeController(ThemeService themeService) {
		this.themeService = themeService;
	}

	@GetMapping
	@Operation(summary = "Public: all themes, to filter the list of sets with")
	public ResponseEntity<List<ThemeResponse>> getThemes() {
		return ResponseEntity.ok(themeService.findAll());
	}
}
