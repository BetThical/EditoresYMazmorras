package usc.etse.editoresymazmorras.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import usc.etse.editoresymazmorras.dto.LoginRequestDTO;
import usc.etse.editoresymazmorras.dto.RefreshRequestDTO;
import usc.etse.editoresymazmorras.dto.RexistroRequestDTO;
import usc.etse.editoresymazmorras.dto.TokenResponseDTO;
import usc.etse.editoresymazmorras.dto.UsuarioResumoDTO;
import usc.etse.editoresymazmorras.exception.NoAutenticadoException;
import usc.etse.editoresymazmorras.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Autenticación", description = "Operaciones para gestionar las sesiones y la autorización.")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @Operation(
            summary = "Registrarse.",
            description = "Usa el nombre de usuario, el correo y la contraseña del RexistroRequestDTO para registrarse. El apodo (nombre) es opcional y, si no se indica, se usa el nombre de usuario."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Se ha registrado con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResumoDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los datos son inválidos.",
                    content = @Content
            )
    })
    @PostMapping("/rexistro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResumoDTO registrar(
            @Parameter(description = "Datos necesarios para registrarse, siguiendo el tipo RexistroRequestDTO.", required = true)
            @Valid @RequestBody RexistroRequestDTO datos) {
        return auth.registrar(datos);
    }

    @Operation(
            summary = "Iniciar sesión.",
            description = "Usa el nombre de usuario y la contraseña pasados en el LoginRequestDTO del cuerpo para iniciar sesión."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ha iniciado sesión con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TokenResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Las credenciales son inválidas.",
                    content = @Content
            )
    })
    @PostMapping("/login")
    public TokenResponseDTO login(
            @Parameter(description = "Datos necesarios para iniciar sesión, siguiendo el tipo LoginRequestDTO.", required = true)
            @Valid @RequestBody LoginRequestDTO credenciales) {
        return auth.login(credenciales);
    }

    @Operation(
            summary = "Refrescar sesión.",
            description = "Usa el token de refresco del RefreshRequestDTO del cuerpo para refrescar la sesión y devolver un nuevo token de acceso."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ha refrescado la sesión con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TokenResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Las credenciales son inválidas.",
                    content = @Content
            )
    })
    @PostMapping("/refresh")
    public TokenResponseDTO refresh(
            @Parameter(description = "Datos necesarios para refrescar la sesión, siguiendo el tipo RefreshRequestDTO.", required = true)
            @Valid @RequestBody RefreshRequestDTO request) {
        return auth.refresh(request.refreshToken());
    }

    @Operation(
            summary = "Cerrar sesión.",
            description = "Invalida el token de refresco del RefreshRequestDTO del cuerpo."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Ha cerrado sesión con éxito.",
                    content = @Content
            )
    })
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @Parameter(description = "Datos necesarios para refrescar la sesión y que invalidaremos, siguiendo el tipo RefreshRequestDTO.", required = true)
            @Valid @RequestBody RefreshRequestDTO request) {
        auth.logout(request.refreshToken());
    }

    @Operation(
            summary = "Ver datos de tu usuario.",
            description = "Recibe tu autenticación y devuelve los datos de tu cuenta."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "La devolución de datos fue exitosa.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResumoDTO.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Las credenciales son inválidas.",
                    content = @Content
            )
    })
    @GetMapping("/me")
    public UsuarioResumoDTO me(Authentication authentication) {
        //Se da código de respuesta 401 si no tenemos Authentication.
        if (authentication == null) {
            throw new NoAutenticadoException("Falta autenticación");
        }
        return auth.me(authentication.getName());
    }
}
