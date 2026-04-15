package ar.com.lucas.loginOAuth2.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ar.com.lucas.loginOAuth2.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// Errores de validación (@Valid)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseEntity<ApiResponse<Object>>> handleValidation(MethodArgumentNotValidException ex) {
		String msg = ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
		return ResponseEntity.badRequest().body(ApiResponse.badRequest(msg));
	}

	// Errores de lógica (Lanzados desde el Service)
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ResponseEntity<ApiResponse<Object>>> handleRuntime(RuntimeException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.badRequest(ex.getMessage()));
	}

	// Todos los erores
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResponseEntity<ApiResponse<Object>>> handleAll(Exception ex) {
		log.error("Error no controlado en el servidor: ", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ApiResponse.internalError("Ups! Algo salió mal. El equipo técnico ya fue notificado."));
	}
}
