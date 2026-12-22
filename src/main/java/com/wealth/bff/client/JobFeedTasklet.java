package com.wealth.bff.client;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.jobs.JobFeedBatchDto;
import com.wealth.common.model.dto.jobs.JobFeedPostingDto;
import com.wealth.common.model.dto.jobs.JobFeedTargetDto;

// The nightly job feed run: asks the BSS which searches are needed, runs each against the licensed feed, and hands the postings back to the BSS to store.
// One run at a time in this JVM. Without WEALTH_SERVICE_KEY or the feed key it does nothing; a refusal from the feed ends the run.
@Component
public class JobFeedTasklet implements Tasklet {

	private static final KarthiLogger LOGGER = new KarthiLogger(JobFeedTasklet.class);

	private final AtomicBoolean running = new AtomicBoolean(false);

	private final WealthFeignClient feignClient;
	private final AdzunaClient feed;
	private final String serviceKey;
	private final long pauseMs;

	public JobFeedTasklet(WealthFeignClient feignClient, AdzunaClient feed, @Value("${WEALTH_SERVICE_KEY:}") String serviceKey,
			@Value("${WEALTH_JOB_FEED_PAUSE_MS:" + WealthConstants.JOB_FEED_PAUSE_MS + "}") long pauseMs) {
		this.feignClient = feignClient;
		this.feed = feed;
		this.serviceKey = serviceKey == null ? "" : serviceKey;
		this.pauseMs = pauseMs;
	}

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
		if (!running.compareAndSet(false, true)) {
			LOGGER.info("JobFeedTasklet skipped, previous run still active in this instance");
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
		if (serviceKey.isEmpty() || !feed.configured()) {
			LOGGER.info("Job feed run skipped: the service key or the feed key is not set");
			return;
		}
		try {
			ApiResponse<List<JobFeedTargetDto>, Void> asked = feignClient.internalJobFeedTargets(serviceKey).getBody();
			List<JobFeedTargetDto> targets = asked == null || asked.getData() == null ? List.of() : asked.getData();
			int stored = 0;
			for (int i = 0; i < targets.size(); i++) {
				if (i > 0 && pauseMs > 0) {
					Thread.sleep(pauseMs);
				}
				stored += runOne(targets.get(i));
			}
			LOGGER.info("Job feed run finished: " + targets.size() + " searches, " + stored + " postings stored");
		} catch (AdzunaClient.StopRunException e) {
			LOGGER.warn("Job feed run stopped: " + e.getMessage());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (RuntimeException e) {
			LOGGER.warn("Job feed run could not reach the BSS (" + e.getClass().getSimpleName() + ")");
		}
	}

	private int runOne(JobFeedTargetDto target) {
		List<JobFeedPostingDto> found = feed.search(target.getWhat(), target.getPlace());
		if (found.isEmpty()) {
			return 0;
		}
		JobFeedBatchDto batch = new JobFeedBatchDto();
		batch.setWhat(target.getWhat());
		batch.setPlace(target.getPlace() == null ? "" : target.getPlace());
		batch.setPostings(found);
		ApiResponse<Integer, Void> saved = feignClient.internalJobFeedIngest(serviceKey, batch).getBody();
		return saved == null || saved.getData() == null ? 0 : saved.getData();
	}
}
