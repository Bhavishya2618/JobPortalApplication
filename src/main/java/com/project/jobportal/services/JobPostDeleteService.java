package com.project.jobportal.services;

import com.project.jobportal.repository.JobPostDeleteRepository;
import com.project.jobportal.repository.JobSeekerSavRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobPostDeleteService {

    private final JobPostDeleteRepository jobPostDeleteRepository;
    private final JobSeekerSavRepository jobSeekerSavRepository;

    @Autowired
    public JobPostDeleteService(JobPostDeleteRepository jobPostDeleteRepository,
                                JobSeekerSavRepository jobSeekerSavRepository) {
        this.jobPostDeleteRepository = jobPostDeleteRepository;
        this.jobSeekerSavRepository = jobSeekerSavRepository;
    }

    @Transactional
    public void deleteJobPost(int id) {

        // Step 1: delete child records (IMPORTANT)
        jobSeekerSavRepository.deleteById(id);

        // Step 2: delete main job
        jobPostDeleteRepository.deleteById(id);
    }
}