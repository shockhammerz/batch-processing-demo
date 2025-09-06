package com.sh0ck.batch_processing_demo.controller;

import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs")
public class JobController {

    JobLauncher jobLauncher;

    Job runJob;

    public JobController(JobLauncher jobLauncher, Job runJob){
        this.jobLauncher = jobLauncher;
        this.runJob = runJob;
    }

    @GetMapping("/importCustomers")
    public ResponseEntity<String> importCsvToDbJob(@RequestParam(required = false) Long startAt) throws Exception {
        JobParametersBuilder builder = new JobParametersBuilder();
        if (startAt != null) {
            builder.addLong("startAt", startAt);
        } else {
            builder.addLong("startAt", System.currentTimeMillis()); // default
        }
        JobParameters params = builder.toJobParameters();
        jobLauncher.run(runJob, params);
        return ResponseEntity.ok("Job launched");
    }


}
