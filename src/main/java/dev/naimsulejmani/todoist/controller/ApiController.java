package dev.naimsulejmani.todoist.controller;

import dev.naimsulejmani.todoist.config.TenantContext;
import dev.naimsulejmani.todoist.domain.BoardColumn;
import dev.naimsulejmani.todoist.service.BoardColumnService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {
    private final BoardColumnService boardColumnService;

    @GetMapping("/boards/{boardId}/columns")
    public List<ColumnDto> getColumnsByBoard(@PathVariable Long boardId, HttpSession session) {
        String tenantSchema = (String) session.getAttribute("tenantSchema");
        TenantContext.setCurrentTenant(tenantSchema);
        
        return boardColumnService.findByBoardId(boardId).stream()
                .map(col -> new ColumnDto(col.getId(), col.getName()))
                .collect(Collectors.toList());
    }
    
    record ColumnDto(Long id, String name) {}
}

