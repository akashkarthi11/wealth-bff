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

// The daily stock evidence tick as a Spring Batch job, built like growx-job-h2h (Job, Step, tasklet, JobLauncher). The cron comes from the env (WEALTH_STOCK_EVIDENCE_JOB_CRON, every minute by default);
// the BSS still decides what is due. Each run asks the BSS to run the daily stock evidence job when it is due (on, weekday, start time passed, not run today), with the shared service key.
@Configuration
public class StockEvidenceJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(StockEvidenceJob.class);

	private final AtomicInteger atomicJobId = new AtomicInteger();

	private final JobLauncher jobLauncher;
	private final JobRepository jobRepository;
	private final KarthiJobExecutionListener jobExecutionListener;
	private final StockEvidenceTasklet tasklet;
	private final PlatformTransactionManager transactionManager;
	private final Long karthiJobId;

	public StockEvidenceJob(JobLauncher jobLauncher, JobRepository jobRepository, KarthiJobExecutionListener jobExecutionListener, StockEvidenceTasklet tasklet,
			PlatformTransactionManager transactionManager, @Value("${wealth.jobid.stockEvidence:4}") Long karthiJobId) {
		this.jobLauncher = jobLauncher;
		this.jobRepository = jobRepository;
		this.jobExecutionListener = jobExecutionListener;
		this.tasklet = tasklet;
		this.transactionManager = transactionManager;
		this.karthiJobId = karthiJobId;
	}

	@Bean("stockEvidenceJobExecution")
	public Job stockEvidenceJobExecution(@Qualifier("stockEvidenceJobStep") Step jobStep) {
		return new JobBuilder("wealthStockEvidenceJob", jobRepository).incrementer(new RunIdIncrementer()).listener(jobExecutionListener).start(jobStep).build();
	}

	@Bean("stockEvidenceJobStep")
	public Step stockEvidenceJobStep() {
		return new StepBuilder("wealthStockEvidenceTasklet", jobRepository).tasklet(tasklet, transactionManager).build();
	}

	@Scheduled(cron = "${wealth.task.stockEvidence-cron:0 * * * * *}")
	public void stockEvidenceJobSchedule() throws JobExecutionException {
		LOGGER.debug("------- stockEvidenceJobSchedule called ---------");
		atomicJobId.incrementAndGet();
		JobParameters params = new JobParametersBuilder().addString(WealthConstants.TASK_PARAM_JOB_ID, atomicJobId.toString())
				.addDate(WealthConstants.TASK_PARAM_DATE, new Date()).addLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID, karthiJobId).toJobParameters();
		jobLauncher.run(stockEvidenceJobExecution(stockEvidenceJobStep()), params);
	}
}
