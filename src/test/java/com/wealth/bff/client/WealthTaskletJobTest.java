package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.PlatformTransactionManager;

import com.wealth.common.generic.ApiResponse;
import com.wealth.common.job.KarthiJobExecutionListener;
import com.wealth.common.model.dto.admin.TaskJobSettingsDto;

class WealthTaskletJobTest {

	private static final String EVERY_SECOND = "* * * * * *";
	private static final String DAILY_AT_THREE = "0 0 3 * * *";

	private final JobLauncher launcher = mock(JobLauncher.class);
	private final WealthFeignClient feign = mock(WealthFeignClient.class);

	private WealthTaskletJob job(String envCron, String serviceKey) {
		return new WealthTaskletJob(launcher, mock(JobRepository.class), new KarthiJobExecutionListener(), new WealthTasklet(), mock(PlatformTransactionManager.class), feign, 7L, envCron,
				serviceKey);
	}

	private void bssCron(String cron) {
		ApiResponse<TaskJobSettingsDto, Void> body = new ApiResponse<>();
		TaskJobSettingsDto dto = new TaskJobSettingsDto();
		dto.setCron(cron);
		body.setData(dto);
		when(feign.internalTaskCron("the-service-key")).thenReturn(ResponseEntity.ok(body));
	}

	@Test
	void theEnvCronDecidesWhenThereIsNoServiceKeyTheFirstTickOnlySetsTheNextTimeAndALaterTickLaunchesTheJob() throws Exception {
		WealthTaskletJob job = job(EVERY_SECOND, "");

		job.wealthTaskletJobSchedule();
		verify(launcher, never()).run(any(Job.class), any(JobParameters.class));
		Thread.sleep(1_100);
		job.wealthTaskletJobSchedule();

		ArgumentCaptor<JobParameters> params = ArgumentCaptor.forClass(JobParameters.class);
		verify(launcher, times(1)).run(any(Job.class), params.capture());
		assertEquals("1", params.getValue().getString("jobID"));
		assertEquals(7L, params.getValue().getLong("karthiJobID"));
		verify(feign, never()).internalTaskCron(any());
	}

	@Test
	void theCronSavedOnTheScreenWinsOverTheEnvCron() throws Exception {
		bssCron(DAILY_AT_THREE);
		WealthTaskletJob job = job(EVERY_SECOND, "the-service-key");

		job.wealthTaskletJobSchedule();
		Thread.sleep(1_100);
		job.wealthTaskletJobSchedule();

		verify(launcher, never()).run(any(Job.class), any(JobParameters.class));
	}

	@Test
	void aBlankOrInvalidSavedCronAndAnUnreachableBssFallBackToTheEnvCron() throws Exception {
		for (String saved : new String[] { "", "not a cron" }) {
			bssCron(saved);
			WealthTaskletJob job = job(EVERY_SECOND, "the-service-key");
			job.wealthTaskletJobSchedule();
			Thread.sleep(1_100);
			job.wealthTaskletJobSchedule();
		}
		when(feign.internalTaskCron(any())).thenThrow(new IllegalStateException("bss down"));
		WealthTaskletJob down = job(EVERY_SECOND, "the-service-key");
		down.wealthTaskletJobSchedule();
		Thread.sleep(1_100);
		down.wealthTaskletJobSchedule();

		verify(launcher, times(3)).run(any(Job.class), any(JobParameters.class));
	}

	@Test
	void anInvalidEnvCronFallsBackToTheShippedDefaultAndDoesNotThrow() throws Exception {
		job("garbage", "").wealthTaskletJobSchedule();

		verify(launcher, never()).run(any(Job.class), any(JobParameters.class));
	}
}
