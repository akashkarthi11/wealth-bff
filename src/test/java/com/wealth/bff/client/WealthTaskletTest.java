package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobInstance;

class WealthTaskletTest {

	private ChunkContext context() {
		JobParameters params = new JobParametersBuilder().addString("jobID", "5").addLong("karthiJobID", 7L).toJobParameters();
		StepExecution step = new StepExecution("step", new JobExecution(new JobInstance(1L, "job"), params));
		return new ChunkContext(new StepContext(step));
	}

	@Test
	void aRunDoesItsWorkAndFinishes() {
		List<String> ran = new ArrayList<>();
		WealthTasklet tasklet = new WealthTasklet() {
			@Override
			protected void execute(Long karthiJobId, String jobId) {
				ran.add(karthiJobId + "/" + jobId);
			}
		};

		assertEquals(RepeatStatus.FINISHED, tasklet.execute(null, context()));
		assertEquals(List.of("7/5"), ran);
	}

	@Test
	void aRunThatStartsWhileAnotherIsActiveIsSkippedAndTheGuardIsFreeAgainAfterwards() {
		List<String> ran = new ArrayList<>();
		WealthTasklet[] holder = new WealthTasklet[1];
		holder[0] = new WealthTasklet() {
			@Override
			protected void execute(Long karthiJobId, String jobId) {
				ran.add("outer");
				holder[0].execute(null, context());
			}
		};

		holder[0].execute(null, context());
		assertEquals(List.of("outer"), ran);

		holder[0].execute(null, context());
		assertEquals(List.of("outer", "outer"), ran);
	}
}
