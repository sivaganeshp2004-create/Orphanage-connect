package com.orphanageconnect.config;

import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.Role;
import com.orphanageconnect.enums.TamilNaduDistrict;
import com.orphanageconnect.repository.OrphanageRepository;
import com.orphanageconnect.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final OrphanageRepository orphanageRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@orphanageconnect.org}")
    private String adminEmail;

    @Value("${app.admin.password:Admin@OC2026!}")
    private String adminPassword;

    @Value("${app.admin.name:System Administrator}")
    private String adminName;

    public DataInitializer(UserRepository userRepository,
                           OrphanageRepository orphanageRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.orphanageRepository = orphanageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initAdminUser();
        initSampleOrphanages();
    }

    private void initAdminUser() {
        if (!userRepository.existsByEmailIgnoreCase(adminEmail)) {
            User admin = new User();
            admin.setFullName(adminName);
            admin.setEmail(adminEmail.toLowerCase().trim());
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ROLE_ADMIN);
            admin.setEnabled(true);
            admin.setEmailVerified(true);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            log.info("Initialized default administrator account: {}", adminEmail);
        }
    }

    private void initSampleOrphanages() {
        if (orphanageRepository.countByApprovedTrue() == 0) {
            log.info("Seeding initial verified Tamil Nadu orphanages for demonstration...");

            createOrphanage(
                    "Anbu Karangal Children Home",
                    TamilNaduDistrict.CHENNAI.name(),
                    "No. 14, Gandhi Road, Tambaram East, Chennai - 600059",
                    "+91 94441 23456",
                    "contact@anbukarangal.org",
                    "Providing shelter, holistic education, nutritional care, and medical support for over 45 underprivileged orphaned and abandoned children since 2012.",
                    45,
                    "State Bank of India",
                    "34892100456",
                    "SBIN0001234",
                    "anbukarangal@sbi"
            );

            createOrphanage(
                    "Annai Teresa Karunai Illam",
                    TamilNaduDistrict.CHENNAI.name(),
                    "Plot 8, 2nd Cross Street, Velachery, Chennai - 600042",
                    "+91 98402 34567",
                    "care@annaiteresaillam.org",
                    "Dedicated care home nurturing young children with loving attention, formal schooling, vocational training, and extracurricular development.",
                    38,
                    "Indian Overseas Bank",
                    "012401000045678",
                    "IOBA0000124",
                    "annaiteresaillam@iob"
            );

            createOrphanage(
                    "Kovai Shanti Children Ashram",
                    TamilNaduDistrict.COIMBATORE.name(),
                    "32, Trichy Road, Singanallur, Coimbatore - 641005",
                    "+91 98945 67890",
                    "trust@kovaishanti.org",
                    "A registered non-profit trust empowering orphaned girls through quality English-medium education, digital literacy, and life-skills coaching.",
                    52,
                    "Canara Bank",
                    "1520101004321",
                    "CNRB0001520",
                    "kovaishanti@canara"
            );

            createOrphanage(
                    "Meenakshi Karunai Orphanage",
                    TamilNaduDistrict.MADURAI.name(),
                    "75, Alagar Kovil Main Road, Tallakulam, Madurai - 625002",
                    "+91 94431 87654",
                    "info@meenakshikarunai.org",
                    "Established in 2008 to support destitute children with healthy food, secure hostel facilities, values-based mentoring, and sports coaching.",
                    60,
                    "Bank of Baroda",
                    "27450100008899",
                    "BARB0TALLAK",
                    "meenakshikarunai@barodampay"
            );

            createOrphanage(
                    "Kaveri Arivalayam Children Home",
                    TamilNaduDistrict.TIRUCHIRAPPALLI.name(),
                    "18, Salai Road, Woraiyur, Tiruchirappalli - 620003",
                    "+91 97890 12345",
                    "support@kaveriarivalayam.org",
                    "Fostering education and emotional well-being for vulnerable children in the Cauvery delta region with complete living care and healthcare.",
                    34,
                    "Punjab National Bank",
                    "412500010007891",
                    "PUNB0412500",
                    "kaveriarivalayam@pnb"
            );

            createOrphanage(
                    "Salem Santhosha Home for Children",
                    TamilNaduDistrict.SALEM.name(),
                    "5/120, Omalur Main Road, Jagir Ammapalayam, Salem - 636302",
                    "+91 94422 55667",
                    "help@salemsanthosha.org",
                    "Compassionate residential home giving shelter, emotional healing, academic coaching, and higher education sponsorships to deserving youngsters.",
                    40,
                    "State Bank of India",
                    "38291004561",
                    "SBIN0004561",
                    "salemsanthosha@sbi"
            );

            createOrphanage(
                    "Thanjavur Marabu Anbu Illam",
                    TamilNaduDistrict.THANJAVUR.name(),
                    "42, Medical College Road, Thanjavur - 613004",
                    "+91 94862 33445",
                    "info@thanjavuranbu.org",
                    "Providing food, clothing, shelter, traditional values, and academic empowerment for orphans and semi-orphans from agrarian families.",
                    30,
                    "Union Bank of India",
                    "552202010012345",
                    "UBIN0552202",
                    "thanjavuranbu@unionbank"
            );

            createOrphanage(
                    "Nellai Nethaji Boys & Girls Home",
                    TamilNaduDistrict.TIRUNELVELI.name(),
                    "12, South Bypass Road, Vannarpettai, Tirunelveli - 627003",
                    "+91 98421 99887",
                    "trust@nellainethaji.org",
                    "Recognized non-profit providing a protective environment, primary and secondary schooling, and computer training for 48 bright students.",
                    48,
                    "Indian Bank",
                    "60481234567",
                    "IDIB000V012",
                    "nellainethaji@indianbk"
            );

            log.info("Initial sample orphanages successfully seeded.");
        }
    }

    private void createOrphanage(String name, String district, String address, String contact,
                                String email, String description, Integer count,
                                String bank, String account, String ifsc, String upi) {
        Orphanage o = new Orphanage();
        o.setOrphanageName(name);
        o.setDistrict(district);
        o.setAddress(address);
        o.setContact(contact);
        o.setEmail(email);
        o.setDescription(description);
        o.setChildrenCount(count);
        o.setBankName(bank);
        o.setAccountNumber(account);
        o.setIfscCode(ifsc);
        o.setUpiId(upi);
        o.setApproved(true);
        o.setCreatedAt(LocalDateTime.now().minusDays(10));
        o.setUpdatedAt(LocalDateTime.now().minusDays(10));
        orphanageRepository.save(o);
    }
}
