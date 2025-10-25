package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.Board;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.service.BoardColumnService;
import dev.naimsulejmani.todoist.service.BoardService;
import dev.naimsulejmani.todoist.service.ProjectService;
import dev.naimsulejmani.todoist.service.TaskService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/boards")
@RequiredArgsConstructor
@Slf4j
public class BoardController {
    private final BoardService boardService;
    private final ProjectService projectService;
    private final BoardColumnService boardColumnService;
    private final TaskService taskService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("boards", boardService.findAllActive());
        model.addAttribute("user", user);
        
        return "boards/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        Board board = boardService.findById(id);
        model.addAttribute("board", board);
        model.addAttribute("columns", boardColumnService.findByBoardId(id));
        model.addAttribute("tasks", taskService.findByBoardId(id));
        model.addAttribute("user", user);
        
        return "boards/view";
    }

    @GetMapping("/create")
    public String createForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        log.info("Board create form accessed by user: {}, tenant: {}",
                 user != null ? user.getUsername() : "null", tenantSchema);

        if (user == null || !user.getIsAdmin()) {
            log.warn("Unauthorized access to board create - user: {}, isAdmin: {}",
                    user != null ? user.getUsername() : "null",
                    user != null ? user.getIsAdmin() : "n/a");
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        log.info("Tenant context set to: {}", tenantSchema);

        var projects = projectService.findAllActive();
        log.info("Found {} projects for tenant {}", projects.size(), tenantSchema);

        model.addAttribute("board", new Board());
        model.addAttribute("projects", projects);
        model.addAttribute("user", user);
        return "boards/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute Board board,
                        @RequestParam(required = false) String columnNames,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        if (result.hasErrors()) {
            TenantContext.setCurrentTenant(tenantSchema);
            model.addAttribute("projects", projectService.findAllActive());
            model.addAttribute("user", user);
            return "boards/form";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        board.setActive(true);
        
        // Parse column names
        List<String> columns = null;
        if (columnNames != null && !columnNames.isEmpty()) {
            columns = Arrays.asList(columnNames.split(","));
        }
        
        boardService.create(board, columns);
        
        return "redirect:/boards";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("board", boardService.findById(id));
        model.addAttribute("projects", projectService.findAllActive());
        model.addAttribute("user", user);
        return "boards/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute Board board,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        if (result.hasErrors()) {
            TenantContext.setCurrentTenant(tenantSchema);
            model.addAttribute("projects", projectService.findAllActive());
            model.addAttribute("user", user);
            return "boards/edit";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        boardService.update(id, board);
        
        return "redirect:/boards";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null || !user.getIsAdmin()) {
            return "redirect:/dashboard";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        boardService.delete(id);
        
        return "redirect:/boards";
    }
}

