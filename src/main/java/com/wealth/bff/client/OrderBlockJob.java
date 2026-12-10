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

// The order block scan tick as a Spring Batch job, built like the other BFF jobs (Job, Step, tasklet, JobLauncher). The cron comes from the env (WEALTH_ORDER_BLOCK_JOB_CRON, every minute by default);
// the BSS still decides what is due. Each run asks the BSS to run the order block scan when its 15-minute slot is due, with the shared service key.
@Configuration
public class OrderBlockJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(OrderBlockJob.class);

	private final AtomicInteger atomicJobId = new AtomicInteger();

	private final JobLauncher jobLauncher;
	private final JobRepository jobRepository;
	private final KarthiJobExecutionListener jobExecutionListener;
	private final OrderBlockTasklet tasklet;
	private final PlatformTransactionManager transactionManager;
	private final Long karthiJobId;

	public OrderBlockJob(JobLauncher jobLauncher, JobRepository jobRepository, KarthiJobExecutionListener jobExecutionListener, OrderBlockTasklet tasklet,
			PlatformTransactionManager transactionManager, @Value("${wealth.jobid.orderBlock:6}") Long karthiJobId) {
		this.jobLauncher = jobLauncher;
		this.jobRepository = jobRepository;
		this.jobExecutionListener = jobExecutionListener;
		this.tasklet = tasklet;
		this.transactionManager = transactionManager;
		this.karthiJobId = karthiJobId;
	}

	@Bean("orderBlockJobExecution")
	public Job orderBlockJobExecution(@Qualifier("orderBlockJobStep") Step jobStep) {
		return new JobBuilder("wealthOrderBlockJob", jobRepository).incrementer(new RunIdIncrementer()).listener(jobExecutionListener).start(jobStep).build();
	}

	@Bean("orderBlockJobStep")
	public Step orderBlockJobStep() {
		return new StepBuilder("wealthOrderBlockTasklet", jobRepository).tasklet(tasklet, transactionManager).build();
	}

	@Scheduled(cron = "${wealth.task.orderBlocks-cron:0 * * * * *}")
	public void orderBlockJobSchedule() throws JobExecutionException {
		LOGGER.debug("------- orderBlockJobSchedule called ---------");
		atomicJobId.incrementAndGet();
		JobParameters params = new JobParametersBuilder().addString(WealthConstants.TASK_PARAM_JOB_ID, atomicJobId.toString())
				.addDate(WealthConstants.TASK_PARAM_DATE, new Date()).addLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID, karthiJobId).toJobParameters();
		jobLauncher.run(orderBlockJobExecution(orderBlockJobStep()), params);
	}
}
