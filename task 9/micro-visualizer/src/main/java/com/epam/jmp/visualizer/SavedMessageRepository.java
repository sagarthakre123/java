package com.epam.jmp.visualizer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedMessageRepository extends JpaRepository<SavedMessage, Long> {
    List<SavedMessage> findAllByOrderByIdDesc();
}
