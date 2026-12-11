package com.ark.investmentmanagement;

import com.ark.investmentmanagement.domain.EntryDirection;
import com.ark.investmentmanagement.domain.TransactionType;
import com.ark.investmentmanagement.web.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.docker.compose.enabled=false"
)
@AutoConfigureRestTestClient
class InvestmentPortalIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("investment_db")
            .withUsername("ark_user")
            .withPassword("ark_password");

    @Autowired
    private RestTestClient restClient;

    @Test
    void shouldCalculateCreditsDebitsAndAsOfReportsAcrossFundsAndInvestors() {
        UUID tenantId = UUID.randomUUID();
        String tenantHeader = tenantId.toString();

        FundResponse fund = restClient.post()
                .uri("/api/v1/funds")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new FundRequest("Alpha Fund", "ALPHA1", "USD"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(FundResponse.class)
                .returnResult()
                .getResponseBody();
        assertThat(fund).isNotNull();

        InvestorResponse inv1 = restClient.post()
                .uri("/api/v1/investors")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new InvestorRequest("Investor One", "inv1@example.com"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(InvestorResponse.class)
                .returnResult()
                .getResponseBody();

        InvestorResponse inv2 = restClient.post()
                .uri("/api/v1/investors")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new InvestorRequest("Investor Two", "inv2@example.com"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(InvestorResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(inv1).isNotNull();
        assertThat(inv2).isNotNull();

        // Credit: Contribution 1000 on 2026-01-10
        TransactionResponse contribution = restClient.post()
                .uri("/api/v1/transactions")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new TransactionRequest(
                        fund.id(), inv1.id(), LocalDate.of(2026, 1, 10),
                        new BigDecimal("1000.00"), TransactionType.CONTRIBUTION, "Initial"
                ))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TransactionResponse.class)
                .returnResult()
                .getResponseBody();
        assertThat(contribution).isNotNull();
        assertThat(contribution.direction()).isEqualTo(EntryDirection.CREDIT);

        // Credit: Interest Income 200 on 2026-02-10
        restClient.post()
                .uri("/api/v1/transactions")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new TransactionRequest(
                        fund.id(), inv1.id(), LocalDate.of(2026, 2, 10),
                        new BigDecimal("200.00"), TransactionType.INTEREST_INCOME, "Interest"
                ))
                .exchange()
                .expectStatus().isCreated();

        // Debit: Management Fee 50 and Distribution 150 on 2026-03-01
        restClient.post()
                .uri("/api/v1/transactions")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new TransactionRequest(
                        fund.id(), inv1.id(), LocalDate.of(2026, 3, 1),
                        new BigDecimal("50.00"), TransactionType.MANAGEMENT_FEE, "Fee"
                ))
                .exchange()
                .expectStatus().isCreated();

        restClient.post()
                .uri("/api/v1/transactions")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new TransactionRequest(
                        fund.id(), inv1.id(), LocalDate.of(2026, 3, 1),
                        new BigDecimal("150.00"), TransactionType.DISTRIBUTION, "Dist"
                ))
                .exchange()
                .expectStatus().isCreated();

        // Debit: General Expense 100 for inv2 on 2026-03-05
        restClient.post()
                .uri("/api/v1/transactions")
                .header("X-Tenant-Id", tenantHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new TransactionRequest(
                        fund.id(), inv2.id(), LocalDate.of(2026, 3, 5),
                        new BigDecimal("100.00"), TransactionType.GENERAL_EXPENSE, "Expense"
                ))
                .exchange()
                .expectStatus().isCreated();

        // As of 2026-02-28: only Contribution (1000) + Interest (200) = 1200
        FundReportResponse febReport = restClient.get()
                .uri("/api/v1/reports/funds/{fundId}?asOf=2026-02-28", fund.id())
                .header("X-Tenant-Id", tenantHeader)
                .exchange()
                .expectStatus().isOk()
                .expectBody(FundReportResponse.class)
                .returnResult()
                .getResponseBody();
        assertThat(febReport).isNotNull();
        assertThat(febReport.totals().totalCredits()).isEqualByComparingTo("1200.0000");
        assertThat(febReport.totals().totalDebits()).isEqualByComparingTo("0.0000");
        assertThat(febReport.totals().netValue()).isEqualByComparingTo("1200.0000");

        // As of 2026-03-31: Credits = 1200, Debits = 50 + 150 + 100 = 300, Net = 900
        FundReportResponse marReport = restClient.get()
                .uri("/api/v1/reports/funds/{fundId}?asOf=2026-03-31", fund.id())
                .header("X-Tenant-Id", tenantHeader)
                .exchange()
                .expectStatus().isOk()
                .expectBody(FundReportResponse.class)
                .returnResult()
                .getResponseBody();
        assertThat(marReport).isNotNull();
        assertThat(marReport.totals().totalCredits()).isEqualByComparingTo("1200.0000");
        assertThat(marReport.totals().totalDebits()).isEqualByComparingTo("300.0000");
        assertThat(marReport.totals().netValue()).isEqualByComparingTo("900.0000");

        // Investor 1 report as of 2026-03-31: 1200 credits - 200 debits = 1000
        InvestorReportResponse inv1Report = restClient.get()
                .uri("/api/v1/reports/investors/{investorId}?asOf=2026-03-31", inv1.id())
                .header("X-Tenant-Id", tenantHeader)
                .exchange()
                .expectStatus().isOk()
                .expectBody(InvestorReportResponse.class)
                .returnResult()
                .getResponseBody();
        assertThat(inv1Report).isNotNull();
        assertThat(inv1Report.totals().netValue()).isEqualByComparingTo("1000.0000");
    }
}
