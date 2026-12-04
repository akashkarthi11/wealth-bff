package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.transaction.PlatformTransactionManager;

import com.wealth.common.job.KarthiJobExecutionListener;

// Each of the four BSS tick jobs launches its Spring Batch job with its own karthiJobID and a running jobID.
class TickJobsLaunchTest {

	private final JobLauncher launcher = mock(JobLauncher.class);
	private final JobRepository repository = mock(JobRepository.class);
	private final KarthiJobExecutionListener listener = new KarthiJobExecutionListener();
	private final PlatformTransactionManager tx = mock(PlatformTransactionManager.class);
	private final WealthFeignClient feign = mock(WealthFeignClient.class);

	private void assertLaunched(long karthiJobId) throws Exception {
		ArgumentCaptor<JobParameters> params = ArgumentCaptor.forClass(JobParameters.class);
		verify(launcher).run(any(Job.class), params.capture());
		assertEquals(karthiJobId, params.getValue().getLong("karthiJobID"));
		assertEquals("1", params.getValue().getString("jobID"));
	}

	@Test
	void brokerSyncLaunchesItsJob() throws Exception {
		new BrokerSyncJob(launcher, repository, listener, new BrokerSyncTasklet(feign, "k"), tx, 2L).brokerSyncJobSchedule();
		assertLaunched(2L);
	}

	@Test
	void gmailSyncLaunchesItsJob() throws Exception {
		new GmailSyncJob(launcher, repository, listener, new GmailSyncTasklet(feign, "k"), tx, 3L).gmailSyncJobSchedule();
		assertLaunched(3L);
	}

	@Test
	void stockEvidenceLaunchesItsJob() throws Exception {
		new StockEvidenceJob(launcher, repository, listener, new StockEvidenceTasklet(feign, "k"), tx, 4L).stockEvidenceJobSchedule();
		assertLaunched(4L);
	}

	@Test
	void interestLaunchesItsJobAndItsTaskletCallsTheBssWithTheKeyOnlyWhenOneIsSet() throws Exception {
		new InterestJob(launcher, repository, listener, new InterestTasklet(feign, "k"), tx, 5L).interestJobSchedule();
		assertLaunched(5L);

		new InterestTasklet(feign, "the-service-key").execute();
		new InterestTasklet(feign, "").execute();
		verify(feign).internalInterestRunDue("the-service-key");
		org.mockito.Mockito.verifyNoMoreInteractions(feign);
	}
}
