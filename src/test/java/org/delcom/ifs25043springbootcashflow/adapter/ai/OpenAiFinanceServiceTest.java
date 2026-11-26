package org.delcom.ifs25043springbootcashflow.adapter.ai;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25043springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25043springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25043springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25043springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OpenAiFinanceServiceTest {

    private HttpServer server;
    private String serverUrl;
    private String mockResponseBody;
    private int mockResponseCode;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/chat/completions", exchange -> {
            byte[] bytes = mockResponseBody != null
                    ? mockResponseBody.getBytes(StandardCharsets.UTF_8)
                    : new byte[0];
            exchange.sendResponseHeaders(mockResponseCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        serverUrl = "http://localhost:" + server.getAddress().getPort();
        mockResponseCode = 200;
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void generatesTransactionsSuccessfully() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "[{\\"description\\": \\"Gaji Bulanan\\", \\"amount\\": 5000000, \\"type\\": \\"INCOME\\"}]"
                      }
                    }
                  ]
                }
                """;

        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl, "valid-key", "test-model");
        List<AiGeneratedTransaction> items = service.generateTransactions("Catatan gaji");

        assertEquals(1, items.size());
        assertEquals("Gaji Bulanan", items.get(0).description());
        assertEquals(5000000, items.get(0).amount());
        assertEquals(TransactionType.INCOME, items.get(0).type());
    }

    @Test
    void handlesCodeFenceInvalidItemsAndFallbackModel() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "```json\\n[{}, {\\"description\\": \\"   \\", \\"amount\\": 100, \\"type\\": \\"INCOME\\"}, {\\"description\\": \\"Nol\\", \\"amount\\": 0, \\"type\\": \\"INCOME\\"}, {\\"description\\": \\"Transfer\\", \\"amount\\": 100, \\"type\\": \\"TRANSFER\\"}, {\\"description\\": \\"Gaji\\", \\"amount\\": 5000000, \\"type\\": \\"income\\"}, {\\"description\\": \\"Sewa\\", \\"amount\\": 1500000, \\"type\\": \\"Pemasukan\\"}, {\\"description\\": \\"Makan\\", \\"amount\\": 25000, \\"type\\": \\"PENGELUARAN\\"}]\\n```"
                      }
                    }
                  ]
                }
                """;

        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl + "/", "valid-key", "   ");
        List<AiGeneratedTransaction> items = service.generateTransactions("  Ringkas keuangan  ");

        assertEquals(3, items.size());
        assertEquals("Gaji", items.get(0).description());
        assertEquals(TransactionType.INCOME, items.get(0).type());
        assertEquals("Sewa", items.get(1).description());
        assertEquals(TransactionType.INCOME, items.get(1).type());
        assertEquals("Makan", items.get(2).description());
        assertEquals(TransactionType.EXPENSE, items.get(2).type());
    }

    @Test
    void handlesCodeFenceWithoutNewlineAndWithoutClosingFence() throws Exception {
        mockResponseBody = """
                {"choices": [{"message": {"content": "```[{\\"description\\": \\"Inline\\", \\"amount\\": 1000, \\"type\\": \\"EXPENSE\\"}]"}}]}
                """;

        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl, "valid-key", "model");
        List<AiGeneratedTransaction> items = service.generateTransactions("Prompt");

        assertEquals(1, items.size());
        assertEquals("Inline", items.get(0).description());
    }

    @Test
    void handlesCodeFenceWithoutNewlineWithClosingFence() throws Exception {
        mockResponseBody = """
                {"choices": [{"message": {"content": "```[{\\"description\\": \\"Inline 2\\", \\"amount\\": 2000, \\"type\\": \\"INCOME\\"}]```"}}]}
                """;

        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl, "valid-key", "model");
        List<AiGeneratedTransaction> items = service.generateTransactions("Prompt");

        assertEquals(1, items.size());
        assertEquals("Inline 2", items.get(0).description());
    }

    @Test
    void handlesEndpointAlreadyEndingWithChatCompletions() throws Exception {
        mockResponseBody = """
                {"choices": [{"message": {"content": "[{\\"description\\": \\"Bonus\\", \\"amount\\": 500, \\"type\\": \\"INCOME\\"}]"}}]}
                """;

        OpenAiFinanceService service = new OpenAiFinanceService(
                serverUrl + "/chat/completions", "valid-key", null);
        List<AiGeneratedTransaction> items = service.generateTransactions("Prompt");

        assertEquals(1, items.size());
        assertEquals("Bonus", items.get(0).description());
    }

    @Test
    void rejectsInvalidInputs() {
        OpenAiFinanceService service = new OpenAiFinanceService("http://localhost", "valid-key", "model");
        assertThrows(ValidationException.class, () -> service.generateTransactions(null));
        assertThrows(ValidationException.class, () -> service.generateTransactions("   "));

        OpenAiFinanceService nullEndpoint = new OpenAiFinanceService(null, "valid-key", "model");
        assertThrows(ValidationException.class, () -> nullEndpoint.generateTransactions("Prompt"));

        OpenAiFinanceService blankEndpoint = new OpenAiFinanceService("   ", "valid-key", "model");
        assertThrows(ValidationException.class, () -> blankEndpoint.generateTransactions("Prompt"));

        OpenAiFinanceService nullKey = new OpenAiFinanceService("http://localhost", null, "model");
        assertThrows(ValidationException.class, () -> nullKey.generateTransactions("Prompt"));

        OpenAiFinanceService blankKey = new OpenAiFinanceService("http://localhost", "   ", "model");
        assertThrows(ValidationException.class, () -> blankKey.generateTransactions("Prompt"));
    }

    @Test
    void throwsOnHttpError() {
        mockResponseCode = 500;
        mockResponseBody = "Internal Server Error";

        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl, "valid-key", "test-model");
        DomainException ex = assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
        assertNotNull(ex.getMessage());
    }

    @Test
    void throwsOnMissingChoicesOrEmptyContent() {
        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl, "valid-key", "test-model");

        mockResponseBody = "{}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        mockResponseBody = "{\"choices\": []}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        mockResponseBody = "{\"choices\": [{}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        mockResponseBody = "{\"choices\": [{\"message\": {}}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        mockResponseBody = "{\"choices\": [{\"message\": {\"content\": \"   \"}}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
    }

    @Test
    void throwsWhenContentIsNotJsonArrayOrEmptyResults() {
        OpenAiFinanceService service = new OpenAiFinanceService(serverUrl, "valid-key", "test-model");

        mockResponseBody = "{\"choices\": [{\"message\": {\"content\": \"{\\\"single\\\": 1}\"}}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        mockResponseBody = "{\"choices\": [{\"message\": {\"content\": \"[{\\\"description\\\": \\\"\\\"}]\"}}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        mockResponseBody = "{\"choices\": [{\"message\": {\"content\": \"invalid json syntax\"}}]}";
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
    }

    @Test
    void handlesHttpClientExceptions() throws Exception {
        HttpClient mockClient = mock(HttpClient.class);
        when(mockClient.send(any(HttpRequest.class), any()))
                .thenThrow(new IOException("Connection refused"));

        OpenAiFinanceService service = new OpenAiFinanceService(
                "http://localhost:1234", "key", "model", mockClient, new ObjectMapper());
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));

        when(mockClient.send(any(HttpRequest.class), any()))
                .thenThrow(new InterruptedException("Interrupted"));
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
    }

    @Test
    void handlesSerializationError() {
        ObjectMapper mockMapper = mock(ObjectMapper.class);
        when(mockMapper.writeValueAsString(any())).thenThrow(new RuntimeException("Serialization failure"));

        OpenAiFinanceService service = new OpenAiFinanceService(
                "http://localhost:1234", "key", "model", HttpClient.newHttpClient(), mockMapper);
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
    }
}
