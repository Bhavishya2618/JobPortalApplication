package com.project.jobportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.jobportal.entity.UsersType;

public interface UsersTypeRepository extends JpaRepository<UsersType, Integer> {
    UsersType findByUserTypeName(String userTypeName);
}
