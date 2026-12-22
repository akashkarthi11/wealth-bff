package com.wealth.bff.client;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wealth.bff.constants.WealthConstants;
import com.wealth.common.logger.KarthiLogger;
import com.wealth.common.model.dto.jobs.JobFeedPostingDto;

// The licensed job feed (Adzuna): one search returns postings with the address of the original advertisement. The key pair comes from the env
// (ADZUNA_APP_ID, ADZUNA_APP_KEY) and is never logged. Without it the client is off.
@Component
public class AdzunaClient {

	private static final KarthiLogger LOGGER = new KarthiLogger(AdzunaClient.class);
	private static final ObjectMapper JSON = new ObjectMapper();
	private static final int STOP_UNAUTHORISED = 401;
	private static final int STOP_FORBIDDEN = 403;
	private static final int STOP_TOO_MANY = 429;

	// The feed refused us (wrong key, over quota): the whole run stops, nothing more is asked tonight.
	public static class StopRunException extends RuntimeException {

		private static final long serialVersionUID = 1L;

		public StopRunException(String message) {
			super(message);
		}
	}

	private final String appId;
	private final String appKey;
	private final String country;
	private final int perSearch;
	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(WealthConstants.JOB_FEED_TIMEOUT_SECONDS)).build();

	public AdzunaClient(@Value("${ADZUNA_APP_ID:}") String appId, @Value("${ADZUNA_APP_KEY:}") String appKey, @Value("${WEALTH_JOB_FEED_COUNTRY:in}") String country,
			@Value("${WEALTH_JOB_FEED_PER_SEARCH:30}") int perSearch) {
		this.appId = appId == null ? "" : appId.trim();
		this.appKey = appKey == null ? "" : appKey.trim();
		this.country = country == null || country.isBlank() ? "in" : country.trim().toLowerCase();
		this.perSearch = Math.max(1, Math.min(perSearch, 50));
	}

	public boolean configured() {
		return !appId.isEmpty() && !appKey.isEmpty();
	}

	// The postings of one search, newest first. StopRunException for a refusal that makes more calls pointless; an empty list for any other failure.
	public List<JobFeedPostingDto> search(String what, String place) {
		StringBuilder url = new StringBuilder(WealthConstants.JOB_FEED_API_BASE).append(country).append("/search/1?app_id=").append(encode(appId)).append("&app_key=").append(encode(appKey))
				.append("&results_per_page=").append(perSearch).append("&what=").append(encode(what)).append("&max_days_old=").append(WealthConstants.JOB_FEED_MAX_DAYS_OLD)
				.append("&sort_by=date&content-type=application/json");
		if (place != null && !place.isBlank()) {
			url.append("&where=").append(encode(place));
		}
		try {
			HttpRequest request = HttpRequest.newBuilder(URI.create(url.toString())).timeout(Duration.ofSeconds(WealthConstants.JOB_FEED_TIMEOUT_SECONDS)).header("Accept", "application/json").GET()
					.build();
			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
			int status = response.statusCode();
			if (status == STOP_UNAUTHORISED || status == STOP_FORBIDDEN || status == STOP_TOO_MANY) {
				throw new StopRunException("The job feed answered " + status);
			}
			if (status != 200) {
				LOGGER.warn("The job feed answered " + status + " for one search; skipped");
				return List.of();
			}
			return parse(response.body());
		} catch (IOException e) {
			LOGGER.warn("The job feed could not be reached (" + e.getClass().getSimpleName() + "); one search skipped");
			return List.of();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new StopRunException("Interrupted");
		}
	}

	// Reads the feed's answer: results[] with id, title, company.display_name, location.display_name, description, redirect_url, created.
	static List<JobFeedPostingDto> parse(String body) {
		List<JobFeedPostingDto> out = new ArrayList<>();
		try {
			JsonNode results = JSON.readTree(body).path("results");
			for (JsonNode item : results) {
				String id = item.path("id").asText("");
				String title = item.path("title").asText("");
				String url = item.path("redirect_url").asText("");
				if (id.isEmpty() || title.isEmpty() || url.isEmpty()) {
					continue;
				}
				JobFeedPostingDto p = new JobFeedPostingDto();
				p.setSourceId(id);
				p.setTitle(title);
				p.setCompany(item.path("company").path("display_name").asText(""));
				p.setLocation(item.path("location").path("display_name").asText(""));
				p.setDescription(item.path("description").asText(""));
				p.setPostedOn(item.path("created").asText(""));
				p.setUrl(url);
				out.add(p);
			}
		} catch (IOException e) {
			LOGGER.warn("The job feed answer could not be read");
		}
		return out;
	}

	private static String encode(String text) {
		return URLEncoder.encode(text, StandardCharsets.UTF_8);
	}
}
