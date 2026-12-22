package com.sums.university.config;

import org.junit.jupiter.api.Test;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class DatabaseSafetyGuardTest {
    @Test
    void rejectsDevelopmentCatalogOnMampPortBeforeContextStartup() {
        assertThatThrownBy(() -> TestDatabaseInitializer.assertSafeUrl(
                "jdbc:mysql://127.0.0.1:8889/smart_university_db?useSSL=false"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void acceptsOnlySeparateCatalogInConfiguredTestUrl() {
        assertThatCode(() -> TestDatabaseInitializer.assertSafeUrl("jdbc:h2:mem:sums_test"))
                .doesNotThrowAnyException();
        assertThatCode(() -> TestDatabaseInitializer.assertSafeUrl("jdbc:mysql://localhost:49170/sums_disposable_test_db"))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsRealCatalogRegardlessOfHostOrPort() throws Exception {
        DataSource source = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        DatabaseMetaData metadata = mock(DatabaseMetaData.class);
        when(source.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(metadata);
        when(metadata.getURL()).thenReturn("jdbc:mysql://other-host:8889/smart_university_db");
        when(connection.getCatalog()).thenReturn("smart_university_db");
        assertThatThrownBy(() -> DatabaseSafetyGuard.assertSafeTestDatabase(source))
                .isInstanceOf(IllegalStateException.class);
        verify(connection).close();
    }
}
