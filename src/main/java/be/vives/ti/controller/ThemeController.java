package be.vives.ti.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import be.vives.ti.config.ApiErrors;
import be.vives.ti.dto.ThemeResponse;
import be.vives.ti.service.ThemeService;

@RestController
@RequestMapping("/api/themes")
@SecurityRequirements
public class ThemeController {

	private final ThemeService themeService;

	public ThemeController(ThemeService themeService) {
		this.themeService = themeService;
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "Public: all themes, to filter the list of sets with")
	public ResponseEntity<List<ThemeResponse>> getThemes() {
		return ResponseEntity.ok(themeService.findAll());
	}
}
