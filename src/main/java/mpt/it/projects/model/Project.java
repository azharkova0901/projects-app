package mpt.it.projects.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Проект — запись таблицы {@code projects} (вариант 10).
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Укажите название проекта")
    @Size(max = 150, message = "Название не должно превышать 150 символов")
    @Column(name = "project_name", nullable = false, length = 150)
    private String projectName;

    @NotBlank(message = "Укажите руководителя проекта")
    @Size(max = 120, message = "Имя руководителя не должно превышать 120 символов")
    @Column(nullable = false, length = 120)
    private String manager;

    @NotNull(message = "Укажите срок выполнения")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate deadline;

    public Project() {
    }

    public Project(String projectName, String manager, LocalDate deadline) {
        this.projectName = projectName;
        this.manager = manager;
        this.deadline = deadline;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}
