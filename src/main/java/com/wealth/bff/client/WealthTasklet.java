package com.wealth.bff.client;

import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.logger.KarthiLogger;

// The task job's tasklet. Safe for overlapping runs: the bean is a singleton and the job launcher runs jobs on a thread pool, so no per-run value is kept in a field.
// An AtomicBoolean allows one run at a time in this JVM; a run that finds it taken logs and finishes without work.
@Component
public class WealthTasklet implements Tasklet {

	private static final KarthiLogger LOGGER = new KarthiLogger(WealthTasklet.class);

	private final AtomicBoolean running = new AtomicBoolean(false);

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
		JobParameters params = chunkContext.getStepContext().getStepExecution().getJobParameters();
		Long karthiJobId = params.getLong(WealthConstants.TASK_PARAM_KARTHI_JOB_ID);
		String jobId = params.getString(WealthConstants.TASK_PARAM_JOB_ID);

		if (!running.compareAndSet(false, true)) {
			LOGGER.info("WealthTasklet skipped, previous run still active in this instance, karthiJobID - " + karthiJobId + " & jobID - " + jobId);
			return RepeatStatus.FINISHED;
		}
		try {
			execute(karthiJobId, jobId);
		} finally {
			running.set(false);
		}
		return RepeatStatus.FINISHED;
	}

	// Business step. Runs only while the guard is held.
	protected void execute(Long karthiJobId, String jobId) {
		LOGGER.info("WealthTasklet Started, karthiJobID - " + karthiJobId + " & jobID - " + jobId);
		LOGGER.info("WealthTasklet Ended, karthiJobID - " + karthiJobId + " & jobID - " + jobId);
	}
}
