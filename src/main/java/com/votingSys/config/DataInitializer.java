package com.votingSys.config;

import com.votingSys.model.User;
import com.votingSys.model.Show;
import com.votingSys.service.UserService;
import com.votingSys.service.ShowService;
import com.votingSys.service.ContestantService;
import com.votingSys.service.AdService;
import com.votingSys.model.Advertisement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private ShowService showService;

    @Autowired
    private ContestantService contestantService;

    @Autowired
    private AdService adService;

    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }

    private void initializeData() {
        try {
            // Create admin user if not exists
            if (!userService.findByUsername("admin").isPresent()) {
                userService.registerUser("admin", "admin@votingsys.com", "password123");
                userService.updateUserRole("admin", User.Role.ADMIN);
                System.out.println("✅ Admin user created successfully!");
            }

            // Create sample regular users if not exist
            createUserIfNotExists("john_doe", "john@example.com", "password123");
            createUserIfNotExists("jane_smith", "jane@example.com", "password123");
            createUserIfNotExists("mike_wilson", "mike@example.com", "password123");
            createUserIfNotExists("sarah_jones", "sarah@example.com", "password123");

            // Create contestant users if not exist
            createContestantUserIfNotExists("alex_rodriguez", "alex@realitystars.com", "password123", "Alex", "Rodriguez");
            createContestantUserIfNotExists("emma_thompson", "emma@realitystars.com", "password123", "Emma", "Thompson");
            createContestantUserIfNotExists("marcus_johnson", "marcus@realitystars.com", "password123", "Marcus", "Johnson");
            createContestantUserIfNotExists("sofia_martinez", "sofia@realitystars.com", "password123", "Sofia", "Martinez");
            createContestantUserIfNotExists("david_chen", "david@realitystars.com", "password123", "David", "Chen");
            createContestantUserIfNotExists("rachel_green", "rachel@survival.com", "password123", "Rachel", "Green");
            createContestantUserIfNotExists("tom_bradley", "tom@survival.com", "password123", "Tom", "Bradley");
            createContestantUserIfNotExists("lisa_wang", "lisa@survival.com", "password123", "Lisa", "Wang");
            createContestantUserIfNotExists("jake_morrison", "jake@survival.com", "password123", "Jake", "Morrison");

            // Create sponsor users if not exist
            createSponsorUserIfNotExists("tech_sponsor", "sponsor@techcorp.com", "password123", "Tech", "Corp");
            createSponsorUserIfNotExists("fashion_sponsor", "sponsor@fashionbrand.com", "password123", "Fashion", "Brand");

            // Create shows if they don't exist
            Show realityStars = createShowIfNotExists("Reality Stars 2025",
                    "The ultimate reality show where contestants compete in various challenges to win the grand prize of $100,000!");

            Show survivalIsland = createShowIfNotExists("Survival Island",
                    "Contestants must survive on a remote island with limited resources. Only the strongest will prevail!");

            // Create contestants for Reality Stars 2025
            if (realityStars != null) {
                createContestantWithUserIfNotExists(realityStars.getId(), "alex_rodriguez", "Alex Rodriguez",
                        "A charismatic entrepreneur from Miami with a passion for adventure and business strategy.",
                        "Experienced in business strategy and team leadership. Alex brings a competitive edge and strategic thinking to every challenge.",
                        "https://via.placeholder.com/300x400?text=Alex+Rodriguez");

                createContestantWithUserIfNotExists(realityStars.getId(), "emma_thompson", "Emma Thompson",
                        "A talented chef from New York who brings creativity and determination to every challenge.",
                        "Professional chef with 10 years of experience. Emma's creativity in the kitchen translates to innovative problem-solving skills.",
                        "https://via.placeholder.com/300x400?text=Emma+Thompson");

                createContestantWithUserIfNotExists(realityStars.getId(), "marcus_johnson", "Marcus Johnson",
                        "A former military officer with exceptional leadership skills and physical prowess.",
                        "Former Army Captain with extensive leadership experience. Marcus excels in high-pressure situations and team coordination.",
                        "https://via.placeholder.com/300x400?text=Marcus+Johnson");

                createContestantWithUserIfNotExists(realityStars.getId(), "sofia_martinez", "Sofia Martinez",
                        "A social media influencer and fitness enthusiast who never backs down from a challenge.",
                        "Fitness influencer with 500K followers. Sofia combines physical strength with social strategy and never gives up.",
                        "https://via.placeholder.com/300x400?text=Sofia+Martinez");

                createContestantWithUserIfNotExists(realityStars.getId(), "david_chen", "David Chen",
                        "A tech genius and problem solver who uses his analytical mind to overcome obstacles.",
                        "Software engineer and tech entrepreneur. David's analytical approach and problem-solving skills give him a unique advantage.",
                        "https://via.placeholder.com/300x400?text=David+Chen");
            }

            // Create contestants for Survival Island
            if (survivalIsland != null) {
                createContestantWithUserIfNotExists(survivalIsland.getId(), "rachel_green", "Rachel Green",
                        "An outdoor enthusiast and survival expert with years of wilderness experience.",
                        "Professional wilderness guide with 15 years of outdoor experience. Rachel knows how to find food, water, and shelter in any environment.",
                        "https://via.placeholder.com/300x400?text=Rachel+Green");

                createContestantWithUserIfNotExists(survivalIsland.getId(), "tom_bradley", "Tom Bradley",
                        "A firefighter with incredible physical strength and mental toughness.",
                        "Veteran firefighter with exceptional physical fitness and mental resilience. Tom thrives under pressure and in dangerous situations.",
                        "https://via.placeholder.com/300x400?text=Tom+Bradley");

                createContestantWithUserIfNotExists(survivalIsland.getId(), "lisa_wang", "Lisa Wang",
                        "A marine biologist who knows how to find food and water in the most challenging environments.",
                        "Marine biologist with expertise in ocean ecosystems. Lisa's scientific knowledge helps her identify safe food sources and understand weather patterns.",
                        "https://via.placeholder.com/300x400?text=Lisa+Wang");

                createContestantWithUserIfNotExists(survivalIsland.getId(), "jake_morrison", "Jake Morrison",
                        "A former Navy SEAL with unmatched survival skills and strategic thinking.",
                        "Former Navy SEAL with elite survival training. Jake's military background and tactical mindset make him a formidable competitor.",
                        "https://via.placeholder.com/300x400?text=Jake+Morrison");
            }

            // Create sample advertisements
            createSampleAds();

            System.out.println("✅ Sample data initialized successfully!");

        } catch (Exception e) {
            System.err.println("⚠️ Error initializing sample data: " + e.getMessage());
        }
    }

    private void createUserIfNotExists(String username, String email, String password) {
        try {
            if (!userService.findByUsername(username).isPresent()) {
                // Use registerUserWithoutEmail for sample data to avoid sending welcome emails
                userService.registerUserWithoutEmail(username, email, password);
                System.out.println("Created sample user: " + username + " (no welcome email sent)");
            }
        } catch (Exception e) {
            System.err.println("Error creating user " + username + ": " + e.getMessage());
        }
    }

    private Show createShowIfNotExists(String title, String description) {
        try {
            if (!showService.existsByTitle(title)) {
                return showService.createShow(title, description);
            } else {
                // Return existing show
                return showService.getAllShows().stream()
                        .filter(show -> show.getTitle().equals(title))
                        .findFirst()
                        .orElse(null);
            }
        } catch (Exception e) {
            System.err.println("Error creating show " + title + ": " + e.getMessage());
            return null;
        }
    }


    private void createContestantUserIfNotExists(String username, String email, String password, String firstName, String lastName) {
        try {
            if (!userService.findByUsername(username).isPresent()) {
                // Use registerUserWithoutEmail for sample data to avoid sending welcome emails
                User user = userService.registerUserWithoutEmail(username, email, password);

                // Set first and last name
                user.setFirstName(firstName);
                user.setLastName(lastName);

                // Set role to CONTESTANT
                user.setRole(User.Role.CONTESTANT);

                // Save the updated user
                userService.saveUser(user);

                System.out.println("Created contestant user: " + username + " (" + firstName + " " + lastName + ")");
            }
        } catch (Exception e) {
            System.err.println("Error creating contestant user " + username + ": " + e.getMessage());
        }
    }

    private void createContestantWithUserIfNotExists(Long showId, String username, String name, String description, String bio, String imageUrl) {
        try {
            // Find the user by username
            User user = userService.findByUsername(username).orElse(null);
            if (user != null) {
                // Check if contestant already exists for this user and show
                boolean contestantExists = contestantService.findByUserId(user.getId())
                        .stream()
                        .anyMatch(c -> c.getShow().getId().equals(showId));

                if (!contestantExists) {
                    // Create contestant with user ID and bio
                    contestantService.createContestantWithUser(showId, user.getId(), name, description, bio, imageUrl);
                    System.out.println("Created contestant profile for user: " + username + " -> " + name);
                } else {
                    System.out.println("Contestant profile already exists for user: " + username);
                }
            } else {
                System.err.println("User not found for contestant: " + username);
            }
        } catch (Exception e) {
            System.err.println("Error creating contestant with user " + username + ": " + e.getMessage());
        }
    }

    private void createSponsorUserIfNotExists(String username, String email, String password, String firstName, String lastName) {
        try {
            if (!userService.findByUsername(username).isPresent()) {
                // Use registerUserWithoutEmail for sample data to avoid sending welcome emails
                User user = userService.registerUserWithoutEmail(username, email, password);

                // Set first and last name
                user.setFirstName(firstName);
                user.setLastName(lastName);

                // Set role to SPONSOR
                user.setRole(User.Role.SPONSOR);

                // Save the updated user
                userService.saveUser(user);

                System.out.println("Created sponsor user: " + username + " (" + firstName + " " + lastName + ")");
            }
        } catch (Exception e) {
            System.err.println("Error creating sponsor user " + username + ": " + e.getMessage());
        }
    }

    private void createSampleAds() {
        try {
            // Get sponsor users
            User techSponsor = userService.findByUsername("tech_sponsor").orElse(null);
            User fashionSponsor = userService.findByUsername("fashion_sponsor").orElse(null);

            if (techSponsor != null) {
                // Create tech ads
                adService.createAdvertisement(
                        techSponsor.getId(),
                        "Latest Tech Gadgets",
                        "Discover the newest smartphones, laptops, and smart devices at unbeatable prices!",
                        "https://via.placeholder.com/300x200?text=Tech+Gadgets",
                        "https://techcorp.com/products",
                        Advertisement.PlacementType.BANNER_TOP,
                        Advertisement.TargetAudience.ALL_USERS,
                        null, null, 1000.0, 0.50, 3
                );

                adService.createAdvertisement(
                        techSponsor.getId(),
                        "Smart Home Solutions",
                        "Transform your home with our AI-powered smart home devices and automation systems.",
                        "https://via.placeholder.com/200x300?text=Smart+Home",
                        "https://techcorp.com/smart-home",
                        Advertisement.PlacementType.SIDEBAR,
                        Advertisement.TargetAudience.DEDICATED_FANS,
                        null, null, 800.0, 0.75, 2
                );
            }

            if (fashionSponsor != null) {
                // Create fashion ads
                adService.createAdvertisement(
                        fashionSponsor.getId(),
                        "Summer Fashion Collection",
                        "Get ready for summer with our exclusive collection of trendy outfits and accessories!",
                        "https://via.placeholder.com/300x200?text=Summer+Fashion",
                        "https://fashionbrand.com/summer",
                        Advertisement.PlacementType.VOTING_MODAL,
                        Advertisement.TargetAudience.CASUAL_VIEWERS,
                        null, null, 1200.0, 0.60, 4
                );

                adService.createAdvertisement(
                        fashionSponsor.getId(),
                        "Designer Shoes Sale",
                        "Step up your style game with our premium designer shoes collection. Limited time offer!",
                        "https://via.placeholder.com/200x300?text=Designer+Shoes",
                        "https://fashionbrand.com/shoes",
                        Advertisement.PlacementType.RESULTS_PAGE,
                        Advertisement.TargetAudience.ALL_USERS,
                        null, null, 600.0, 0.40, 3
                );
            }

            System.out.println("✅ Sample advertisements created successfully!");

        } catch (Exception e) {
            System.err.println("⚠️ Error creating sample ads: " + e.getMessage());
        }
    }
}
