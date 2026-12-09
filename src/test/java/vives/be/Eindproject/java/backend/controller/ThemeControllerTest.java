package vives.be.Eindproject.java.backend.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.client.RebrickableGateway;
import vives.be.Eindproject.java.backend.client.RebrickableTheme;
import vives.be.Eindproject.java.backend.service.ThemeService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ThemeController.class)
@Import(ThemeService.class)
class ThemeControllerTest extends ControllerTestSupport {

	@MockitoBean
	private RebrickableGateway rebrickable;

	@Test
	void visitorsGetThemesSortedWithTheirParentNames() throws Exception {
		when(rebrickable.listThemes()).thenReturn(List.of(
				new RebrickableTheme(2, 1, "Competition"),
				new RebrickableTheme(3, null, "Castle"),
				new RebrickableTheme(1, null, "Technic")));

		mockMvc.perform(get("/api/themes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Castle"))
				.andExpect(jsonPath("$[1].name").value("Technic"))
				.andExpect(jsonPath("$[2].id").value(2))
				.andExpect(jsonPath("$[2].name").value("Technic › Competition"));
	}
}
