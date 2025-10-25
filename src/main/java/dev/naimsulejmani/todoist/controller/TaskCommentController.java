package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.TaskComment;
import dev.naimsulejmani.todoist.domain.User;
import dev.naimsulejmani.todoist.service.TaskCommentService;
import dev.naimsulejmani.todoist.service.TaskService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/comments")
@RequiredArgsConstructor
public class TaskCommentController {
    private final TaskCommentService taskCommentService;
    private final TaskService taskService;

    @PostMapping("/create")
    public String create(@RequestParam Long taskId,
                        @RequestParam String content,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            TenantContext.setCurrentTenant(tenantSchema);

            TaskComment comment = new TaskComment();
            comment.setContent(content);
            comment.setTask(taskService.findById(taskId));
            comment.setCreatedBy(user);
            comment.setActive(true);

            taskCommentService.create(comment);

            redirectAttributes.addFlashAttribute("success", "Comment added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add comment: " + e.getMessage());
        }

        return "redirect:/tasks/" + taskId + "/edit";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                        @RequestParam Long taskId,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        String tenantSchema = (String) session.getAttribute("tenantSchema");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            TenantContext.setCurrentTenant(tenantSchema);
            TaskComment comment = taskCommentService.findById(id);

            // Only allow deleting own comments or if admin
            if (comment.getCreatedBy().getId().equals(user.getId()) || user.getIsAdmin()) {
                taskCommentService.delete(id);
                redirectAttributes.addFlashAttribute("success", "Comment deleted successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "You can only delete your own comments!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete comment: " + e.getMessage());
        }

        return "redirect:/tasks/" + taskId + "/edit";
    }
}

