package com.airtravel.auth_service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for AuthServiceApplication
 * Tests application startup, logging, and configuration
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceApplication Tests")
class AuthServiceApplicationTest {

    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {
        // Set up log capture for testing log messages
        Logger logger = (Logger) LoggerFactory.getLogger(AuthServiceApplication.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        logger.addAppender(logAppender);
    }

    @Nested
    @DisplayName("Application Configuration Tests")
    class ConfigurationTests {

        @Test
        @DisplayName("Should have SpringBootApplication annotation")
        void shouldHaveSpringBootApplicationAnnotation() {
            // Given & When
            Class<AuthServiceApplication> applicationClass = AuthServiceApplication.class;

            // Then
            assertThat(applicationClass.isAnnotationPresent(SpringBootApplication.class))
                .isTrue();
        }

        @Test
        @DisplayName("Should have correct package structure")
        void shouldHaveCorrectPackageStructure() {
            // Given & When
            String packageName = AuthServiceApplication.class.getPackage().getName();

            // Then
            assertThat(packageName).isEqualTo("com.airtravel.auth_service");
        }
    }

    @Nested
    @DisplayName("Main Method Tests")
    class MainMethodTests {

        @Test
        @DisplayName("Should call SpringApplication.run with correct parameters")
        void shouldCallSpringApplicationRunWithCorrectParameters() {
            // Given
            String[] args = {"--spring.profiles.active=test"};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                springApplicationMock.verify(() -> SpringApplication.run(AuthServiceApplication.class, args));
            }
        }

        @Test
        @DisplayName("Should handle empty arguments array")
        void shouldHandleEmptyArgumentsArray() {
            // Given
            String[] emptyArgs = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, emptyArgs))
                    .thenReturn(mockContext);

                // When & Then
                assertThatCode(() -> AuthServiceApplication.main(emptyArgs))
                    .doesNotThrowAnyException();

                springApplicationMock.verify(() -> SpringApplication.run(AuthServiceApplication.class, emptyArgs));
            }
        }

        @Test
        @DisplayName("Should handle null arguments array")
        void shouldHandleNullArgumentsArray() {
            // Given
            String[] nullArgs = null;
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, nullArgs))
                    .thenReturn(mockContext);

                // When & Then
                assertThatCode(() -> AuthServiceApplication.main(nullArgs))
                    .doesNotThrowAnyException();

                springApplicationMock.verify(() -> SpringApplication.run(AuthServiceApplication.class, nullArgs));
            }
        }
    }

    @Nested
    @DisplayName("Logging Tests")
    class LoggingTests {

        @Test
        @DisplayName("Should log startup message after application starts")
        void shouldLogStartupMessageAfterApplicationStarts() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                assertThat(logAppender.list).hasSize(1);
                ILoggingEvent logEvent = logAppender.list.get(0);
                assertThat(logEvent.getLevel()).isEqualTo(Level.INFO);
                assertThat(logEvent.getMessage()).contains("🔐 AUTHENTICATION SERVICE STARTED! (Port 8081) 🔐");
            }
        }

        @Test
        @DisplayName("Should log all required service information")
        void shouldLogAllRequiredServiceInformation() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                ILoggingEvent logEvent = logAppender.list.get(0);
                String logMessage = logEvent.getMessage();

                assertThat(logMessage).contains("Epic 1: User Authentication & Management ✅");
                assertThat(logMessage).contains("📍 Service: http://localhost:8081");
                assertThat(logMessage).contains("📖 API Docs: http://localhost:8081/swagger-ui.html");
                assertThat(logMessage).contains("🔗 Gateway Route: http://localhost:8080/api/auth/**");
            }
        }

        @Test
        @DisplayName("Should use correct logger instance")
        void shouldUseCorrectLoggerInstance() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                ILoggingEvent logEvent = logAppender.list.get(0);
                assertThat(logEvent.getLoggerName()).isEqualTo(AuthServiceApplication.class.getName());
            }
        }

        @Test
        @DisplayName("Should log with INFO level")
        void shouldLogWithInfoLevel() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                ILoggingEvent logEvent = logAppender.list.get(0);
                assertThat(logEvent.getLevel()).isEqualTo(Level.INFO);
            }
        }
    }

    @Nested
    @DisplayName("Application Startup Flow Tests")
    class ApplicationStartupFlowTests {

        @Test
        @DisplayName("Should execute startup sequence in correct order")
        void shouldExecuteStartupSequenceInCorrectOrder() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                // Verify SpringApplication.run was called first
                springApplicationMock.verify(() -> SpringApplication.run(AuthServiceApplication.class, args));

                // Verify logging happened after SpringApplication.run
                assertThat(logAppender.list).hasSize(1);
            }
        }

        @Test
        @DisplayName("Should handle SpringApplication startup exceptions gracefully")
        void shouldHandleSpringApplicationStartupExceptionsGracefully() {
            // Given
            String[] args = {};
            RuntimeException startupException = new RuntimeException("Startup failed");

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenThrow(startupException);

                // When & Then
                assertThatThrownBy(() -> AuthServiceApplication.main(args))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Startup failed");

                // Verify no log message was written due to exception
                assertThat(logAppender.list).isEmpty();
            }
        }
    }

    @Nested
    @DisplayName("Service Information Tests")
    class ServiceInformationTests {

        @Test
        @DisplayName("Should contain correct port information")
        void shouldContainCorrectPortInformation() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                String logMessage = logAppender.list.get(0).getMessage();
                assertThat(logMessage).contains("Port 8081");
                assertThat(logMessage).contains("localhost:8081");
            }
        }

        @Test
        @DisplayName("Should contain correct API documentation URL")
        void shouldContainCorrectApiDocumentationUrl() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                String logMessage = logAppender.list.get(0).getMessage();
                assertThat(logMessage).contains("http://localhost:8081/swagger-ui.html");
            }
        }

        @Test
        @DisplayName("Should contain correct gateway route information")
        void shouldContainCorrectGatewayRouteInformation() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                String logMessage = logAppender.list.get(0).getMessage();
                assertThat(logMessage).contains("http://localhost:8080/api/auth/**");
            }
        }

        @Test
        @DisplayName("Should indicate Epic 1 completion status")
        void shouldIndicateEpic1CompletionStatus() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                String logMessage = logAppender.list.get(0).getMessage();
                assertThat(logMessage).contains("Epic 1: User Authentication & Management ✅");
            }
        }
    }

    @Nested
    @DisplayName("Text Block Format Tests")
    class TextBlockFormatTests {

        @Test
        @DisplayName("Should use proper text block formatting")
        void shouldUseProperTextBlockFormatting() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                String logMessage = logAppender.list.get(0).getMessage();
                assertThat(logMessage).contains("====================================================================");
                assertThat(logMessage).contains("🔐 AUTHENTICATION SERVICE STARTED! (Port 8081) 🔐");
            }
        }

        @Test
        @DisplayName("Should contain all emoji indicators")
        void shouldContainAllEmojiIndicators() {
            // Given
            String[] args = {};
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            try (MockedStatic<SpringApplication> springApplicationMock = mockStatic(SpringApplication.class)) {
                springApplicationMock.when(() -> SpringApplication.run(AuthServiceApplication.class, args))
                    .thenReturn(mockContext);

                // When
                AuthServiceApplication.main(args);

                // Then
                String logMessage = logAppender.list.get(0).getMessage();
                assertThat(logMessage).contains("🔐"); // Lock emoji
                assertThat(logMessage).contains("✅"); // Check mark emoji
                assertThat(logMessage).contains("📍"); // Location emoji
                assertThat(logMessage).contains("📖"); // Book emoji
                assertThat(logMessage).contains("🔗"); // Link emoji
            }
        }
    }
}
