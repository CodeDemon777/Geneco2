package com.geneco.service;

import com.geneco.model.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Resilient storage service that persists to MongoDB when reachable
 * and seamlessly falls back to a thread-safe in-memory store otherwise.
 */
@Service
public class DataStoreService {

  private static final Logger log = LoggerFactory.getLogger(DataStoreService.class);

  private final MongoTemplate mongoTemplate;
  private final AtomicBoolean mongoAvailable = new AtomicBoolean(false);

  private final Map<String, AdvocacyResource> stories = new ConcurrentHashMap<>();
  private final Map<String, AdvocacyCampaign> campaigns = new ConcurrentHashMap<>();
  private final Map<String, Opportunity> opportunities = new ConcurrentHashMap<>();
  private final Map<String, OpportunityApplication> applications = new ConcurrentHashMap<>();
  private final Map<String, PayEquityData> payEquityRecords = new ConcurrentHashMap<>();
  private final Map<String, PolicySimulation> simulations = new ConcurrentHashMap<>();
  private final Map<String, UserAccount> users = new ConcurrentHashMap<>();
  private final Map<String, NewsletterSubscriber> subscribers = new ConcurrentHashMap<>();

  @Autowired
  public DataStoreService(@Autowired(required = false) MongoTemplate mongoTemplate) {
    this.mongoTemplate = mongoTemplate;
  }

  @PostConstruct
  public void init() {
    detectMongo();
    seedInitialData();
  }

  private void detectMongo() {
    if (mongoTemplate == null) {
      log.info("MongoTemplate not configured; running with in-memory fallback storage.");
      mongoAvailable.set(false);
      return;
    }
    try {
      mongoTemplate.executeCommand("{ ping: 1 }");
      mongoAvailable.set(true);
      log.info("Connected to MongoDB successfully. Using MongoDB persistence.");
    } catch (Exception ex) {
      mongoAvailable.set(false);
      log.warn("MongoDB unreachable ({}). Using resilient in-memory storage fallback.", ex.getMessage());
    }
  }

  public boolean isMongoAvailable() {
    return mongoAvailable.get();
  }

  public String getStorageMode() {
    return mongoAvailable.get() ? "mongodb" : "in-memory";
  }

  public <T> List<T> findAll(Class<T> clazz, Map<String, T> fallbackMap) {
    if (mongoAvailable.get()) {
      try {
        return mongoTemplate.findAll(clazz);
      } catch (Exception ex) {
        log.warn("MongoDB read failed for {}: {}. Falling back to memory.", clazz.getSimpleName(), ex.getMessage());
        mongoAvailable.set(false);
      }
    }
    return new ArrayList<>(fallbackMap.values());
  }

  public <T> Optional<T> findById(String id, Class<T> clazz, Map<String, T> fallbackMap) {
    if (id == null || id.isBlank()) {
      return Optional.empty();
    }
    if (mongoAvailable.get()) {
      try {
        return Optional.ofNullable(mongoTemplate.findById(id, clazz));
      } catch (Exception ex) {
        log.warn("MongoDB findById failed for {}: {}. Falling back to memory.", clazz.getSimpleName(), ex.getMessage());
        mongoAvailable.set(false);
      }
    }
    return Optional.ofNullable(fallbackMap.get(id));
  }

  public <T> T save(T entity, Function<T, String> idGetter, java.util.function.BiConsumer<T, String> idSetter,
                    Map<String, T> fallbackMap) {
    if (idGetter.apply(entity) == null || idGetter.apply(entity).isBlank()) {
      idSetter.accept(entity, UUID.randomUUID().toString());
    }
    if (mongoAvailable.get()) {
      try {
        T saved = mongoTemplate.save(entity);
        fallbackMap.put(idGetter.apply(saved), saved);
        return saved;
      } catch (Exception ex) {
        log.warn("MongoDB save failed for {}: {}. Falling back to memory.", entity.getClass().getSimpleName(), ex.getMessage());
        mongoAvailable.set(false);
      }
    }
    fallbackMap.put(idGetter.apply(entity), entity);
    return entity;
  }

  // Expose fallback maps for services
  public Map<String, AdvocacyResource> storiesMap() { return stories; }
  public Map<String, AdvocacyCampaign> campaignsMap() { return campaigns; }
  public Map<String, Opportunity> opportunitiesMap() { return opportunities; }
  public Map<String, OpportunityApplication> applicationsMap() { return applications; }
  public Map<String, PayEquityData> payEquityMap() { return payEquityRecords; }
  public Map<String, PolicySimulation> simulationsMap() { return simulations; }
  public Map<String, UserAccount> usersMap() { return users; }
  public Map<String, NewsletterSubscriber> subscribersMap() { return subscribers; }

  private void seedInitialData() {
    seedStories();
    seedCampaigns();
    seedOpportunities();
    seedPayEquity();
    seedSimulations();
    seedDemoUser();
  }

  private void seedStories() {
    if (!findAll(AdvocacyResource.class, stories).isEmpty()) {
      return;
    }
    List<AdvocacyResource> seed = List.of(
        new AdvocacyResource(
            "story-1",
            "Breaking Through the Glass Ceiling",
            "Workplace Experiences",
            "Jane Doe",
            "After 10 years in tech, I finally secured a VP Engineering role. What made the difference was documenting every measurable outcome and building a coalition of peers who shared transparent compensation benchmarks.",
            false,
            24,
            new ArrayList<>(List.of(
                new AdvocacyResource.Comment("Maya Lin", "So inspiring! Transparent metrics changed my review too.", daysAgo(1))
            )),
            daysAgo(2)
        ),
        new AdvocacyResource(
            "story-2",
            "The Unexpected Salary Gap Discovery",
            "Salary Negotiations",
            "Anonymous",
            "I discovered a 22% pay gap between me and a colleague with the exact same scope. Using GenEco's Pay Equity Tracker data in my annual review, I calmly presented market evidence and secured an 18% equity adjustment.",
            true,
            42,
            new ArrayList<>(List.of(
                new AdvocacyResource.Comment("Elena R.", "Data removes the emotion from salary conversations. Well done!", daysAgo(1)),
                new AdvocacyResource.Comment("Priya S.", "Thank you for sharing exact percentages—this gives me courage.", hoursAgo(12))
            )),
            daysAgo(4)
        ),
        new AdvocacyResource(
            "story-3",
            "How Our Company Changed Its Parental Leave Policy",
            "Policy Impact",
            "Robert M.",
            "As an HR director, I modeled equal 16-week paid parental leave in the GenEco Policy Simulator. Showing leadership the projected retention ROI convinced the board—and turnover dropped 15% in the first six months.",
            false,
            37,
            new ArrayList<>(List.of(
                new AdvocacyResource.Comment("David K.", "Retention ROI is the language executives immediately understand.", daysAgo(2))
            )),
            daysAgo(6)
        ),
        new AdvocacyResource(
            "story-4",
            "Finding My First Board Mentor Through Community",
            "Mentorship & Support",
            "Amara Okafor",
            "Breaking into fintech leadership felt isolating until I joined a mentorship circle. Having a sponsor in the room when promotion slates were discussed transformed my career trajectory.",
            false,
            19,
            new ArrayList<>(),
            daysAgo(9)
        ),
        new AdvocacyResource(
            "story-5",
            "Negotiating Flexible Hours Without Stalling Promotion",
            "Leadership Challenges",
            "Sofia Alvarez",
            "I worried requesting hybrid caregiving flexibility would sideline me from director track. Setting clear output-based KPIs alongside my manager proved that flexibility and high impact reinforce each other.",
            false,
            31,
            new ArrayList<>(List.of(
                new AdvocacyResource.Comment("Hannah T.", "Output-based KPIs are key!", daysAgo(3))
            )),
            daysAgo(12)
        )
    );
    seed.forEach(s -> save(s, AdvocacyResource::getId, AdvocacyResource::setId, stories));
  }

  private void seedCampaigns() {
    if (!findAll(AdvocacyCampaign.class, campaigns).isEmpty()) {
      return;
    }
    List<AdvocacyCampaign> seed = List.of(
        new AdvocacyCampaign(
            "camp-1",
            "Pay Transparency in Every Job Posting",
            "Encourage employers across tech, finance, and healthcare to publish verified salary bands upfront on all open roles.",
            "Policy Reform",
            5000,
            3840,
            "Active",
            daysAgo(30)
        ),
        new AdvocacyCampaign(
            "camp-2",
            "Equal Paid Parental Leave Pledge",
            "Coalition calling on mid-to-large employers to provide gender-neutral paid family leave and return-to-work coaching.",
            "Workplace Equity",
            3000,
            2415,
            "Active",
            daysAgo(20)
        ),
        new AdvocacyCampaign(
            "camp-3",
            "Closing the Women Founders Capital Gap",
            "Expanding transparent angel and venture funding access for women-led startups in underserved regions.",
            "Capital Access",
            4000,
            2980,
            "Active",
            daysAgo(15)
        )
    );
    seed.forEach(c -> save(c, AdvocacyCampaign::getId, AdvocacyCampaign::setId, campaigns));
  }

  private void seedOpportunities() {
    if (!findAll(Opportunity.class, opportunities).isEmpty()) {
      return;
    }
    List<Opportunity> seed = List.of(
        new Opportunity(
            "opp-1",
            "Senior Data Scientist — People Analytics",
            "Job",
            "Technology",
            "San Francisco, United States",
            "TechForward Inc.",
            "Lead data science initiatives focused on addressing gender disparities in tech hiring, promotion velocity, and pay equity.",
            "https://geneco.org/apply/techforward-ds",
            daysFromNow(30),
            daysAgo(2),
            "$130,000 - $160,000",
            "Full-time (Hybrid)",
            "5+ years in analytics or ML; passion for equitable workforce systems.",
            18,
            true
        ),
        new Opportunity(
            "opp-2",
            "Women Entrepreneurs Innovation Grant",
            "Grant",
            "Finance",
            "United States",
            "Women's Economic Fund",
            "Non-dilutive capital for women-led startups tackling economic inequality, caregiving infrastructure, or financial inclusion.",
            "https://geneco.org/apply/wef-grant",
            daysFromNow(22),
            daysAgo(5),
            "Up to $50,000",
            "Equity-free grant",
            "Women-founded early-stage venture with active MVP or community pilot.",
            44,
            true
        ),
        new Opportunity(
            "opp-3",
            "Executive Leadership Mentorship Cohort",
            "Mentorship",
            "Technology",
            "Remote",
            "Equity Champions Network",
            "Pair 1:1 with Fortune 500 executives and board directors for six months of sponsorship, negotiation prep, and executive presence coaching.",
            "https://geneco.org/apply/ecn-mentorship",
            daysFromNow(18),
            daysAgo(3),
            "Fully Sponsored",
            "6-month virtual cohort",
            "Mid-to-senior professionals aiming for Director, VP, or C-suite roles.",
            63,
            true
        ),
        new Opportunity(
            "opp-4",
            "Financial Leadership & Negotiation Certificate",
            "Education",
            "Finance",
            "Remote",
            "Future Finance Academy",
            "12-week self-paced fellowship covering capital allocation, executive compensation negotiation, and board financial literacy.",
            "https://geneco.org/apply/ffa-cert",
            daysFromNow(45),
            daysAgo(4),
            "100% Scholarship Available",
            "12-week program",
            "Open to early and mid-career women and non-binary professionals globally.",
            51,
            true
        ),
        new Opportunity(
            "opp-5",
            "Director of Compensation Strategy",
            "Job",
            "Healthcare",
            "Boston, United States",
            "HealthEquity Solutions",
            "Architect transparent pay bands and lead annual gender pay audits across a 24,000-employee healthcare network.",
            "https://geneco.org/apply/healthequity-comp",
            daysFromNow(28),
            daysAgo(1),
            "$145,000 - $175,000",
            "Full-time",
            "7+ years total rewards / compensation analytics experience.",
            12,
            true
        ),
        new Opportunity(
            "opp-6",
            "Women in Rural Economics Micro-Grant",
            "Grant",
            "Government",
            "Africa",
            "Economic Growth Initiative",
            "Supporting women-led cooperatives and agritech initiatives that strengthen household income resilience in rural communities.",
            "https://geneco.org/apply/egi-rural",
            daysFromNow(40),
            daysAgo(6),
            "$5,000 - $25,000",
            "Direct project funding",
            "Community-anchored women-led organizations in emerging regions.",
            29,
            true
        ),
        new Opportunity(
            "opp-7",
            "Lead Policy Economist — Gender & Labor",
            "Job",
            "Government",
            "London, Europe",
            "Civic Prosperity Institute",
            "Conduct econometric research on childcare subsidies, parental leave uptake, and regional labor force participation.",
            "https://geneco.org/apply/cpi-economist",
            daysFromNow(35),
            daysAgo(7),
            "£78,000 - £94,000",
            "Full-time (Hybrid)",
            "Master's or PhD in Economics / Public Policy with strong empirical background.",
            15,
            true
        ),
        new Opportunity(
            "opp-8",
            "STEM Returners Career Re-entry Fellowship",
            "Mentorship",
            "Technology",
            "Asia",
            "BridgeBack Global",
            "Paid 16-week returnship with technical upskilling and dedicated engineering mentorship for professionals returning after caregiving breaks.",
            "https://geneco.org/apply/bridgeback-stem",
            daysFromNow(25),
            daysAgo(8),
            "$4,500/month stipend",
            "16-week returnship",
            "2+ years career break after prior STEM industry experience.",
            37,
            true
        ),
        new Opportunity(
            "opp-9",
            "Pay Equity Audit & Labor Law Clinic",
            "Education",
            "Education",
            "Europe",
            "Nordic Parity Lab",
            "Practical certification for HR leaders and union advocates on conducting statistically sound pay equity regression audits.",
            "https://geneco.org/apply/nordic-audit",
            daysFromNow(50),
            daysAgo(10),
            "Tuition Waived for Nonprofits",
            "8-week workshop",
            "HR, legal, or people operations practitioners.",
            21,
            true
        )
    );
    seed.forEach(o -> save(o, Opportunity::getId, Opportunity::setId, opportunities));
  }

  private void seedPayEquity() {
    if (!findAll(PayEquityData.class, payEquityRecords).isEmpty()) {
      return;
    }
    List<PayEquityData> seed = List.of(
        new PayEquityData("pe-1", "Software Engineer", "Technology", "United States", 5, 94000.0, "female", 108500.0, 91200.0, 15.9, "benchmark-tech-us", daysAgo(10)),
        new PayEquityData("pe-2", "Product Manager", "Technology", "San Francisco", 6, 128000.0, "female", 145000.0, 124700.0, 14.0, "benchmark-tech-sf", daysAgo(9)),
        new PayEquityData("pe-3", "Financial Analyst", "Finance", "New York", 4, 86000.0, "female", 104000.0, 84200.0, 19.0, "benchmark-fin-ny", daysAgo(8)),
        new PayEquityData("pe-4", "Registered Nurse", "Healthcare", "United States", 5, 81000.0, "female", 89500.0, 79800.0, 10.8, "benchmark-health-us", daysAgo(7)),
        new PayEquityData("pe-5", "Curriculum Lead", "Education", "Europe", 7, 64000.0, "female", 69800.0, 62900.0, 9.9, "benchmark-edu-eu", daysAgo(6)),
        new PayEquityData("pe-6", "Operations Manager", "Retail", "United States", 5, 68000.0, "female", 79500.0, 66800.0, 16.0, "benchmark-ret-us", daysAgo(5)),
        new PayEquityData("pe-7", "Industrial Engineer", "Manufacturing", "United States", 6, 84000.0, "female", 98200.0, 81500.0, 17.0, "benchmark-mfg-us", daysAgo(4)),
        new PayEquityData("pe-8", "Data Scientist", "Technology", "Remote", 5, 112000.0, "female", 126000.0, 109400.0, 13.2, "benchmark-tech-rem", daysAgo(3))
    );
    seed.forEach(p -> save(p, PayEquityData::getId, PayEquityData::setId, payEquityRecords));
  }

  private void seedSimulations() {
    if (!findAll(PolicySimulation.class, simulations).isEmpty()) {
      return;
    }
    PolicySimulation sim1 = new PolicySimulation();
    sim1.setId("sim-equal-pay-default");
    sim1.setName("Equal Pay Audit & Band Transparency");
    sim1.setPolicyType("equal-pay");
    sim1.setFocus("Corporate");
    sim1.setInvestment(500000);
    sim1.setTimeframe(5);
    sim1.setIntensity("moderate");
    sim1.setLabels(List.of("Year 0", "Year 1", "Year 2", "Year 3", "Year 4", "Year 5"));
    sim1.setWithPolicySeries(List.of(100.0, 107.0, 115.0, 124.0, 134.0, 145.0));
    sim1.setWithoutPolicySeries(List.of(100.0, 103.0, 106.0, 109.0, 113.0, 116.0));
    sim1.setRoiPercentage(215.0);
    sim1.setWomensEarningsLiftPct(24.3);
    sim1.setWorkforceParticipationLiftPct(12.7);
    sim1.setGdpImpactPct(1.4);
    sim1.setBaselineEarnings(52400);
    sim1.setProjectedEarnings(65133);
    sim1.setBaselinePayGapPct(19.2);
    sim1.setProjectedPayGapPct(7.8);
    sim1.setBaselineParticipationPct(68.2);
    sim1.setProjectedParticipationPct(80.9);
    sim1.setBaselineLeadershipPct(22.7);
    sim1.setProjectedLeadershipPct(31.9);
    sim1.setProductivityIndex(112.6);
    sim1.setCreatedAt(daysAgo(3));

    PolicySimulation sim2 = new PolicySimulation();
    sim2.setId("sim-childcare-default");
    sim2.setName("Subsidized Childcare & Caregiving Support");
    sim2.setPolicyType("childcare");
    sim2.setFocus("Government");
    sim2.setInvestment(750000);
    sim2.setTimeframe(5);
    sim2.setIntensity("aggressive");
    sim2.setLabels(List.of("Year 0", "Year 1", "Year 2", "Year 3", "Year 4", "Year 5"));
    sim2.setWithPolicySeries(List.of(100.0, 109.0, 119.0, 131.0, 144.0, 159.0));
    sim2.setWithoutPolicySeries(List.of(100.0, 103.0, 106.0, 109.0, 113.0, 116.0));
    sim2.setRoiPercentage(248.0);
    sim2.setWomensEarningsLiftPct(28.5);
    sim2.setWorkforceParticipationLiftPct(18.4);
    sim2.setGdpImpactPct(2.1);
    sim2.setBaselineEarnings(52400);
    sim2.setProjectedEarnings(67334);
    sim2.setBaselinePayGapPct(19.2);
    sim2.setProjectedPayGapPct(6.5);
    sim2.setBaselineParticipationPct(68.2);
    sim2.setProjectedParticipationPct(86.6);
    sim2.setBaselineLeadershipPct(22.7);
    sim2.setProjectedLeadershipPct(35.1);
    sim2.setProductivityIndex(118.2);
    sim2.setCreatedAt(daysAgo(2));

    save(sim1, PolicySimulation::getId, PolicySimulation::setId, simulations);
    save(sim2, PolicySimulation::getId, PolicySimulation::setId, simulations);
  }

  private void seedDemoUser() {
    boolean exists = findAll(UserAccount.class, users).stream()
        .anyMatch(u -> "demo@geneco.org".equalsIgnoreCase(u.getEmail()));
    if (!exists) {
      UserAccount demo = new UserAccount(
          "user-demo-1",
          "Maya Lin (Demo)",
          "demo@geneco.org",
          hashPassword("GenEco2026!"),
          "MEMBER",
          daysAgo(14)
      );
      save(demo, UserAccount::getId, UserAccount::setId, users);
    }
  }

  public static String hashPassword(String rawPassword) {
    try {
      byte[] salt = new byte[16];
      new SecureRandom().nextBytes(salt);
      PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, 65536, 256);
      SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
      byte[] hash = skf.generateSecret(spec).getEncoded();
      return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    } catch (Exception e) {
      try {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return Base64.getEncoder().encodeToString(md.digest(rawPassword.getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException ex) {
        throw new IllegalStateException(ex);
      }
    }
  }

  public static boolean verifyPassword(String rawPassword, String storedHash) {
    if (storedHash == null || rawPassword == null) {
      return false;
    }
    if (!storedHash.contains(":")) {
      return false;
    }
    try {
      String[] parts = storedHash.split(":");
      byte[] salt = Base64.getDecoder().decode(parts[0]);
      byte[] expected = Base64.getDecoder().decode(parts[1]);
      PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, 65536, 256);
      SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
      byte[] actual = skf.generateSecret(spec).getEncoded();
      return MessageDigest.isEqual(expected, actual);
    } catch (Exception e) {
      return false;
    }
  }

  private static Date daysAgo(int days) {
    return Date.from(Instant.now().minus(days, ChronoUnit.DAYS));
  }

  private static Date hoursAgo(int hours) {
    return Date.from(Instant.now().minus(hours, ChronoUnit.HOURS));
  }

  private static Date daysFromNow(int days) {
    return Date.from(Instant.now().plus(days, ChronoUnit.DAYS));
  }
}
