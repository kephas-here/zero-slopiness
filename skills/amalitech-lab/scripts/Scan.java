import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Sloppiness pre-check for a lab repo. Flags the mechanical problems the AmaliTech
 * hygiene check penalises: leftovers, placeholders, console output, secrets, standards
 * violations, missing build file, noisy git history.
 *
 * <p>Patterns live in ../references/scan-patterns.json so the trainer can grow them.
 *
 * <p>Usage (JDK 21+, any OS): {@code java Scan.java [repoPath] [--max-per-check N]}.
 * Exit code 1 if any high-severity finding, else 0.
 */
public class Scan {
    private static final Set<String> SKIP_DIRS = Set.of(
            ".git", "node_modules", "venv", ".venv", "env", "__pycache__", "dist", "build",
            "target", "out", ".next", ".idea", ".vscode", "coverage", "vendor", ".gradle",
            ".mvn", "bin", "obj", ".terraform",
            ".claude", ".agents", ".codex", ".cursor");
    private static final Set<String> TEXT_EXTENSIONS = Set.of(
            ".java", ".kt", ".py", ".js", ".jsx", ".ts", ".tsx", ".go", ".rs", ".rb", ".php",
            ".cs", ".c", ".h", ".cpp", ".hpp", ".swift", ".scala", ".sh", ".ps1", ".sql",
            ".html", ".css", ".scss", ".vue", ".svelte", ".md", ".txt", ".yml", ".yaml",
            ".json", ".toml", ".ini", ".cfg", ".env", ".xml", ".gradle", ".kts", ".properties",
            ".tf");
    private static final Set<String> TEXT_NAMES =
            Set.of("Dockerfile", "Makefile", "Jenkinsfile", ".env", "Procfile");
    private static final Set<String> DOC_EXTENSIONS = Set.of(".md", ".txt");
    private static final Set<String> BUILD_FILES =
            Set.of("pom.xml", "build.gradle", "build.gradle.kts");
    private static final Pattern COMMENT_PREFIX = Pattern.compile("^\\s*(//|#|--)\\s?");
    private static final Pattern CODE_LIKE = Pattern.compile(
            "(\\w+\\s*=\\s*\\S|\\w+\\(.*\\)|[{};]\\s*$|^\\s*(def|class|return|import|if|for|"
                    + "while|const|let|var|function|public|private|new)\\b)");
    private static final Pattern VAGUE_COMMIT = Pattern.compile(
            "(?i)^(wip|fix|fixes|fixed|update|updates|updated|changes|change|minor|stuff|test|"
                    + "tests|misc|cleanup|\\.|asdf|commit|save|done|final|final version)$");
    private static final Pattern COMMIT_PREFIX = Pattern.compile("^\\w+(\\([^)]*\\))?!?:\\s*");
    private static final Pattern CONVENTIONAL_COMMIT = Pattern.compile(
            "^(feat|fix|refactor|test|tests|docs|build|chore|perf|style|ci|revert)(\\([^)]*\\))?!?:\\s");
    private static final String ATTRIBUTION_RULE_ID = "ai-attribution";
    private static final int MAX_SUBJECT_LENGTH = 72;
    private static final int MIN_COMMITS_FOR_PREFIX_CHECK = 3;
    private static final double CONVENTIONAL_SHARE_REQUIRED = 0.8;
    private static final long BIG_FILE_BYTES = 5L * 1024 * 1024;
    private static final int MIN_README_LINES = 15;
    private static final int GIT_LOG_DEPTH = 50;
    private static final Map<String, Integer> SEVERITY_RANK = Map.of("high", 0, "medium", 1, "low", 2);
    private static final Map<String, Pattern> POM_SETTINGS = Map.of(
            "mutationThreshold", Pattern.compile("<mutationThreshold>\\s*(\\d+)\\s*<"),
            "coverageThreshold", Pattern.compile("<coverageThreshold>\\s*(\\d+)\\s*<"),
            "Java release", Pattern.compile(
                    "<(?:maven\\.compiler\\.release|maven\\.compiler\\.source|release)>\\s*(\\d+)\\s*<"));
    private static final Map<String, Pattern> DOC_CLAIMS = Map.of(
            "mutationThreshold", Pattern.compile(
                    "(?i)mutation[ _-]?threshold\\D{0,25}?(\\d{1,3})\\s*%?"),
            "coverageThreshold", Pattern.compile(
                    "(?i)coverage[ _-]?threshold\\D{0,25}?(\\d{1,3})\\s*%?"),
            "Java release", Pattern.compile(
                    "(?i)\\b(?:targets?|release|compiled? (?:for|with)|requires?)\\s+(?:java|jdk)\\s*(\\d{2})\\b"));
    private static final Pattern BROKEN_BUILD_FIX = Pattern.compile(
            "(?i)\\b(malformed|syntax error|extra brace|missing brace|compil(e|ation) error|broken (build|pom)"
                    + "|fix(es|ed)? (the )?(build|compilation)|does ?n[o']t compile)\\b");
    private static final Pattern MISLABELLED_REFACTOR = Pattern.compile(
            "(?i)^refactor(\\([^)]*\\))?!?:.*\\b(readme|docs?|documentation|\\.gitignore|gitignore)\\b");
    private static final Pattern JAVAC_COMMAND = Pattern.compile("^\\s*(\\$\\s*)?javac\\s");
    private static final Pattern MAVEN_COMMAND = Pattern.compile("\\b(mvnw?|\\./mvnw)\\s+[a-z-]");

    record Rule(String id, String severity, String description, Pattern regex, List<String> extensions,
                List<String> excludedPrefixes) {
        boolean appliesTo(Path file) {
            String name = file.getFileName().toString();
            String lowerName = name.toLowerCase(Locale.ROOT);
            boolean excluded = excludedPrefixes.stream()
                    .anyMatch(prefix -> lowerName.startsWith(prefix.toLowerCase(Locale.ROOT)));
            boolean extensionMatches = extensions.isEmpty()
                    || extensions.contains(extensionOf(file))
                    || extensions.contains(name);
            return !excluded && extensionMatches;
        }
    }

    record Finding(String check, String severity, String description, String file, int line, String text) {
        String location() {
            return line > 0 ? file + ":" + line : file;
        }
    }

    private final Path root;
    private final List<Finding> findings = new ArrayList<>();

    Scan(Path root) {
        this.root = root;
    }

    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        String repo = ".";
        int maxPerCheck = 15;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--max-per-check") && i + 1 < args.length) {
                maxPerCheck = Integer.parseInt(args[++i]);
            } else if (args[i].equals("-h") || args[i].equals("--help")) {
                out.println("Usage: java Scan.java [repoPath] [--max-per-check N]");
                return;
            } else {
                repo = args[i];
            }
        }
        Path root = Path.of(repo).toAbsolutePath().normalize();
        if (!Files.isDirectory(root)) {
            System.err.println("Not a directory: " + root);
            System.exit(2);
        }
        Scan scan = new Scan(root);
        scan.run(loadRules());
        scan.report(out, maxPerCheck);
        System.exit(scan.hasHighSeverity() ? 1 : 0);
    }

    void run(List<Rule> rules) throws IOException {
        List<Path> files = listFiles();
        checkRepoLevel(files);
        for (Path file : files) {
            scanFile(file, rules);
        }
        checkGitHistory(rules);
        findings.sort(Comparator
                .comparing((Finding f) -> SEVERITY_RANK.getOrDefault(f.severity(), 9))
                .thenComparing(Finding::check)
                .thenComparing(Finding::file)
                .thenComparingInt(Finding::line));
    }

    boolean hasHighSeverity() {
        return findings.stream().anyMatch(f -> f.severity().equals("high"));
    }

    private List<Path> listFiles() throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                boolean skip = !dir.equals(root) && SKIP_DIRS.contains(dir.getFileName().toString());
                return skip ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                files.add(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException e) {
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private void checkRepoLevel(List<Path> files) {
        boolean hasReadme = files.stream().anyMatch(this::isRootReadme);
        if (!hasReadme) {
            add("no-readme", "high", "No README at the repo root", root, 0, "");
        }
        boolean hasJava = files.stream().anyMatch(f -> extensionOf(f).equals(".java"));
        boolean hasBuildFile = files.stream()
                .anyMatch(f -> f.getParent().equals(root) && BUILD_FILES.contains(f.getFileName().toString()));
        if (hasJava && !hasBuildFile) {
            add("no-build-file", "medium",
                    "Java sources but no pom.xml / build.gradle; fine only for a single-file starter run with javac,"
                            + " otherwise tests aren't reproducible (R11)",
                    root, 0, "");
        }
        checkBuildConsistency(files);
    }

    /**
     * Cross-checks the root pom.xml against the docs. One mismatched threshold put three
     * grader categories at Level 2 (R21), and an unused pom beside javac commands is two
     * build paths (R11).
     */
    private void checkBuildConsistency(List<Path> files) {
        Path pom = root.resolve("pom.xml");
        if (!Files.isRegularFile(pom)) {
            return;
        }
        String pomText;
        try {
            pomText = Files.readString(pom, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return;
        }
        Map<String, String> pomValues = new LinkedHashMap<>();
        for (Map.Entry<String, Pattern> setting : POM_SETTINGS.entrySet()) {
            var matcher = setting.getValue().matcher(pomText);
            if (matcher.find()) {
                pomValues.put(setting.getKey(), matcher.group(1));
            }
        }
        boolean docsUseJavac = false;
        boolean docsUseMaven = false;
        for (Path file : files) {
            if (!extensionOf(file).equals(".md")) {
                continue;
            }
            List<String> lines;
            try {
                lines = Files.readString(file, StandardCharsets.UTF_8).lines().toList();
            } catch (IOException e) {
                continue;
            }
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                docsUseJavac |= JAVAC_COMMAND.matcher(line).find();
                docsUseMaven |= MAVEN_COMMAND.matcher(line).find();
                for (Map.Entry<String, Pattern> claim : DOC_CLAIMS.entrySet()) {
                    String pomValue = pomValues.get(claim.getKey());
                    var matcher = claim.getValue().matcher(line);
                    if (pomValue != null && matcher.find() && !matcher.group(1).equals(pomValue)) {
                        add("docs-contradict-pom", "high",
                                "Docs state " + claim.getKey() + " " + matcher.group(1) + " but pom.xml has "
                                        + pomValue + "; the grader put Config, Build and Docs at Level 2 for this (R21)",
                                file, i + 1, line);
                    }
                }
            }
        }
        if (docsUseJavac && !docsUseMaven) {
            add("two-build-paths", "medium",
                    "pom.xml is committed but the docs build with javac only; wire the docs to Maven or remove the pom (R11)",
                    pom, 0, "");
        }
    }

    private void scanFile(Path file, List<Rule> rules) throws IOException {
        String name = file.getFileName().toString();
        long size = Files.size(file);
        if (size > BIG_FILE_BYTES) {
            add("big-file", "medium", "Large file committed (over 5 MB)", file, 0, size / 1024 + " KB");
            return;
        }
        boolean isEnvFile = name.equals(".env") || (name.startsWith(".env.")
                && !name.endsWith(".example") && !name.endsWith(".sample") && !name.endsWith(".template"));
        if (isEnvFile) {
            add("env-file", "high", "Environment file present; it may hold secrets", file, 0, "");
        }
        if (!isText(file)) {
            return;
        }
        if (size == 0) {
            add("empty-file", "low", "Empty file", file, 0, "");
            return;
        }
        List<String> lines = new String(Files.readAllBytes(file), StandardCharsets.UTF_8).lines().toList();
        if (isRootReadme(file)) {
            long nonEmpty = lines.stream().filter(l -> !l.isBlank()).count();
            if (nonEmpty < MIN_README_LINES) {
                add("thin-readme", "medium", "README is very short; it likely misses build/run/test steps",
                        file, 0, nonEmpty + " non-empty lines");
            }
        }
        scanLines(file, lines, rules);
        if (extensionOf(file).equals(".java")) {
            checkBlankLines(file, lines);
        }
    }

    /** Doubled blank lines and blank lines at end of file: cited as Readability lapses in two labs. */
    private void checkBlankLines(Path file, List<String> lines) {
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank() && lines.get(i - 1).isBlank()) {
                add("double-blank-line", "low", "Two blank lines in a row; collapse to one", file, i + 1, "");
                break;
            }
        }
        if (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
            add("trailing-blank-lines", "low", "Blank lines at end of file; end with a single newline",
                    file, lines.size(), "");
        }
    }

    private void scanLines(Path file, List<String> lines, List<Rule> rules) {
        boolean isDoc = DOC_EXTENSIONS.contains(extensionOf(file));
        int runStart = 0;
        int runLength = 0;
        String runFirst = "";
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int lineNumber = i + 1;
            for (Rule rule : rules) {
                if (rule.appliesTo(file) && rule.regex().matcher(line).find()) {
                    add(rule.id(), rule.severity(), rule.description(), file, lineNumber, line);
                }
            }
            if (containsEmoji(line)) {
                add("emoji", "low", "Emoji in code or docs", file, lineNumber, line);
            }
            var prefix = COMMENT_PREFIX.matcher(line);
            boolean commentedCode = !isDoc && prefix.find()
                    && CODE_LIKE.matcher(line.substring(prefix.end())).find();
            if (commentedCode) {
                if (runLength == 0) {
                    runStart = lineNumber;
                    runFirst = line;
                }
                runLength++;
                continue;
            }
            flushCommentedCode(file, runStart, runLength, runFirst);
            runLength = 0;
        }
        flushCommentedCode(file, runStart, runLength, runFirst);
    }

    private void flushCommentedCode(Path file, int start, int length, String first) {
        if (length >= 3) {
            add("commented-out-code", "medium", "Block of commented-out code (standards §10.2)",
                    file, start, first);
        }
    }

    private void checkGitHistory(List<Rule> rules) {
        if (!Files.isDirectory(root.resolve(".git"))) {
            return;
        }
        checkCommitAttribution(rules);
        List<String> subjects = gitLog("%s");
        checkConventionalPrefixes(subjects);
        Map<String, String> seen = new HashMap<>();
        for (String subject : subjects) {
            if (subject.length() > MAX_SUBJECT_LENGTH) {
                addGit("long-commit-subject", "low",
                        "Commit subject over " + MAX_SUBJECT_LENGTH + " characters; move detail to the body (R13)",
                        subject.length() + " chars: " + subject);
            }
            if (VAGUE_COMMIT.matcher(subject.strip()).matches()) {
                addGit("vague-commit", "medium", "Commit message says nothing about the change", subject);
            }
            if (BROKEN_BUILD_FIX.matcher(subject).find()) {
                addGit("broken-build-commit", "medium",
                        "Commit repairs a build or syntax error that reached history; squash it into the commit it"
                                + " fixes. The grader put Build at Level 2 for these (R13)", subject);
            }
            if (MISLABELLED_REFACTOR.matcher(subject).find()) {
                addGit("mislabelled-prefix", "low",
                        "refactor: on a docs or ignore-file change; use docs: / chore: / build: (R13)", subject);
            }
            if (subject.startsWith("Merge pull request") || subject.startsWith("Merge branch")) {
                addGit("merge-commit", "low",
                        "Merge commit in the history; the grader wants a one-line rationale or a linear history (R13)",
                        subject);
            }
            String lower = subject.toLowerCase(Locale.ROOT);
            if (lower.startsWith("rename") && (lower.contains("match") || lower.contains("case"))) {
                addGit("rename-fix-commit", "low",
                        "Rename-only fix commit; name files right first time or squash (R13)", subject);
            }
            String key = normalizeSubject(subject);
            if (key.length() > 5 && seen.containsKey(key)) {
                addGit("duplicate-commit", "low",
                        "Near-duplicate commit messages; squash re-runs into the change that caused them (R13)",
                        subject + "  ~  " + seen.get(key));
            } else {
                seen.put(key, subject);
            }
        }
    }

    private void checkConventionalPrefixes(List<String> subjects) {
        if (subjects.size() < MIN_COMMITS_FOR_PREFIX_CHECK) {
            return;
        }
        long conventional = subjects.stream()
                .filter(s -> CONVENTIONAL_COMMIT.matcher(s).find())
                .count();
        if (conventional < subjects.size() * CONVENTIONAL_SHARE_REQUIRED) {
            addGit("no-conventional-prefix", "medium",
                    "Commits mostly lack conventional prefixes (feat:, fix:, docs: ...) (R13)",
                    conventional + " of " + subjects.size() + " recent commits use a prefix");
        }
    }

    /** Applies the ai-attribution pattern to full commit messages, where trailers live. */
    private void checkCommitAttribution(List<Rule> rules) {
        rules.stream().filter(rule -> rule.id().equals(ATTRIBUTION_RULE_ID)).findFirst().ifPresent(rule -> {
            for (String line : gitLog("%B")) {
                if (rule.regex().matcher(line).find()) {
                    addGit("ai-attribution-commit", "high",
                            "AI attribution in a commit message; reword the commit and force-push (zero-attribution rule)",
                            line);
                }
            }
        });
    }

    private List<String> gitLog(String format) {
        try {
            Process git = new ProcessBuilder("git", "-C", root.toString(), "log",
                    "--format=" + format, "-n", String.valueOf(GIT_LOG_DEPTH))
                    .redirectErrorStream(true).start();
            List<String> lines = new String(git.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                    .lines().filter(l -> !l.isBlank()).toList();
            boolean finished = git.waitFor(10, TimeUnit.SECONDS);
            return finished && git.exitValue() == 0 ? lines : List.of();
        } catch (IOException e) {
            return List.of();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of();
        }
    }

    /** Strips a conventional-commit prefix and the leading verb, so "add X" and "refresh X" collide. */
    private static String normalizeSubject(String subject) {
        String body = COMMIT_PREFIX.matcher(subject.toLowerCase(Locale.ROOT).strip()).replaceFirst("");
        int firstSpace = body.indexOf(' ');
        return firstSpace < 0 ? body : body.substring(firstSpace + 1).strip();
    }

    private void add(String check, String severity, String description, Path file, int line, String text) {
        String relative = root.relativize(file).toString().replace('\\', '/');
        findings.add(new Finding(check, severity, description, relative.isEmpty() ? "." : relative,
                line, truncate(text.strip())));
    }

    private void addGit(String check, String severity, String description, String subject) {
        findings.add(new Finding(check, severity, description, "git log", 0, truncate(subject)));
    }

    void report(PrintStream out, int maxPerCheck) {
        if (findings.isEmpty()) {
            out.println("# Scan: no mechanical issues found");
            out.println();
            out.println("Mechanical checks only. Still run the requirements, standards and grader-rules review.");
            return;
        }
        Map<String, Long> bySeverity = new LinkedHashMap<>();
        for (String severity : List.of("high", "medium", "low")) {
            bySeverity.put(severity, findings.stream().filter(f -> f.severity().equals(severity)).count());
        }
        out.printf("# Scan: %d findings (high %d, medium %d, low %d)%n", findings.size(),
                bySeverity.get("high"), bySeverity.get("medium"), bySeverity.get("low"));

        Map<String, List<Finding>> groups = new LinkedHashMap<>();
        for (Finding finding : findings) {
            groups.computeIfAbsent(finding.severity() + "|" + finding.check(), k -> new ArrayList<>()).add(finding);
        }
        for (List<Finding> group : groups.values()) {
            Finding first = group.get(0);
            out.printf("%n## [%s] %s: %s (%d)%n", first.severity().toUpperCase(Locale.ROOT),
                    first.check(), first.description(), group.size());
            group.stream().limit(maxPerCheck).forEach(f -> out.println(f.text().isEmpty()
                    ? "- `" + f.location() + "`"
                    : "- `" + f.location() + "` " + f.text()));
            if (group.size() > maxPerCheck) {
                out.printf("- ... %d more not shown%n", group.size() - maxPerCheck);
            }
        }
        out.println();
        out.println("These are candidates, not verdicts. Check each one before changing code.");
    }

    private boolean isRootReadme(Path file) {
        return file.getParent().equals(root)
                && file.getFileName().toString().toLowerCase(Locale.ROOT).startsWith("readme");
    }

    private static boolean isText(Path file) {
        return TEXT_EXTENSIONS.contains(extensionOf(file)) || TEXT_NAMES.contains(file.getFileName().toString());
    }

    private static String extensionOf(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot).toLowerCase(Locale.ROOT);
    }

    private static boolean containsEmoji(String line) {
        return line.codePoints().anyMatch(cp -> (cp >= 0x1F000 && cp <= 0x1FAFF) || (cp >= 0x2600 && cp <= 0x27BF));
    }

    private static String truncate(String text) {
        return text.length() > 160 ? text.substring(0, 157) + "..." : text;
    }

    private static List<Rule> loadRules() throws IOException {
        Path scriptDir = Path.of(Scan.class.getProtectionDomain().getCodeSource().getLocation().getPath()
                .replaceFirst("^/([A-Za-z]:)", "$1"));
        Path patternsFile = locatePatterns(scriptDir);
        Object parsed = new Json(Files.readString(patternsFile, StandardCharsets.UTF_8)).parse();
        List<Rule> rules = new ArrayList<>();
        for (Object entry : (List<?>) ((Map<?, ?>) parsed).get("patterns")) {
            Map<?, ?> rule = (Map<?, ?>) entry;
            int flags = Boolean.TRUE.equals(rule.get("ignore_case")) ? Pattern.CASE_INSENSITIVE : 0;
            rules.add(new Rule((String) rule.get("id"), (String) rule.get("severity"),
                    (String) rule.get("description"), Pattern.compile((String) rule.get("regex"), flags),
                    stringList(rule.get("extensions")), stringList(rule.get("exclude_files"))));
        }
        return rules;
    }

    private static List<String> stringList(Object value) {
        List<String> strings = new ArrayList<>();
        if (value instanceof List<?> list) {
            list.forEach(item -> strings.add((String) item));
        }
        return strings;
    }

    /** The source launcher compiles into memory, so fall back to likely locations of the patterns file. */
    private static Path locatePatterns(Path scriptDir) throws IOException {
        String relative = "references/scan-patterns.json";
        String override = System.getenv("SCAN_PATTERNS");
        List<Path> candidates = new ArrayList<>();
        if (override != null) {
            candidates.add(Path.of(override));
        }
        String sourceFile = System.getProperty("jdk.launcher.sourcefile");
        if (sourceFile != null) {
            candidates.add(Path.of(sourceFile).toAbsolutePath().getParent().resolveSibling(relative));
        }
        candidates.add(scriptDir.resolveSibling(relative));
        candidates.add(Path.of("scripts").toAbsolutePath().resolveSibling(relative));
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        throw new IOException("scan-patterns.json not found; set SCAN_PATTERNS to its path. Tried: " + candidates);
    }

    /** Minimal JSON reader: enough for scan-patterns.json, no external dependencies. */
    private static final class Json {
        private final String text;
        private int pos;

        Json(String text) {
            this.text = text;
        }

        Object parse() {
            skipWhitespace();
            char c = text.charAt(pos);
            return switch (c) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                case 't', 'f', 'n' -> parseLiteral();
                default -> parseNumber();
            };
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> object = new LinkedHashMap<>();
            pos++;
            skipWhitespace();
            if (text.charAt(pos) == '}') {
                pos++;
                return object;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                object.put(key, parse());
                skipWhitespace();
                if (text.charAt(pos++) == '}') {
                    return object;
                }
            }
        }

        private List<Object> parseArray() {
            List<Object> array = new ArrayList<>();
            pos++;
            skipWhitespace();
            if (text.charAt(pos) == ']') {
                pos++;
                return array;
            }
            while (true) {
                array.add(parse());
                skipWhitespace();
                if (text.charAt(pos++) == ']') {
                    return array;
                }
            }
        }

        private String parseString() {
            expect('"');
            StringBuilder value = new StringBuilder();
            while (text.charAt(pos) != '"') {
                char c = text.charAt(pos++);
                if (c != '\\') {
                    value.append(c);
                    continue;
                }
                char escaped = text.charAt(pos++);
                switch (escaped) {
                    case 'n' -> value.append('\n');
                    case 't' -> value.append('\t');
                    case 'r' -> value.append('\r');
                    case 'b' -> value.append('\b');
                    case 'f' -> value.append('\f');
                    case 'u' -> {
                        value.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> value.append(escaped);
                }
            }
            pos++;
            return value.toString();
        }

        private Object parseLiteral() {
            for (String literal : List.of("true", "false", "null")) {
                if (text.startsWith(literal, pos)) {
                    pos += literal.length();
                    return literal.equals("null") ? null : Boolean.valueOf(literal);
                }
            }
            throw new IllegalStateException("Bad JSON literal at " + pos);
        }

        private Double parseNumber() {
            int start = pos;
            while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
                pos++;
            }
            return Double.valueOf(text.substring(start, pos));
        }

        private void expect(char expected) {
            if (text.charAt(pos++) != expected) {
                throw new IllegalStateException("Expected '" + expected + "' at " + (pos - 1));
            }
        }

        private void skipWhitespace() {
            while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }
    }
}
