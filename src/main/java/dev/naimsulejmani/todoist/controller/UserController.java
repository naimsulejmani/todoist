package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.Company;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (currentUser == null || !currentUser.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("users", userService.findAllActive());
        model.addAttribute("user", currentUser);
        
        return "users/list";
    }

    @GetMapping("/create")
    public String createForm(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        
        if (currentUser == null || !currentUser.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        model.addAttribute("newUser", new User());
        model.addAttribute("user", currentUser);
        return "users/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newUser") User user,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User currentUser = (User) session.getAttribute("user");
        Company company = (Company) session.getAttribute("company");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (currentUser == null || !currentUser.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("user", currentUser);
            return "users/form";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        user.setCompany(company);
        user.setActive(true);
        userService.create(user);
        
        return "redirect:/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (currentUser == null || !currentUser.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("editUser", userService.findById(id));
        model.addAttribute("user", currentUser);
        return "users/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute("editUser") User user,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User currentUser = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (currentUser == null || !currentUser.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("user", currentUser);
            return "users/edit";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        userService.update(id, user);
        
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (currentUser == null || !currentUser.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        userService.delete(id);
        
        return "redirect:/users";
    }
}

