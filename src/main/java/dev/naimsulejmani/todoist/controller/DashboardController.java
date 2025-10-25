package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.Company;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.service.ProjectService;
import dev.naimsulejmani.todoist.service.TaskService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final ProjectService projectService;
    private final TaskService taskService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        Company company = (Company) session.getAttribute("company");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || company == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        
        model.addAttribute("user", user);
        model.addAttribute("company", company);
        model.addAttribute("projects", projectService.findAllActive());
        model.addAttribute("myTasks", taskService.findByAssignedUserId(user.getId()));
        
        return "dashboard/index";
    }
}

