package com.alanjmrt94.consolefilternext.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import org.junit.jupiter.api.Test;

class JavaFilterTest {

	@Test
	void usesCurrentThreadNameWhenIdsMatch() {
		LogRecord record = new LogRecord(Level.INFO, "hola");
		record.setLongThreadID(Thread.currentThread().getId());
		assertEquals(Thread.currentThread().getName(), JavaFilter.resolveThreadName(record));
	}

	@Test
	void resolvesNameFromRecordThreadId() throws Exception {
		CountDownLatch started = new CountDownLatch(1);
		CountDownLatch release = new CountDownLatch(1);
		Thread worker = new Thread(() -> {
			started.countDown();
			try {
				release.await(5, TimeUnit.SECONDS);
			} catch (InterruptedException interrupted) {
				Thread.currentThread().interrupt();
			}
		}, "cf-jul-worker");
		worker.start();
		started.await(5, TimeUnit.SECONDS);
		try {
			LogRecord record = new LogRecord(Level.INFO, "hola");
			record.setLongThreadID(worker.getId());
			assertEquals("cf-jul-worker", JavaFilter.resolveThreadName(record));
		} finally {
			release.countDown();
			worker.join(5_000);
		}
	}

	@Test
	void usesCachedNameAfterWorkerDies() throws Exception {
		CountDownLatch started = new CountDownLatch(1);
		CountDownLatch release = new CountDownLatch(1);
		Thread worker = new Thread(() -> {
			started.countDown();
			try {
				release.await(5, TimeUnit.SECONDS);
			} catch (InterruptedException interrupted) {
				Thread.currentThread().interrupt();
			}
		}, "cf-jul-dead");
		worker.start();
		started.await(5, TimeUnit.SECONDS);
		LogRecord record = new LogRecord(Level.INFO, "hola");
		record.setLongThreadID(worker.getId());
		assertEquals("cf-jul-dead", JavaFilter.resolveThreadName(record));
		release.countDown();
		worker.join(5_000);
		assertEquals("cf-jul-dead", JavaFilter.resolveThreadName(record));
	}
}
