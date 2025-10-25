package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.Task;
import dev.naimsulejmani.todoist.domain.TaskPriority;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.service.BoardColumnService;
import dev.naimsulejmani.todoist.service.BoardService;
import dev.naimsulejmani.todoist.service.TaskCommentService;
import dev.naimsulejmani.todoist.service.TaskService;
import dev.naimsulejmani.todoist.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;
    private final BoardService boardService;
    private final BoardColumnService boardColumnService;
    private final UserService userService;
    private final TaskCommentService taskCommentService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("tasks", taskService.findByCreatedById(user.getId()));
        model.addAttribute("user", user);
        
        return "tasks/list";
    }

    @GetMapping("/my-tasks")
    public String myTasks(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        model.addAttribute("tasks", taskService.findByAssignedUserId(user.getId()));
        model.addAttribute("user", user);
        
        return "tasks/my-tasks";
    }

    @GetMapping("/create")
    public String createForm(@RequestParam(required = false) Long boardId,
                            HttpSession session,
                            Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        Task task = new Task();
        if (boardId != null) {
            task.setBoard(boardService.findById(boardId));
        }
        
        model.addAttribute("task", task);
        model.addAttribute("boards", boardService.findAllActive());
        model.addAttribute("users", userService.findAllActive());
        model.addAttribute("priorities", TaskPriority.values());
        model.addAttribute("user", user);
        return "tasks/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute Task task,
                        @RequestParam Long boardId,
                        @RequestParam Long columnId,
                        @RequestParam(required = false) Long assignedUserId,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dueDate,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        if (result.hasErrors()) {
            TenantContext.setCurrentTenant(tenantSchema);
            model.addAttribute("boards", boardService.findAllActive());
            model.addAttribute("users", userService.findAllActive());
            model.addAttribute("priorities", TaskPriority.values());
            model.addAttribute("user", user);
            return "tasks/form";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        task.setBoard(boardService.findById(boardId));
        task.setColumn(boardColumnService.findById(columnId));
        task.setCreatedBy(user);
        task.setDueDate(dueDate);
        
        if (assignedUserId != null) {
            task.setAssignedUser(userService.findById(assignedUserId));
        }
        
        task.setActive(true);
        taskService.create(task);
        
        return "redirect:/boards/" + boardId;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        Task task = taskService.findById(id);
        
        model.addAttribute("task", task);
        model.addAttribute("boards", boardService.findAllActive());
        model.addAttribute("columns", boardColumnService.findByBoardId(task.getBoard().getId()));
        model.addAttribute("users", userService.findAllActive());
        model.addAttribute("priorities", TaskPriority.values());
        model.addAttribute("comments", taskCommentService.findByTaskId(id));
        model.addAttribute("commentCount", taskCommentService.countByTaskId(id));
        model.addAttribute("user", user);
        return "tasks/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute Task task,
                        @RequestParam Long columnId,
                        @RequestParam(required = false) Long assignedUserId,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dueDate,
                        BindingResult result,
                        HttpSession session,
                        Model model) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        if (result.hasErrors()) {
            TenantContext.setCurrentTenant(tenantSchema);
            Task existingTask = taskService.findById(id);
            model.addAttribute("boards", boardService.findAllActive());
            model.addAttribute("columns", boardColumnService.findByBoardId(existingTask.getBoard().getId()));
            model.addAttribute("users", userService.findAllActive());
            model.addAttribute("priorities", TaskPriority.values());
            model.addAttribute("user", user);
            return "tasks/edit";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        task.setColumn(boardColumnService.findById(columnId));
        task.setDueDate(dueDate);
        
        if (assignedUserId != null) {
            task.setAssignedUser(userService.findById(assignedUserId));
        } else {
            task.setAssignedUser(null);
        }
        
        Task updatedTask = taskService.update(id, task);
        
        return "redirect:/boards/" + updatedTask.getBoard().getId();
    }

    @PostMapping("/{id}/move")
    public String moveTask(@PathVariable Long id,
                          @RequestParam Long columnId,
                          HttpSession session) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        Task task = taskService.moveToColumn(id, columnId);
        
        return "redirect:/boards/" + task.getBoard().getId();
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        
        if (user == null) {
            return "redirect:/login";
        }
        
        TenantContext.setCurrentTenant(tenantSchema);
        Task task = taskService.findById(id);
        Long boardId = task.getBoard().getId();
        taskService.delete(id);
        
        return "redirect:/boards/" + boardId;
    }
}

