package mpt.it.projects.controller;

import mpt.it.projects.model.Project;
import mpt.it.projects.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class ProjectWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjectRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void tableProjectsHasColumnsRequiredByVariant10() {
        List<String> columns = jdbcTemplate.queryForList(
                "select lower(column_name) from information_schema.columns where lower(table_name) = 'projects'",
                String.class
        );

        assertThat(columns).containsExactlyInAnyOrder("id", "project_name", "manager", "deadline");
    }

    @Test
    void rootRedirectsToItems() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));
    }

    @Test
    void listPageShowsEmptyStateWhenThereAreNoProjects() throws Exception {
        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeExists("item", "items", "managerCount"))
                .andExpect(model().attribute("managerCount", is(0L)))
                .andExpect(content().string(containsString("В реестре пока пусто")));
    }

    @Test
    void listPageRendersProjectsAndSummary() throws Exception {
        repository.save(new Project("Портал клиента", "Анна Соколова", LocalDate.of(2026, 12, 31)));
        repository.save(new Project("Мобильное приложение", "Иван Петров", LocalDate.of(2026, 11, 15)));
        repository.save(new Project("CRM для продаж", "Анна Соколова", LocalDate.of(2027, 2, 1)));

        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attribute("managerCount", is(2L)))
                .andExpect(model().attribute("nearestDeadline", is(LocalDate.of(2026, 11, 15))))
                .andExpect(content().string(containsString("Портал клиента")))
                .andExpect(content().string(containsString("Мобильное приложение")))
                .andExpect(content().string(containsString("CRM для продаж")))
                .andExpect(content().string(containsString("15.11.2026")))
                .andExpect(content().string(containsString("Анна Соколова")));
    }

    @Test
    void createProjectSavesEntityAndRedirectsToList() throws Exception {
        mockMvc.perform(post("/items/save")
                        .param("projectName", "Портал клиента")
                        .param("manager", "Анна Соколова")
                        .param("deadline", "2026-12-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));

        assertThat(repository.findAll()).singleElement().satisfies(saved -> {
            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getProjectName()).isEqualTo("Портал клиента");
            assertThat(saved.getManager()).isEqualTo("Анна Соколова");
            assertThat(saved.getDeadline()).isEqualTo(LocalDate.of(2026, 12, 31));
        });
    }

    @Test
    void editFormOpensWithSelectedProject() throws Exception {
        Project saved = repository.save(
                new Project("Портал клиента", "Анна Соколова", LocalDate.of(2026, 12, 31)));

        mockMvc.perform(get("/items/edit/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attribute("item", hasProperty("id", is(saved.getId()))))
                .andExpect(model().attribute("item", hasProperty("projectName", is("Портал клиента"))))
                .andExpect(content().string(containsString("Изменить проект")))
                .andExpect(content().string(containsString("Сохранить изменения")))
                .andExpect(content().string(containsString("31.12.2026")));
    }

    @Test
    void updateProjectChangesFieldsWithoutCreatingDuplicate() throws Exception {
        Project saved = repository.save(
                new Project("Старое название", "Иван Петров", LocalDate.of(2026, 10, 1)));

        mockMvc.perform(post("/items/save")
                        .param("id", saved.getId().toString())
                        .param("projectName", "Новое название")
                        .param("manager", "Мария Иванова")
                        .param("deadline", "2027-03-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));

        assertThat(repository.findAll()).singleElement().satisfies(updated -> {
            assertThat(updated.getId()).isEqualTo(saved.getId());
            assertThat(updated.getProjectName()).isEqualTo("Новое название");
            assertThat(updated.getManager()).isEqualTo("Мария Иванова");
            assertThat(updated.getDeadline()).isEqualTo(LocalDate.of(2027, 3, 20));
        });
    }

    @Test
    void deleteProjectRemovesItAndRedirectsToList() throws Exception {
        Project saved = repository.save(
                new Project("Удаляемый проект", "Анна Соколова", LocalDate.of(2026, 12, 31)));

        mockMvc.perform(get("/items/delete/{id}", saved.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));

        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void invalidFormShowsValidationErrorsAndDoesNotSave() throws Exception {
        mockMvc.perform(post("/items/save")
                        .param("projectName", "   ")
                        .param("manager", "")
                        .param("deadline", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeHasFieldErrors("item", "projectName", "manager", "deadline"))
                .andExpect(content().string(containsString("Укажите название проекта")))
                .andExpect(content().string(containsString("Укажите руководителя проекта")))
                .andExpect(content().string(containsString("Укажите срок выполнения")));

        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void editFormReturnsNotFoundForUnknownProject() throws Exception {
        mockMvc.perform(get("/items/edit/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }
}
