import dev.throng.core.*;

/** Plain-Java checks: javac -d /tmp/t src/main/java/dev/throng/core/*.java test/CoreTest.java && java -cp /tmp/t CoreTest */
public class CoreTest {
    static int checks;
    static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError(what);
    }

    public static void main(String[] args) {
        Config c = new Config();
        check(AiTiers.interval(c, 0, 1e9, false) == 1, "no load means vanilla");
        check(AiTiers.interval(c, 3, 1e9, true) == 1, "mobs with a target are exempt");
        check(AiTiers.interval(c, 3, 10 * 10, false) == 1, "mobs near players are exempt");
        check(AiTiers.interval(c, 1, 40 * 40, false) == 4, "mid tier");
        check(AiTiers.interval(c, 1, 200 * 200, false) == 8, "far tier");
        check(AiTiers.interval(c, 3, 200 * 200, false) == 32, "far tier, heavy load");
        check(AiTiers.interval(c, 3, Double.MAX_VALUE, false) == 32, "no players");

        // Every mob must still think, at the expected rate, on ticks vanilla also uses.
        for (int interval : new int[] {4, 8, 16, 32}) {
            for (int id = 0; id < 100; id++) {
                int thoughts = 0;
                for (int age = 2; age < 2 + 320; age++) {
                    boolean vanillaFullTick = (age + id) % 2 == 0;
                    if (vanillaFullTick && AiTiers.thinks(age, id, interval)) thoughts++;
                }
                check(thoughts == 320 / interval, "rate for interval " + interval + " id " + id);
            }
        }

        LoadController l = new LoadController(new double[] {0.8, 1.0, 1.5}, 20, 0.1);
        for (int i = 0; i < 500; i++) l.sample(0.3);
        check(l.level() == 0, "idle stays at 0");
        l.sample(20);
        for (int i = 0; i < 100; i++) l.sample(0.3);
        check(l.level() == 0, "recovers after one spike");
        for (int i = 0; i < 500; i++) l.sample(3);
        check(l.level() == 3, "sustained load reaches 3");
        for (int i = 0; i < 500; i++) l.sample(0.3);
        check(l.level() == 0, "recovers to 0");

        PathBudget b = new PathBudget();
        b.newTick(2);
        check(b.tryAcquire(false) && b.tryAcquire(false), "within budget");
        check(!b.tryAcquire(false), "over budget refused");
        check(b.tryAcquire(true), "priority always allowed");
        b.newTick(2);
        check(b.tryAcquire(false), "budget resets");
        check(b.refused() == 1, "refusals counted");

        Config bad = new Config();
        bad.pathBudget = null;
        bad.entityRenderDistance = new double[0];
        bad.targetFps = 0;
        bad.midAiRadius = -5;
        bad.sanitize();
        check(bad.pathBudget.length == 3 && bad.entityRenderDistance.length == 3, "arrays repaired");
        check(bad.targetFps == 60 && bad.midAiRadius == bad.fullAiRadius, "numbers repaired");
        check(AiTiers.mobTickInterval(c, 0, 1e9) == 1, "no load, every tick");
        check(AiTiers.mobTickInterval(c, 3, 100) == 1, "near mobs every tick");
        check(AiTiers.mobTickInterval(c, 1, 1e6) == 2 && AiTiers.mobTickInterval(c, 3, 1e6) == 4, "far intervals");

        double[] mobs = new double[30_000];
        for (int i = 0; i < 10_000; i++) mobs[i * 3] = i;
        double[] out = new double[10_000];
        ParallelDistances.compute(mobs, 10_000, new double[] {0, 0, 0, 9_999, 0, 0}, out);
        for (int i = 0; i < 10_000; i++) {
            double d = Math.min(i, 9_999 - i);
            check(out[i] == d * d, "parallel distance " + i);
        }
        System.out.println("OK: " + checks + " checks passed");
    }
}
