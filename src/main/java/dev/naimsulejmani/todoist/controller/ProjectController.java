package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.Project;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.service.ProjectService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("projects", projectService.findAllActive());
        model.addAttribute("user", user);
        
        return "projects/list";
    }

    @GetMapping("/create")
    public String createForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        model.addAttribute("project", new Project());
        model.addAttribute("user", user);
        return "projects/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute Project project,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            return "projects/form";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        project.setActive(true);
        projectService.create(project);
        
        return "redirect:/projects";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("project", projectService.findById(id));
        model.addAttribute("user", user);
        return "projects/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute Project project,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            return "projects/edit";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        projectService.update(id, project);
        
        return "redirect:/projects";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        projectService.delete(id);
        
        return "redirect:/projects";
    }
}

