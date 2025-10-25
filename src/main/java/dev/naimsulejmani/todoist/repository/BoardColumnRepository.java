package dev.naimsulejmani.todoist.repository;

import dev.naimsulejmani.todoist.domain.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {
    List<BoardColumn> findByBoardIdAndActiveTrueOrderByPosition(Long boardId);
    List<BoardColumn> findByBoardIdOrderByPosition(Long boardId);
}

