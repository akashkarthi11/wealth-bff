package com.wealth.bff.client;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecutionException;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.job.KarthiJobExecutionListener;
import com.wealth.common.logger.KarthiLogger;

// The nightly job feed run as a Spring Batch job, built like the other BFF jobs. It starts at 02:30 India time (the property wealth.task.jobFeed-cron overrides the schedule);
// the tasklet asks the BSS for the searches, runs them against the licensed feed and hands the postings back.
@Configuration
public class JobFeedJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(JobFeedJob.class);

	private final AtomicInteger atomicJobId = new AtomicInteger();

	private final JobLauncher jobLauncher;
	private final JobRepository jobRepository;
	private final KarthiJobExecutionListener jobExecutionListener;
	private final JobFeedTasklet tasklet;
	private final PlatformTransactionManager transactionManager;
	private final Long karthiJobId;

	public JobFeedJob(JobLauncher jobLauncher, JobRepository jobRepository, KarthiJobExecutionListener jobExecutionListener, JobFeedTasklet tasklet,
			PlatformTransactionManager transactionManager, @Value("${wealth.jobid.jobFeed:8}") Long karthiJobId) {
		this.jobLauncher = jobLauncher;
		this.jobRepository = jobRepository;
		this.jobExecutionListener = jobExecutionListener;
		this.tasklet = tasklet;
		this.transactionManager = transactionManager;
		this.karthiJobId = karthiJobId;
	}

	@Bean("jobFeedJobExecution")
	public Job jobFeedJobExecution(@Qualifier("jobFeedJobStep") Step jobStep) {
		return new JobBuilder("wealthJobFeedJob", jobRepository).incrementer(new RunIdIncrementer()).listener(jobExecutionListener).start(jobStep).build();
	}

	@Bean("jobFeedJobStep")
	public Step jobFeedJobStep() {
		return new StepBuilder("wealthJobFeedTasklet", jobRepository).tasklet(tasklet, transactionManager).build();
	}

	@Scheduled(cron = "${wealth.task.jobFeed-cron:0 30 2 * * *}", zone = WealthConstants.JOB_FEED_TIME_ZONE)
	public void jobFeedJobSchedule() throws JobExecutionException {
		LOGGER.debug("------- jobFeedJobSchedule called ---------");
		atomicJobId.incrementAndGet();
		JobParameters params = new JobParametersBuilder().addString(WealthConstants.TASK_PARAM_JOB_ID, atomicJobId.toString())
				.addDate(WealthConstants.TASK_PARAM_DATE, new Date()).addLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID, karthiJobId).toJobParameters();
		jobLauncher.run(jobFeedJobExecution(jobFeedJobStep()), params);
	}
}
