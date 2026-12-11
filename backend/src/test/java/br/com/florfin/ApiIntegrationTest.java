package br.com.florfin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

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
        // Bruno só enxerga as próprias carteiras padrão.
        List<String> brunoAccounts = JsonPath.read(getJson(bruno, "/api/accounts"), "$[*].name");
        assertThat(brunoAccounts).containsExactlyInAnyOrder("Dinheiro em espécie", "Salário");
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

    // ------------------------------------------------------------ fluxos da reestruturação

    private String send(MockHttpSession session, MockHttpServletRequestBuilder request,
            String body, int expectedStatus) throws Exception {
        return mvc.perform(request.session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString();
    }

    private String getJson(MockHttpSession session, String path) throws Exception {
        return mvc.perform(get(path).session(session)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    /** Campo numérico de uma carteira da lista, achada pelo id (a lista também traz as carteiras padrão). */
    private static double accountField(String json, String listPath, String accountId, String field) {
        List<Number> values = JsonPath.read(json, listPath + "[?(@.id == '" + accountId + "')]." + field);
        assertThat(values).hasSize(1);
        return values.get(0).doubleValue();
    }

    private static double number(String json, String path) {
        return ((Number) JsonPath.read(json, path)).doubleValue();
    }

    private String yearRange() {
        LocalDate today = LocalDate.now();
        return "from=" + today.minusMonths(1) + "&to=" + today.plusMonths(14);
    }

    @Test
    void contaComSalarioRecorrenteSoEntraNoSaldoQuandoRecebido() throws Exception {
        MockHttpSession ana = register("ana");
        LocalDate today = LocalDate.now();
        String account = JsonPath.read(send(ana, post("/api/accounts"), """
                {"name": "Salário Tecban", "institution": "Tecban", "type": "CORRENTE", "initialBalance": 1000.00,
                 "balanceDate": "%s",
                 "income": {"description": "Salário", "amount": 1500.00, "date": "%s", "recurring": true,
                            "frequency": "MENSAL"}}
                """.formatted(today, today), 201), "$.id");

        // 1 e 2: o salário aparece como receita prevista, todo mês, sem mexer no saldo.
        String list = getJson(ana, "/api/transactions?kind=RECEITA&accountId=" + account + "&" + yearRange());
        assertThat((Integer) JsonPath.read(list, "$.length()")).isEqualTo(12);
        assertThat((List<String>) JsonPath.read(list, "$[*].status"))
                .containsOnly("PREVISTA");
        String dashboard = getJson(ana, "/api/dashboard");
        assertThat(number(dashboard, "$.currentBalance")).isEqualTo(1000.00);
        assertThat(number(dashboard, "$.availableToSpend")).isEqualTo(1000.00);
        assertThat(number(dashboard, "$.summary.incomeExpected")).isEqualTo(1500.00);
        assertThat(accountField(dashboard, "$.accounts", account, "expectedIncome")).isEqualTo(1500.00);

        // 3: confirmar o recebimento aumenta o saldo da conta.
        String first = JsonPath.read(list, "$[0].id");
        send(ana, post("/api/transactions/" + first + "/settle"), "{\"accountId\": \"%s\"}".formatted(account), 200);
        dashboard = getJson(ana, "/api/dashboard");
        assertThat(number(dashboard, "$.currentBalance")).isEqualTo(2500.00);
        assertThat(number(dashboard, "$.summary.incomeReceived")).isEqualTo(1500.00);
        assertThat(accountField(dashboard, "$.accounts", account, "balance")).isEqualTo(2500.00);

        // Alterar o valor refaz só as previsões futuras: o recebido fica, nada se repete na mesma data.
        send(ana, put("/api/accounts/" + account), """
                {"name": "Salário Tecban", "institution": "Tecban", "type": "CORRENTE", "initialBalance": 1000.00,
                 "balanceDate": "%s",
                 "income": {"description": "Salário", "amount": 1600.00, "date": "%s", "recurring": true,
                            "frequency": "MENSAL"}}
                """.formatted(today, today), 200);
        list = getJson(ana, "/api/transactions?kind=RECEITA&accountId=" + account + "&" + yearRange());
        List<String> dates = JsonPath.read(list, "$[*].date");
        assertThat(dates).doesNotHaveDuplicates();
        assertThat((List<String>) JsonPath.read(list,
                "$[?(@.status == 'RECEBIDA')].date")).containsExactly(today.toString());
        assertThat((List<Double>) JsonPath.read(list,
                "$[?(@.status == 'PREVISTA')].amount")).allMatch(amount -> amount == 1600.00);

        // A conta tem movimentação: não pode ser excluída, só arquivada.
        send(ana, delete("/api/accounts/" + account), "", 422);
        send(ana, post("/api/accounts/" + account + "/archive"), "{}", 200);
    }

    @Test
    void contaSemMovimentacaoPodeSerExcluidaELevaAsPrevisoes() throws Exception {
        MockHttpSession ana = register("ana");
        LocalDate today = LocalDate.now();
        String account = JsonPath.read(send(ana, post("/api/accounts"), """
                {"name": "Freela", "type": "CORRENTE", "initialBalance": 0, "balanceDate": "%s",
                 "income": {"amount": 300.00, "date": "%s", "recurring": true, "frequency": "QUINZENAL"}}
                """.formatted(today, today), 201), "$.id");
        String list = getJson(ana, "/api/transactions?kind=RECEITA&" + yearRange());
        assertThat((Integer) JsonPath.read(list, "$.length()")).isEqualTo(26);

        send(ana, delete("/api/accounts/" + account), "", 204);
        list = getJson(ana, "/api/transactions?kind=RECEITA&" + yearRange());
        assertThat((Integer) JsonPath.read(list, "$.length()")).isZero();
    }

    @Test
    void despesaMensalPagaPelaContaEExclusaoEstornam() throws Exception {
        MockHttpSession ana = register("ana");
        String account = createAccount(ana); // saldo 1000
        LocalDate today = LocalDate.now();

        // 4 e 5: internet mensal vira compromisso nos próximos meses.
        String created = send(ana, post("/api/transactions"), """
                {"kind": "DESPESA", "description": "Internet", "amount": 85.00, "date": "%s",
                 "accountId": "%s", "frequency": "MENSAL"}
                """.formatted(today, account), 201);
        assertThat((Integer) JsonPath.read(created, "$.length()")).isEqualTo(12);
        String internet = JsonPath.read(created, "$[0].id");
        String dashboard = getJson(ana, "/api/dashboard");
        assertThat(number(dashboard, "$.summary.committed")).isEqualTo(85.00);
        assertThat(number(dashboard, "$.availableToSpend")).isEqualTo(915.00);
        assertThat((String) JsonPath.read(dashboard, "$.nextDue.description"))
                .isEqualTo("Internet");

        // 6, 7 e 8: pagar com a conta desconta uma única vez e atualiza o painel.
        send(ana, post("/api/transactions/" + internet + "/settle"), """
                {"accountId": "%s", "amount": 85.00, "date": "%s"}
                """.formatted(account, today), 200);
        send(ana, post("/api/transactions/" + internet + "/settle"), """
                {"accountId": "%s", "amount": 85.00, "date": "%s"}
                """.formatted(account, today), 422);
        dashboard = getJson(ana, "/api/dashboard");
        assertThat(number(dashboard, "$.currentBalance")).isEqualTo(915.00);
        assertThat(number(dashboard, "$.availableToSpend")).isEqualTo(915.00);
        assertThat(number(dashboard, "$.summary.expensesPaid")).isEqualTo(85.00);
        assertThat(number(dashboard, "$.summary.committed")).isEqualTo(0.00);
        String paid = getJson(ana, "/api/transactions/" + internet);
        assertThat((String) JsonPath.read(paid, "$.accountId")).isEqualTo(account);

        // Um lançamento pago não pode ficar sem conta (o valor sumiria do saldo).
        send(ana, put("/api/transactions/" + internet), """
                {"kind": "DESPESA", "description": "Internet", "amount": 85.00, "date": "%s"}
                """.formatted(today), 422);

        // 9: excluir o lançamento pago devolve o valor ao saldo.
        send(ana, delete("/api/transactions/" + internet), "", 204);
        dashboard = getJson(ana, "/api/dashboard");
        assertThat(number(dashboard, "$.currentBalance")).isEqualTo(1000.00);
    }

    @Test
    void excluirEstaEProximasPreservaOQueJaFoiPago() throws Exception {
        MockHttpSession ana = register("ana");
        String account = createAccount(ana);
        LocalDate today = LocalDate.now();
        String created = send(ana, post("/api/transactions"), """
                {"kind": "DESPESA", "description": "Academia", "amount": 100.00, "date": "%s",
                 "accountId": "%s", "frequency": "MENSAL"}
                """.formatted(today, account), 201);
        String first = JsonPath.read(created, "$[0].id");
        String second = JsonPath.read(created, "$[1].id");
        // Pagou adiantado a do mês que vem.
        send(ana, post("/api/transactions/" + second + "/settle"), "{\"accountId\": \"%s\"}".formatted(account), 200);

        send(ana, delete("/api/transactions/" + first + "?scope=FOLLOWING"), "", 204);

        String list = getJson(ana, "/api/transactions?" + yearRange());
        assertThat((List<String>) JsonPath.read(list, "$[*].id"))
                .containsExactly(second);
        assertThat(number(getJson(ana, "/api/dashboard"), "$.currentBalance"))
                .isEqualTo(900.00);
    }

    @Test
    void compraParceladaNoCartaoSoSaiDaContaNoPagamentoDaFatura() throws Exception {
        MockHttpSession ana = register("ana");
        String account = createAccount(ana);
        LocalDate today = LocalDate.now();
        String card = JsonPath.read(send(ana, post("/api/cards"), """
                {"name": "Roxinho", "creditLimit": 3000.00, "closingDay": 5, "dueDay": 12}
                """, 201), "$.id");

        // 10: parcelado no cartão compromete o limite, entra na fatura e não mexe na conta.
        send(ana, post("/api/installments"), """
                {"kind": "DESPESA", "description": "Geladeira", "totalAmount": 900.00,
                 "installments": 3, "firstDate": "%s", "cardId": "%s"}
                """.formatted(today, card), 201);
        String cardJson = getJson(ana, "/api/cards");
        assertThat(number(cardJson, "$[0].availableLimit")).isEqualTo(2100.00);
        assertThat(number(cardJson, "$[0].currentInvoice.total")).isEqualTo(300.00);
        assertThat(number(cardJson, "$[0].futureInstallments")).isEqualTo(600.00);
        String dashboard = getJson(ana, "/api/dashboard");
        assertThat(number(dashboard, "$.currentBalance")).isEqualTo(1000.00);
        assertThat(number(dashboard, "$.cards[0].invoiceTotal")).isEqualTo(300.00);
        assertThat(number(dashboard, "$.cards[0].futureInstallments")).isEqualTo(600.00);

        // 11: pagar a fatura sai da conta escolhida, uma vez só.
        String month = JsonPath.read(cardJson, "$[0].currentInvoice.month");
        send(ana, post("/api/cards/" + card + "/invoices/" + month + "/payment"), """
                {"accountId": "%s", "paidDate": "%s"}
                """.formatted(account, today), 200);
        send(ana, post("/api/cards/" + card + "/invoices/" + month + "/payment"), """
                {"accountId": "%s", "paidDate": "%s"}
                """.formatted(account, today), 422);
        dashboard = getJson(ana, "/api/dashboard");
        assertThat(number(dashboard, "$.currentBalance")).isEqualTo(700.00);
        assertThat(number(getJson(ana, "/api/cards"), "$[0].availableLimit"))
                .isEqualTo(2400.00);
    }

    @Test
    void tutorialApareceSoParaQuemAcabouDeSeCadastrar() throws Exception {
        MockHttpSession ana = register("ana");
        mvc.perform(get("/api/auth/me").session(ana)).andExpect(jsonPath("$.tutorialCompleted").value(false));
        send(ana, post("/api/auth/me/tutorial"), "{}", 200);
        mvc.perform(get("/api/auth/me").session(ana)).andExpect(jsonPath("$.tutorialCompleted").value(true));
    }

    @Test
    void cadastroCriaCarteirasPadraoZeradas() throws Exception {
        MockHttpSession ana = register("ana");
        String accounts = getJson(ana, "/api/accounts");
        assertThat((List<String>) JsonPath.read(accounts, "$[*].name"))
                .containsExactlyInAnyOrder("Dinheiro em espécie", "Salário");
        assertThat((List<String>) JsonPath.read(accounts, "$[*].type")).containsExactlyInAnyOrder("DINHEIRO", "CORRENTE");
        assertThat(number(accounts, "$[0].balance")).isZero();
        assertThat(number(accounts, "$[1].balance")).isZero();
    }

    @Test
    void carteiraSemDataDoSaldoUsaHojeERecebimentoLevaONome() throws Exception {
        MockHttpSession ana = register("ana");
        LocalDate today = LocalDate.now();
        String account = send(ana, post("/api/accounts"), """
                {"name": "Auxílio faculdade", "type": "CORRENTE", "initialBalance": 100.00,
                 "income": {"amount": 400.00, "date": "%s", "recurring": true, "frequency": "MENSAL"}}
                """.formatted(today), 201);
        assertThat((String) JsonPath.read(account, "$.balanceDate")).isEqualTo(today.toString());
        assertThat((String) JsonPath.read(account, "$.recurringIncome.description")).isEqualTo("Auxílio faculdade");
    }

    @Test
    void receitaManualEhAvulsaRecebidaENumaCarteira() throws Exception {
        MockHttpSession ana = register("ana");
        String account = createAccount(ana);
        String today = LocalDate.now().toString();

        // Sem carteira, recorrente ou ainda não recebida: recusada.
        send(ana, post("/api/transactions"), """
                {"kind": "RECEITA", "description": "Pix", "amount": 50.00, "date": "%s", "settled": true}
                """.formatted(today), 422);
        send(ana, post("/api/transactions"), """
                {"kind": "RECEITA", "description": "Freela", "amount": 50.00, "date": "%s", "accountId": "%s",
                 "frequency": "MENSAL", "settled": true, "settledDate": "%s"}
                """.formatted(today, account, today), 422);
        send(ana, post("/api/transactions"), """
                {"kind": "RECEITA", "description": "Freela", "amount": 50.00, "date": "%s", "accountId": "%s"}
                """.formatted(today, account), 422);

        // Avulsa, recebida hoje na carteira: soma no saldo.
        send(ana, post("/api/transactions"), """
                {"kind": "RECEITA", "description": "Manutenção", "amount": 200.00, "date": "%s", "accountId": "%s",
                 "frequency": "UNICA", "settled": true, "settledDate": "%s"}
                """.formatted(today, account, today), 201);
        String accounts = getJson(ana, "/api/accounts");
        assertThat(accountField(accounts, "$", account, "balance")).isEqualTo(1200.00);
    }
}
