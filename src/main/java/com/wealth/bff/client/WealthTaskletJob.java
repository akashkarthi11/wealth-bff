package com.wealth.bff.client;

import java.time.ZoneId;
import java.time.ZonedDateTime;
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
import org.springframework.context.annotation.Primary;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.transaction.PlatformTransactionManager;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.job.KarthiJobExecutionListener;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.admin.TaskJobSettingsDto;

// The task job, built like growx-job-h2h (Job, Step, tasklet, JobLauncher) but with the cron from the Environment screen. Once a minute (fixedDelay) the BFF asks the BSS for the saved cron
// (shared service key); blank, no key or an unreachable BSS means the env cron (WEALTH_TASK_JOB_CRON). The job runs when the cron's next time has passed, so the cron is followed to the minute.
@Configuration
public class WealthTaskletJob {

	private static final KarthiLogger LOGGER = new KarthiLogger(WealthTaskletJob.class);
	private static final ZoneId ZONE = ZoneId.of(WealthConstants.TASK_TIME_ZONE);

	private final AtomicInteger taskAtomicJobId = new AtomicInteger();

	private final JobLauncher jobLauncher;
	private final JobRepository jobRepository;
	private final KarthiJobExecutionListener jobExecutionListener;
	private final WealthTasklet tasklet;
	private final PlatformTransactionManager transactionManager;
	private final WealthFeignClient feignClient;
	private final Long karthiJobId;
	private final String envCron;
	private final String serviceKey;

	private String activeCron;
	private ZonedDateTime nextRun;

	public WealthTaskletJob(JobLauncher jobLauncher, JobRepository jobRepository, KarthiJobExecutionListener jobExecutionListener, WealthTasklet tasklet,
			PlatformTransactionManager transactionManager, WealthFeignClient feignClient, @Value("${wealth.jobid.task:1}") Long karthiJobId,
			@Value("${wealth.task.task-cron:0 */5 * * * *}") String envCron, @Value("${WEALTH_SERVICE_KEY:}") String serviceKey) {
		this.jobLauncher = jobLauncher;
		this.jobRepository = jobRepository;
		this.jobExecutionListener = jobExecutionListener;
		this.tasklet = tasklet;
		this.transactionManager = transactionManager;
		this.feignClient = feignClient;
		this.karthiJobId = karthiJobId;
		this.envCron = envCron;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
	}

	@Bean
	@Primary
	public Job wealthTaskletJobExecution(@Qualifier("wealthTaskletJobStep") Step jobStep) {
		return new JobBuilder(WealthConstants.TASK_JOB_NAME, jobRepository).incrementer(new RunIdIncrementer()).listener(jobExecutionListener).start(jobStep).build();
	}

	@Bean("wealthTaskletJobStep")
	public Step wealthTaskletJobStep() {
		return new StepBuilder(WealthConstants.TASK_STEP_NAME, jobRepository).tasklet(tasklet, transactionManager).build();
	}

	@Scheduled(fixedDelay = WealthConstants.BROKER_TICK_MILLIS, initialDelay = WealthConstants.BROKER_TICK_FIRST_DELAY_MILLIS)
	public void wealthTaskletJobSchedule() throws JobExecutionException {
		ZonedDateTime now = ZonedDateTime.now(ZONE);
		String cron = currentCron();
		if (!cron.equals(activeCron) || nextRun == null) {
			activeCron = cron;
			nextRun = CronExpression.parse(cron).next(now);
			return;
		}
		if (now.isBefore(nextRun)) {
			return;
		}
		nextRun = CronExpression.parse(cron).next(now);

		LOGGER.info("------- wealthTaskletJobSchedule called ---------");
		taskAtomicJobId.incrementAndGet();
		JobParameters params = new JobParametersBuilder().addString(WealthConstants.TASK_PARAM_JOB_ID, taskAtomicJobId.toString())
				.addDate(WealthConstants.TASK_PARAM_DATE, new Date()).addLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID, karthiJobId).toJobParameters();
		jobLauncher.run(wealthTaskletJobExecution(wealthTaskletJobStep()), params);
	}

	// The screen's cron when it is set and valid, else the env cron, else the shipped default.
	private String currentCron() {
		String saved = savedCron();
		if (!saved.isEmpty() && CronExpression.isValidExpression(saved)) {
			return saved;
		}
		return CronExpression.isValidExpression(envCron.trim()) ? envCron.trim() : WealthConstants.TASK_DEFAULT_CRON;
	}

	private String savedCron() {
		if (serviceKey.isEmpty()) {
			return "";
		}
		try {
			ResponseEntity<ApiResponse<TaskJobSettingsDto, Void>> answer = feignClient.internalTaskCron(serviceKey);
			TaskJobSettingsDto saved = answer.getBody() == null ? null : answer.getBody().getData();
			return saved == null || saved.getCron() == null ? "" : saved.getCron().trim();
		} catch (RuntimeException e) {
			LOGGER.warn("The task job cron could not be read from the BSS (" + e.getClass().getSimpleName() + "); the env cron is used");
			return "";
		}
	}
}
