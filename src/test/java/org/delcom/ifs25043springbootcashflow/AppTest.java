package org.delcom.ifs25043springbootcashflow;

import com.vaadin.flow.server.AppShellSettings;
import org.delcom.ifs25043springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25043springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25043springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25043springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25043springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25043springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25043springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25043springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25043springbootcashflow.usecase.UserUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
class AppTest {

    @Autowired
    private ITransactionRepository transactionRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private FinanceUseCase financeUseCase;

    @Autowired
    private IFinanceAiService financeAiService;

    @Autowired
    private FinanceAiUseCase financeAiUseCase;

    @Autowired
    private AuthUseCase authUseCase;

    @Autowired
    private UserUseCase userUseCase;

    @Autowired
    private FinancePresenter financePresenter;

    @Autowired
    private FileStorage fileStorage;

    @Test
    void contextLoadsAndWiresCleanArchitectureBeans() {
        assertNotNull(transactionRepository);
        assertNotNull(userRepository);
        assertNotNull(financeUseCase);
        assertNotNull(financeAiService);
        assertNotNull(financeAiUseCase);
        assertNotNull(authUseCase);
        assertNotNull(userUseCase);
        assertNotNull(financePresenter);
        assertNotNull(fileStorage);
    }

    @Test
    void mainDelegatesToSpringApplicationRun() throws Exception {
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(
                    eq(App.class),
                    any(String[].class)
            )).thenReturn(context);

            App.main(new String[]{"--server.port=0"});

            mocked.verify(() -> SpringApplication.run(
                    eq(App.class),
                    any(String[].class)
            ));
        }
    }

    @Test
    void configurePageSetsInitialTitle() {
        AppShellSettings settings = mock(AppShellSettings.class);

        new App().configurePage(settings);

        verify(settings).setPageTitle("Cashflow");
    }
}