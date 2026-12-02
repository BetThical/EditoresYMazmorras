package usc.etse.editoresymazmorras.service;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usc.etse.editoresymazmorras.dto.CrearUsuarioDTO;
import usc.etse.editoresymazmorras.dto.JuegoDTO;
import usc.etse.editoresymazmorras.dto.UsuarioDTO;
import usc.etse.editoresymazmorras.exception.NoAutenticadoException;
import usc.etse.editoresymazmorras.exception.NoEncontradoException;
import usc.etse.editoresymazmorras.exception.PeticionInvalidaException;
import usc.etse.editoresymazmorras.model.Juego;
import usc.etse.editoresymazmorras.model.Usuario;
import usc.etse.editoresymazmorras.repository.JuegoRepository;
import usc.etse.editoresymazmorras.repository.UsuarioRepository;

@Service
public class JuegoService {
    private final JuegoRepository juegos;
    public JuegoService(JuegoRepository juegos){
        this.juegos=juegos;
    }
    @Transactional
    public JuegoDTO anadirJuego(JuegoDTO body) {
        Juego j = new Juego();
        j.setMazmorra(body.mazmorra());
        return JuegoDTO.de(juegos.save(j));
    }
}
