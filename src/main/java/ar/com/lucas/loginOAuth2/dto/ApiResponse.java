package ar.com.lucas.loginOAuth2.dto;

public record ApiResponse<T>(
	    String message,
	    boolean success,
	    T data
	) {
	    // Constructor estático para Éxito (ayuda a la inferencia)
	    public static <T> ApiResponse<T> success(String message, T data) {
	        return new ApiResponse<>(message, true, data);
	    }

	    // Constructor estático para Error
	    public static <T> ApiResponse<T> error(String message) {
	        return new ApiResponse<>(message, false, null);
	    }
	}