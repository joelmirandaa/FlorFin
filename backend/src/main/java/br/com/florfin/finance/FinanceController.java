package br.com.florfin.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import br.com.florfin.card.Card;
import br.com.florfin.category.Category;
import br.com.florfin.category.CategoryService;
import br.com.florfin.common.BusinessException;
import br.com.florfin.common.Kind;
import br.com.florfin.common.Money;
import br.com.florfin.common.YearMonths;
import br.com.florfin.transaction.Transaction;
import br.com.florfin.transaction.TransactionController.DisplayStatus;
import br.com.florfin.transaction.TransactionController.TransactionDto;
import br.com.florfin.user.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Dashboard, calendário e relatórios: só leitura, tudo calculado pelo {@link Ledger}. */
@RestController
@RequestMapping("/api")
public class FinanceController {

    public record InvoiceSummaryDto(UUID cardId, String cardName, String month, LocalDate dueDate, BigDecimal total,
            Ledger.InvoiceStatus status) {

        static InvoiceSummaryDto from(Ledger.Invoice invoice) {
            return new InvoiceSummaryDto(invoice.card().getId(), invoice.card().getName(), invoice.month().toString(),
                    invoice.dueDate(), invoice.total(), invoice.status());
        }
    }

    public record CategoryTotalDto(UUID categoryId, String name, BigDecimal total) {
    }

    public record BalancePointDto(LocalDate date, BigDecimal balance, boolean projected) {
    }

    public record DashboardDto(
            String month,
            LocalDate today,
            boolean hasAccounts,
            BigDecimal currentBalance,
            BigDecimal projectedEndOfMonth,
            BigDecimal availableToSpend,
            Ledger.MonthSummary summary,
            List<TransactionDto> upcomingIncome,
            List<TransactionDto> upcomingExpenses,
            List<TransactionDto> overdue,
            List<InvoiceSummaryDto> invoices,
            List<CategoryTotalDto> expensesByCategory,
            List<BalancePointDto> balanceSeries) {
    }

    public record CalendarItemDto(String type, String description, BigDecimal amount, String status,
            UUID transactionId, UUID cardId, String invoiceMonth) {
    }

    public record CalendarDayDto(LocalDate date, BigDecimal balance, boolean projected, List<CalendarItemDto> items) {
    }

    public record CalendarDto(String month, List<CalendarDayDto> days) {
    }

    public record MonthReportDto(String month, BigDecimal income, BigDecimal incomeReceived, BigDecimal expenses,
            BigDecimal expensesPaid, BigDecimal balanceEnd, boolean projected) {
    }

    public record ReportDto(String from, String to, List<MonthReportDto> months,
            List<CategoryTotalDto> expensesByCategory, List<CategoryTotalDto> incomeByCategory) {
    }

    private static final int UPCOMING_DAYS = 7;
    private static final int MAX_REPORT_MONTHS = 36;

    private final LedgerLoader ledgerLoader;
    private final CategoryService categoryService;
    private final CurrentUser currentUser;

    public FinanceController(LedgerLoader ledgerLoader, CategoryService categoryService, CurrentUser currentUser) {
        this.ledgerLoader = ledgerLoader;
        this.categoryService = categoryService;
        this.currentUser = currentUser;
    }

    @GetMapping("/dashboard")
    DashboardDto dashboard(@RequestParam(required = false) String month) {
        UUID userId = currentUser.id();
        YearMonth yearMonth = YearMonths.parseOrCurrent(month);
        Ledger ledger = ledgerLoader.load(userId);
        LocalDate today = ledger.today();
        LocalDate end = yearMonth.atEndOfMonth();
        LocalDate upcomingLimit = today.plusDays(UPCOMING_DAYS);

        List<TransactionDto> upcomingIncome = new ArrayList<>();
        List<TransactionDto> upcomingExpenses = new ArrayList<>();
        List<TransactionDto> overdue = new ArrayList<>();
        ledger.transactions().stream()
                .filter(tx -> !tx.isCardPurchase())
                .sorted(Comparator.comparing(Transaction::getDueDate))
                .map(tx -> TransactionDto.from(tx, today))
                .forEach(dto -> {
                    boolean upcoming = !dto.date().isBefore(today) && !dto.date().isAfter(upcomingLimit);
                    if (dto.status() == DisplayStatus.ATRASADA) {
                        overdue.add(dto);
                    } else if (upcoming && dto.status() == DisplayStatus.PREVISTA) {
                        upcomingIncome.add(dto);
                    } else if (upcoming && dto.status() == DisplayStatus.PENDENTE) {
                        upcomingExpenses.add(dto);
                    }
                });

        List<InvoiceSummaryDto> invoices = ledger.cards().stream()
                .filter(card -> !card.isArchived())
                .map(card -> nextInvoice(ledger, card))
                .map(InvoiceSummaryDto::from)
                .toList();

        LocalDate seriesStart = yearMonth.atDay(1);
        Map<LocalDate, BigDecimal> daily = ledger.dailyBalance(seriesStart, end);
        List<BalancePointDto> series = daily.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new BalancePointDto(entry.getKey(), entry.getValue(), !entry.getKey().isBefore(today)))
                .toList();

        BigDecimal projectedEnd = end.isBefore(today) ? ledger.balanceAt(end) : ledger.projectionAt(end);
        return new DashboardDto(
                yearMonth.toString(),
                today,
                !ledger.accounts().isEmpty(),
                ledger.currentBalance(),
                projectedEnd,
                ledger.availableToSpend(yearMonth).orElse(null),
                ledger.summary(yearMonth),
                upcomingIncome,
                upcomingExpenses,
                overdue,
                invoices,
                totalsByCategory(userId, ledger, yearMonth, yearMonth, Kind.DESPESA),
                series);
    }

    @GetMapping("/calendar")
    CalendarDto calendar(@RequestParam(required = false) String month) {
        UUID userId = currentUser.id();
        YearMonth yearMonth = YearMonths.parseOrCurrent(month);
        Ledger ledger = ledgerLoader.load(userId);
        LocalDate today = ledger.today();
        Map<LocalDate, List<CalendarItemDto>> items = new HashMap<>();

        for (Transaction tx : ledger.transactions()) {
            if (!YearMonth.from(tx.getDueDate()).equals(yearMonth)) {
                continue;
            }
            TransactionDto dto = TransactionDto.from(tx, today);
            String type = tx.isCardPurchase() ? "COMPRA_CARTAO" : tx.getKind().name();
            items.computeIfAbsent(tx.getDueDate(), d -> new ArrayList<>()).add(new CalendarItemDto(type,
                    tx.getDescription(), tx.getAmount(), dto.status().name(), tx.getId(), tx.getCardId(),
                    dto.invoiceMonth()));
        }
        for (Card card : ledger.cards()) {
            for (Ledger.Invoice invoice : ledger.invoices(card)) {
                if (YearMonth.from(invoice.dueDate()).equals(yearMonth) && invoice.total().signum() > 0) {
                    items.computeIfAbsent(invoice.dueDate(), d -> new ArrayList<>()).add(new CalendarItemDto("FATURA",
                            "Fatura " + card.getName(), invoice.total(), invoice.status().name(), null, card.getId(),
                            invoice.month().toString()));
                }
            }
        }

        Map<LocalDate, BigDecimal> daily = ledger.dailyBalance(yearMonth.atDay(1), yearMonth.atEndOfMonth());
        List<CalendarDayDto> days = new ArrayList<>();
        for (LocalDate day = yearMonth.atDay(1); !day.isAfter(yearMonth.atEndOfMonth()); day = day.plusDays(1)) {
            days.add(new CalendarDayDto(day, daily.get(day), !day.isBefore(today),
                    items.getOrDefault(day, List.of())));
        }
        return new CalendarDto(yearMonth.toString(), days);
    }

    @GetMapping("/reports")
    ReportDto reports(@RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        UUID userId = currentUser.id();
        YearMonth end = YearMonths.parseOrCurrent(to);
        YearMonth start = from == null || from.isBlank() ? end.minusMonths(5) : YearMonths.parseOrCurrent(from);
        if (start.isAfter(end)) {
            throw new BusinessException("O início do período precisa ser antes do fim.");
        }
        if (start.plusMonths(MAX_REPORT_MONTHS).isBefore(end)) {
            throw new BusinessException("Escolha um período de até 3 anos.");
        }
        Ledger ledger = ledgerLoader.load(userId);
        LocalDate today = ledger.today();

        List<MonthReportDto> months = new ArrayList<>();
        for (YearMonth month = start; !month.isAfter(end); month = month.plusMonths(1)) {
            Ledger.MonthSummary summary = ledger.summary(month);
            LocalDate last = month.atEndOfMonth();
            boolean projected = !last.isBefore(today);
            months.add(new MonthReportDto(month.toString(),
                    Money.of(summary.incomeReceived().add(summary.incomeExpected())),
                    summary.incomeReceived(),
                    Money.of(summary.expensesPaid().add(summary.expensesPending())),
                    summary.expensesPaid(),
                    projected ? ledger.projectionAt(last) : ledger.balanceAt(last),
                    projected));
        }
        return new ReportDto(start.toString(), end.toString(), months,
                totalsByCategory(userId, ledger, start, end, Kind.DESPESA),
                totalsByCategory(userId, ledger, start, end, Kind.RECEITA));
    }

    /** Primeira fatura ainda não paga com valor; se não houver, a fatura atual. */
    private static Ledger.Invoice nextInvoice(Ledger ledger, Card card) {
        return ledger.invoices(card).stream()
                .filter(invoice -> invoice.payment() == null && invoice.total().signum() > 0)
                .findFirst()
                .orElseGet(() -> ledger.currentInvoice(card));
    }

    /**
     * Totais por categoria no período, pela data de cada lançamento (compras no cartão pela data da compra).
     * Aqui cada compra aparece uma vez; o pagamento da fatura não é somado de novo.
     */
    private List<CategoryTotalDto> totalsByCategory(UUID userId, Ledger ledger, YearMonth from, YearMonth to,
            Kind kind) {
        Map<UUID, String> names = new HashMap<>();
        for (Category category : categoryService.list(userId)) {
            names.put(category.getId(), category.getName());
        }
        Map<UUID, BigDecimal> totals = new LinkedHashMap<>();
        for (Transaction tx : ledger.transactions()) {
            YearMonth month = YearMonth.from(tx.getDueDate());
            if (tx.getKind() == kind && !month.isBefore(from) && !month.isAfter(to)) {
                totals.merge(tx.getCategoryId(), tx.getAmount(), BigDecimal::add);
            }
        }
        return totals.entrySet().stream()
                .map(entry -> new CategoryTotalDto(entry.getKey(),
                        entry.getKey() == null ? "Sem categoria" : names.getOrDefault(entry.getKey(), "Sem categoria"),
                        Money.of(entry.getValue())))
                .sorted(Comparator.comparing(CategoryTotalDto::total).reversed())
                .toList();
    }
}
