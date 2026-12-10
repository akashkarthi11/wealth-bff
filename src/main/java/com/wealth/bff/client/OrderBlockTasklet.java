package com.wealth.bff.client;

import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.logger.KarthiLogger;

// Each run asks the BSS to run the order block scan when it is due (weekday market hours, once per 15-minute slot), with the shared service key.
// An AtomicBoolean allows one run at a time in this JVM; a run that finds it taken logs and finishes. Without WEALTH_SERVICE_KEY it does nothing.
@Component
public class OrderBlockTasklet implements Tasklet {

	private static final KarthiLogger LOGGER = new KarthiLogger(OrderBlockTasklet.class);

	private final AtomicBoolean running = new AtomicBoolean(false);

	private final WealthFeignClient feignClient;
	private final String serviceKey;
	private volatile boolean failing;

	public OrderBlockTasklet(WealthFeignClient feignClient, @Value("${WEALTH_SERVICE_KEY:}") String serviceKey) {
		this.feignClient = feignClient;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
	}

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
		JobParameters params = chunkContext.getStepContext().getStepExecution().getJobParameters();
		Long karthiJobId = params.getLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID);
		String jobId = params.getString(WealthConstants.TASK_PARAM_JOB_ID);

		if (!running.compareAndSet(false, true)) {
			LOGGER.info("OrderBlockTasklet skipped, previous run still active in this instance, karthiJobID - " + karthiJobId + " & jobID - " + jobId);
			return RepeatStatus.FINISHED;
		}
		try {
			execute();
		} finally {
			running.set(false);
		}
		return RepeatStatus.FINISHED;
	}

	// Business step. Runs only while the guard is held.
	protected void execute() {
		if (serviceKey.isEmpty()) {
			return;
		}
		try {
			feignClient.internalOrderBlockRunDue(serviceKey);
			failing = false;
		} catch (RuntimeException e) {
			if (!failing) {
				failing = true;
				LOGGER.warn("The order block tick could not reach the BSS (" + e.getClass().getSimpleName() + "); trying again in a minute");
			}
		}
	}
}
