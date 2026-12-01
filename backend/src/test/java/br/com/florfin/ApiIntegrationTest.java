package br.com.florfin;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/** Fluxos principais com banco PostgreSQL real (Testcontainers). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private MockHttpSession register(String name) throws Exception {
        MockHttpSession session = new MockHttpSession();
        String email = name + "-" + UUID.randomUUID() + "@exemplo.com";
        mvc.perform(post("/api/auth/register").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "email": "%s", "password": "senha-segura-123"}
                                """.formatted(name, email)))
                .andExpect(status().isCreated());
        return session;
    }

    private String createAccount(MockHttpSession session) throws Exception {
        String body = mvc.perform(post("/api/accounts").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Banco", "type": "CORRENTE", "initialBalance": 1000.00,
                                 "balanceDate": "%s"}
                                """.formatted(LocalDate.now().minusDays(1))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void rotasDaApiExigemLogin() throws Exception {
        mvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/transactions")).andExpect(status().isUnauthorized());
    }

    @Test
    void postSemTokenCsrfERecusado() throws Exception {
        MockHttpSession session = register("ana");
        mvc.perform(post("/api/accounts").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginComSenhaErradaNaoRevelaSeOEmailExiste() throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "ninguem@exemplo.com", "password": "qualquer"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-mail ou senha incorretos."));
    }

    @Test
    void usuarioNaoAcessaDadosDeOutro() throws Exception {
        MockHttpSession ana = register("ana");
        MockHttpSession bruno = register("bruno");
        String anaAccount = createAccount(ana);

        String created = mvc.perform(post("/api/transactions").session(ana).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind": "DESPESA", "description": "Aluguel", "amount": 900.00,
                                 "date": "%s", "accountId": "%s"}
                                """.formatted(LocalDate.now().plusDays(3), anaAccount)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String anaTx = JsonPath.read(created, "$[0].id");

        mvc.perform(get("/api/transactions/" + anaTx).session(bruno)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/transactions/" + anaTx).session(bruno).with(csrf()))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/accounts/" + anaAccount).session(bruno).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Invadida", "type": "CORRENTE", "initialBalance": 0, "balanceDate": "2026-01-01"}
                                """))
                .andExpect(status().isNotFound());
        // Bruno também não pode lançar usando a conta da Ana.
        mvc.perform(post("/api/transactions").session(bruno).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind": "RECEITA", "description": "Teste", "amount": 10.00,
                                 "date": "%s", "accountId": "%s"}
                                """.formatted(LocalDate.now(), anaAccount)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/accounts").session(bruno)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/transactions/" + anaTx).session(ana)).andExpect(status().isOk());
    }

    @Test
    void pagarDespesaAtualizaSaldoSemDuplicar() throws Exception {
        MockHttpSession ana = register("ana");
        String account = createAccount(ana);
        String created = mvc.perform(post("/api/transactions").session(ana).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind": "DESPESA", "description": "Energia", "amount": 120.00,
                                 "date": "%s", "accountId": "%s"}
                                """.formatted(LocalDate.now(), account)))
                .andReturn().getResponse().getContentAsString();
        String tx = JsonPath.read(created, "$[0].id");

        mvc.perform(post("/api/transactions/" + tx + "/settle").session(ana).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGA"));

        mvc.perform(get("/api/dashboard").session(ana))
                .andExpect(jsonPath("$.currentBalance").value(880.00))
                .andExpect(jsonPath("$.projectedEndOfMonth").value(880.00));

        mvc.perform(post("/api/transactions/" + tx + "/settle").session(ana).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void parcelamentoNoCartaoDistribuiNasFaturas() throws Exception {
        MockHttpSession ana = register("ana");
        createAccount(ana);
        String cardBody = mvc.perform(post("/api/cards").session(ana).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Roxinho", "creditLimit": 3000.00, "closingDay": 5, "dueDay": 12}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String card = JsonPath.read(cardBody, "$.id");

        mvc.perform(post("/api/installments").session(ana).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind": "DESPESA", "description": "Geladeira", "totalAmount": 1000.00,
                                 "installments": 3, "firstDate": "2026-03-01", "cardId": "%s"}
                                """.formatted(card)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.installmentAmount").value(333.33));

        mvc.perform(get("/api/cards/" + card + "/invoices/2026-03").session(ana))
                .andExpect(jsonPath("$.invoice.total").value(333.33))
                .andExpect(jsonPath("$.purchases[0].description").value("Geladeira (1/3)"));
        mvc.perform(get("/api/cards/" + card + "/invoices/2026-05").session(ana))
                .andExpect(jsonPath("$.invoice.total").value(333.34));
    }
}
