package br.com.vitalink;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Sobe o contexto Spring completo contra o H2 de teste.
 * Deve ser o primeiro a rodar e o primeiro a checar quando algo quebra.
 */
@SpringBootTest
class VitaLinkApplicationTests {

    @Test
    void contextLoads() {
    }
}
