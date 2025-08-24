package com.footballai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "*")
public class BackendApplication {

    // بيانات الفرق
    private Map<String, Team> teams = new HashMap<>();
    // بيانات الدوريات
    private Map<String, League> leagues = new HashMap<>();
    // مصادر الأخبار
    private List<String> newsSources = Arrays.asList(
            "كورة 365", "يوروسبورت", "فيل جول", "بي إن سبورت", "ديازيرا"
    );

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

    public BackendApplication() {
        initializeData();
    }

    // تهيئة البيانات الأولية
    private void initializeData() {
        // إضافة الدوريات
        leagues.put("saudi", new League("الدوري السعودي", "bg-green-700"));
        leagues.put("champions", new League("دوري أبطال أوروبا", "bg-blue-700"));
        leagues.put("world", new League("كأس العالم", "bg-red-700"));
        leagues.put("english", new League("الدوري الإنجليزي", "bg-purple-700"));
        leagues.put("spanish", new League("الدوري الإسباني", "bg-yellow-600"));

        // إضافة الفرق
        teams.put("alnassr", new Team("النصر", "https://logos-world.net/wp-content/uploads/2020/11/Al-Nassr-Logo.png"));
        teams.put("alhilal", new Team("الهلال", "https://logos-world.net/wp-content/uploads/2020/11/Al-Hilal-Logo.png"));
        teams.put("mancity", new Team("مانشستر سيتي", "https://logos-world.net/wp-content/uploads/2020/06/Manchester-City-Logo.png"));
        teams.put("realmadrid", new Team("ريال مدريد", "https://logos-world.net/wp-content/uploads/2020/06/Real-Madrid-Logo.png"));
        teams.put("brazil", new Team("البرازيل", "https://logos-world.net/wp-content/uploads/2022/10/Brazil-National-Football-Team-Logo.png"));
        teams.put("argentina", new Team("الأرجنتين", "https://logos-world.net/wp-content/uploads/2022/10/Argentina-National-Football-Team-Logo.png"));
        teams.put("liverpool", new Team("ليفربول", "https://logos-world.net/wp-content/uploads/2020/06/Liverpool-Logo.png"));
        teams.put("chelsea", new Team("تشيلسي", "https://logos-world.net/wp-content/uploads/2020/06/Chelsea-Logo.png"));
        teams.put("barcelona", new Team("برشلونة", "https://logos-world.net/wp-content/uploads/2020/06/Barcelona-Logo.png"));
        teams.put("atletico", new Team("أتليتكو مدريد", "https://logos-world.net/wp-content/uploads/2020/06/Atletico-Madrid-Logo.png"));
    }

    // endpoint للصفحة الرئيسية
    @GetMapping("/")
    public String home() {
        return "مرحباً بك في تطبيق كورة AI - نظام نتائج المباريات";
    }

    // endpoint للحصول على المباريات
    @GetMapping("/matches")
    public ResponseEntity<List<Match>> getMatches() {
        List<Match> matches = generateMatches();
        return new ResponseEntity<>(matches, HttpStatus.OK);
    }

    // endpoint للحصول على الأخبار
    @GetMapping("/news")
    public ResponseEntity<List<News>> getNews() {
        List<News> news = generateNews();
        return new ResponseEntity<>(news, HttpStatus.OK);
    }

    // endpoint للحصول على التحليلات
    @GetMapping("/analysis")
    public ResponseEntity<List<Analysis>> getAnalysis() {
        List<Analysis> analysis = generateAiAnalysis();
        return new ResponseEntity<>(analysis, HttpStatus.OK);
    }

    // توليد بيانات المباريات
    private List<Match> generateMatches() {
        List<Match> matches = new ArrayList<>();
        String[] matchStatuses = {"live", "upcoming", "finished"};
        String[] times = {"45+2'", "63'", "30'", "15'", "80'", "نهائي"};

        // الحصول على قائمة مفاتيح الفرق والدوريات
        List<String> teamKeys = new ArrayList<>(teams.keySet());
        List<String> leagueKeys = new ArrayList<>(leagues.keySet());

        // إنشاء 6 مباريات عشوائية
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            String homeTeamKey = teamKeys.get(random.nextInt(teamKeys.size()));
            Team homeTeam = teams.get(homeTeamKey);

            String awayTeamKey;
            Team awayTeam;
            do {
                awayTeamKey = teamKeys.get(random.nextInt(teamKeys.size()));
                awayTeam = teams.get(awayTeamKey);
            } while (awayTeam.getName().equals(homeTeam.getName()));

            String leagueKey = leagueKeys.get(random.nextInt(leagueKeys.size()));
            League league = leagues.get(leagueKey);

            String status = matchStatuses[random.nextInt(matchStatuses.length)];

            int homeScore, awayScore;
            String time;
            boolean isLive;

            if (status.equals("live")) {
                homeScore = random.nextInt(4);
                awayScore = random.nextInt(4);
                time = times[random.nextInt(times.length)];
                isLive = true;
            } else if (status.equals("finished")) {
                homeScore = random.nextInt(4);
                awayScore = random.nextInt(4);
                time = "إنتهت";
                isLive = false;
            } else {
                homeScore = -1;
                awayScore = -1;
                time = "21:00";
                isLive = false;
            }

            int aiPrediction = random.nextInt(100);

            Match match = new Match(
                    homeTeam,
                    awayTeam,
                    league,
                    homeScore,
                    awayScore,
                    time,
                    isLive,
                    aiPrediction,
                    status
            );

            matches.add(match);
        }

        return matches;
    }

    // توليد بيانات الأخبار
    private List<News> generateNews() {
        List<News> newsList = new ArrayList<>();

        String[] newsTitles = {
                "انتقالات الصيف: صفقة مليونية تجلب نجم البرازيل إلى الدوري السعودي",
                "مدرب برشلونة الجديد يعلن عن خطته لإعادة الفريق إلى المنافسات القارية",
                "إصابة نجم ليفربول تبعده عن الملاعب لمدة 3 أشهر",
                "مفاجأة: نادي أوروبي كبير يقدم عرضاً خيالياً لهداف الدوري المصري",
                "الاتحاد الآسيوي يعلن عن تغييرات جذرية في بطولة دوري الأبطال",
                "تحليل: لماذا يعتبر هذا الموسم هو الأقوى في تاريخ الدوري الإنجليزي",
                "أسطورة الكرة العالمية يعلن اعتزاله كرة القدم بشكل نهائي",
                "مفاوضات سرية بين نجم الريال وأحد الأندية الإنجليزية"
        };

        Random random = new Random();
        for (int i = 0; i < 4; i++) {
            String title = newsTitles[random.nextInt(newsTitles.length)];
            String source = newsSources.get(random.nextInt(newsSources.size()));
            String time = random.nextInt(12) + " ساعات";

            News news = new News(title, source, time);
            newsList.add(news);
        }

        return newsList;
    }

    // توليد تحليل الذكاء الاصطناعي
    private List<Analysis> generateAiAnalysis() {
        String[] teams = {
                "مانشستر سيتي", "ريال مدريد", "النصر", "الهلال", "نيوكاسل", "ليفربول"
        };

        String[] titles = {"أفضل هجوم", "أفضل دفاع", "مفاجأة اليوم"};
        String[] colors = {"text-green-400", "text-blue-400", "text-yellow-400"};

        List<Analysis> analysisList = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < 3; i++) {
            String team = teams[random.nextInt(teams.length)];
            String value;

            if (i == 0) {
                value = String.format("%.1f", random.nextDouble() * 5);
            } else if (i == 1) {
                value = String.format("%.1f", random.nextDouble() * 2);
            } else {
                value = random.nextInt(50) + "%";
            }

            Analysis analysis = new Analysis(titles[i], team, value, colors[i]);
            analysisList.add(analysis);
        }

        return analysisList;
    }

    // نموذج البيانات - الفريق
    class Team {
        private String name;
        private String logo;

        public Team(String name, String logo) {
            this.name = name;
            this.logo = logo;
        }

        public String getName() { return name; }
        public String getLogo() { return logo; }
    }

    // نموذج البيانات - الدوري
    class League {
        private String name;
        private String color;

        public League(String name, String color) {
            this.name = name;
            this.color = color;
        }

        public String getName() { return name; }
        public String getColor() { return color; }
    }

    // نموذج البيانات - المباراة
    class Match {
        private Team homeTeam;
        private Team awayTeam;
        private League league;
        private int homeScore;
        private int awayScore;
        private String time;
        private boolean isLive;
        private int aiPrediction;
        private String status;

        public Match(Team homeTeam, Team awayTeam, League league, int homeScore,
                     int awayScore, String time, boolean isLive, int aiPrediction, String status) {
            this.homeTeam = homeTeam;
            this.awayTeam = awayTeam;
            this.league = league;
            this.homeScore = homeScore;
            this.awayScore = awayScore;
            this.time = time;
            this.isLive = isLive;
            this.aiPrediction = aiPrediction;
            this.status = status;
        }

        // getters لكل الخصائص
        public Team getHomeTeam() { return homeTeam; }
        public Team getAwayTeam() { return awayTeam; }
        public League getLeague() { return league; }
        public int getHomeScore() { return homeScore; }
        public int getAwayScore() { return awayScore; }
        public String getTime() { return time; }
        public boolean isLive() { return isLive; }
        public int getAiPrediction() { return aiPrediction; }
        public String getStatus() { return status; }
    }

    // نموذج البيانات - الخبر
    class News {
        private String title;
        private String source;
        private String time;

        public News(String title, String source, String time) {
            this.title = title;
            this.source = source;
            this.time = time;
        }

        public String getTitle() { return title; }
        public String getSource() { return source; }
        public String getTime() { return time; }
    }

    // نموذج البيانات - التحليل
    class Analysis {
        private String title;
        private String team;
        private String value;
        private String color;

        public Analysis(String title, String team, String value, String color) {
            this.title = title;
            this.team = team;
            this.value = value;
            this.color = color;
        }

        public String getTitle() { return title; }
        public String getTeam() { return team; }
        public String getValue() { return value; }
        public String getColor() { return color; }
    }
}