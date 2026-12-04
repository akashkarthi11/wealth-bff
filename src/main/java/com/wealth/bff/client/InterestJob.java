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

// The nightly interest tick as a Spring Batch job, built like growx-job-h2h (Job, Step, tasklet, JobLauncher). The cron comes from the env (WEALTH_INTEREST_JOB_CRON, every minute by default);
// the BSS still decides what is due. Each run asks the BSS to run the nightly interest job when it is due (02:00 India time passed, not run today), with the shared service key.
@Configuration
public class InterestJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(InterestJob.class);

	private final AtomicInteger atomicJobId = new AtomicInteger();

	private final JobLauncher jobLauncher;
	private final JobRepository jobRepository;
	private final KarthiJobExecutionListener jobExecutionListener;
	private final InterestTasklet tasklet;
	private final PlatformTransactionManager transactionManager;
	private final Long karthiJobId;

	public InterestJob(JobLauncher jobLauncher, JobRepository jobRepository, KarthiJobExecutionListener jobExecutionListener, InterestTasklet tasklet,
			PlatformTransactionManager transactionManager, @Value("${wealth.jobid.interest:5}") Long karthiJobId) {
		this.jobLauncher = jobLauncher;
		this.jobRepository = jobRepository;
		this.jobExecutionListener = jobExecutionListener;
		this.tasklet = tasklet;
		this.transactionManager = transactionManager;
		this.karthiJobId = karthiJobId;
	}

	@Bean("interestJobExecution")
	public Job interestJobExecution(@Qualifier("interestJobStep") Step jobStep) {
		return new JobBuilder("wealthInterestJob", jobRepository).incrementer(new RunIdIncrementer()).listener(jobExecutionListener).start(jobStep).build();
	}

	@Bean("interestJobStep")
	public Step interestJobStep() {
		return new StepBuilder("wealthInterestTasklet", jobRepository).tasklet(tasklet, transactionManager).build();
	}

	@Scheduled(cron = "${wealth.task.interest-cron:0 * * * * *}")
	public void interestJobSchedule() throws JobExecutionException {
		LOGGER.debug("------- interestJobSchedule called ---------");
		atomicJobId.incrementAndGet();
		JobParameters params = new JobParametersBuilder().addString(WealthConstants.TASK_PARAM_JOB_ID, atomicJobId.toString())
				.addDate(WealthConstants.TASK_PARAM_DATE, new Date()).addLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID, karthiJobId).toJobParameters();
		jobLauncher.run(interestJobExecution(interestJobStep()), params);
	}
}
