package mpt.it.projects.controller;

import jakarta.validation.Valid;
import mpt.it.projects.model.Project;
import mpt.it.projects.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/items")
public class ProjectWebController {

    private final ProjectService service;

    public ProjectWebController(ProjectService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        preparePage(model, new Project(), service.findAll());
        return "items";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("item") Project item, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            preparePage(model, item, service.findAll());
            return "items";
        }
        service.save(item);
        return "redirect:/items";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Project project = service.findById(id);
        if (project == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Проект с id=" + id + " не найден");
        }
        preparePage(model, project, service.findAll());
        return "items";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteById(id);
        return "redirect:/items";
    }

    /**
     * Наполняет модель данными страницы: списком проектов, формой и сводными показателями.
     */
    private void preparePage(Model model, Project item, List<Project> items) {
        model.addAttribute("item", item);
        model.addAttribute("items", items);
        model.addAttribute("managerCount", items.stream()
                .map(Project::getManager)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .map(String::toLowerCase)
                .distinct()
                .count());
        model.addAttribute("nearestDeadline", items.stream()
                .map(Project::getDeadline)
                .filter(Objects::nonNull)
                .min(LocalDate::compareTo)
                .orElse(null));
    }
}
