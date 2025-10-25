package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.Company;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.service.CompanyService;
import dev.naimsulejmani.todoist.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final CompanyService companyService;
    private final UserService userService;

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                       @RequestParam String password,
                       @RequestParam String companySchema,
                       HttpSession session,
                       Model model) {
        try {
            Company company = companyService.findBySchemaName(companySchema);
            
            if (!company.getActive()) {
                model.addAttribute("error", "Company account is disabled");
                return "auth/login";
            }

            // Set tenant context
            TenantContext.setCurrentTenant(company.getSchemaName());
            
            User user = userService.authenticate(username, password, company.getId());
            
            session.setAttribute("user", user);
            session.setAttribute("company", company);
            session.setAttribute("tenantSchema", company.getSchemaName());
            
            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("company", new Company());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute Company company,
                          BindingResult result,
                          Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            // Create company
            Company savedCompany = companyService.create(company);
            
            // Set tenant context to create admin user in company schema
            TenantContext.setCurrentTenant(savedCompany.getSchemaName());
            
            // Create admin user
            User adminUser = new User();
            adminUser.setUsername(company.getAdminUsername());
            adminUser.setPassword(company.getAdminPassword());
            adminUser.setFullName("Administrator");
            adminUser.setIsAdmin(true);
            adminUser.setActive(true);
            adminUser.setCompany(savedCompany);
            userService.create(adminUser);
            
            TenantContext.clear();
            
            model.addAttribute("success", "Company registered successfully! You can now login.");
            return "auth/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        TenantContext.clear();
        session.invalidate();
        return "redirect:/login";
    }
}

