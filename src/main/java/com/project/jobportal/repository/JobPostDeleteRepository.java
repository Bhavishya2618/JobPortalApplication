package com.project.jobportal.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.jobportal.entity.JobPostActivity;

public interface JobPostDeleteRepository extends JpaRepository<JobPostActivity, Integer>{
	

}
