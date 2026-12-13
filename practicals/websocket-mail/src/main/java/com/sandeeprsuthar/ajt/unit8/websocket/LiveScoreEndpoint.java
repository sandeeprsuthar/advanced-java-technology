package com.sandeeprsuthar.ajt.unit8.websocket;

import com.sandeeprsuthar.ajt.unit8.util.Json;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * W02 - SERVER PUSH: live cricket score.
 *
 * With plain HTTP the browser must keep asking "any update?" (polling). With WebSocket the
 * server sends a message whenever something happens - here, every ball (every 2 seconds).
 *
 * One shared match simulation runs only while at least one viewer is connected. All viewers
 * receive the same update (broadcast) through getAsyncRemote(), which does not block.
 *
 * @author sandeeprsuthar
 */
@ServerEndpoint("/ws/live-score")
public class LiveScoreEndpoint {

    private static final Set<Session> VIEWERS = ConcurrentHashMap.newKeySet();
    private static final ScheduledExecutorService TIMER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "live-score");
        t.setDaemon(true);
        return t;
    });
    private static final Match MATCH = new Match();
    private static ScheduledFuture<?> task;
    static long ballIntervalMs = 2000;

    @OnOpen
    public void onOpen(Session session) {
        VIEWERS.add(session);
        session.getAsyncRemote().sendText(MATCH.toJson("Welcome! You joined the live match", VIEWERS.size()));
        startIfNeeded();
    }

    @OnClose
    public void onClose(Session session) {
        VIEWERS.remove(session);
        synchronized (LiveScoreEndpoint.class) {
            if (VIEWERS.isEmpty() && task != null) { task.cancel(false); task = null; }   // nobody watching: stop
        }
    }

    @OnError
    public void onError(Session session, Throwable t) {
        VIEWERS.remove(session);
    }

    private static synchronized void startIfNeeded() {
        if (task == null) task = TIMER.scheduleAtFixedRate(LiveScoreEndpoint::nextBall, ballIntervalMs, ballIntervalMs, TimeUnit.MILLISECONDS);
    }

    private static void nextBall() {
        String commentary = MATCH.bowl();
        String json = MATCH.toJson(commentary, VIEWERS.size());
        for (Session s : VIEWERS) {
            if (s.isOpen()) s.getAsyncRemote().sendText(json);
        }
    }

    /** Called by AppLifecycleListener when the application stops. */
    public static void shutdown() {
        TIMER.shutdownNow();
    }

    /** A very small T20 chase simulation. */
    static final class Match {
        private final Random random = new Random();
        private final int target = 168;
        private int runs, wickets, balls;
        private String lastSix = "";

        synchronized String bowl() {
            if (isOver()) reset();
            balls++;
            int r = random.nextInt(100);
            String text;
            if (r < 8 && wickets < 10) { wickets++; text = "OUT! Wicket number " + wickets; }
            else if (r < 30) text = "Dot ball";
            else if (r < 62) { runs += 1; text = "1 run"; }
            else if (r < 75) { runs += 2; text = "2 runs"; }
            else if (r < 78) { runs += 3; text = "3 runs"; }
            else if (r < 92) { runs += 4; text = "FOUR!"; }
            else { runs += 6; text = "SIX!"; lastSix = over(); }
            if (runs >= target) text += " - DDU Tigers WIN by " + (10 - wickets) + " wickets!";
            else if (wickets == 10 || balls == 120) text += " - Nadiad Kings WIN by " + (target - 1 - runs) + " runs!";
            return text;
        }

        private boolean isOver() { return runs >= target || wickets == 10 || balls == 120; }

        private void reset() { runs = 0; wickets = 0; balls = 0; lastSix = ""; }

        private String over() { return (balls / 6) + "." + (balls % 6); }

        synchronized String toJson(String commentary, int viewers) {
            int ballsLeft = 120 - balls, need = Math.max(0, target - runs);
            double rrr = ballsLeft == 0 ? 0 : need * 6.0 / ballsLeft;
            return Json.object(
                    "batting", "DDU Tigers", "bowling", "Nadiad Kings",
                    "runs", runs, "wickets", wickets, "overs", over(), "target", target,
                    "need", need, "ballsLeft", ballsLeft,
                    "requiredRate", Math.round(rrr * 100) / 100.0,
                    "lastSix", lastSix, "commentary", commentary, "viewers", viewers);
        }
    }
}
