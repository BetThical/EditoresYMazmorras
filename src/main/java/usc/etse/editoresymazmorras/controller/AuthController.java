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

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/rexistro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResumoDTO registrar(@Valid @RequestBody RexistroRequestDTO datos) {
        return auth.registrar(datos);
    }

    @PostMapping("/login")
    public TokenResponseDTO login(@Valid @RequestBody LoginRequestDTO credenciales) {
        return auth.login(credenciales);
    }

    @PostMapping("/refresh")
    public TokenResponseDTO refresh(@Valid @RequestBody RefreshRequestDTO request) {
        return auth.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequestDTO request) {
        auth.logout(request.refreshToken());
    }

    @GetMapping("/me")
    public UsuarioResumoDTO me(Authentication authentication) {
        if (authentication == null) {
            throw new NoAutenticadoException("Falta autenticación");
        }
        return auth.me(authentication.getName());
    }
}
