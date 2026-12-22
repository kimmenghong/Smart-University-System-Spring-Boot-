package com.sums.university;

import com.sums.university.controller.StudyMaterialController;
import com.sums.university.entity.Notification;
import com.sums.university.repository.NotificationRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static com.sums.university.service.NotificationService.STUDY_MATERIAL_CATEGORY;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StudyMaterialControllerTest {
    private final NotificationRepository repository = mock(NotificationRepository.class);
    private final CurrentUserService currentUser = mock(CurrentUserService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        NotificationService notifications = new NotificationService(repository, mock(UserRepository.class));
        mvc = MockMvcBuilders.standaloneSetup(new StudyMaterialController(notifications, currentUser)).build();
    }

    @Test
    void onlyLoadsNotesAssignedToTheSignedInAccount() throws Exception {
        when(currentUser.getCurrentUserId()).thenReturn(42L);
        Notification note = new Notification(null, "Java study guide", "Review class constructors.", STUDY_MATERIAL_CATEGORY, null);
        when(repository.findTop30ByUserIdAndCategoryOrderByCreatedAtDesc(42L, STUDY_MATERIAL_CATEGORY))
                .thenReturn(List.of(note));

        mvc.perform(get("/study-materials").param("userId", "99").param("category", "CAMPUS_ANNOUNCEMENT"))
                .andExpect(status().isOk())
                .andExpect(view().name("study-materials/index"))
                .andExpect(model().attribute("activeNav", "study-materials"))
                .andExpect(model().attribute("studyMaterials", contains(hasProperty("title", is("Java study guide")))));
        verify(repository).findTop30ByUserIdAndCategoryOrderByCreatedAtDesc(42L, STUDY_MATERIAL_CATEGORY);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void missingIdentityNeverQueriesSharedMaterials() throws Exception {
        when(currentUser.getCurrentUserId()).thenReturn(null);
        mvc.perform(get("/study-materials"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("studyMaterials", empty()));
        verifyNoInteractions(repository);
    }
}
