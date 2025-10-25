package dev.naimsulejmani.todoist.service;

import dev.naimsulejmani.todoist.domain.BoardColumn;
import dev.naimsulejmani.todoist.repository.BoardColumnRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardColumnService {
    private final BoardColumnRepository boardColumnRepository;

    public List<BoardColumn> findAll() {
        return boardColumnRepository.findAll();
    }

    public List<BoardColumn> findByBoardId(Long boardId) {
        return boardColumnRepository.findByBoardIdAndActiveTrueOrderByPosition(boardId);
    }

    public BoardColumn findById(Long id) {
        return boardColumnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Column not found with id: " + id));
    }

    @Transactional
    public BoardColumn create(BoardColumn column) {
        return boardColumnRepository.save(column);
    }

    @Transactional
    public BoardColumn update(Long id, BoardColumn column) {
        BoardColumn existing = findById(id);
        existing.setName(column.getName());
        existing.setPosition(column.getPosition());
        existing.setActive(column.getActive());
        return boardColumnRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        BoardColumn column = findById(id);
        column.setActive(false);
        boardColumnRepository.save(column);
    }
}

