package br.com.vitalink.security;

import br.com.vitalink.model.Cargo;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


class JwtServiceTests {

    private static final String SEGREDO = "segredo-de-teste-para-jwtservice-com-mais-de-32-caracteres";
    private static final String OUTRO_SEGREDO = "um-segredo-completamente-diferente-tambem-com-mais-de-32-caracteres";
    private static final long UMA_HORA_EM_MS = 3_600_000L;

    @Test
    void gerarTokenEValidarRetornaUsuarioAutenticadoComDadosCorretosTest() {
        JwtService jwtService = new JwtService(SEGREDO, UMA_HORA_EM_MS);

        String token = jwtService.gerarToken(42L, "ana@teste.com", Cargo.ADMIN);
        Optional<UsuarioAutenticado> resultado = jwtService.validar(token);

        assertTrue(resultado.isPresent());
        assertEquals(42L, resultado.get().id());
        assertEquals("ana@teste.com", resultado.get().email());
        assertEquals(Cargo.ADMIN, resultado.get().cargo());
    }

    @Test
    void validarComTokenExpiradoRetornaEmptyTest() {
        JwtService jwtServiceExpirado = new JwtService(SEGREDO, -1000L);

        String token = jwtServiceExpirado.gerarToken(1L, "ana@teste.com", Cargo.PACIENTE);

        assertTrue(jwtServiceExpirado.validar(token).isEmpty());
    }

    @Test
    void validarComAssinaturaAdulteradaRetornaEmptyTest() {
        JwtService jwtService = new JwtService(SEGREDO, UMA_HORA_EM_MS);
        String token = jwtService.gerarToken(1L, "ana@teste.com", Cargo.PACIENTE);

        String tokenAdulterado = token.substring(0, token.length() - 1)
                + (token.charAt(token.length() - 1) == 'A' ? 'B' : 'A');

        assertTrue(jwtService.validar(tokenAdulterado).isEmpty());
    }

    @Test
    void validarComAssinadoComOutroSegredoRetornaEmptyTest() {
        JwtService jwtServiceSegredoA = new JwtService(SEGREDO, UMA_HORA_EM_MS);
        JwtService jwtServiceSegredoB = new JwtService(OUTRO_SEGREDO, UMA_HORA_EM_MS);

        String token = jwtServiceSegredoA.gerarToken(1L, "ana@teste.com", Cargo.PACIENTE);

        assertTrue(jwtServiceSegredoB.validar(token).isEmpty());
    }

    @Test
    void validarComTokenNuloRetornaEmptyTest() {
        JwtService jwtService = new JwtService(SEGREDO, UMA_HORA_EM_MS);

        assertTrue(jwtService.validar(null).isEmpty());
    }

    @Test
    void validarComTokenEmBrancoRetornaEmptyTest() {
        JwtService jwtService = new JwtService(SEGREDO, UMA_HORA_EM_MS);

        assertTrue(jwtService.validar("   ").isEmpty());
    }

    @Test
    void validarComTokenMalformadoRetornaEmptyTest() {
        JwtService jwtService = new JwtService(SEGREDO, UMA_HORA_EM_MS);

        assertTrue(jwtService.validar("isso-nao-e-um-jwt").isEmpty());
    }

    
    @Test
    void validarComEmissorDiferenteRetornaEmptyTest() {
        JwtService jwtService = new JwtService(SEGREDO, UMA_HORA_EM_MS);
        SecretKey chave = Keys.hmacShaKeyFor(SEGREDO.getBytes(StandardCharsets.UTF_8));

        long agora = System.currentTimeMillis();
        String tokenComOutroEmissor = Jwts.builder()
                .issuer("outro-emissor")
                .subject("1")
                .claim("email", "ana@teste.com")
                .claim("cargo", Cargo.PACIENTE.name())
                .issuedAt(new Date(agora))
                .expiration(new Date(agora + UMA_HORA_EM_MS))
                .signWith(chave)
                .compact();

        assertTrue(jwtService.validar(tokenComOutroEmissor).isEmpty());
    }

    @Test
    void getExpiracaoSegundosRetornaValorConvertidoTest() {
        JwtService jwtService = new JwtService(SEGREDO, UMA_HORA_EM_MS);

        assertEquals(3600L, jwtService.getExpiracaoSegundos());
    }
}
