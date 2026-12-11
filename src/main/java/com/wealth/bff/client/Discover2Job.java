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

// The AI Discover 2 tick as a Spring Batch job, built like the other BFF jobs (Job, Step, tasklet, JobLauncher). The cron comes from the env (WEALTH_DISCOVER2_JOB_CRON, every minute by default);
// the BSS still decides what is due. Each run asks the BSS to take its next step, with the shared service key.
@Configuration
public class Discover2Job {

	private static final KarthiLogger LOGGER = new KarthiLogger(Discover2Job.class);

	private final AtomicInteger atomicJobId = new AtomicInteger();

	private final JobLauncher jobLauncher;
	private final JobRepository jobRepository;
	private final KarthiJobExecutionListener jobExecutionListener;
	private final Discover2Tasklet tasklet;
	private final PlatformTransactionManager transactionManager;
	private final Long karthiJobId;

	public Discover2Job(JobLauncher jobLauncher, JobRepository jobRepository, KarthiJobExecutionListener jobExecutionListener, Discover2Tasklet tasklet,
			PlatformTransactionManager transactionManager, @Value("${wealth.jobid.discover2:7}") Long karthiJobId) {
		this.jobLauncher = jobLauncher;
		this.jobRepository = jobRepository;
		this.jobExecutionListener = jobExecutionListener;
		this.tasklet = tasklet;
		this.transactionManager = transactionManager;
		this.karthiJobId = karthiJobId;
	}

	@Bean("discover2JobExecution")
	public Job discover2JobExecution(@Qualifier("discover2JobStep") Step jobStep) {
		return new JobBuilder("wealthDiscover2Job", jobRepository).incrementer(new RunIdIncrementer()).listener(jobExecutionListener).start(jobStep).build();
	}

	@Bean("discover2JobStep")
	public Step discover2JobStep() {
		return new StepBuilder("wealthDiscover2Tasklet", jobRepository).tasklet(tasklet, transactionManager).build();
	}

	@Scheduled(cron = "${wealth.task.discover2-cron:0 * * * * *}")
	public void discover2JobSchedule() throws JobExecutionException {
		LOGGER.debug("------- discover2JobSchedule called ---------");
		atomicJobId.incrementAndGet();
		JobParameters params = new JobParametersBuilder().addString(WealthConstants.TASK_PARAM_JOB_ID, atomicJobId.toString())
				.addDate(WealthConstants.TASK_PARAM_DATE, new Date()).addLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID, karthiJobId).toJobParameters();
		jobLauncher.run(discover2JobExecution(discover2JobStep()), params);
	}
}
