package dev.naimsulejmani.todoist.service;

import dev.naimsulejmani.todoist.domain.Board;
import dev.naimsulejmani.todoist.domain.BoardColumn;
import dev.naimsulejmani.todoist.repository.BoardColumnRepository;
import dev.naimsulejmani.todoist.repository.BoardRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {
    private final BoardRepository boardRepository;
    private final BoardColumnRepository boardColumnRepository;

    public List<Board> findAll() {
        return boardRepository.findAll();
    }

    public List<Board> findAllActive() {
        return boardRepository.findByActiveTrue();
    }

    public List<Board> findByProjectId(Long projectId) {
        return boardRepository.findByProjectIdAndActiveTrue(projectId);
    }

    public Board findById(Long id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Board not found with id: " + id));
    }

    @Transactional
    public Board create(Board board, List<String> columnNames) {
        Board savedBoard = boardRepository.save(board);
        
        // Create default columns if provided
        if (columnNames != null && !columnNames.isEmpty()) {
            for (int i = 0; i < columnNames.size(); i++) {
                BoardColumn column = new BoardColumn();
                column.setName(columnNames.get(i));
                column.setPosition(i);
                column.setBoard(savedBoard);
                column.setActive(true);
                boardColumnRepository.save(column);
            }
        }
        
        return savedBoard;
    }

    @Transactional
    public Board update(Long id, Board board) {
        Board existing = findById(id);
        existing.setName(board.getName());
        existing.setDescription(board.getDescription());
        existing.setActive(board.getActive());
        return boardRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Board board = findById(id);
        board.setActive(false);
        boardRepository.save(board);
    }
}

