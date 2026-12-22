package com.wealth.bff.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.wealth.common.model.dto.jobs.JobFeedPostingDto;

class AdzunaClientTest {

	private static final String BODY = "{\"count\":2,\"results\":[{\"id\":\"4812345\",\"title\":\"Java <strong>Developer</strong>\",\"company\":{\"display_name\":\"Acme\"},"
			+ "\"location\":{\"display_name\":\"Chennai, Tamil Nadu\"},\"description\":\"Build services\",\"redirect_url\":\"https://www.adzuna.in/land/ad/4812345\",\"created\":\"2026-12-20T08:00:00Z\"},"
			+ "{\"id\":4812346,\"title\":\"No address\"},{\"title\":\"No id\",\"redirect_url\":\"https://x.test\"}]}";

	@Test
	void parseKeepsPostingsWithIdTitleAndAddress() {
		List<JobFeedPostingDto> out = AdzunaClient.parse(BODY);
		assertEquals(1, out.size());
		JobFeedPostingDto p = out.get(0);
		assertEquals("4812345", p.getSourceId());
		assertEquals("Acme", p.getCompany());
		assertEquals("Chennai, Tamil Nadu", p.getLocation());
		assertEquals("2026-12-20T08:00:00Z", p.getPostedOn());
		assertEquals("https://www.adzuna.in/land/ad/4812345", p.getUrl());
	}

	@Test
	void parseAcceptsANumericIdAndSurvivesJunk() {
		assertEquals("7", AdzunaClient.parse("{\"results\":[{\"id\":7,\"title\":\"T\",\"redirect_url\":\"https://x.test/7\"}]}").get(0).getSourceId());
		assertTrue(AdzunaClient.parse("not json").isEmpty());
		assertTrue(AdzunaClient.parse("{}").isEmpty());
	}

	@Test
	void theClientIsOffWithoutBothKeys() {
		assertFalse(new AdzunaClient("", "", "in", 30).configured());
		assertFalse(new AdzunaClient("id", "", "in", 30).configured());
		assertTrue(new AdzunaClient("id", "key", "in", 30).configured());
	}
}
