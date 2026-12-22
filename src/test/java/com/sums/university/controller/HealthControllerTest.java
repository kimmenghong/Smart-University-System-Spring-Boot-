package com.sums.university.controller;

import org.junit.jupiter.api.Test;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class HealthControllerTest {
    @Test void readinessClosesSuccessfulConnection() throws Exception {
        DataSource source = mock(DataSource.class); Connection connection = mock(Connection.class);
        when(source.getConnection()).thenReturn(connection); when(connection.isValid(2)).thenReturn(true);
        var response = new HealthController(source).ready();
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).containsEntry("status", "UP");
        verify(connection).close();
    }
    @Test void databaseFailureIs503WithoutInternalDetails() throws Exception {
        DataSource source = mock(DataSource.class);
        when(source.getConnection()).thenThrow(new SQLException("private connection details"));
        var controller = new HealthController(source);
        assertThat(controller.ready().getStatusCode().value()).isEqualTo(503);
        assertThat(controller.ready().getBody()).containsOnlyKeys("status").containsEntry("status", "DOWN");
        assertThat(controller.live()).containsEntry("status", "UP");
    }
}
