package com.company.internal_management.repository;

import com.company.internal_management.model.CreatePost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CreatePostRepo extends JpaRepository<CreatePost, Integer> {
}
