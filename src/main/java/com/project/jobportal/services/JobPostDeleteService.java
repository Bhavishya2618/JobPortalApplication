package com.project.jobportal.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.jobportal.repository.JobPostDeleteRepository;
import com.project.jobportal.repository.JobSeekerApplyRepository;
import com.project.jobportal.repository.JobSeekerSavRepository;

@Service
public class JobPostDeleteService {

    private final JobPostDeleteRepository jobPostDeleteRepository;
    private final JobSeekerSavRepository jobSeekerSavRepository;
    private final JobSeekerApplyRepository jobSeekerApplyRepository;

    @Autowired
    public JobPostDeleteService(JobPostDeleteRepository jobPostDeleteRepository,
                                JobSeekerSavRepository jobSeekerSavRepository,
                                JobSeekerApplyRepository jobSeekerApplyRepository) {
        this.jobPostDeleteRepository = jobPostDeleteRepository;
        this.jobSeekerSavRepository = jobSeekerSavRepository;
        this.jobSeekerApplyRepository = jobSeekerApplyRepository;
    }

    @Transactional
    public void deleteJobPost(int id) {

        // Step 1: delete child records (IMPORTANT)
        jobSeekerSavRepository.deleteByJobId(id);
        jobSeekerApplyRepository.deleteByJobId(id);

        // Step 2: delete main job
        jobPostDeleteRepository.deleteById(id);
    }
}