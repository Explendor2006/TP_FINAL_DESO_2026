package ar.edu.utn.frsf.deso.evaluaciones.adapter;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IUsuarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Consultor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Patrón Adapter: adapta la autenticación de consultores (simulada sobre la tabla usuario/consultor con hash SHA-256)
 * a la interfaz {@link IAutenticacionLDAP} definida en el diseño.
 */
@Component
public class AdaptadorLDAP implements IAutenticacionLDAP {

    private final IUsuarioDAO usuarioDAO;

    public AdaptadorLDAP(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public Optional<Consultor> autenticar(String usuario, String password) {
        if (usuario == null || password == null) {
            return Optional.empty();
        }
        String passwordHash = sha256Hex(password);
        return usuarioDAO.buscarConsultorPorUsuario(usuario.trim().toUpperCase())
                .filter(Consultor::estaActivo)
                .filter(consultor -> passwordHash.equalsIgnoreCase(consultor.getPasswordHash()));
    }

    static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }
}
