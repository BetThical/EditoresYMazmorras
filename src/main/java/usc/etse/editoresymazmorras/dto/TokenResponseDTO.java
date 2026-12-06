package usc.etse.editoresymazmorras.dto;

// Respuesta de /auth/login y /auth/refresh.
// `token` es el access token JWT; `refreshToken` es opaco y se guarda en BD.
public record TokenResponseDTO(String token, String refreshToken) {
}
