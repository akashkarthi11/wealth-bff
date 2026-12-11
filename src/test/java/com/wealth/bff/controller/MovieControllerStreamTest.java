package com.wealth.bff.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.sun.net.httpserver.HttpServer;
import com.wealth.bff.client.WealthFeignClient;
import com.wealth.common.generic.ApiResponse;
import com.wealth.common.model.dto.movie.MovieTicketDto;
import com.wealth.common.model.dto.movie.MovieTicketRequestDto;

class MovieControllerStreamTest {

	private static final String ID = "e0f070ae-e163-4fb6-b7ad-1c9e62abad9b";
	private HttpServer bss;
	private WealthFeignClient feign;
	private MovieController controller;
	private final AtomicReference<String> seenRange = new AtomicReference<>();
	private final AtomicReference<String> seenQuery = new AtomicReference<>();

	@BeforeEach
	void start() throws Exception {
		bss = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		bss.createContext("/wealth-service/api/v1/movie-files/" + ID + "/stream", exchange -> {
			seenRange.set(exchange.getRequestHeaders().getFirst("Range"));
			seenQuery.set(exchange.getRequestURI().getRawQuery());
			byte[] body = { 1, 2, 3, 4 };
			exchange.getResponseHeaders().add("Content-Type", "video/mp4");
			exchange.getResponseHeaders().add("Content-Range", "bytes 0-3/100");
			exchange.sendResponseHeaders(206, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		bss.start();
		feign = mock(WealthFeignClient.class);
		controller = new MovieController(feign, "http://127.0.0.1:" + bss.getAddress().getPort());
	}

	@AfterEach
	void stop() {
		bss.stop(0);
	}

	private void ticket(int status, String value) {
		ApiResponse<MovieTicketDto, Void> reply = new ApiResponse<>();
		reply.setStatus(status);
		if (status == 1) {
			MovieTicketDto dto = new MovieTicketDto();
			dto.setTicket(value);
			reply.setData(dto);
		}
		when(feign.movieTicket(any(), any(), any(MovieTicketRequestDto.class))).thenReturn(ResponseEntity.ok(reply));
	}

	@Test
	void passesTheSliceAndDefaultsTheRange() throws Exception {
		ticket(1, "a+b");
		ResponseEntity<StreamingResponseBody> out = controller.stream("Bearer x", ID, null);
		ByteArrayOutputStream sink = new ByteArrayOutputStream();
		out.getBody().writeTo(sink);
		assertEquals(206, out.getStatusCode().value());
		assertArrayEquals(new byte[] { 1, 2, 3, 4 }, sink.toByteArray());
		assertEquals("bytes 0-3/100", out.getHeaders().getFirst("Content-Range"));
		assertEquals("bytes=0-", seenRange.get());
		assertEquals("t=a%2Bb", seenQuery.get());
	}

	@Test
	void forwardsTheBrowserRange() throws Exception {
		ticket(1, "tk");
		controller.stream("Bearer x", ID, "bytes=10-20").getBody().writeTo(new ByteArrayOutputStream());
		assertEquals("bytes=10-20", seenRange.get());
	}

	@Test
	void refusesWhenTheTicketIsRefused() throws Exception {
		ticket(0, null);
		ResponseEntity<StreamingResponseBody> out = controller.stream("Bearer x", ID, null);
		assertEquals(403, out.getStatusCode().value());
		assertNull(seenRange.get());
	}

	@Test
	void refusesABadId() throws Exception {
		assertEquals(404, controller.stream("Bearer x", "../etc", null).getStatusCode().value());
		verify(feign, never()).movieTicket(any(), any(), any());
	}
}
