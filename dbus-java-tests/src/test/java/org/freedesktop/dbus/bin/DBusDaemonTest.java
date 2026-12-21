package org.freedesktop.dbus.bin;

import org.freedesktop.dbus.test.AbstractBaseTest;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

class DBusDaemonTest extends AbstractBaseTest {

    /**
     * The daemon must report running as soon as {@link DBusDaemon#start()} returns, even while its thread has not run
     * yet: {@link EmbeddedDBusDaemon} accepts a client right after starting the daemon and stops accepting (closing that
     * client's connection) when the daemon does not report running.
     */
    @Test
    void testRunningAsSoonAsStarted() throws InterruptedException {
        // never released: the thread waits here until close() interrupts it, so it never gets to run the daemon
        CountDownLatch hold = new CountDownLatch(1);
        DBusDaemon daemon = new DBusDaemon(null) {
            @Override
            public void run() {
                try {
                    hold.await();
                } catch (InterruptedException _ex) {
                    return;
                }
                super.run();
            }
        };

        daemon.start();
        try {
            assertTrue(daemon.isRunning(), "Daemon should be running once started, before its thread runs");
        } finally {
            daemon.close();
            daemon.join(MAX_WAIT);
        }
        assertFalse(daemon.isAlive(), "Daemon thread should have terminated");
    }
}
