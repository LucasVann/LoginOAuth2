package ar.com.lucas.loginOAuth2.dto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public record ApiResponse<T>(int status, String message, boolean success, T data) {

	public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
		return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(200, message, true, data));
	}

	public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
		return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(201, message, true, data));
	}

	public static <T> ResponseEntity<ApiResponse<T>> badRequest(String message) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(400, message, false, null));
	}

	public static <T> ResponseEntity<ApiResponse<T>> unauthorized(String message) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>(401, message, false, null));
	}

	public static <T> ResponseEntity<ApiResponse<T>> notFound(String message) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(404, message, false, null));
	}

	public static <T> ResponseEntity<ApiResponse<T>> internalError(String message) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ApiResponse<>(500, message, false, null));
	}
}