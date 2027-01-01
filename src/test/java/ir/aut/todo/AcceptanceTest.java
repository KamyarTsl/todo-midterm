package ir.aut.todo;

import java.io.Reader;
import java.io.StringWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.stream.Stream;

public final class AcceptanceTest {
    private static final String[] SIGN_IN_A =
            {"1", "alice", "Strong456", "2", "alice", "Strong456"};
    private static final String[] SWITCH_TO_B =
            {"3", "1", "bob", "Strong789", "2", "bob", "Strong789"};

    private AcceptanceTest() { }

    public static void main(String[] args) throws Exception {
        String log = run("1", " ", "Strong456", "1", "alice", "seven77",
                "1", " alice ", "Strong456", "1", "alice", "Other456", "0");
        contains(log, "نام کاربری الزامی است.", "رمز عبور باید دست‌کم ۸ نویسه باشد.",
                "نام کاربری تکراری است.");
        count(log, "ثبت‌نام انجام شد.", 1);
        pass(1, log);

        log = run("1", " alice ", "Strong456", "2", "alice", "wrong",
                "2", "unknown", "Strong456", "5", "2", " alice ", "Strong456", "0");
        count(log, "نام کاربری یا رمز عبور نادرست است.", 2);
        count(log, "ابتدا وارد حساب شوید.", 1);
        count(log, "ورود انجام شد.", 1);
        pass(2, log);

        log = signed("4", "Work", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12",
                "2", "alice", "Strong456", "5", "0");
        count(log, "ابتدا وارد حساب شوید.", 9);
        contains(log, "از حساب خارج شدید.", "1 | Work | انجام‌نشده: 0");
        pass(3, log);

        log = run(join(SIGN_IN_A, new String[]{"4", " ", "4", "x".repeat(41),
                "4", "x".repeat(40), "4", "  Work  ", "4", "Work"}, SWITCH_TO_B,
                new String[]{"4", "Work", "5", "0"}));
        count(log, "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.", 2);
        count(log, "نام فهرست تکراری است.", 1);
        count(log, "فهرست ایجاد شد.", 3);
        contains(log, "3 | Work | انجام‌نشده: 0");
        pass(4, log);

        log = signed("5", "4", "Empty", "4", "Work", "7", "2", "Mail", "1", "",
                "7", "2", "Call", "3", "", "10", "1", "1", "5", "0");
        contains(log, "فهرستی ندارید.", "1 | Empty | انجام‌نشده: 0", "2 | Work | انجام‌نشده: 1");
        pass(5, log);

        log = signed("4", "Empty", "4", "Work", "6", "1", "6", "1", "7", "2", "Mail",
                "1", "", "10", "1", "1", "6", "2", "5", "0");
        count(log, "فهرست حذف شد.", 1);
        contains(log, "مورد یافت نشد", "فهرست خالی نیست.", "2 | Work | انجام‌نشده: 0");
        absent(log, "1 | Empty |");
        pass(6, log);

        log = signed("4", "Work", "7", "1", "  Task  ", "1", "2030-01-10",
                "7", "1", "Task", "3", "", "7", "1", "bad", "2", "2030-02-30",
                "7", "1", "past", "2", "2030-01-09", "7", "1", "bad priority", "4",
                "7", "1", "x".repeat(81), "1", "", "7", "1", "x".repeat(80), "2", "", "8", "1", "0");
        count(log, "کار اضافه شد.", 3);
        contains(log, "1 | Task | کم | 2030-01-10 | انجام‌نشده",
                "2 | Task | زیاد | بدون مهلت | انجام‌نشده", "3 | " + "x".repeat(80),
                "مهلت باید تاریخ میلادی معتبر", "مهلت نمی‌تواند قبل از امروز باشد.",
                "اولویت نامعتبر است.", "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        pass(7, log);

        log = run(join(SIGN_IN_A, new String[]{"4", "Work", "8", "1",
                "7", "1", "Secret", "3", "", "8", "1"}, SWITCH_TO_B,
                new String[]{"8", "1", "6", "1", "7", "1", "9", "1", "10", "1", "11", "1",
                        "8", "999", "3", "2", "alice", "Strong456", "8", "1", "0"}));
        contains(log, "این فهرست کاری ندارد.");
        count(log, "1 | Secret | زیاد | بدون مهلت | انجام‌نشده", 2);
        count(log, "مورد یافت نشد", 7);
        pass(8, log);

        log = signed("4", "Work", "7", "1", "Original", "1", "2030-01-10",
                "9", "1", "Should not change", "3", "2030-02-30", "8", "1",
                "@NEXT_DAY", "9", "1", "Keep deadline", "", "", "8", "1",
                "9", "1", "Updated", "2", "-", "8", "1",
                "10", "1", "1", "9", "1", "8", "1", "0");
        contains(log, "1 | Original | کم | 2030-01-10 | انجام‌نشده",
                "1 | Keep deadline | کم | 2030-01-10 | انجام‌نشده",
                "1 | Updated | متوسط | بدون مهلت | انجام‌نشده",
                "کار انجام‌شده قابل ویرایش نیست.", "1 | Updated | متوسط | بدون مهلت | انجام‌شده");
        absent(log, "1 | Should not change");
        count(log, "کار ویرایش شد.", 2);
        pass(9, log);

        log = signed("4", "Work", "7", "1", "Task", "2", "", "10", "1", "2",
                "5", "10", "1", "1", "5", "10", "1", "1", "10", "1", "2", "5", "0");
        count(log, "کار از قبل همین وضعیت را دارد.", 2);
        count(log, "وضعیت کار تغییر کرد.", 2);
        ordered(log, "1 | Work | انجام‌نشده: 1", "1 | Work | انجام‌نشده: 0",
                "1 | Work | انجام‌نشده: 1");
        pass(10, log);

        log = signed("4", "Work", "7", "1", "Open", "1", "", "7", "1", "Done", "2", "",
                "10", "2", "1", "11", "1", "n", "8", "1", "11", "1", "y",
                "11", "2", "y", "8", "1", "0");
        contains(log, "حذف لغو شد.", "1 | Open | کم | بدون مهلت | انجام‌نشده",
                "2 | Done | متوسط | بدون مهلت | انجام‌شده", "این فهرست کاری ندارد.");
        count(log, "تأیید حذف [y/N]:", 3);
        count(log, "کار حذف شد.", 2);
        pass(11, log);

        log = run(join(SIGN_IN_A, new String[]{"4", "A", "4", "B", "12",
                "7", "2", "EqualFirst", "1", "2030-01-11",
                "7", "1", "Earlier", "1", "2030-01-10",
                "7", "1", "EqualSecond", "2", "2030-01-11",
                "7", "1", "Closed", "1", "2030-01-10", "10", "4", "1",
                "7", "2", "No date", "1", "", "7", "2", "Today", "1", "2030-01-12",
                "7", "2", "Future", "1", "2030-01-13"}, SWITCH_TO_B,
                new String[]{"4", "Private", "7", "3", "Other owner", "1", "2030-01-10",
                        "3", "2", "alice", "Strong456", "@NEXT_DAY", "@NEXT_DAY", "12", "0"}));
        contains(log, "کار عقب‌افتاده‌ای ندارید.");
        ordered(log, "2 | Earlier | کم | 2030-01-10 | انجام‌نشده | فهرست: A",
                "1 | EqualFirst | کم | 2030-01-11 | انجام‌نشده | فهرست: B",
                "3 | EqualSecond | متوسط | 2030-01-11 | انجام‌نشده | فهرست: A");
        absent(log, "4 | Closed", "5 | No date", "6 | Today", "7 | Future", "8 | Other owner");
        count(log, " | فهرست: ", 3);
        pass(12, log);
    }

    private static String signed(String... args) throws Exception {
        return run(join(SIGN_IN_A, args));
    }

    private static String run(String... lines) throws Exception {
        TestClock clock = new TestClock();
        StringWriter output = new StringWriter();
        Main.run(new Script(lines, clock), output, clock);
        return output.toString().replace("\r\n", "\n");
    }

    private static String[] join(String[]... groups) {
        return Arrays.stream(groups).flatMap(Stream::of).toArray(String[]::new);
    }

    private static void contains(String text, String... phrases) {
        for (String phrase : phrases) {
            require(text.contains(phrase), "Expected " + phrase, text);
        }
    }

    private static void absent(String text, String... phrases) {
        for (String phrase : phrases) {
            require(!text.contains(phrase), "Unexpected " + phrase, text);
        }
    }

    private static void count(String text, String phrase, int expected) {
        int actual = 0;
        for (int i = text.indexOf(phrase); i >= 0; i = text.indexOf(phrase, i + phrase.length())) {
            actual++;
        }
        require(actual == expected, phrase + ": expected " + expected + ", got " + actual, text);
    }

    private static void ordered(String text, String... phrases) {
        int next = 0;
        for (String phrase : phrases) {
            int found = text.indexOf(phrase, next);
            require(found >= 0, "Expected in order: " + phrase, text);
            next = found + phrase.length();
        }
    }

    private static void require(boolean condition, String error, String text) {
        if (!condition) {
            throw new AssertionError(error + "\n" + text);
        }
    }

    private static void pass(int story, String log) {
        System.out.println("PASS story " + story);
        System.out.print(log);
    }

    private static final class TestClock extends Clock {
        private Instant now = Instant.parse("2030-01-10T10:00:00Z");

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        @Override public Instant instant() { return now; }

        void nextDay() {
            now = now.plus(1, ChronoUnit.DAYS);
        }
    }

    private static final class Script extends Reader {
        private final String[] lines;
        private final TestClock clock;
        private int index;
        private String current = "";
        private int offset;

        Script(String[] lines, TestClock clock) {
            this.lines = lines;
            this.clock = clock;
        }

        @Override public int read(char[] buffer, int start, int length) {
            if (length == 0) {
                return 0;
            }
            while (offset == current.length()) {
                if (index == lines.length) {
                    return -1;
                }
                String next = lines[index++];
                if (next.equals("@NEXT_DAY")) {
                    clock.nextDay();
                } else {
                    current = next + "\n";
                    offset = 0;
                }
            }
            int count = Math.min(length, current.length() - offset);
            current.getChars(offset, offset + count, buffer, start);
            offset += count;
            return count;
        }

        @Override public void close() { }
    }
}
