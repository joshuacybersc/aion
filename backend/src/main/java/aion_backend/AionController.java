package aion_backend;

import java.util.Map;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = {
    "http://127.0.0.1:5500",
    "http://localhost:5500"
})

@RestController
public class AionController {

    private final PasswordServices passwordServices;

    public AionController(PasswordServices passwordServices) {
        this.passwordServices = passwordServices;
    }

    private static final Logger logger =
    LoggerFactory.getLogger(AionController.class);

    @PostMapping("/api/usuarios")
    public ResponseEntity<Map<String, String>> cadastrarUsuario(
        @RequestBody Map<String, String> dados) {

        String usuario = dados.get("usuario");
        String senha = dados.get("senha");

        if (usuario == null || usuario.isBlank()
            || senha == null || senha.length() < 8) {
            return ResponseEntity.badRequest().body(Map.of(
                "mensagem", "Informe um usuário e uma senha com pelo menos 8 caracteres."
            ));
        }

        String senhaHash = passwordServices.hashPassword(senha);

        String sql = """
            INSERT INTO usuarios (usuario, senha_hash)
            VALUES (?, ?)
            """;

        try (
            Connection conexao = BancoDeDados.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setString(1, usuario);
            comando.setString(2, senhaHash);
            comando.executeUpdate();
            logger.info("Novo usuário cadastrado com sucesso.");

        } catch (SQLException erro) {
            return ResponseEntity.badRequest().body(Map.of(
                "mensagem", "Não foi possível cadastrar. Verifique se o usuário já existe."
            ));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
            "mensagem", "Usuário cadastrado com sucesso!"
        ));
    }

       
    
    @PostMapping("/api/login")
    public ResponseEntity<Map<String, String>> login(
        @RequestBody Map<String, String> dados) {

        String usuario = dados.get("usuario");
        String senha = dados.get("senha");

        if (usuario == null || usuario.isBlank()
            || senha == null || senha.isBlank()) {

            logger.warn("Tentativa de login com campos vazios.");

            return ResponseEntity.badRequest().body(Map.of(
                "mensagem", "Informe usuário e senha."
            ));
        }

        String sql = """
            SELECT senha_hash FROM usuarios
            WHERE usuario = ?
            """;

        try (
            Connection conexao = BancoDeDados.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setString(1, usuario);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    String hash = resultado.getString("senha_hash");

                    if (passwordServices.verificarSenha(senha, hash)) {

                        logger.info("Login realizado com sucesso.");

                        return ResponseEntity.ok(Map.of(
                            "mensagem", "Login realizado com sucesso!"
                        ));
                    }
                }

            }

        } catch (SQLException erro) {

            logger.error("Erro interno durante o login.", erro);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("mensagem", "Erro interno ao realizar login."));
        }

        logger.warn("Tentativa de login com credenciais inválidas.");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
            "mensagem", "Usuário ou senha inválidos."
        ));
    }


    @PostMapping("/api/profissionais")
    public ResponseEntity<Map<String, String>> prof(
        @RequestBody Map<String, String> infos) {

        String sql = """
            INSERT INTO profissionais 
            (nome, servico, categoria, cidade, cidade_nome, descricao, telefone)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        String nome = infos.get("nome");
        String servico = infos.get("servico");
        String categoria = infos.get("categoria");
        String cidade = infos.get("cidade");
        String cidade_nome = infos.get("cidade_nome");
        String descricao = infos.get("descricao");
        String telefone = infos.get("telefone");

        if (nome == null || nome.isBlank() || servico == null || servico.isBlank() || categoria == null || categoria.isBlank() || cidade == null || cidade.isBlank() || cidade_nome == null || cidade_nome.isBlank() || descricao == null || descricao.isBlank() || telefone == null || telefone.isBlank()) {
            return ResponseEntity
                .badRequest()
                .body(Map.of("mensagem", "Informe nome, serviço, cidade."));
        }

        try (
            Connection conexao = BancoDeDados.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql);
        ) {
            comando.setString(1, nome);
            comando.setString(2, servico);
            comando.setString(3, categoria);
            comando.setString(4, cidade);
            comando.setString(5, cidade_nome);
            comando.setString(6, descricao);
            comando.setString(7, telefone);
            comando.executeUpdate();
        } catch (SQLException erro) {
            return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("mensagem", "Erro ao cadastrar profissional."));
        }

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of("mensagem", "Informações criadas!"));
    }
}