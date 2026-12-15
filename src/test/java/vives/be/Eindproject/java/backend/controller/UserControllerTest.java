package vives.be.Eindproject.java.backend.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.UserResponse;
import vives.be.Eindproject.java.backend.exception.ConflictException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.Role;
import vives.be.Eindproject.java.backend.service.ReviewService;
import vives.be.Eindproject.java.backend.service.UserService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ UserController.class, AdminReviewController.class })
class UserControllerTest extends ControllerTestSupport {

	private static final UserResponse ME = new UserResponse(USER_ID, "falco", "falco@example.com", Role.USER);

	@MockitoBean
	private UserService userService;

	@MockitoBean
	private ReviewService reviewService;

	@Test
	void meReturnsTheLoggedInAccountWithoutPassword() throws Exception {
		when(userService.findById(USER_ID)).thenReturn(ME);

		mockMvc.perform(get("/api/users/me").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("falco"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	void adminCanListUsers() throws Exception {
		when(userService.findAll()).thenReturn(List.of(ME));

		mockMvc.perform(get("/api/users").with(asAdmin()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void userMayNotListUsers() throws Exception {
		mockMvc.perform(get("/api/users").with(asUser()))
				.andExpect(status().isForbidden());
		verifyNoInteractions(userService);
	}

	@Test
	void adminCanDeleteAUser() throws Exception {
		mockMvc.perform(delete("/api/users/12").with(asAdmin()))
				.andExpect(status().isNoContent());
		verify(userService).delete(USER_ID, 12L);
	}

	@Test
	void userMayNotDeleteUsers() throws Exception {
		mockMvc.perform(delete("/api/users/12").with(asUser()))
				.andExpect(status().isForbidden());
		verifyNoInteractions(userService);
	}

	@Test
	void deletingYourOwnAccountGivesConflict() throws Exception {
		doThrow(new ConflictException("own account")).when(userService).delete(USER_ID, USER_ID);

		mockMvc.perform(delete("/api/users/" + USER_ID).with(asAdmin()))
				.andExpect(status().isConflict());
	}

	@Test
	void adminCanMakeAnotherUserAdmin() throws Exception {
		when(userService.promote(12L))
				.thenReturn(new UserResponse(12L, "mia", "mia@example.com", Role.ADMIN));

		mockMvc.perform(put("/api/users/12/admin").with(asAdmin()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"));
	}

	@Test
	void userMayNotMakeAnAdmin() throws Exception {
		mockMvc.perform(put("/api/users/12/admin").with(asUser()))
				.andExpect(status().isForbidden());
		verifyNoInteractions(userService);
	}

	@Test
	void makingAnUnknownUserAdminGivesNotFound() throws Exception {
		when(userService.promote(99L)).thenThrow(new ResourceNotFoundException("User", 99L));

		mockMvc.perform(put("/api/users/99/admin").with(asAdmin()))
				.andExpect(status().isNotFound());
	}

	@Test
	void makingAnAdminAdminAgainGivesConflict() throws Exception {
		when(userService.promote(12L)).thenThrow(new ConflictException("already admin"));

		mockMvc.perform(put("/api/users/12/admin").with(asAdmin()))
				.andExpect(status().isConflict());
	}

	@Test
	void adminCanDeleteAnyReview() throws Exception {
		mockMvc.perform(delete("/api/admin/reviews/5").with(asAdmin()))
				.andExpect(status().isNoContent());
		verify(reviewService).deleteAsAdmin(5L);
	}

	@Test
	void deletingAnUnknownReviewGivesNotFound() throws Exception {
		doThrow(new ResourceNotFoundException("Review", 5L)).when(reviewService).deleteAsAdmin(5L);

		mockMvc.perform(delete("/api/admin/reviews/5").with(asAdmin()))
				.andExpect(status().isNotFound());
	}

	@Test
	void userMayNotModerateReviews() throws Exception {
		mockMvc.perform(delete("/api/admin/reviews/5").with(asUser()))
				.andExpect(status().isForbidden());
		verifyNoInteractions(reviewService);
	}
}
