package cl.gaselvolcan.backend.usuario;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repository.findByActivoTrue();
    }

    public Usuario crear(UsuarioController.UsuarioRequest datos) {
        if (datos.clave() == null || datos.clave().isBlank()) {
            throw error(HttpStatus.BAD_REQUEST, "Debes ingresar una contraseña.");
        }
        Usuario usuario = new Usuario();
        copiar(datos, usuario);
        return repository.save(usuario);
    }

    public Usuario actualizar(Long id, UsuarioController.UsuarioRequest datos) {
        Usuario usuario = editable(id);
        copiar(datos, usuario);
        return usuario;
    }

    public void eliminar(Long id) {
        editable(id).setActivo(false);
    }

    private Usuario editable(Long id) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "La cuenta no existe."));
        if (usuario.getRol() == Rol.ADMIN) {
            throw error(HttpStatus.FORBIDDEN, "No se puede modificar una cuenta administradora.");
        }
        return usuario;
    }

    private void copiar(UsuarioController.UsuarioRequest d, Usuario usuario) {
        if (d.rol() == Rol.ADMIN) {
            throw error(HttpStatus.FORBIDDEN, "No se pueden crear administradores desde el panel.");
        }
        String run = d.run().trim().toUpperCase();
        String correo = d.correo().trim().toLowerCase();

        repository.findByCorreo(correo)
                .filter(otro -> !otro.getId().equals(usuario.getId()))
                .ifPresent(otro -> { throw error(HttpStatus.CONFLICT, "Ese correo ya está registrado."); });
        repository.findByRun(run)
                .filter(otro -> !otro.getId().equals(usuario.getId()))
                .ifPresent(otro -> { throw error(HttpStatus.CONFLICT, "Ese RUN ya está registrado."); });

        if (d.rol() == Rol.CLIENTE) {
            ValidadorDireccion.validar(d.region(), d.comuna(), d.calle(), d.numero(),
                    d.departamento(), d.referencia());
        }

        usuario.setRun(run);
        usuario.setCorreo(correo);
        usuario.setNombre(d.nombre().trim());
        usuario.setApellidoPaterno(d.apellidoPaterno().trim());
        usuario.setApellidoMaterno(d.apellidoMaterno());
        usuario.setRol(d.rol());
        usuario.setRegion(d.region());
        usuario.setComuna(d.comuna());
        usuario.setCalle(d.calle());
        usuario.setNumero(d.numero());
        usuario.setDepartamento(d.departamento());
        usuario.setReferencia(d.referencia());
        if (d.clave() != null && !d.clave().isBlank()) {
            usuario.setClaveHash(passwordEncoder.encode(d.clave()));
        }
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}
